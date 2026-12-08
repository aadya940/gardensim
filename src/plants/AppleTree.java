package plants;

import base.Fruit;
import base.GardenLog;
import base.Plant;
import base.Shapes;

import javafx.scene.Group;
import javafx.scene.shape.Path;

public class AppleTree extends Plant {
    private final int maxCrop = 60;
    private float pendingLeaves;
    private boolean isTree;

    public AppleTree(float plantedDay) {
        super(plantedDay);
        name = "Apple Tree";
        color = "#D32F2F";
        hasFruit = true;
        maxAge = 18250;
        growthRate = 0.4f;
        waterTolerance = 25;
        waterRequirement = 10;
        minTemp = 30;
        maxTemp = 95;
        parasites.addAll(java.util.List.of("Termite", "Locust"));
        becomesTree = true;
        prunable = true;
        plantToTreeTransition = 1460;
        leafFruitGrowthGradient = 0.08f;
        reduceLeavesOnPrune = 0.7f;
        canopyY = -128;
        canopyRadius = 46;
    }

    @Override
    public void grow() {
        if (becomesTree && !isTree && currAge >= plantToTreeTransition) {
            convertToTree();
        }

        pendingLeaves += isTree ? growthRate * 2 : growthRate;
        int whole = (int) pendingLeaves;
        leafCount += whole;
        pendingLeaves -= whole;

        if (isTree) {
            int capacity = Math.min(maxCrop, (int) (leafCount * leafFruitGrowthGradient));
            if (fruits.size() < capacity) {
                addFruit(new Fruit("Apple", color, 1.0f, 14f, plantedDay + currAge));
            }
        }
    }

    private final Group rings = new Group();
    private int ringsDrawn = -1;

    @Override
    public void render() {
        Path trunk = shape(Shapes.TRUNK, "#8D6E63", "#5D4037");

        Path canopy = shape(Shapes.CANOPY_APPLE, "#4E6B2A", "#3E5522");
        canopy.setLayoutY(-128);

        getChildren().addAll(trunk, rings, canopy);
        refresh();
    }

    @Override
    public void refresh() {
        super.refresh();
        refreshRings();
    }

    private void refreshRings() {
        int want = (int) (currAge / 365);
        if (want == ringsDrawn) return;
        ringsDrawn = want;

        rings.getChildren().clear();
        if (want < 1) return;

        for (int i = want; i >= 1; i--) {
            double scale = i / (double) want * 1.45;
            Path r = shape(Shapes.RING, null, "#5D4037");
            r.setStrokeWidth(0.9);
            r.setLayoutY(-48);
            r.setScaleX(scale);
            r.setScaleY(scale * 1.25);
            r.setOpacity(0.45 + 0.4 * (1 - scale));
            rings.getChildren().add(r);
        }
    }

    @Override
    public void convertToTree() {
        isTree = true;
        GardenLog.event(GardenLog.GROWTH, getName(), "matured into a tree, now bears fruit");
    }

    @Override
    public Plant seed(float day) {
        return new AppleTree(day);
    }
}
