package plants;

import base.GardenLog;
import base.Plant;
import javafx.scene.shape.Path;
import base.Shapes;

public class CherryBlossom extends Plant {
    private float pendingLeaves;
    private boolean isTree;

    public CherryBlossom(float plantedDay) {
        super(plantedDay);
        name = "Cherry Blossom";
        color = "#F8BBD0";
        hasFruit = false;
        maxAge = 10950;
        growthRate = 0.5f;
        waterTolerance = 20;
        waterRequirement = 8;
        minTemp = 30;
        maxTemp = 90;
        parasites.addAll(java.util.List.of("Termite", "Locust"));
        becomesTree = true;
        prunable = true;
        plantToTreeTransition = 1095;
        leafFruitGrowthGradient = 0;
        reduceLeavesOnPrune = 0.6f;
        canopyY = -128;
        canopyRadius = 42;
        leafTones = new String[]{"#F48FB1", "#FCE4EC", "#F06292"};
        leafSize = 0.38f;
        leavesPerNode = 12;
        maxVisibleLeaves = 120;
    }

    @Override
    public void grow() {
        if (becomesTree && !isTree && currAge >= plantToTreeTransition) {
            convertToTree();
        }
        pendingLeaves += isTree ? growthRate * 3 : growthRate;
        int whole = (int) pendingLeaves;
        leafCount += whole;
        pendingLeaves -= whole;
    }

    @Override
    public void convertToTree() {
        isTree = true;
        GardenLog.event(GardenLog.GROWTH, getName(), "matured into a tree");
    }

    @Override
    public void render() {
        Path canopy = shape(Shapes.CANOPY_CHERRY, "#F8BBD0", "#F48FB1");
        canopy.setLayoutY(-128);
        getChildren().addAll(shape(Shapes.TRUNK, "#8D6E63", "#5D4037"), canopy);
    }

    @Override
    public Plant seed(float day) {
        return new CherryBlossom(day);
    }
}
