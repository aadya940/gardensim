package pestcontrol;

import base.GardenLog;
import base.Plant;

import java.util.List;

public class PestControl {
    private float sprayRate = 0.5f;
    private float noticeAfter = 3;
    private long sprayed;

    public int spray(List<Plant> plants, float day) {
        int n = 0;
        for (Plant p : plants) {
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

    public void setNoticeAfter(float days) { this.noticeAfter = Math.max(0, days); }

    public long getSprayed() { return sprayed; }
}
