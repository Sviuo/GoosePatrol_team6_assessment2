package io.github.goosegame.Notifications_Achievements;

import com.badlogic.gdx.graphics.Texture;

/**
 * A class to express an achievement
 */
public class Achievement {

    protected Texture icon;
    protected String title;
    protected String description;
    protected int score;

    protected boolean obtained;

    public Achievement(String title, String description, int score, Texture icon) {
        this.title = title;
        this.description = description;
        this.score = score;
        this.icon = icon;

        obtained = false;
    }

    public void obtain() {obtained = true;}
    public boolean isObtained() {return obtained;}

}
