package io.github.goosegame.Notifications_Achievements;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Align;
import io.github.goosegame.Main;

/**
 * Notification implementation for achievements.
 * Notification slides out from the right side of the screen to pos given and slides back in.
 */
public class AchievementNotification extends Notification{
    // Notification attributes
    private float iconSize;
    private float width;
    private float height;
    private float border;
    private final Color borderColor;
    private final Color bannerColor;

    // Achievement attributes
    private final Texture icon;
    private final String title;
    private final String description;
    private final int score;

    // Original position values
    private float originalX;
    private final float originalY;

    /**
     * Notification object without message:
     * @param y pos of bottom left corner relative to the screen, 0 to 1
     * @param achievement the achievement linked to the notification
     * @param hover_time time that the notification remains on screen in full view
     * @param total_time the total time that a notification exists for
     * @param game a local reference to Main object
     * @throws IllegalArgumentException when pos not in range > 0 and < 1
     */
    public AchievementNotification(float y, Achievement achievement, float hover_time, float total_time, Main game) throws IllegalArgumentException {
        super(0, y, hover_time, total_time, game); //starts off-Screen
        originalY = y;

        borderColor = game.getBorderColor();
        bannerColor = game.getBannerColor();

        icon = achievement.getIcon();
        title = achievement.getTitle();
        description = achievement.getDescription();
        score = achievement.getScore();
    }

    /**
     * Draws the notification on screen
     * @param delta time since last render call
     * @param batch draw batch
     * @param shapeRenderer shape renderer draw batch
     */
    @Override
    public void draw(float delta, ShapeRenderer shapeRenderer, SpriteBatch batch) throws IllegalArgumentException{
        if (shapeRenderer == null || batch == null) throw new IllegalArgumentException("Null not expected in this method.");
        width = Gdx.graphics.getWidth()/2.8f;
        height = Gdx.graphics.getHeight()/7.2f;
        border = Math.min(width, height)/10f;
        originalX = (Gdx.graphics.getWidth() - width) / Gdx.graphics.getWidth();
        iconSize = height - (border*2);
        timeLeft -= delta;

        setRelativeX(originalX/Gdx.graphics.getWidth());

        // If timeLeft < 0 drawing finished flag set, else draw
        if (timeLeft <= 0) {
            finishedDrawing = true;
            return;
        }

        // Adds pos to original based on time through transition and which stage the draw is it :
        // Transition 1, Hover or Transition 2
        if (timeLeft > TOTAL_TIME - TRANSITION_TIME/2f)
            setRelativeX(1 - ((1 - originalX) * (TOTAL_TIME - timeLeft) / (TRANSITION_TIME/2f)));
        else if (timeLeft <= TRANSITION_TIME/2f)
            setRelativeX(1 - ((1 - originalX) * (timeLeft / (TRANSITION_TIME/2f))));
        else
            setRelativeX(originalX);
        setRelativeY(originalY); // doesn't change

        // Sets current screen values
        currentX = getCurrentX();
        currentY = getCurrentY();

        // Draw notification background
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(borderColor);
        shapeRenderer.rect(currentX, currentY, width, height);
        shapeRenderer.setColor(bannerColor);
        shapeRenderer.rect(currentX+border, currentY+border, width-(border*2), height-(border*2));
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        // Draw icon and text
        batch.begin();
        currentX += border;
        currentY += border;
        batch.draw(icon, currentX, currentY, iconSize, iconSize);

        currentX += iconSize;
        currentY += iconSize;
        layout.setText(smallFont, title);
        smallFont.draw(batch, layout, currentX, currentY);
        currentY -= layout.height * 1.5f;
        layout.setText(tinyFont, description, tinyFont.getColor(), width - iconSize - border*2, Align.left, true);
        tinyFont.draw(batch, layout, currentX, currentY);
        batch.end();
    }
}
