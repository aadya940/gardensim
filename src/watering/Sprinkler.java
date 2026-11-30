package watering;

import base.GardenSimBase;
import base.Plant;

public class Sprinkler extends GardenSimBase {
    protected float range;
    protected boolean on = true;
    protected int wateredToday;

    public Sprinkler(String name, float range) {
        this.name = name;
        this.range = range;
    }

    public void water(Plant plant, float currentDay) {
        if (!on) return;
        plant.water(currentDay);
        wateredToday++;
    }

    public void turnOn() {
        on = true;
        logger.info(getName() + " turned on.");
    }

    public void turnOff() {
        on = false;
        logger.info(getName() + " turned off.");
    }

    public void resetCount() {
        wateredToday = 0;
    }

    public String getName() { return name; }

    public boolean isOn() { return on; }

    public float getRange() { return range; }

    public int getWateredToday() { return wateredToday; }
}
