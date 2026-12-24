package io.github.goosegame.Notifications_Achievements;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/**
 * A class to express an achievement
 */
public class Achievement {
    // Notification
    protected AchievementNotification notification;

    // Attributes
    protected Texture icon;
    protected String title;
    protected String description;
    protected int score;

    // States
    protected boolean obtained;

    /**
     * Creates an Achievement object with the following attributes
     * @param title title of achievements - short and bigger font when displayed
     * @param description brief explanation for how the achievement is obtained
     * @param score the score value received by the player when achievement obtained
     * @param icon the icon for the achievement - used when drawing
     */
    public Achievement(String title, String description, int score, Texture icon) throws IllegalArgumentException{
        if (title == null || description == null  || icon == null) throw new IllegalArgumentException("Parameters cannot be null");
        this.title = title;
        this.description = description;
        this.score = score;
        this.icon = icon;

        obtained = false;
    }

    // State alterations and checks
    public void obtain() {obtained = true;}
    public void unobtain() {obtained = false;}
    public boolean isObtained() {return obtained;}

    // --- Getters --- //
    public Texture getIcon() {return icon;}
    public String getTitle() {return title;}
    public String getDescription() {return description;}
    public int getScore() {return score;}
}
