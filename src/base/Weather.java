package base;

public abstract class Weather extends GardenSimBase {
    protected float temperature;
    protected float rainfall;
    protected float sunlight;

    public String getName() {
        return this.name;
    }

    public void apply(Plant plant, float currentDay) {
        if (rainfall > 0) {
            plant.water(currentDay);
        }
    }

    public boolean needsWatering() {
        return rainfall <= 0;
    }

    public float getTemperature() { return temperature; }

    public float getRainfall() { return rainfall; }

    public float getSunlight() { return sunlight; }
}
