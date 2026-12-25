package io.github.goosegame.Notifications_Achievements;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Null;
import io.github.goosegame.Main;


/**
 * Keeps track of all achievements
 */
public class AchievementTracker {
    // Notification pos - X pos is worked out using width of the notification
    private final float y = 0.8f;

    private int heldScore = 0;      // holds score that has just been gained before adding it to players total

    private final NotificationManager notificationManager;

    private final Array<Achievement> achievements;
    private final Main game;


    public AchievementTracker(Main game) {
        this.game = game;
        achievements = new Array<>();
        notificationManager = new NotificationManager();
    }


    // NEED TO BEGIN BATCHES IN SMART PLACES

    public void draw(float delta, SpriteBatch batch, ShapeRenderer shapeRenderer) {
        notificationManager.draw(delta, shapeRenderer, batch);
    }

    /**
     * Adds achievement to tracker
     * @param achievement achievement to add
     * @return true on success. Fails when achievement is null, or achievement already in tracker
     */
    public boolean add(Achievement achievement) {
        if (achievement == null) return false;
        if (achievements.contains(achievement, false)) return false;
        achievements.add(achievement);
        return true;
    }

    public void reset() {
        for (Achievement achievement : achievements)
            achievement.unobtain();
        notificationManager.clear();
    }

    /**
     * Sets an achievement to obtained = true if it exists and is not already obtained.
     * @param title the title by which the achievement is identified
     * Queues a notification if the achievement was newly completed.
     */
    @Null
    public void completeAchievement(String title) {
        for (Achievement achievement : achievements) {
            if (achievement != null && achievement.getTitle().equals(title))  {
                if (!achievement.isObtained()) {
                    achievement.obtain();
                    heldScore += achievement.getScore();
                    notificationManager.queue(new AchievementNotification(y, achievement, 2, 3, game));
                    return;
                }
            }
        }
    }

    public int getCompleted() {
        int completed = 0;
        for (Achievement achievement: achievements)
            if (achievement.isObtained()) ++ completed;
        return completed;
    }
    public Array<Achievement> getAchievements() {return achievements;}
    public int getAmount() {return achievements.size;}
    public int claimHeldScore() {
        int output = heldScore;
        heldScore = 0;
        return output;
    }

}
