package base;

import javafx.scene.paint.Color;
import javafx.scene.shape.Path;

public class Leaf extends GardenSimBase {

    protected String color;
    protected float size;
    protected float grownDay;
    protected float angle;
    protected boolean fallen;
    protected float[][] outline = Shapes.LEAF;

    public Leaf(float[][] outline, String color, float size, float angle, float grownDay) {
        this(color, size, angle, grownDay);
        this.outline = outline;
    }

    public Leaf(String color, float size, float angle, float grownDay) {
        this.name = "Leaf";
        this.color = color;
        this.size = size;
        this.angle = angle;
        this.grownDay = grownDay;
    }

    @Override
    public void render() {
        Path blade = new Compositor(Shapes.toPoints(outline)).getPath();
        blade.setFill(Color.web(color));
        blade.setStroke(Color.web("#3E5522"));
        blade.setStrokeWidth(0.5);
        getChildren().add(blade);
        setRotate(angle);
        refresh();
    }

    @Override
    public void update(float currentDay) {
        if (fallen) return;
        float age = currentDay - grownDay;
        if (age < 12) {
            setScaleX(size * (0.4f + 0.6f * age / 12f));
            setScaleY(size * (0.4f + 0.6f * age / 12f));
        }
    }

    public void refresh() {
        setScaleX(fallen ? size * 0.9 : size);
        setScaleY(fallen ? size * 0.9 : size);
        setOpacity(fallen ? 0.4 : 1.0);
    }

    public void fall() {
        fallen = true;
        GardenLog.event(GardenLog.GROWTH, getName(), "fell");
        refresh();
    }

    public String getName() {
        return this.name;
    }

    public boolean isFallen() {
        return fallen;
    }

    public float getSize() {
        return size;
    }
}
