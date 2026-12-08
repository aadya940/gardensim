package plants;

import base.Plant;
import javafx.scene.transform.Rotate;
import javafx.scene.Group;
import javafx.scene.shape.Path;
import base.Shapes;

public class Rose extends Plant {
    private float pendingLeaves;

    public Rose(float plantedDay) {
        super(plantedDay);
        name = "Rose";
        color = "#C2185B";
        hasFruit = false;
        maxAge = 2555;
        growthRate = 0.8f;
        waterTolerance = 10;
        waterRequirement = 10;
        minTemp = 40;
        maxTemp = 95;
        parasites.addAll(java.util.List.of("Aphid", "Beetle"));
        becomesTree = false;
        plantToTreeTransition = -1;
        leafFruitGrowthGradient = 0;
        reduceLeavesOnPrune = 0.5f;
        canopyY = -46;
        canopyRadius = 15;
        leafSize = 0.5f;
        leavesPerNode = 60;
        maxVisibleLeaves = 14;
    }

    @Override
    public void grow() {
        pendingLeaves += growthRate;
        int whole = (int) pendingLeaves;
        leafCount += whole;
        pendingLeaves -= whole;
    }

    @Override
    public void prune() {
        super.prune();
        pendingLeaves += growthRate * 2;
    }

    @Override
    public void convertToTree() {
    }

    @Override
    public void render() {
        Group bloom = new Group();
        for (int i = 0; i < 7; i++) {
            Path pet = shape(Shapes.PETAL, "#D81B60", "#880E4F");
            pet.setStrokeWidth(0.9);
            pet.getTransforms().add(new Rotate(i * 51.4, 0, 0));
            bloom.getChildren().add(pet);
        }
        Path core = shape(Shapes.PETAL, "#F06292", "#880E4F");
        core.setScaleX(0.5);
        core.setScaleY(0.5);
        bloom.getChildren().add(core);
        bloom.setLayoutY(-74);
        getChildren().addAll(shape(Shapes.STEM, "#5D7A3A", "#44562A"), bloom);
    }

    @Override
    public Plant seed(float day) {
        return new Rose(day);
    }
}
