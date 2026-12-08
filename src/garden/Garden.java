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
    private float sprinklerFails = 0.004f;
    private float sprinklerFixed = 0.3f;
    private float groundSpan = 170;
    private float wateringRate = 1f;
    private float rainChance = 0.34f;
    private boolean rerollWeather = false;
    private float soil = 1f;
    private float lastSoilDay = -1;
    private float sproutChance = 0.15f;
    private boolean reseeding = true;
    private float pestChance = 0.008f;
    private float pestSpread = 0.25f;
    private float tempShift = 0;
    private float rainToday = 0;
    private Float tempToday = null;
    private static final List<String> PESTS = List.of("Termite", "Locust");
    private float simulatedTo = 0;
    private float germination = 10f;
    private final java.util.Map<String, Integer> faults = new java.util.HashMap<>();

    public Garden(long seed) {
        this.name = "Garden";
        this.rnd = new Randomizer(seed);
    }

    public void setGroundSpan(float span) {
        this.groundSpan = span;
    }

    public void plant(Plant p, double x, double z) {
        plant(p, x);
        p.setLayoutY(-(1 - z) * groundSpan);
        p.setDepth((float) z);
        p.refresh();
    }

    public void startLog() {
        GardenLog.clock(0, "Day");
        GardenLog.event(GardenLog.GARDEN, "Garden",
                "simulation started, seed " + rnd.getSeed());
    }

    public void plant(Plant p, double x) {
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

        float rainNow = rainToday;
        Float tempNow = tempToday;
        rainToday = 0;
        tempToday = null;
        if (rainNow > 0) {
            for (Plant p : plants) if (p.isAlive()) p.addWater(rainNow);
            GardenLog.event(GardenLog.WEATHER, "Rain", String.format("%.0f units of water to every plant", rainNow));
        }

        boolean wet = weather.getRainfall() > 0 || rainNow > 0;
        if (weather.needsWatering() && rainNow <= 0 && rnd.chance(wateringRate)) {
            watering.run(plants, currentDay);
            if (watering.getSprinklers().stream().anyMatch(Sprinkler::isOn)) wet = true;
        }
        float dt = lastSoilDay < 0 ? 1 : Math.max(0, currentDay - lastSoilDay);
        lastSoilDay = currentDay;
        soil += ((wet ? 1f : 0f) - soil) * (1f - (float) Math.exp(-dt / 4f));

        if (rnd.chance(1f - (float) Math.pow(1 - pestChance, dt))) {
            releasePest(PESTS.get(Math.min(PESTS.size() - 1, (int) (rnd.nextFloat() * PESTS.size()))), 12);
        }

        if (rnd.chance(1f - (float) Math.pow(1 - pestControl.getSprayRate(), dt))) {
            pestControl.spray(plants, currentDay);
        }

        float fahrenheit = tempNow != null ? tempNow : weather.getTemperature() * 9 / 5 + 32 + tempShift;
        if (tempNow != null) GardenLog.event(GardenLog.WEATHER, "Temperature", String.format("%.0fF for the day", fahrenheit));
        for (Plant p : plants) {
            try {
                p.setTemperature(fahrenheit);
                weather.apply(p, currentDay);
                p.update(currentDay);
            } catch (Throwable ex) {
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
        boolean reroll = rerollWeather || rnd.chance(weatherChange);
        rerollWeather = false;
        if (!reroll) return weather;
        Weather sunny = climate.get(0), rainy = climate.get(1), cloudy = climate.get(2);
        if (rnd.chance(rainChance)) return rainy;
        return rnd.chance(0.5f) ? sunny : cloudy;
    }

    private void fault(String actor, Throwable ex) {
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

    private void reseed(float day, float dt) {
        if (!reseeding || !groundIsMoist()) return;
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

    public void setReseeding(boolean on) { this.reseeding = on; }

    public void replace(Plant dead, Plant sprout) {
        int i = plants.indexOf(dead);
        if (i < 0) return;
        sprout.setHardiness(rnd.range(0.6f, 1.6f));
        sprout.render();
        sprout.setLayoutX(dead.getLayoutX());
        sprout.setLayoutY(dead.getLayoutY());
        sprout.setDepth(dead.getDepth());
        sprout.refresh();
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

    public int releasePest(String pest, float days) {
        int hit = 0;
        for (Plant p : rnd.pickPestTargets(pest, plants, pestSpread)) if (p.infest(pest, simulatedTo, days)) hit++;
        GardenLog.event(GardenLog.PEST, pest, "outbreak, " + hit + " plants infested for " + (int) days + " days");
        return hit;
    }

    public void prune(int leaves) {
        int trees = 0;
        for (Plant p : plants) if (p.prune(leaves)) trees++;
        GardenLog.event(GardenLog.TENDING, "Gardener", "pruned " + leaves + " leaves from each of " + trees + " trees");
    }

    public void harvest(int each) {
        int picked = 0;
        for (Plant p : plants) picked += p.harvest(each);
        GardenLog.event(GardenLog.TENDING, "Gardener", "harvested " + picked + " fruit");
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

    public void setRainToday(float amount) { this.rainToday = Math.max(0, amount); }

    public void setTemperatureToday(float fahrenheit) { this.tempToday = fahrenheit; }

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
