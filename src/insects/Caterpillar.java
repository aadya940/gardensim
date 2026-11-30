package insects;

import base.GardenLog;
import base.Insect;
import javafx.scene.shape.Path;
import javafx.scene.shape.Line;
import javafx.scene.paint.Color;
import javafx.scene.Group;
import base.Shapes;
import base.Plant;

public class Caterpillar extends Insect {
    public Caterpillar(float bornDay) {
        super(bornDay);
        name = "Caterpillar";
        color = "#8BC34A";
        maxAge = 20;
        size = 0.6f;
        fly = false;
        favouriteFruit = null;
        eatRate = 2;
        pesticideResistance = 0.3f;
        speed = 1.2f;
    }

    @Override
    public void feed(Plant plant, float currentDay) {
        if (!alive) return;
        int before = plant.getLeafCount();
        plant.loseLeaves((int) eatRate);
        GardenLog.event(GardenLog.PEST, getName(), "ate " + (before - plant.getLeafCount())
                + " leaves off " + plant.getName() + ", " + plant.getLeafCount() + " left");
    }

    @Override
    public void render() {
        Group body = new Group();
        for (int i = 0; i < 8; i++) {
            double hump = Math.sin(i / 7.0 * Math.PI) * 4.5;
            double k = 0.62 + Math.sin(i / 7.0 * Math.PI) * 0.34;
            Path seg = shape(Shapes.SEGMENT, i % 2 == 0 ? "#7CB342" : "#8BC34A", "#466B1E");
            seg.setStrokeWidth(0.7);
            seg.setLayoutX(-22 + i * 6.4);
            seg.setLayoutY(-hump);
            seg.setScaleX(k);
            seg.setScaleY(k);
            body.getChildren().add(seg);

            if (i > 0 && i < 7 && i % 2 == 1) {
                Path foot = shape(Shapes.SEGMENT, "#558B2F", null);
                foot.setScaleX(0.22);
                foot.setScaleY(0.3);
                foot.setLayoutX(-22 + i * 6.4);
                foot.setLayoutY(4.4 - hump * 0.3);
                body.getChildren().add(foot);
            }
        }

        Path head = shape(Shapes.SEGMENT, "#689F38", "#33691E");
        head.setStrokeWidth(0.8);
        head.setLayoutX(29);
        head.setScaleX(0.95);
        head.setScaleY(0.95);

        Path eye = shape(Shapes.SEGMENT, "#1B2A14", null);
        eye.setScaleX(0.17);
        eye.setScaleY(0.2);
        eye.setLayoutX(31.5);
        eye.setLayoutY(-1.5);

        Line a1 = new Line(30, -5, 34, -11);
        Line a2 = new Line(32, -4.5, 37, -9);
        a1.setStroke(Color.web("#33691E")); a1.setStrokeWidth(0.9);
        a2.setStroke(Color.web("#33691E")); a2.setStrokeWidth(0.9);

        getChildren().addAll(body, head, eye, a1, a2);
    }
}
