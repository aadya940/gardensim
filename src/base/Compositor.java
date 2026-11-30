package base;

import javafx.scene.shape.CubicCurveTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;

import java.util.ArrayList;

public class Compositor {

    protected Path path = new Path();

    public Compositor(ArrayList<ArrayList<Float>> points) {
        // Compositor takes in a set of points and
        // derives control points to build a spline.
        // This renders objects without complex composition of
        // unfit predefined java-fx shapes.

        int n = points.toArray().length;
        if (n < 3) return;

        path.getElements().add(new MoveTo(points.get(0).get(0), points.get(0).get(1)));

        for (int i = 0; i < n - 1; i++) {
            var point = points.get(i);
            float x1 = point.get(0);
            float y1 = point.get(1);
            var x2 = points.get(i + 1).get(0);
            var y2 = points.get(i + 1).get(1);
            float x0;
            float y0;
            float x3;
            float y3;

            var clampRight =   i == n - 2;
            var clampLeft =  i == 0;

            if (!clampRight && !clampLeft) {
                var prev = points.get(i - 1);
                var next = points.get(i + 2);

                x0 = prev.get(0);
                y0 = prev.get(1);

                x3 = next.get(0);
                y3 = next.get(1);
            } else {
                if (clampRight) {
                    var prev = points.get(i - 1);
                    x0 = prev.get(0);
                    y0 = prev.get(1);

                    x3 = x2;
                    y3 = y2;
                } else {
                    var next = points.get(i + 2);

                    x0 = x1;
                    y0 = y1;
                    x3 = next.get(0);
                    y3 = next.get(1);
                }
            }


        var c1x = x1 + (x2 - x0) / 6;
        var c1y = y1 + (y2 - y0) / 6;
        var c2x = x2 - (x3 - x1) / 6;
        var c2y = y2 - (y3 - y1) / 6;

        var curve = new CubicCurveTo(c1x, c1y, c2x, c2y, x2, y2);
        path.getElements().add(curve);
        }
    }

    public Path getPath() {
        return this.path;
    }
}
