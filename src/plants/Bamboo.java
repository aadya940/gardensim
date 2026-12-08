package plants;

import base.GardenLog;
import base.Plant;
import base.Shapes;

public class Bamboo extends Plant {
    private float pendingLeaves;
    private boolean isTree;

    public Bamboo(float plantedDay) {
        super(plantedDay);
        name = "Bamboo";
        color = "#9CCC65";
        hasFruit = false;
        maxAge = 7300;
        growthRate = 4.0f;
        waterTolerance = 10;
        waterRequirement = 12;
        minTemp = 40;
        maxTemp = 105;
        parasites.addAll(java.util.List.of("Termite", "Locust"));
        becomesTree = true;
        plantToTreeTransition = 120;
        leafFruitGrowthGradient = 0;
        reduceLeavesOnPrune = 0.3f;
        canopyY = -96;
        canopyRadius = 18;
        leafTones = new String[]{"#8BC34A", "#9CCC65", "#7CB342"};
        leafSize = 0.5f;
        leavesPerNode = 90;
        maxVisibleLeaves = 26;
    }

    @Override
    public void grow() {
        if (becomesTree && !isTree && currAge >= plantToTreeTransition) {
            convertToTree();
        }
        pendingLeaves += growthRate;
        int whole = (int) pendingLeaves;
        leafCount += whole;
        pendingLeaves -= whole;
    }

    @Override
    public void convertToTree() {
        isTree = true;
        GardenLog.event(GardenLog.GROWTH, getName(), "went woody");
    }

    @Override
    public void render() {
        getChildren().add(shape(Shapes.BAMBOO, "#9CCC65", "#689F38"));
    }

    @Override
    public Plant seed(float day) {
        return new Bamboo(day);
    }
}
