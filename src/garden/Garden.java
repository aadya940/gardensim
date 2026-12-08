package garden;

import base.*;
import pestcontrol.PestControl;
import watering.Sprinkler;
import watering.WateringSystem;
import weather.Cloudy;
import weather.Rainy;
import weather.Sunny;

import java.util.ArrayList;
import java.util.List;

public class Garden extends GardenSimBase {

    private final GardenClock clock = new GardenClock();
    private final Randomizer rnd;
    private final WateringSystem watering = new WateringSystem();
    private final PestControl pestControl = new PestControl();

    private final List<Plant> plants = new ArrayList<>();
    private final List<Insect> insects = new ArrayList<>();
    private final List<Weather> climate = List.of(new Sunny(), new Rainy(), new Cloudy());

    private Weather weather = climate.get(0);
    private float weatherChange = 0.07f;
    private float sprinklerFails = 0.004f;   // chance a sprinkler is left off
    private float sprinklerFixed = 0.3f;     // chance someone notices
    private float groundSpan = 170;          // pixels between horizon and front edge
    private float wateringRate = 1f;         // chance the sprinklers run on a dry day
    private float rainChance = 0.34f;        // chance a weather reroll picks rain
    private boolean rerollWeather = false;   // set when the rain knob moves, so it acts the next day
    private float soil = 1f;                 // 0 dry to 1 soaked, rises when wet, dries over days
    private float lastSoilDay = -1;
    private float sproutChance = 0.15f;      // per day, for each empty spot in moist soil
    private float pestChance = 0.008f;       // per day, an outbreak of a random pest
    private float tempShift = 0;             // F added to the weather's own temperature
    private static final List<String> PESTS = List.of("Termite", "Locust");
    private float simulatedTo = 0;           // the day update() has been run up to
    private float germination = 10f;         // days a spot stays bare before a seed comes up
    private final java.util.Map<String, Integer> faults = new java.util.HashMap<>();

    public Garden(long seed) {
        this.name = "Garden";
        this.rnd = new Randomizer(seed);
    }

    public void setGroundSpan(float span) {
        this.groundSpan = span;
    }

    public void plant(Plant p, double x, double z) {
        // z 0 = far, 1 = near. sets how far back it stands and how big it reads.
        plant(p, x);
        p.setLayoutY(-(1 - z) * groundSpan);
        p.setDepth((float) z);
        p.refresh();   // size it now, not on its first update
    }

    public void startLog() {
        GardenLog.clock(0, "Day");
        GardenLog.event(GardenLog.GARDEN, "Garden",
                "simulation started, seed " + rnd.getSeed());
    }

    public void plant(Plant p, double x) {
        // plants of one kind are not identical: some stand up to pests better
        p.setHardiness(rnd.range(0.6f, 1.6f));
        p.render();
        p.setLayoutX(x);
        p.setLayoutY(0);
        plants.add(p);
        getChildren().add(p);
    }

    public void release(Insect i) {
        i.setRandomizer(rnd);
        insects.add(i);
        getChildren().add(i);
    }

    public void install(Sprinkler s, double x) {
        s.setLayoutX(x);
        watering.add(s);
        getChildren().add(s);
    }

    public void tick() {
        clock.tick();
        // a fast clock can jump many days in one tick. step through each day
        // rather than skipping them, or the sprinklers only run once per jump
        // and everything dies of thirst at high speed.
        float now = clock.getDay();
        while (simulatedTo < now) {
            simulatedTo = Math.min(now, simulatedTo + 1f);
            try {
                update(simulatedTo);
            } catch (Throwable ex) {
                GardenLog.event(GardenLog.GARDEN, "Garden",
                        "day failed, skipped: " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
            }
        }
    }

    @Override
    public void update(float currentDay) {
        GardenLog.clock(currentDay, clock.getPhase());

        // order matters: water before the plants check their tolerance.
        Weather was = weather;
        weather = nextWeather();
        if (was != weather) {
            GardenLog.event(GardenLog.WEATHER, weather.getName(),
                    String.format("%.0fC, rainfall %.0f, sun %.2f",
                            weather.getTemperature(), weather.getRainfall(), weather.getSunlight()));
        }

        for (Sprinkler s : watering.getSprinklers()) {
            if (s.isOn()) {
                if (rnd.chance(sprinklerFails)) s.turnOff();
            } else if (rnd.chance(sprinklerFixed)) {
                s.turnOn();
            }
        }

        // wateringRate is how reliably the sprinklers actually come on. at 0
        // they never run, and with no rain either the garden dies of thirst.
        boolean wet = weather.getRainfall() > 0;
        if (weather.needsWatering() && rnd.chance(wateringRate)) {
            watering.run(plants, currentDay);
            if (watering.getSprinklers().stream().anyMatch(Sprinkler::isOn)) wet = true;
        }
        // soil moisture follows the watering, drying out over about four days.
        // in simulated days, so it behaves the same at any speed.
        float dt = lastSoilDay < 0 ? 1 : Math.max(0, currentDay - lastSoilDay);
        lastSoilDay = currentDay;
        soil += ((wet ? 1f : 0f) - soil) * (1f - (float) Math.exp(-dt / 4f));

        if (rnd.chance(1f - (float) Math.pow(1 - pestChance, dt))) {
            releasePest(PESTS.get(Math.min(PESTS.size() - 1, (int) (rnd.nextFloat() * PESTS.size()))), 12);
        }

        if (rnd.chance(1f - (float) Math.pow(1 - pestControl.getSprayRate(), dt))) {
            pestControl.spray(plants, currentDay);
        }

        float fahrenheit = weather.getTemperature() * 9 / 5 + 32 + tempShift;
        for (Plant p : plants) {
            try {
                p.setTemperature(fahrenheit);
                weather.apply(p, currentDay);
                p.update(currentDay);
            } catch (Throwable ex) {
                // one sick plant must not stop the rest of the garden updating
                fault(p.getName(), ex);
            }
        }

        for (Insect i : insects) {
            try {
                if (i.getTarget() == null || i.getTarget().getOpacity() == 0) {
                    i.setTarget(rnd.pickTargetFor(i, plants));
                }
                if (i.move(i.getTarget(), currentDay)) {
                    i.setTarget(rnd.pickTargetFor(i, plants));
                }
                i.update(currentDay);
            } catch (Throwable ex) {
                fault(i.getName(), ex);
            }
        }

        reseed(currentDay, dt);
    }

    private Weather nextWeather() {
        // rainChance decides how often rain is picked, so it can be turned off
        // entirely. the dry options share what is left. a moved knob rerolls
        // straight away rather than waiting for the weather to change by itself.
        boolean reroll = rerollWeather || rnd.chance(weatherChange);
        rerollWeather = false;
        if (!reroll) return weather;
        // return the shared instances, so an unchanged pick compares equal and
        // is not logged as a change
        Weather sunny = climate.get(0), rainy = climate.get(1), cloudy = climate.get(2);
        if (rnd.chance(rainChance)) return rainy;
        return rnd.chance(0.5f) ? sunny : cloudy;
    }

    private void fault(String actor, Throwable ex) {
        // a permanently broken object would otherwise write a line a day.
        // report the first, then thin out.
        String key = actor + "/" + ex.getClass().getSimpleName();
        int n = faults.merge(key, 1, Integer::sum);
        if (n == 1 || n % 100 == 0) {
            GardenLog.event(GardenLog.GARDEN, actor,
                    "update failed, skipped: " + ex.getClass().getSimpleName()
                    + (n == 1 ? "" : " (" + n + " times)"));
        }
    }

    public Plant targetFor(Insect i) {
        return rnd.pickTargetFor(i, plants);
    }

    /// Dead spots come back as a seedling of the same kind, but only in soil
    /// that has stayed moist, and each spot by its own chance per day. Without
    /// the chance, a whole species replanted on the same frame after a die-off,
    /// grew up in step and died in step. Without the moisture rule, seedlings
    /// kept sprouting into ground too dry to keep them.
    private void reseed(float day, float dt) {
        if (!groundIsMoist()) return;
        float chance = 1f - (float) Math.pow(1 - sproutChance, dt);
        for (int i = 0; i < plants.size(); i++) {
            Plant p = plants.get(i);
            if (p.isAlive() || day - p.getDiedOn() < germination) continue;
            if (!rnd.chance(chance)) continue;
            Plant sprout = p.seed(day);
            GardenLog.tally(GardenLog.GARDEN, sprout.getName(), "sprouted where one died");
            replace(p, sprout);
        }
    }

    public void setGermination(float days) { this.germination = Math.max(0, days); }

    public void replace(Plant dead, Plant sprout) {
        int i = plants.indexOf(dead);
        if (i < 0) return;
        sprout.setHardiness(rnd.range(0.6f, 1.6f));
        sprout.render();
        sprout.setLayoutX(dead.getLayoutX());
        sprout.setLayoutY(dead.getLayoutY());
        sprout.setDepth(dead.getDepth());
        sprout.refresh();   // a new sprout must not be drawn full size for a frame
        plants.set(i, sprout);
        getChildren().remove(dead);
        getChildren().add(sprout);
    }

    public void replace(Insect dead, Insect born) {
        int i = insects.indexOf(dead);
        if (i < 0) return;
        born.setRandomizer(rnd);
        insects.set(i, born);
        getChildren().remove(dead);
        getChildren().add(born);
    }

    public GardenClock getClock() { return clock; }

    public Randomizer getRandomizer() { return rnd; }

    public WateringSystem getWatering() { return watering; }

    public PestControl getPestControl() { return pestControl; }

    public Weather getWeather() { return weather; }

    public void setWeatherChange(float chance) { this.weatherChange = chance; }

    public void setSprinklerFails(float chance) { this.sprinklerFails = chance; }

    public void setSprinklerFixed(float chance) { this.sprinklerFixed = chance; }

    public void setWateringRate(float rate) { this.wateringRate = Math.clamp(rate, 0f, 1f); }

    public float getWateringRate() { return wateringRate; }

    public void setRainChance(float chance) {
        this.rainChance = Math.clamp(chance, 0f, 1f);
        this.rerollWeather = true;
    }

    /// Seeds only take in ground that has had water in the last few days.
    /// With no sprinklers and no rain, dead plants are not replaced, so the
    /// garden really does die rather than cycling through seedlings forever.
    /// An outbreak: every plant vulnerable to this pest is infested for the
    /// given number of days. The Pests slider, the Release button and the
    /// grading API's parasite() all come through here.
    public int releasePest(String pest, float days) {
        int hit = 0;
        for (Plant p : plants) if (p.infest(pest, clock.getDay(), days)) hit++;
        GardenLog.event(GardenLog.PEST, pest, "outbreak, " + hit + " plants infested for " + (int) days + " days");
        return hit;
    }

    public int countInfested() {
        int n = 0;
        for (Plant p : plants) if (p.isAlive() && p.isInfested()) n++;
        return n;
    }

    public List<String> getPests() { return PESTS; }

    public void setPestChance(float chance) { this.pestChance = Math.clamp(chance, 0f, 1f); }

    public float getPestChance() { return pestChance; }

    public void setTemperatureShift(float fahrenheit) { this.tempShift = fahrenheit; }

    public float getTemperatureShift() { return tempShift; }

    public boolean hasLivingPlants() {
        for (Plant p : plants) if (p.isAlive()) return true;
        return false;
    }

    public boolean groundIsMoist() {
        return soil >= 0.6f;
    }

    public float getSoilMoisture() { return soil; }

    public float getRainChance() { return rainChance; }

    public List<Plant> getPlants() { return plants; }

    public List<Insect> getInsects() { return insects; }

    public float getDay() { return clock.getDay(); }
}
