package insects;

import base.Fruit;
import base.GardenLog;
import base.Insect;
import javafx.scene.Group;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Path;
import base.Shapes;
import base.Plant;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;

public class Bee extends Insect {
    public Bee(float bornDay) {
        super(bornDay);
        name = "Bee";
        color = "#FBC02D";
        maxAge = 45;
        size = 0.2f;
        fly = true;
        favouriteFruit = "Apple";
        eatRate = 0;
        pesticideResistance = 0.2f;
        speed = 4.2f;
        baseScale = 1f;
    }

    @Override
    public void feed(Plant plant, float currentDay) {
        if (!alive) return;

        for (Fruit f : plant.getFruits()) {
            if (f.isEaten() || !f.isRipe() || !f.isVisible() || f.getChildren().isEmpty()) continue;   // drawn fruit only
            if (f.getChildren().contains(this)) return;
            f.getChildren().add(this);
            setLayoutX(0);
            setLayoutY(-9);
            GardenLog.event(GardenLog.PEST, getName(), "pollinated " + plant.getName() + ", settled on a ripe " + f.getName());
            return;
        }
    }

    private boolean hopping;
    private static final double GRAVITY = 0.115;

    // the trail sits in the bee's parent, not inside the bee: it has to stay
    // where the bee has been, not travel with it.
    private final Circle[] trail = new Circle[9];
    private Group trailHome;   // where the trail was put, which is not always the current parent

    private void layTrail() {
        if (!(getParent() instanceof Group world)) return;
        if (trailHome == null) {
            int at = world.getChildren().indexOf(this);
            for (int i = 0; i < trail.length; i++) {
                Circle c = new Circle(1.9);
                c.setFill(Color.web("#FFF59D"));
                c.setOpacity(0.30 * (1 - i / (double) trail.length));
                trail[i] = c;
            }
            world.getChildren().addAll(Math.max(0, at), java.util.Arrays.asList(trail));
            trailHome = world;
        }
        for (int i = trail.length - 1; i > 0; i--) {
            trail[i].setLayoutX(trail[i - 1].getLayoutX());
            trail[i].setLayoutY(trail[i - 1].getLayoutY());
        }
        trail[0].setLayoutX(getLayoutX());
        trail[0].setLayoutY(getLayoutY());
        for (int i = 0; i < trail.length; i++) {
            trail[i].setRadius(1.9 * depth * (1 - i / (double) trail.length));
            trail[i].setVisible(isVisible());
        }
    }

    @Override
    public void die() {
        super.die();
        // remove from where the trail actually lives: a bee that dies perched
        // on a fruit has a different parent than the one holding its trail.
        if (trailHome != null) {
            trailHome.getChildren().removeAll(trail);
            trailHome = null;
        }
    }

    @Override
    protected void step(double dx, double dy, double dist, double spd, double ty) {
        // a bee lobs itself: each hop is an arc aimed at the target, then
        // it relaunches. flight time and loft vary per hop.
        if (!hopping) {
            double flight = Math.clamp(dist / (spd * 0.9), 6, 34) * rand(0.8f, 1.25f);
            vx = dx / flight;
            vy = dy / flight - 0.5 * GRAVITY * flight - rand(0.2f, 1.3f);
            hopping = true;
        }
        vy += GRAVITY;
        setLayoutX(getLayoutX() + vx);
        setLayoutY(getLayoutY() + vy);
        setRotate(Math.toDegrees(Math.atan2(vy, Math.max(0.4, Math.abs(vx)))) * 0.55);
        if (vy > 0 && getLayoutY() >= ty) hopping = false;
        layTrail();
    }

    @Override
    public void render() {
        Path sting = shape(Shapes.STINGER, "#2B1A12", null);
        sting.setLayoutX(-11);

        Path body = shape(Shapes.BEE_BODY, color, "#2B1A12");
        Line s1 = new Line(-4, -6, -4, 6);
        Line s2 = new Line(2, -6.5, 2, 6.5);
        s1.setStroke(Color.web("#2B1A12")); s1.setStrokeWidth(2.3);
        s2.setStroke(Color.web("#2B1A12")); s2.setStrokeWidth(2.3);

        Path wing = shape(Shapes.BEE_WING, "#E3F2FD", "#90A4AE");
        wing.setStrokeWidth(0.6);
        wing.setLayoutX(-2);
        wing.setLayoutY(-5);
        wing.setOpacity(0.85);

        getChildren().addAll(sting, body, s1, s2, wing);
    }
}
