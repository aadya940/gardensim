package base;

import javafx.scene.Group;

import java.util.UUID;

import java.util.logging.Logger; // logs all Operations.

public abstract class GardenSimBase extends Group {

    // Any object in the garden.
    // Keeps general traits like where it is placed.
    // Could build a UI with it.

    protected String name;          // Name. protected so base.plants can set it.
    UUID id = UUID.randomUUID();    // Unique ID.
    float health;                   // Plants, trees, insects etc can age and die.
    boolean interactable = true;    // If onClick handler should work or not.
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
// All objects of the garden extend this class.
