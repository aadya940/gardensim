package plants;

import base.Plant;
import base.Shapes;

public class Cactus extends Plant {
    private float pendingLeaves;

    public Cactus(float plantedDay) {
        super(plantedDay);
        name = "Cactus";
        color = "#2E7D32";
        hasFruit = false;
        maxAge = 7300;
        growthRate = 0.05f;
        waterTolerance = 60;
        waterRequirement = 1;
        minTemp = 45;
        maxTemp = 120;
        parasites.addAll(java.util.List.of("Mealybug"));
        becomesTree = false;
        plantToTreeTransition = -1;
        leafFruitGrowthGradient = 0;
        reduceLeavesOnPrune = 0.9f;
    }

    @Override
    public void grow() {
        pendingLeaves += growthRate;
        int whole = (int) pendingLeaves;
        leafCount += whole;
        pendingLeaves -= whole;
    }

    @Override
    public void convertToTree() {
    }

    @Override
    public void render() {
        getChildren().add(shape(Shapes.CACTUS, "#2E7D32", "#1B5E20"));
    }

    @Override
    public Plant seed(float day) {
        return new Cactus(day);
    }
}
