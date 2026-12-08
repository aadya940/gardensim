package base;

import javafx.scene.paint.Color;
import javafx.scene.shape.Path;
import javafx.scene.shape.StrokeLineJoin;

import java.util.ArrayList;
import java.util.List;

public abstract class Plant extends GardenSimBase {

    protected final List<Fruit> fruits = new ArrayList<>();
    protected final List<Leaf> leaves = new ArrayList<>();
    private final javafx.scene.Group foliage = new javafx.scene.Group();
    private int leavesDrawn = -1;

    // where leaves and fruit hang. zero radius = species draws no foliage.
    protected float canopyY = 0;
    protected float canopyRadius = 0;
    protected String[] leafTones = {"#6B8E3D", "#7CB342", "#5A7A30"};
    protected float[][] leafShape = Shapes.LEAF;
    protected float leafSize = 0.52f;
    protected int maxVisibleLeaves = 170;
    protected int maxVisibleFruit = 14;
    protected int leavesPerNode = 4;
    protected float depthScale = 1f;   // how far back it stands, 1 = front row

    protected boolean hasFruit;
    protected String color;
    protected int maxAge; // for lifecycle management.
    protected float growthRate; // some plants grow little, some a lot.
    protected float currAge = 0; // usually starts from zero (seed)
    protected boolean becomesTree;
    protected int plantToTreeTransition; // Age at which the plant becomes an adult.
    protected float reduceLeavesOnPrune = 0.4f; // remove 40% leaves on Harvest and flowers.
    protected float plantedDay;
    protected float lastWateredDay;
    protected float waterTolerance; // Days without water
    protected boolean alive=true;
    protected float diedOn = -1;
    // scale about (0,0), the point where the plant meets the ground. setScaleX
    // scales about the centre instead, which lifted young plants off the ground.
    private final javafx.scene.transform.Scale growth = new javafx.scene.transform.Scale(0.1, 0.1, 0, 0);   // seedling size until the first refresh
    protected int fruitCount;
    protected int leafCount;
    protected float leafFruitGrowthGradient; // will be implemented in subclasses grow()

    // health. 0 to 100, carried from day to day. thirst, temperature and pests
    // take it down, good days bring it back slowly. the plant dies at 0.
    protected int waterRequirement = 10;          // water used per day
    protected float minTemp = 40, maxTemp = 95;   // comfortable range, F
    protected final List<String> parasites = new ArrayList<>();
    protected float healRate = 2f;                // health regained per good day
    protected float hardiness = 1f;               // how well this one plant stands up to pests, set when planted
    private float water = -1;                     // stored water, filled on first update
    private float temperature = 70;               // today's, set by the Garden
    private float lastUpdate = -1;
    // pest -> {day it clears, how bad it is, day it started}
    private final java.util.Map<String, float[]> infested = new java.util.HashMap<>();
    private final javafx.scene.effect.ColorAdjust wilt = new javafx.scene.effect.ColorAdjust();
    private final javafx.scene.effect.ColorAdjust haze = new javafx.scene.effect.ColorAdjust();
    protected float depth = 1f;                   // 0 far back, 1 front row

    public Plant(float plantedDay) {
        // constructor.
        this.plantedDay = plantedDay;
        this.lastWateredDay = plantedDay;
        this.health = 100;
        getTransforms().add(growth);
        haze.setInput(wilt);      // depth haze on top of how sick it looks
        setEffect(haze);
    }

    public String getName() {
        return this.name;
    }

    @Override
    public void update(float currentDay) {
        // This is a general update mechanism.
        // This happens every day.
        if (!alive) return;

        currAge = currentDay - plantedDay;

        if (currAge >= maxAge) {
            die(null);
            return;
        }

        String cause = weather(currentDay);
        if (health <= 0) {
            die(cause);
            return;
        }

        grow();

        for (Fruit f : fruits) {
            f.update(currentDay);
        }
        dropFallenFruit();

        refresh();
    }

    /// One day of thirst, temperature, pests and age. Returns what hurt it
    /// most, for the log if it dies, or null if it was old age.
    private String weather(float day) {
        float dt = lastUpdate < 0 ? 0 : Math.max(0, day - lastUpdate);
        lastUpdate = day;
        if (water < 0) water = capacity();

        float thirst = 0, heat = 0, pests = 0, aging = 0;

        water -= waterRequirement * dt;
        if (water < 0) {
            thirst = 12 * dt;
            water = 0;
        }

        float off = temperature < minTemp ? minTemp - temperature
                  : temperature > maxTemp ? temperature - maxTemp : 0;
        heat = off * 0.6f * dt;

        infested.values().removeIf(v -> v[0] <= day);
        for (float[] v : infested.values()) pests += 9 * v[1] * dt / hardiness;   // 9 a day per level

        // the last 15% of a life runs health down to nothing, so an old plant
        // withers and browns before it goes rather than vanishing at full health
        float late = 0.85f * maxAge;
        if (currAge > late) aging = 100f / (maxAge - late) * dt;

        float harm = thirst + heat + pests + aging;
        if (harm > 0) health -= harm;
        else health = Math.min(100, health + healRate * dt);

        if (aging >= thirst && aging >= heat && aging >= pests) return null;   // old age, routine
        if (thirst >= heat && thirst >= pests) return "ran out of water";
        if (heat >= pests) return String.format("too %s at %.0fF", temperature > maxTemp ? "hot" : "cold", temperature);
        return "infested by " + String.join(", ", infested.keySet());
    }

    /// Stores this many days of water. waterTolerance keeps its old meaning:
    /// how long it lasts without any.
    public float capacity() {
        return waterRequirement * waterTolerance;
    }

    public void addWater(float amount) {
        if (water < 0) water = capacity();
        water = Math.min(capacity(), water + amount);
    }

    public void setTemperature(float fahrenheit) {
        this.temperature = fahrenheit;
    }

    /// Starts an infestation if this species is vulnerable to the pest. It
    /// clears by itself after the given number of days. Another outbreak of a
    /// pest that is already there makes it worse rather than longer, up to 5x.
    public boolean infest(String pest, float day, float days) {
        if (!alive || !parasites.contains(pest)) return false;
        float[] v = infested.get(pest);
        if (v == null) infested.put(pest, new float[]{day + days, 1, day});
        else v[1] = Math.min(5, v[1] + 1);
        return true;
    }

    /// The day the oldest current infestation started, for pest control to
    /// judge whether it would have noticed yet.
    public float infestedSince() {
        float first = Float.MAX_VALUE;
        for (float[] v : infested.values()) first = Math.min(first, v[2]);
        return first;
    }

    /// Pest control: ends infestations. Does not restore health.
    public void treat() {
        infested.clear();
    }

    public boolean isInfested() { return !infested.isEmpty(); }

    public float getHealth() { return health; }

    public void setHardiness(float h) { this.hardiness = h; }

    public int getWaterRequirement() { return waterRequirement; }

    public List<String> getParasites() { return parasites; }

    public float getWater() { return Math.max(0, water); }

    public void setDepth(float z) {
        // depth decides how far back it stands, how big it is, and how hazy
        depth = z;
        depthScale = 0.38f + 0.72f * z;
        haze.setBrightness((1 - z) * 0.26);
        haze.setSaturation(-(1 - z) * 0.45);
    }

    public float getDepth() { return depth; }

    protected float maturity() {
        int span = becomesTree ? plantToTreeTransition : maxAge;
        if (span <= 0) return 1f;
        return Math.min(1f, currAge / (float) span);
    }

    public void setDepthScale(float d) {
        this.depthScale = d;
    }

    public void refresh() {
        float s = (0.10f + 0.90f * maturity()) * depthScale;
        growth.setX(s);
        growth.setY(s);

        float sick = 1 - Math.max(0, health) / 100f;
        wilt.setSaturation(-0.7 * sick);
        wilt.setHue(-0.06 * sick);
        wilt.setBrightness(-0.18 * sick);

        refreshLeaves();
        refreshFruit();
    }

    protected void refreshLeaves() {
        if (canopyRadius <= 0) return;
        if (!getChildren().contains(foliage)) getChildren().add(foliage);

        int want = Math.clamp(leafCount / leavesPerNode, 0, maxVisibleLeaves);
        if (want == leavesDrawn) return;
        leavesDrawn = want;

        while (leaves.size() > want) {
            foliage.getChildren().remove(leaves.removeLast());
        }
        while (leaves.size() < want) {
            int i = leaves.size();
            double a = i * 2.39996;
            Leaf l = new Leaf(leafShape, leafTones[i % leafTones.length],
                              leafSize * (0.84f + (i % 7) * 0.05f),
                              (float) (Math.toDegrees(a) % 360), plantedDay + currAge);
            l.render();
            placeLeaf(l, i, want);
            leaves.add(l);
            foliage.getChildren().add(l);
        }

    }

    protected void placeLeaf(Leaf l, int i, int want) {
        // the spot depends only on the leaf's own index, never on how many
        // there are, so adding a leaf never moves the ones already there.
        // early leaves sit near the middle and the canopy fills outward.
        double a = i * 2.39996;
        double rad = canopyRadius * Math.sqrt((i + 3) / (maxVisibleLeaves + 3.0));
        l.setLayoutX(Math.cos(a) * rad);
        l.setLayoutY(canopyY + Math.sin(a) * rad * 0.8);
    }

    protected void refreshFruit() {
        int want = Math.min(maxVisibleFruit, (int) Math.sqrt(fruits.size() * 2.0));
        for (int i = 0; i < fruits.size(); i++) {
            Fruit f = fruits.get(i);
            boolean show = i < want;
            if (show && f.getChildren().isEmpty()) {
                f.render();
                placeFruit(f, i);
            }
            f.setVisible(show);
            if (show) f.refresh();
        }
    }

    protected void placeFruit(Fruit f, int index) {
        double a = index * 2.39996;
        double rad = canopyRadius * 0.78 * Math.sqrt((index + 1) / (double) maxVisibleFruit);
        f.setLayoutX(Math.cos(a) * rad);
        f.setLayoutY(canopyY + Math.sin(a) * rad * 0.85);
    }


    private void dropFallenFruit() {
        for (int i = fruits.size() - 1; i >= 0; i--) {
            Fruit f = fruits.get(i);
            if (!f.hasFallen()) continue;
            releasePerched(f);
            fruits.remove(i);
            getChildren().remove(f);
        }
        fruitCount = fruits.size();
    }

    /// An insect sitting on a fruit is a child of it. When the fruit falls,
    /// hand the insect back to the garden at the same spot, or it goes with it.
    private void releasePerched(Fruit f) {
        if (!(getParent() instanceof javafx.scene.Group world)) return;
        for (javafx.scene.Node n : new ArrayList<>(f.getChildren())) {
            if (!(n instanceof Insect)) continue;
            javafx.geometry.Point2D at = world.sceneToLocal(n.localToScene(0, 0));
            f.getChildren().remove(n);
            n.setLayoutX(at.getX());
            n.setLayoutY(at.getY());
            world.getChildren().add(n);
        }
    }

    protected void addFruit(Fruit f) {
        fruits.add(f);
        getChildren().add(f);
        fruitCount = fruits.size();
    }

    public List<Fruit> getFruits() {
        return fruits;
    }

    public double getGrowthScale() {
        return growth.getX();
    }

    public boolean isAlive() {
        return alive;
    }

    public float getDiedOn() {
        return diedOn;
    }

    public float getDepthScale() {
        return depthScale;
    }

    public int getLeafCount() {
        return leafCount;
    }

    public void loseLeaves(int n) {
        leafCount = Math.max(0, leafCount - n);
    }

    public void water(float currentDay) {
        // Actual Growth Happens here.
        lastWateredDay = currentDay;
        water = capacity();
    }

    public abstract void grow();
        // Plant specific Growth.
        // If exceeds max age, die.

    public abstract void convertToTree();

    /// A new plant of the same kind, for replacing this one when it dies.
    public abstract Plant seed(float day);

    public void harvest() {
        // the plants where hasFruit is true.
        GardenLog.event(GardenLog.TENDING, getName(), "harvested, " + fruits.size() + " fruit on the plant");
        int keep = (int) (fruits.size() * reduceLeavesOnPrune);
        while (fruits.size() > keep) {
            Fruit f = fruits.removeLast();
            getChildren().remove(f);
        }
        fruitCount = fruits.size();
    }

    public void prune() {
        // Common plan maintainence
        // Cut short leaf etc.
        // Cut short trunk if tree etc.
        // Cut flowers etc.
        // Need to implement in such a way that it reflects in the UI.
        GardenLog.event(GardenLog.TENDING, getName(), "pruned, leaves " + leafCount + " -> " + (int)(leafCount * reduceLeavesOnPrune));
        leafCount = (int)(leafCount * reduceLeavesOnPrune);
    }

    public void die() {
        die(null);
    }

    /// cause null means old age, which is routine and only tallied.
    public void die(String cause) {
        // Make invisible, use opacity.
        // Same for all classes.
        alive = false;
        diedOn = plantedDay + currAge;
        setOpacity(0);
        if (cause == null) {
            GardenLog.tally(GardenLog.DEATH, getName(), "died of old age at " + maxAge + " days");
        } else {
            GardenLog.event(GardenLog.DEATH, getName(),
                String.format("died at age %.0f of %d, %d leaves, %d fruit: %s",
                              currAge, maxAge, leafCount, fruits.size(), cause));
        }
    }

}
