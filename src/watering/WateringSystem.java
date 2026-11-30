package watering;

import base.GardenSimBase;
import base.Plant;

import java.util.ArrayList;
import java.util.List;

public class WateringSystem {
    private final List<Sprinkler> sprinklers = new ArrayList<>();
    private int lastActive = -1;
    private float lastLogged = -999;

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

        // a line a day is noise. log when the coverage changes, and a
        // heartbeat every 30 days so a quiet stretch is still accounted for.
        if (active.size() != lastActive || currentDay - lastLogged >= 30) {
            base.GardenLog.event(base.GardenLog.WATER, "WateringSystem",
                    plants.size() + " plants watered by " + active.size()
                    + " of " + sprinklers.size() + " sprinklers");
            lastActive = active.size();
            lastLogged = currentDay;
        }
    }

    public List<Sprinkler> getSprinklers() {
        return sprinklers;
    }

    public List<GardenSimBase> getNodes() {
        return new ArrayList<>(sprinklers);
    }
}
