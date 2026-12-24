package io.github.goosegame.Notifications_Achievements;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import java.util.ArrayDeque;

/**
 * Implements a queue for notifications
 */
public class NotificationManager {
    private final ArrayDeque<Notification> notifications;
    private Notification currentNotification;

    public NotificationManager() {
        notifications = new ArrayDeque<>();
    }

    public void queue(Notification notification) {
        if (notification != null) notifications.add(notification);
    }

    public boolean dequeue(Notification notification) {
        return notifications.remove(notification);
    }

    public void clear() {
        notifications.clear();
        currentNotification = null;
    }

    /**
     * Draws notifications one by one until queue is empty -
     * notifications wait for the previous notification to finish
     * @param delta time since last render frame
     * @param batch current draw batch
     */
    public void draw(float delta, ShapeRenderer shapeRenderer, SpriteBatch batch) {

        // checks current is finished and gets next notification
        if (currentNotification != null && currentNotification.isFinishedDrawing()) {
            if (notifications.isEmpty()) {
                currentNotification = null;
                return; // return early
            }
            else currentNotification = notifications.poll();
        }

        if (currentNotification == null && !notifications.isEmpty())
            currentNotification = notifications.poll();

        if (currentNotification != null) {
            currentNotification.draw(delta, shapeRenderer, batch);
        }



    }

    public Notification getCurrentNotification() {return currentNotification;}
}
