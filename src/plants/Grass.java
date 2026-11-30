package plants;

import base.Leaf;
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

        // a tuft is blades, not one shape. they multiply first, then lengthen.
        leafShape = Shapes.GRASS_BLADE;
        leafTones = new String[]{"#7CB342", "#8BC34A", "#689F38", "#9CCC65"};
        leafSize = 0.6f;
        leavesPerNode = 11;
        maxVisibleLeaves = 22;
        canopyY = 0;
        canopyRadius = 30;
    }

    @Override
    protected void placeLeaf(Leaf l, int i, int want) {
        // fan along the ground from the centre out, each blade leaning away.
        double t = want < 2 ? 0.5 : i / (double) (want - 1);
        double x = (t - 0.5) * canopyRadius * 2;
        l.setLayoutX(x);
        l.setLayoutY(2);
        l.setRotate(x * 1.15 + ((i * 37) % 13) - 6);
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
    }

    @Override
    public Plant seed(float day) {
        return new Grass(day);
    }
}
