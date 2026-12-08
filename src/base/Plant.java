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

    protected float canopyY = 0;
    protected float canopyRadius = 0;
    protected String[] leafTones = {"#6B8E3D", "#7CB342", "#5A7A30"};
    protected float[][] leafShape = Shapes.LEAF;
    protected float leafSize = 0.52f;
    protected int maxVisibleLeaves = 170;
    protected int maxVisibleFruit = 14;
    protected int leavesPerNode = 4;
    protected float depthScale = 1f;

    protected boolean hasFruit;
    protected String color;
    protected int maxAge;
    protected float growthRate;
    protected float currAge = 0;
    protected boolean becomesTree;
    protected boolean prunable;
    protected int plantToTreeTransition;
    protected float reduceLeavesOnPrune = 0.4f;
    protected float plantedDay;
    protected float lastWateredDay;
    protected float waterTolerance;
    protected boolean alive=true;
    protected float diedOn = -1;
    private final javafx.scene.transform.Scale growth = new javafx.scene.transform.Scale(0.1, 0.1, 0, 0);
    protected int fruitCount;
    protected int leafCount;
    protected float leafFruitGrowthGradient;

    protected int waterRequirement = 10;
    protected float minTemp = 40, maxTemp = 95;
    protected final List<String> parasites = new ArrayList<>();
    protected float healRate = 2f;
    protected float hardiness = 1f;
    private float water = -1;
    private float temperature = 70;
    private float lastUpdate = -1;
    private final java.util.Map<String, float[]> infested = new java.util.HashMap<>();
    private final javafx.scene.effect.ColorAdjust wilt = new javafx.scene.effect.ColorAdjust();
    private final javafx.scene.effect.ColorAdjust haze = new javafx.scene.effect.ColorAdjust();
    protected float depth = 1f;

    public Plant(float plantedDay) {
        this.plantedDay = plantedDay;
        this.lastWateredDay = plantedDay;
        this.health = 100;
        getTransforms().add(growth);
        haze.setInput(wilt);
        setEffect(haze);
    }

    public String getName() {
        return this.name;
    }

    @Override
    public void update(float currentDay) {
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

    private String weather(float day) {
        float dt = lastUpdate < 0 ? 0 : Math.max(0, day - lastUpdate);
        lastUpdate = day;
        if (water < 0) water = capacity();

        float thirst = 0, heat = 0, pests = 0, aging = 0;

        water -= waterRequirement * dt;
        if (water < 0) {
            thirst = 12 * dt / hardiness;
            water = 0;
        }

        float off = temperature < minTemp ? minTemp - temperature
                  : temperature > maxTemp ? temperature - maxTemp : 0;
        heat = off * 0.6f * dt / hardiness;

        infested.values().removeIf(v -> v[0] <= day);
        for (float[] v : infested.values()) pests += 9 * v[1] * dt / hardiness;

        float late = 0.85f * maxAge;
        if (currAge > late) aging = 100f / (maxAge - late) * dt;

        float harm = thirst + heat + pests + aging;
        if (harm > 0) health -= harm;
        else health = Math.min(100, health + healRate * dt);

        if (aging >= thirst && aging >= heat && aging >= pests) return null;
        if (thirst >= heat && thirst >= pests) return "ran out of water";
        if (heat >= pests) return String.format("too %s at %.0fF", temperature > maxTemp ? "hot" : "cold", temperature);
        return "infested by " + String.join(", ", infested.keySet());
    }

    public float capacity() {
        return waterRequirement * waterTolerance * hardiness;
    }

    public void addWater(float amount) {
        if (water < 0) water = capacity();
        water = Math.min(capacity(), water + amount);
    }

    public void setTemperature(float fahrenheit) {
        this.temperature = fahrenheit;
    }

    public boolean infest(String pest, float day, float days) {
        if (!alive || !parasites.contains(pest)) return false;
        float[] v = infested.get(pest);
        if (v == null) infested.put(pest, new float[]{day + days, 1, day});
        else v[1] = Math.min(5, v[1] + 1);
        return true;
    }

    public float infestedSince() {
        float first = Float.MAX_VALUE;
        for (float[] v : infested.values()) first = Math.min(first, v[2]);
        return first;
    }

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
        lastWateredDay = currentDay;
        water = capacity();
    }

    public abstract void grow();

    public abstract void convertToTree();

    public abstract Plant seed(float day);

    public boolean prune(int n) {
        if (!prunable || !alive) return false;
        leafCount = Math.max(0, Math.min(leafCount, maxVisibleLeaves * leavesPerNode) - n);
        refresh();
        return true;
    }

    public int harvest(int n) {
        if (!alive) return 0;
        int take = Math.min(n, fruits.size());
        for (int i = 0; i < take; i++) {
            Fruit f = fruits.removeLast();
            releasePerched(f);
            getChildren().remove(f);
        }
        fruitCount = fruits.size();
        if (take > 0) refresh();
        return take;
    }

    public void harvest() {
        GardenLog.event(GardenLog.TENDING, getName(), "harvested, " + fruits.size() + " fruit on the plant");
        int keep = (int) (fruits.size() * reduceLeavesOnPrune);
        while (fruits.size() > keep) {
            Fruit f = fruits.removeLast();
            getChildren().remove(f);
        }
        fruitCount = fruits.size();
    }

    public void prune() {
        GardenLog.event(GardenLog.TENDING, getName(), "pruned, leaves " + leafCount + " -> " + (int)(leafCount * reduceLeavesOnPrune));
        leafCount = (int)(leafCount * reduceLeavesOnPrune);
    }

    public void die() {
        die(null);
    }

    public void die(String cause) {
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
