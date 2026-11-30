import base.GardenSimBase;
import insects.Bee;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

/// Views one object on its own, scaled up, for checking its shape.
/// Change the subject line to look at something else.
public class Preview extends Application {
    @Override
    public void start(Stage stage) {
        GardenSimBase subject = new Bee(0);

        subject.render();
        subject.setLayoutX(300);
        subject.setLayoutY(200);
        subject.setScaleX(20);
        subject.setScaleY(20);

        Pane root = new Pane(subject);
        Scene scene = new Scene(root, 600, 400, Color.web("#FAFAF5"));
        stage.setTitle("gardensim preview");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
