package io.github.goosegame.Notifications_Achievements;

import io.github.goosegame.Main;

public class AchievementNotification extends Notification{

    /**
     * Notification object:
     *
     * @param x          top middle of text x pos
     * @param y          top middle of text y pos
     * @param message    text for the notification to display with its methods
     * @param hoverTimer time that the notification remains on screen in full view
     * @param total_time the total time that a notification exists for
     * @param game       a local reference to Main object
     */
    public AchievementNotification(float x, float y, String message, float hoverTimer, float total_time, Main game) {
        super(x, y, message, hoverTimer, total_time, game);
    }
}
