package io.github.goosegame.Notifications_Achievements;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.goosegame.Main;

public class WarningNotification extends Notification{
    private static float x = Gdx.graphics.getWidth() / 2f;
    private static float y = Gdx.graphics.getHeight() * 0.75f;

    /**
     * Notification object:
     * @param message    text for the notification to display with its methods
     * @param hoverTimer time that the notification remains on screen in full view
     * @param total_time the total time that a notification exists for
     * @param game       a local reference to Main object
     */
    public WarningNotification(String message, float hoverTimer, float total_time, Main game) {
        super(x, y, message, hoverTimer, total_time, game);
    }

    /**
     * Draws notification and sets finishedDrawing flag when done
     * @param delta time since last render call
     * @param batch current draw batch
     */
    @Override
    public void draw(float delta, SpriteBatch batch) {
        currentX = Gdx.graphics.getWidth() / 2f;
        currentY = Gdx.graphics.getHeight() * 0.75f;

        // Gets and then resets old color to avoid issues later
        float oldAlpha = warningFont.getColor().a;
        timeLeft -= delta;

        // Sets color to fade out after hoverTime
        if (TOTAL_TIME - HOVER_TIME >= timeLeft && timeLeft > 0) {
            warningFont.getColor().a = timeLeft / (TOTAL_TIME - HOVER_TIME);
        }

        // If timeLeft < 0 drawing finished flag set, else draw
        if (timeLeft <= 0) {
            finishedDrawing = true;
        }
        else {
            layout.setText(warningFont, message);
            warningFont.draw(batch, layout, currentX - layout.width/2f, currentY - layout.height/2f);
        }

        // Set back to old alpha
        warningFont.getColor().a = oldAlpha;
    }
}
