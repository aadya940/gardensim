package base;

/*
    Implements the notion of time for the garden.

    This basically takes the whole Garden Object that encapsulates everything
     as Input and calls the update method of all the objects contained inside it.

 */

public class GardenClock extends GardenSimBase {
    private float day = 0;
    private float speed = 1.0f; // Simulation speed

    // days per tick is speed * (1 + day/365) ^ curve.
    // curve 0 is linear. above 0 the first years play out slowly and later
    // ones accelerate, so a seedling and a 50 year tree are both watchable.
    private float curve = 0f;
    private float maxSpeed = 30f;
    private float dayLength = 1f; // sim days in one day/night cycle.

    public void tick() {
        day += daysPerTick();
    }

    public float daysPerTick() {
        float scaled = (float) (speed * Math.pow(1 + day / 365f, curve));
        return Math.min(scaled, maxSpeed);
    }

    public float getDay() {
        return day;
    }

    public void setSpeed(float speed) {
        this.speed = speed;
    }

    public float getSpeed() {
        return speed;
    }

    public void setCurve(float curve) {
        this.curve = curve;
    }

    public float getCurve() {
        return curve;
    }

    public void setMaxSpeed(float maxSpeed) {
        this.maxSpeed = maxSpeed;
    }

    public void setDayLength(float dayLength) {
        this.dayLength = dayLength;
    }

    public float getDayLength() {
        return dayLength;
    }

    public int getYear() {
        return (int) (day / 365);
    }

    public float phaseOfDay() {
        // 0..1 through one day/night cycle.
        float t = (day / dayLength) % 1f;
        return t < 0 ? t + 1f : t;
    }

    public boolean isDay() {
        return phaseOfDay() < 0.62f;
    }

    public String getPhase() {
        return isDay() ? "Day" : "Night";
    }
}
