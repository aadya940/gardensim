package base;

import java.util.ArrayList;

public final class Shapes {
    private Shapes() {
    }

    public static final float[][] GRASS = {
        {0, 4}, {20, 0}, {24, -52}, {8, -20}, {3, -78}, {-2, -77},
        {-10, -18}, {-28, -48}, {-22, 0}, {0, 4}
    };

    public static final float[][] CACTUS = {
        {0, 5}, {16, 0}, {18, -50}, {34, -58}, {42, -78}, {30, -84},
        {26, -68}, {16, -74}, {14, -96}, {0, -112}, {-14, -96}, {-16, -70},
        {-26, -64}, {-30, -80}, {-42, -74}, {-34, -56}, {-18, -48}, {-16, 0}, {0, 5}
    };

    public static final float[][] STEM = {
        {0, 2}, {5, 0}, {7, -30}, {3, -58}, {-3, -58}, {-7, -30}, {-5, 0}, {0, 2}
    };

    public static final float[][] BLOOM = {
        {0, 26}, {18, 18}, {27, 0}, {18, -18}, {0, -26},
        {-18, -18}, {-27, 0}, {-18, 18}, {0, 26}
    };

    public static final float[][] LEAF = {
        {-15, 0}, {-3, -11}, {16, -13}, {2, 2}, {-10, 5}, {-15, 0}
    };

    public static final float[][] APPLE = {
        {0, -4}, {4, -6}, {7, -3}, {7, 2}, {4, 6}, {0, 7},
        {-4, 6}, {-7, 2}, {-7, -3}, {-4, -6}, {0, -4}
    };

    public static final float[][] TRUNK = {
        {0, 5}, {20, 2}, {13, -14}, {15, -38}, {11, -62}, {16, -84}, {7, -94},
        {-7, -94}, {-16, -84}, {-11, -62}, {-15, -38}, {-13, -14}, {-20, 2}, {0, 5}
    };

    public static final float[][] RING = {
        {0, 10}, {7, 7}, {10, 0}, {7, -7}, {0, -10}, {-7, -7}, {-10, 0}, {-7, 7}, {0, 10}
    };

    public static final float[][] CANOPY_CHERRY = {
        {0, 34}, {22, 30}, {40, 14}, {46, -12}, {32, -36}, {6, -46},
        {-20, -42}, {-42, -22}, {-44, 6}, {-24, 30}, {0, 34}
    };

    public static final float[][] CANOPY_APPLE = {
        {0, 38}, {26, 34}, {48, 16}, {54, -12}, {38, -40}, {8, -52},
        {-22, -46}, {-48, -20}, {-50, 10}, {-26, 34}, {0, 38}
    };

    public static final float[][] BAMBOO = {
        {0, 3}, {6, 0}, {7, -46}, {5, -92}, {6, -130}, {0, -140},
        {-6, -130}, {-5, -92}, {-7, -46}, {-6, 0}, {0, 3}
    };

    public static final float[][] GRASS_BLADE = {
        {0, 0}, {2.2f, -22}, {3.2f, -48}, {0.6f, -56}, {-1.4f, -34}, {-2.4f, -12}, {0, 0}
    };

    public static final float[][] PETAL = {
        {0, 0}, {7, -6}, {14, -5}, {15, 2}, {8, 7}, {1, 5}, {0, 0}
    };

    public static final float[][] BEE_BODY = {
        {0, 7}, {6, 6}, {11, 3}, {12, 0}, {11, -3}, {6, -6}, {0, -7},
        {-6, -6}, {-10, -3}, {-11, 0}, {-10, 3}, {-6, 6}, {0, 7}
    };

    public static final float[][] BEE_WING = {
        {0, 0}, {5, -6}, {12, -9}, {16, -6}, {13, -1}, {6, 1}, {0, 0}
    };

    public static final float[][] STINGER = {
        {0, 3}, {-5, 1}, {-10, 0.3f}, {-10, -0.3f}, {-5, -1}, {0, -3}, {0, 3}
    };

    public static final float[][] BEETLE_SHELL = {
        {0, 9}, {7, 8}, {13, 4}, {15, 0}, {13, -4}, {7, -8}, {0, -9},
        {-8, -8}, {-14, -4}, {-16, 0}, {-14, 4}, {-8, 8}, {0, 9}
    };

    public static final float[][] BEETLE_HEAD = {
        {0, 4}, {3, 3}, {5, 0}, {3, -3}, {0, -4}, {-3, -3}, {-5, 0}, {-3, 3}, {0, 4}
    };

    public static final float[][] LEG = {
        {0, 0}, {4, 4}, {8, 7}, {11, 11}
    };

    public static final float[][] SEGMENT = {
        {0, 6}, {4, 4}, {6, 0}, {4, -4}, {0, -6}, {-4, -4}, {-6, 0}, {-4, 4}, {0, 6}
    };

    public static final float[][] SPRINKLER_BASE = {
        {0, 2}, {7, 0}, {4, -7}, {2.6f, -24}, {2.2f, -42}, {-2.2f, -42},
        {-2.6f, -24}, {-4, -7}, {-7, 0}, {0, 2}
    };

    public static final float[][] SPRINKLER_HEAD = {
        {0, 6}, {4, 5}, {5.5f, 0}, {4.5f, -5}, {0, -6.5f},
        {-4.5f, -5}, {-5.5f, 0}, {-4, 5}, {0, 6}
    };

    public static final float[][] SPRINKLER_NOZZLE = {
        {0, 2.5f}, {8, -2}, {15, -7}, {16.5f, -4.5f}, {9.5f, 0.5f}, {1, 5}, {0, 2.5f}
    };

    public static final float[][] SPRAY = {
        {0, 0}, {10, -10}, {24, -14}, {38, -8}, {46, 4}
    };

    public static final float[][] DROP = {
        {0, -8}, {3, -2}, {4, 2}, {2, 5}, {0, 6}, {-2, 5}, {-4, 2}, {-3, -2}, {0, -8}
    };

    public static final float[][] SUN = {
        {0, 14}, {10, 10}, {14, 0}, {10, -10}, {0, -14},
        {-10, -10}, {-14, 0}, {-10, 10}, {0, 14}
    };

    public static final float[][] SUN_RAY = {
        {0, 0}, {2.5f, -5}, {0, -13}, {-2.5f, -5}, {0, 0}
    };

    public static final float[][] CLOUD = {
        {0, 12}, {14, 11}, {22, 4}, {34, 2}, {36, -4}, {26, -8}, {20, -16},
        {6, -18}, {-6, -12}, {-18, -16}, {-28, -10}, {-34, -2}, {-30, 6}, {-16, 11}, {0, 12}
    };

    public static final float[][] MOON = {
        {0, -16}, {11, -11}, {16, 0}, {11, 11}, {0, 16},
        {2, 8}, {4, 0}, {2, -8}, {0, -16}
    };

    public static ArrayList<ArrayList<Float>> toPoints(float[][] raw) {
        ArrayList<ArrayList<Float>> out = new ArrayList<>();
        for (float[] p : raw) {
            ArrayList<Float> q = new ArrayList<>();
            q.add(p[0]);
            q.add(p[1]);
            out.add(q);
        }
        return out;
    }
}
