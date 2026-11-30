package plants;

import base.Plant;
import base.Shapes;

public class Grass extends Plant {
    private float pendingLeaves;

    public Grass(float plantedDay) {
        super(plantedDay);
        name = "Grass";
        color = "#7CB342";
        hasFruit = false;
        maxAge = 365;
        growthRate = 6.0f;
        waterTolerance = 3;
        becomesTree = false;
        plantToTreeTransition = -1;
        leafFruitGrowthGradient = 0;
        reduceLeavesOnPrune = 0.2f;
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
        getChildren().add(shape(Shapes.GRASS, "#7CB342", "#558B2F"));
    }
}
