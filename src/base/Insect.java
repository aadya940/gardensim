package base;

public abstract class Insect extends GardenSimBase {
    protected String color;
    protected int maxAge;
    protected float size;
    protected boolean fly;
    protected String favouriteFruit;
    protected float bornDay;
    protected float currAge = 0;
    protected boolean alive = true;
    protected float eatRate;
    protected float pesticideResistance;

    public Insect(float bornDay) {
        this.bornDay = bornDay;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public void update(float currentDay) {
        if (!alive) return;

        currAge = currentDay - bornDay;

        if (currAge >= maxAge) {
            die();
        }
    }

    public abstract void feed(Plant plant, float currentDay);

    public void spray(float strength) {
        if (!alive) return;
        if (strength > pesticideResistance) {
            die();
        } else {
            logger.info(getName() + " survived a spray of strength " + strength);
        }
    }

    public void die() {
        alive = false;
        setOpacity(0);
        logger.info(getName() + " has died.");
    }

    public boolean isAlive() { return alive; }

    public boolean canFly() { return fly; }

    public String getColor() { return color; }

    public float getSize() { return size; }
}
