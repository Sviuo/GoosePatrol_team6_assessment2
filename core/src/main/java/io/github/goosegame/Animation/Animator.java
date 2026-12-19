package io.github.goosegame.Animation;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/**
 * Express's an animation using a sprite sheet
 */
public class Animator {
    // Constants
    private final int FRAME_ROWS;
    private final int FRAME_COLS;
    private final String tag;

    // Texture Objects
    private final Texture spriteSheet;
    private final Animation<TextureRegion> animation;

    // Timing
    private final float FRAME_INTERVAL;
    private float animationTimer;

    // Splits a sprite sheet into keyframes and cycles through keyframes based on delta time
    public Animator(Texture spriteSheet, int rows, int cols, int fps, String tag) throws IllegalArgumentException {
        if (spriteSheet == null || rows <= 0 || cols <= 0 || fps <= 0) {
            throw new IllegalArgumentException("Invalid Animator parameters");
        }
        this.spriteSheet = spriteSheet;
        FRAME_ROWS = rows;
        FRAME_COLS = cols;
        FRAME_INTERVAL = 1f / fps;
        this.tag = tag;

        animationTimer = 0f;

        int frameWidth = spriteSheet.getWidth() / FRAME_COLS;
        int frameHeight = spriteSheet.getHeight() / FRAME_ROWS;
        if (frameWidth <= 0 || frameHeight <= 0) {
            throw new IllegalArgumentException(
                "Sprite sheet for '" + tag + "' (" + spriteSheet.getWidth() + "x" + spriteSheet.getHeight()
                    + ") is too small for " + FRAME_ROWS + "x" + FRAME_COLS + " frames"
            );
        }

        TextureRegion[][] temp = TextureRegion.split(spriteSheet, frameWidth, frameHeight);
        TextureRegion[] frames = new TextureRegion[FRAME_COLS * FRAME_ROWS];

        for (int i = 0; i < FRAME_ROWS; ++i) {
            for (int j = 0; j < FRAME_COLS; ++j) {
                frames[(i * FRAME_COLS) + j] = temp[i][j];
            }
        }

        animation = new Animation<>(FRAME_INTERVAL, frames);
    }


    /**
     * Updates and returns most up to date keyframe
     * @param delta time since last render call
     * @return Texture - keyframe
     */
    public TextureRegion animate(float delta) {
        update(delta);
        return getCurrentTexture();
    }

    /**
     * Increments animation timer
     * @param delta time since last render call
     */
    public void update(float delta) {
        animationTimer += delta;
    }

    /**
     * Gets current keyframe for animation
     * @return TextureRegion - keyframe
     */
    public TextureRegion getCurrentTexture() {
        return animation.getKeyFrame(animationTimer, true);
    }

    /**
     * Resets timer - next frame should then be keyframe 1
     * EG) if player running then stops and starts again - resetting meaning we get keyframe 0 again
     */
    public void reset(){
        animationTimer = 0f;
    }

    public String getTag() {
        return tag;
    }
}
