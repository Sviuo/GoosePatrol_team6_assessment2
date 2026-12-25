package io.github.goosegame.Notifications_Achievements;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import io.github.goosegame.Main;

public class GeneralNotification extends Notification {
    /**
     * Creates a warning notification
     * @param x 0.0 to 1.0 relative to the screen
     * @param y 0.0 to 1.0 relative to the screen
     * @param message the notification text
     * @param hoverTimer time the text remains a solid color
     * @param total_time time the text hovers for + fade time which happens after hovering
     * @param game local reference to game object
     */
    public GeneralNotification(float x, float y, String message, float hoverTimer, float total_time, Main game) {
        super(x, y, message, hoverTimer, total_time, game);
    }

    /**
     * Draws notification and sets finishedDrawing flag when done
     * @param delta time since last render call
     * @param batch current draw batch
     */
    @Override
    public void draw(float delta, ShapeRenderer shapeRenderer, SpriteBatch batch)  throws IllegalArgumentException{
        if (batch == null) throw new IllegalArgumentException("Null not expected for batch in this method.");
        batch.begin();
        super.draw(delta, shapeRenderer, batch);
        oldAlpha = smallFont.getColor().a;

        // Sets color to fade out after hoverTime
        if (TRANSITION_TIME >= timeLeft && timeLeft > 0) {
            smallFont.getColor().a = timeLeft / TRANSITION_TIME;
        }

        // If timeLeft < 0 drawing finished flag set, else draw
        if (timeLeft <= 0) {
            finishedDrawing = true;
            batch.end();
            return;
        }
        else {
            layout.setText(smallFont, message);
            smallFont.draw(batch, layout, currentX - layout.width/2f, currentY - layout.height/2f);
        }

        // Set back to old alpha
        smallFont.getColor().a = oldAlpha;
        batch.end();
    }
}

