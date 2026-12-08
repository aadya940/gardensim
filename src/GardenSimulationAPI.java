import base.GardenLog;
import base.Plant;
import garden.Garden;
import plants.AppleTree;
import plants.Bamboo;
import plants.Cactus;
import plants.CherryBlossom;
import plants.Grass;
import plants.Rose;
import watering.Sprinkler;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/// Grading API. No window. One real hour is one simulated day.
public class GardenSimulationAPI {
    private static final Path CONFIG = Path.of("garden-config.json");
    private static final Path LOG = Path.of("log.txt");

    private static final Map<String, Function<Float, Plant>> SPECIES = new LinkedHashMap<>();
    static {
        SPECIES.put("rose", Rose::new);
        SPECIES.put("grass", Grass::new);
        SPECIES.put("cactus", Cactus::new);
        SPECIES.put("bamboo", Bamboo::new);
        SPECIES.put("cherryblossom", CherryBlossom::new);
        SPECIES.put("appletree", AppleTree::new);
    }

    private Garden garden;
    private final List<String> kinds = new ArrayList<>();
    private long startNanos;
    private int daysDone;
    private final double secondsPerDay = Double.parseDouble(System.getProperty("garden.secondsPerDay", "3600"));

    public void initializeGarden() {
        try {
            GardenLog.close();
            Files.deleteIfExists(LOG);
            GardenLog.setFile(LOG);

            garden = new Garden(11);
            garden.getClock().setSpeed(1f);
            garden.getClock().setCurve(0f);
            garden.getClock().setMaxSpeed(1f);
            garden.setRainChance(0);
            garden.setPestChance(0);
            garden.setReseeding(false);
            garden.getPestControl().setSprayRate(1f);
            garden.getPestControl().setNoticeAfter(1);
            garden.startLog();

            Map<String, Integer> wanted = readConfig();
            kinds.clear();
            int x = 0;
            for (Map.Entry<String, Integer> e : wanted.entrySet()) {
                for (int i = 0; i < e.getValue(); i++) {
                    Plant p = SPECIES.get(e.getKey()).apply(-garden.getRandomizer().range(0, 60));
                    garden.plant(p, x, 1);
                    x += 20;
                    if (!kinds.contains(p.getName())) kinds.add(p.getName());
                }
            }
            for (int i = 0; i < 3; i++) garden.install(new Sprinkler("Sprinkler " + (char) ('A' + i), 6f), i * 300);

            daysDone = 0;
            startNanos = System.nanoTime();
            GardenLog.event(GardenLog.API, "initializeGarden",
                    alive() + " plants, " + kinds.size() + " kinds: " + String.join(", ", kinds));
        } catch (Throwable t) {
            failed("initializeGarden", t);
        }
        GardenLog.flush();
    }

    public Map<String, Object> getPlants() {
        Map<String, Object> out = new LinkedHashMap<>();
        List<String> names = new ArrayList<>();
        List<Integer> water = new ArrayList<>();
        List<List<String>> pests = new ArrayList<>();
        try {
            catchUp();
            for (String kind : kinds) {
                for (Plant p : garden.getPlants()) {
                    if (!p.isAlive() || !p.getName().equals(kind)) continue;
                    names.add(kind);
                    water.add(p.getWaterRequirement());
                    pests.add(new ArrayList<>(p.getParasites()));
                    break;
                }
            }
            GardenLog.event(GardenLog.API, "getPlants", names.size() + " kinds alive, plants alive " + alive());
        } catch (Throwable t) {
            failed("getPlants", t);
        }
        out.put("plants", names);
        out.put("waterRequirement", water);
        out.put("parasites", pests);
        GardenLog.flush();
        return out;
    }

    public void rain(int amount) {
        try {
            catchUp();
            garden.setRainToday(amount);
            GardenLog.event(GardenLog.API, "rain", amount + ", plants alive " + alive());
        } catch (Throwable t) {
            failed("rain", t);
        }
        GardenLog.flush();
    }

    public void temperature(int fahrenheit) {
        try {
            catchUp();
            garden.setTemperatureToday(fahrenheit);
            GardenLog.event(GardenLog.API, "temperature", fahrenheit + "F, plants alive " + alive());
        } catch (Throwable t) {
            failed("temperature", t);
        }
        GardenLog.flush();
    }

    public void parasite(String name) {
        try {
            catchUp();
            String pest = matchPest(name);
            if (pest == null) {
                GardenLog.event(GardenLog.API, "parasite", name + ": no plant here is vulnerable to it, plants alive " + alive());
            } else {
                int hit = garden.releasePest(pest, 12);
                GardenLog.event(GardenLog.API, "parasite", pest + ", " + hit + " plants infested, plants alive " + alive());
            }
        } catch (Throwable t) {
            failed("parasite", t);
        }
        GardenLog.flush();
    }

    public void getState() {
        try {
            catchUp();
            int total = garden.getPlants().size();
            GardenLog.event(GardenLog.STATE, "Garden",
                    "day " + daysDone + ", " + alive() + " of " + total + " plants alive");
            for (String kind : kinds) {
                int alive = 0, dead = 0, infested = 0;
                float health = 0;
                for (Plant p : garden.getPlants()) {
                    if (!p.getName().equals(kind)) continue;
                    if (p.isAlive()) {
                        alive++;
                        health += p.getHealth();
                        if (p.isInfested()) infested++;
                    } else {
                        dead++;
                    }
                }
                GardenLog.event(GardenLog.STATE, kind, String.format(
                        "%d alive, %d dead, average health %.0f, %d infested",
                        alive, dead, alive == 0 ? 0 : health / alive, infested));
            }
        } catch (Throwable t) {
            failed("getState", t);
        }
        GardenLog.flush();
    }

    private void catchUp() {
        if (garden == null) throw new IllegalStateException("initializeGarden() has not been called");
        long elapsed = System.nanoTime() - startNanos;
        int due = (int) (elapsed / 1e9 / secondsPerDay);
        while (daysDone < due) {
            garden.tick();
            daysDone++;
        }
    }

    private int alive() {
        int n = 0;
        for (Plant p : garden.getPlants()) if (p.isAlive()) n++;
        return n;
    }

    private String matchPest(String name) {
        if (name == null) return null;
        for (String pest : garden.getPests()) if (pest.equalsIgnoreCase(name.trim())) return pest;
        return null;
    }

    private Map<String, Integer> readConfig() {
        Map<String, Integer> wanted = new LinkedHashMap<>();
        try {
            String json = Files.readString(CONFIG);
            Matcher obj = Pattern.compile("\\{[^{}]*\\}").matcher(json);
            while (obj.find()) {
                String o = obj.group();
                Matcher n = Pattern.compile("\"name\"\\s*:\\s*\"([^\"]+)\"").matcher(o);
                Matcher a = Pattern.compile("\"amount\"\\s*:\\s*(\\d+)").matcher(o);
                if (!n.find() || !a.find()) continue;
                String key = n.group(1).toLowerCase().replaceAll("[^a-z]", "");
                if (!SPECIES.containsKey(key)) {
                    GardenLog.event(GardenLog.API, "config", "skipped \"" + n.group(1) + "\": not a plant this garden grows");
                    continue;
                }
                wanted.merge(key, Integer.parseInt(a.group(1)), Integer::sum);
            }
        } catch (Throwable t) {
            GardenLog.event(GardenLog.API, "config", "could not read " + CONFIG + " (" + t.getMessage() + "), using defaults");
        }
        for (String key : SPECIES.keySet()) {
            if (wanted.getOrDefault(key, 0) < 1) {
                wanted.put(key, 1);
                GardenLog.event(GardenLog.API, "config", "added one " + key + " so every kind is present");
            }
        }
        int total = wanted.values().stream().mapToInt(Integer::intValue).sum();
        if (total < 10) {
            wanted.merge("grass", 10 - total, Integer::sum);
            GardenLog.event(GardenLog.API, "config", "added " + (10 - total) + " grass to reach ten plants");
        }
        return wanted;
    }

    private void failed(String call, Throwable t) {
        GardenLog.event(GardenLog.API, call, "failed and was skipped: " + t);
    }
}
