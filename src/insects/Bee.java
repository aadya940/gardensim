package insects;

import base.Fruit;
import base.Insect;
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
    }

    @Override
    public void feed(Plant plant, float currentDay) {
        if (!alive) return;

        for (Fruit f : plant.getFruits()) {
            if (f.isEaten() || !f.isRipe()) continue;
            if (f.getChildren().contains(this)) return;
            f.getChildren().add(this);
            setLayoutX(0);
            setLayoutY(-9);
            logger.info(getName() + " pollinated " + plant.getName() + " on day " + currentDay);
            return;
        }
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
