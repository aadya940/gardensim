package base;

import javafx.scene.paint.Color;
import javafx.scene.shape.Path;
import javafx.scene.shape.Line;

public class Fruit extends GardenSimBase {
    protected String color;
    protected float size;
    protected float grownDay;
    protected float ripenAfter;
    protected boolean ripe;
    protected boolean eaten;
    protected float hangFor = 40;     // days a ripe fruit stays on before it falls
    private float ripeDay = -1, eatenDay = -1;
    private boolean fallen;
    private Path flesh;

    public Fruit(String name, String color, float size, float ripenAfter, float grownDay) {
        this.name = name;
        this.color = color;
        this.size = size;
        this.ripenAfter = ripenAfter;
        this.grownDay = grownDay;
    }

    @Override
    public void update(float currentDay) {
        // ripe fruit falls after a while and eaten fruit soon after, which is
        // what leaves room on the tree for the next crop
        if (eaten) {
            if (eatenDay < 0) eatenDay = currentDay;
            if (currentDay - eatenDay > 3) fallen = true;
            return;
        }
        if (!ripe && currentDay - grownDay >= ripenAfter) {
            ripe = true;
            ripeDay = currentDay;
            GardenLog.tally(GardenLog.FRUIT, getName(), "ripened after " + (int) ripenAfter + " days", 1000);
        }
        if (ripe && currentDay - ripeDay > hangFor) fallen = true;
    }

    public boolean hasFallen() { return fallen; }

    @Override
    public void render() {
        flesh = new Compositor(Shapes.toPoints(Shapes.APPLE)).getPath();
        flesh.setFill(Color.web(color));
        flesh.setStroke(Color.web("#2B1A12"));
        flesh.setStrokeWidth(0.7);
        flesh.setScaleX(size);
        flesh.setScaleY(size);

        Line stalk = new Line(0, -4 * size, 1.5 * size, -8 * size);
        stalk.setStroke(Color.web("#5D4037"));
        stalk.setStrokeWidth(1.1);

        Path leaf = new Compositor(Shapes.toPoints(Shapes.LEAF)).getPath();
        leaf.setFill(Color.web("#6B8E3D"));
        leaf.setScaleX(0.22 * size);
        leaf.setScaleY(0.22 * size);
        leaf.setLayoutX(2 * size);
        leaf.setLayoutY(-8 * size);

        getChildren().addAll(stalk, leaf, flesh);
        refresh();
    }

    public void refresh() {
        setScaleX(ripe ? 1.0 : 0.6);
        setScaleY(ripe ? 1.0 : 0.6);
        setOpacity(eaten ? 0.35 : 1.0);
        if (flesh != null) {
            flesh.setFill(ripe ? Color.web(color) : Color.web("#7CB342"));
        }
    }

    public void eat() {
        eaten = true;
        GardenLog.event(GardenLog.FRUIT, getName(), "eaten");
    }

    public String getName() { return name; }

    public String getColor() { return color; }

    public float getSize() { return size; }

    public boolean isRipe() { return ripe; }

    public boolean isEaten() { return eaten; }
}
