package watering;

import base.GardenSimBase;
import base.Plant;

import java.util.ArrayList;
import java.util.List;

public class WateringSystem {
    private final List<Sprinkler> sprinklers = new ArrayList<>();

    public void add(Sprinkler s) {
        sprinklers.add(s);
    }

    public void run(List<Plant> plants, float currentDay) {
        List<Sprinkler> active = new ArrayList<>();
        for (Sprinkler s : sprinklers) {
            s.resetCount();
            if (s.isOn()) active.add(s);
        }

        if (active.isEmpty()) return;

        for (int i = 0; i < plants.size(); i++) {
            active.get(i % active.size()).water(plants.get(i), currentDay);
        }
    }

    public List<Sprinkler> getSprinklers() {
        return sprinklers;
    }

    public List<GardenSimBase> getNodes() {
        return new ArrayList<>(sprinklers);
    }
}
