package com.WebLab4.APIResoucres.beans;

import com.WebLab4.APIResoucres.beans.mbeans.HitRatioMXBean;
import com.WebLab4.APIResoucres.beans.mbeans.HitStatisticsMXBean;

public class HitRatio implements HitRatioMXBean {

    private final HitStatisticsMXBean hitStats;

    public HitRatio(HitStatisticsMXBean hitStats) {
        this.hitStats = hitStats;
    }

    public double getHitRatio() {
        int totalPoints = hitStats.getTotalPoints();
        int misses = hitStats.getMisses();

        return totalPoints == 0 ? 0 : ((totalPoints - misses) * 100.0) / totalPoints;
    }
}
