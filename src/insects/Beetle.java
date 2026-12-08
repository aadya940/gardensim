package insects;

import base.Fruit;
import base.GardenLog;
import base.Insect;
import javafx.scene.shape.Path;
import javafx.scene.shape.Line;
import javafx.scene.paint.Color;
import javafx.scene.Group;
import base.Shapes;
import base.Plant;

public class Beetle extends Insect {
    public Beetle(float bornDay) {
        super(bornDay);
        name = "Beetle";
        color = "#4E342E";
        maxAge = 300;
        size = 1.0f;
        fly = false;
        favouriteFruit = "Apple";
        eatRate = 1;
        pesticideResistance = 0.6f;
        speed = 1.5f;
        baseScale = 0.8f;
    }

    @Override
    public void feed(Plant plant, float currentDay) {
        if (!alive) return;

        for (Fruit f : plant.getFruits()) {
            if (f.isEaten() || !f.isRipe() || !f.isVisible() || f.getChildren().isEmpty()) continue;   // drawn fruit only
            if (!f.getName().equals(favouriteFruit)) continue;

            GardenLog.event(GardenLog.PEST, getName(), "ate a ripe " + f.getName() + " from " + plant.getName());
            f.eat();
            if (!f.getChildren().contains(this)) f.getChildren().add(this);
            setLayoutX(0);
            setLayoutY(-7);
            return;
        }
    }

    @Override
    public void render() {
        Group legs = new Group();
        for (int i = 0; i < 3; i++) {
            for (int s = -1; s <= 1; s += 2) {
                Path l = shape(Shapes.LEG, null, "#2B1A12");
                l.setStrokeWidth(1.5);
                l.setLayoutX(-8 + i * 8);
                l.setScaleY(s);
                legs.getChildren().add(l);
            }
        }

        Path head = shape(Shapes.BEETLE_HEAD, "#3E2723", "#2B1A12");
        head.setStrokeWidth(0.8);
        head.setLayoutX(17);

        Path shell = shape(Shapes.BEETLE_SHELL, color, "#2B1A12");
        Line split = new Line(-15, 0, 13, 0);
        split.setStroke(Color.web("#2B1A12"));
        split.setStrokeWidth(1.0);

        getChildren().addAll(legs, head, shell, split);
    }
}
