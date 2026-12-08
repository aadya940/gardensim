package base;

import javafx.scene.Group;

import java.util.UUID;

import java.util.logging.Logger;

public abstract class GardenSimBase extends Group {
    protected String name;
    UUID id = UUID.randomUUID();
    float health;
    boolean interactable = true;
    boolean selected;

    protected final Logger logger = Logger.getLogger(getClass().getName());

    public void update(float currentDay) {
    }

    public void render(){}

    protected static javafx.scene.shape.Path shape(float[][] points, String fill, String stroke) {
        javafx.scene.shape.Path p = new Compositor(Shapes.toPoints(points)).getPath();
        if (fill != null) p.setFill(javafx.scene.paint.Color.web(fill));
        if (stroke != null) p.setStroke(javafx.scene.paint.Color.web(stroke));
        p.setStrokeWidth(1.2);
        p.setStrokeLineJoin(javafx.scene.shape.StrokeLineJoin.ROUND);
        return p;
    }

}
