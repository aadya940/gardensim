package garden;

import base.*;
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

    private final List<Plant> plants = new ArrayList<>();
    private final List<Insect> insects = new ArrayList<>();
    private final List<Weather> climate = List.of(new Sunny(), new Rainy(), new Cloudy());

    private Weather weather = new Sunny();
    private float weatherChange = 0.07f;
    private float sprinklerFails = 0.004f;   // chance a sprinkler is left off
    private float sprinklerFixed = 0.3f;     // chance someone notices
    private float groundSpan = 170;          // pixels between horizon and front edge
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
        p.setDepthScale((float) (0.38 + 0.72 * z));
    }

    public void startLog() {
        GardenLog.clock(0, "Day");
        GardenLog.event(GardenLog.GARDEN, "Garden",
                "simulation started, seed " + rnd.getSeed());
    }

    public void plant(Plant p, double x) {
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
        try {
            update(clock.getDay());
        } catch (Throwable ex) {
            GardenLog.event(GardenLog.GARDEN, "Garden",
                    "day failed, skipped: " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
    }

    @Override
    public void update(float currentDay) {
        GardenLog.clock(currentDay, clock.getPhase());

        // order matters: water before the plants check their tolerance.
        Weather was = weather;
        weather = rnd.nextWeather(weather, climate, weatherChange);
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

        if (weather.needsWatering()) {
            watering.run(plants, currentDay);
        }

        for (Plant p : plants) {
            try {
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

    public void replace(Plant dead, Plant sprout) {
        int i = plants.indexOf(dead);
        if (i < 0) return;
        sprout.render();
        sprout.setLayoutX(dead.getLayoutX());
        sprout.setLayoutY(dead.getLayoutY());
        sprout.setDepthScale(dead.getDepthScale());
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

    public Weather getWeather() { return weather; }

    public void setWeatherChange(float chance) { this.weatherChange = chance; }

    public void setSprinklerFails(float chance) { this.sprinklerFails = chance; }

    public void setSprinklerFixed(float chance) { this.sprinklerFixed = chance; }

    public List<Plant> getPlants() { return plants; }

    public List<Insect> getInsects() { return insects; }

    public float getDay() { return clock.getDay(); }
}
