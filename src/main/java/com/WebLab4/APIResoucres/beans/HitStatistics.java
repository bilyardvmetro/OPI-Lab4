package com.WebLab4.APIResoucres.beans;

import com.WebLab4.APIResoucres.beans.mbeans.HitStatisticsMXBean;

import javax.management.MBeanNotificationInfo;
import javax.management.Notification;
import javax.management.NotificationBroadcasterSupport;

public class HitStatistics extends NotificationBroadcasterSupport implements HitStatisticsMXBean {
    private int totalPoints = 0;
    private int misses = 0;

    @Override
    public MBeanNotificationInfo[] getNotificationInfo() {
        String[] types = new String[]{"hit-statistics"};
        String name = Notification.class.getName();
        String description = "Notification was sent when total points count is a multiple of 15";
        return new MBeanNotificationInfo[]{new MBeanNotificationInfo(types, name, description)};
    }

    private void notifyListeners() {
        sendNotification(new Notification(
                "hit-statistics",
                this,
                System.currentTimeMillis(),
                "Total points count: " + totalPoints + " is a multiple of 15"
        ));
    }


    public void addPoint(boolean isHit) {
        totalPoints++;
        if (!isHit) {
            misses++;
        }
        if (totalPoints % 15 == 0) {
            notifyListeners();
        }
    }


    public int getTotalPoints() {
        return totalPoints;
    }


    public int getMisses() {
        return misses;
    }
}
