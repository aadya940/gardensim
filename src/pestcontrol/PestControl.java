package pestcontrol;

import base.GardenLog;
import base.Plant;

import java.util.List;

public class PestControl {

    // Sprays every infested plant when it gets round to it. Spraying ends an
    // infestation but does not give back health already lost.

    private float sprayRate = 0.5f;   // chance per day that it gets round to spraying
    private float noticeAfter = 3;    // days before an infestation is spotted
    private long sprayed;

    public int spray(List<Plant> plants, float day) {
        int n = 0;
        for (Plant p : plants) {
            // only what has been there long enough to notice. this is why
            // spraying limits damage rather than preventing it.
            if (p.isAlive() && p.isInfested() && day - p.infestedSince() >= noticeAfter) {
                p.treat();
                n++;
            }
        }
        if (n > 0) {
            sprayed += n;
            GardenLog.event(GardenLog.PEST, "PestControl", "sprayed " + n + " infested plants");
        }
        return n;
    }

    public void setSprayRate(float rate) { this.sprayRate = Math.clamp(rate, 0f, 1f); }

    public float getSprayRate() { return sprayRate; }

    public long getSprayed() { return sprayed; }
}
