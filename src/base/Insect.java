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

    protected Plant target;
    protected Randomizer rnd;
    protected float depth = 1f;        // matches the depthScale of what it visits
    protected float baseScale = 1f;
    protected float speed = 1.5f;
    protected double vx = 1, vy = 0;
    private float lastMoved = -1;
    private boolean wandering;
    private double homeX, homeY, wanderX, wanderY;

    public void setRandomizer(Randomizer r) { this.rnd = r; }

    public Plant getTarget() { return target; }

    public void setTarget(Plant p) { this.target = p; }

    public float getDepth() { return depth; }

    public boolean move(Plant tgt, float currentDay) {
        // returns true once it has arrived and fed, so the caller re-targets.
        if (!alive) return false;
        if (getParent() instanceof Fruit) return false;   // perched, fruit owns it
        if (tgt == null) {
            wander(currentDay);
            return false;
        }
        wandering = false;

        depth += (tgt.getDepthScale() - depth) * 0.035f;

        double lane = tgt.getLayoutY();
        double tx = tgt.getLayoutX();
        double ty = fly ? lane - 110 * tgt.getGrowthScale() : lane - 5;
        double dx = tx - getLayoutX(), dy = ty - getLayoutY();
        // move by elapsed days, not per call: at a fast clock a caterpillar
        // only gets a handful of calls in its 20 day life and would never
        // arrive anywhere.
        float dt = lastMoved < 0 ? 1 : Math.clamp(currentDay - lastMoved, 0.2f, 6f);
        lastMoved = currentDay;

        double dist = Math.hypot(dx, dy);
        double spd = speed * (0.45 + 0.55 * depth) * dt;

        if (dist <= spd * 2) {
            feed(tgt, currentDay);
            return true;
        }

        step(dx, dy, dist, spd, ty);

        double s = baseScale * depth;
        setScaleX(vx >= 0 ? s : -s);
        setScaleY(s);
        return false;
    }

    protected void step(double dx, double dy, double dist, double spd, double ty) {
        // crawl: steer toward the target with some inertia, so it curves.
        double ux = dx / dist, uy = dy / dist;
        vx += (ux - vx) * 0.16;
        vy += (uy - vy) * 0.16;
        double n = Math.hypot(vx, vy);
        if (n > 0) { vx /= n; vy /= n; }
        setLayoutX(getLayoutX() + vx * spd);
        setLayoutY(getLayoutY() + vy * spd);
    }

    /// Nothing alive to feed on: drift around where it was, searching,
    /// rather than freezing in place. Uses the species' own step(), so a bee
    /// still hops and a caterpillar still crawls.
    protected void wander(float currentDay) {
        float dt = lastMoved < 0 ? 1 : Math.clamp(currentDay - lastMoved, 0.2f, 6f);
        lastMoved = currentDay;
        if (!wandering) {
            wandering = true;
            homeX = getLayoutX();
            homeY = getLayoutY();
            pickWanderPoint();
        }
        double dx = wanderX - getLayoutX(), dy = wanderY - getLayoutY();
        double dist = Math.hypot(dx, dy);
        double spd = speed * (0.45 + 0.55 * depth) * dt * 0.6;   // slower when searching
        if (dist <= spd * 2) {
            pickWanderPoint();
            return;
        }
        step(dx, dy, dist, spd, wanderY);
        double s = baseScale * depth;
        setScaleX(vx >= 0 ? s : -s);
        setScaleY(s);
    }

    private void pickWanderPoint() {
        wanderX = homeX + rand(-200f, 200f);
        wanderY = fly ? homeY + rand(-50f, 30f) : homeY;
    }

    protected float rand(float lo, float hi) {
        return rnd == null ? (lo + hi) / 2f : rnd.range(lo, hi);
    }

    public abstract void feed(Plant plant, float currentDay);

    public void spray(float strength) {
        if (!alive) return;
        if (strength > pesticideResistance) {
            GardenLog.event(GardenLog.PEST, getName(),
                    String.format("killed by spray %.2f, resistance %.2f", strength, pesticideResistance));
            die();
        } else {
            GardenLog.event(GardenLog.PEST, getName(),
                    String.format("survived spray %.2f, resistance %.2f", strength, pesticideResistance));
        }
    }

    public void die() {
        alive = false;
        setOpacity(0);
        GardenLog.tally(GardenLog.DEATH, getName(),
            "died of old age at " + maxAge + " days");
    }

    public boolean isAlive() { return alive; }

    public boolean canFly() { return fly; }

    public String getColor() { return color; }

    public float getSize() { return size; }
}
