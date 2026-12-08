package base;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Randomizer {
    private final Random rand;
    private final long seed;

    public Randomizer(long seed) {
        this.seed = seed;
        this.rand = new Random(seed);
    }

    public long getSeed() {
        return seed;
    }

    public boolean chance(float p) {
        return rand.nextFloat() < p;
    }

    public float nextFloat() {
        return rand.nextFloat();
    }

    public float range(float lo, float hi) {
        return lo + rand.nextFloat() * (hi - lo);
    }

    public Weather pickWeather(List<Weather> options) {
        if (options.isEmpty()) return null;
        return options.get(rand.nextInt(options.size()));
    }

    public Weather nextWeather(Weather current, List<Weather> options, float changeChance) {
        if (current != null && rand.nextFloat() >= changeChance) return current;
        return pickWeather(options);
    }

    public void assignInsects(List<Insect> insects, List<Plant> plants, float currentDay) {
        for (Insect i : insects) {
            if (!i.isAlive()) continue;
            Plant target = pickTargetFor(i, plants);
            if (target != null) {
                i.feed(target, currentDay);
            }
        }
    }

    public List<Plant> pickPestTargets(String pest, List<Plant> plants, float share) {
        List<Plant> open = new ArrayList<>();
        for (Plant p : plants) if (p.alive && p.getParasites().contains(pest)) open.add(p);
        java.util.Collections.shuffle(open, rand);
        int n = open.isEmpty() ? 0 : Math.max(1, Math.round(open.size() * share));
        return open.subList(0, n);
    }

    public Plant pickTargetFor(Insect insect, List<Plant> plants) {
        List<Plant> living = new ArrayList<>();
        List<Plant> preferred = new ArrayList<>();

        for (Plant p : plants) {
            if (!p.alive) continue;
            living.add(p);

            if (insect.favouriteFruit == null) continue;
            for (Fruit f : p.getFruits()) {
                if (!f.isEaten() && f.getName().equals(insect.favouriteFruit)) {
                    preferred.add(p);
                    break;
                }
            }
        }

        if (!preferred.isEmpty()) return preferred.get(rand.nextInt(preferred.size()));
        if (living.isEmpty()) return null;
        return living.get(rand.nextInt(living.size()));
    }
}
