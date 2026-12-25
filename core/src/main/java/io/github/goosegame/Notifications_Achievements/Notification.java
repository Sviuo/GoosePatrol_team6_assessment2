package io.github.goosegame.Notifications_Achievements;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import io.github.goosegame.Main;

/**
 * Class to express notifications that tell the player things about the current state of the game
 */
public abstract class Notification {
    // Reference to Main
    protected final Main game;

    // Font drawing
    protected final GlyphLayout layout;
    protected final BitmapFont warningFont;
    protected final BitmapFont smallFont;
    protected final BitmapFont bigFont;
    protected final BitmapFont tinyFont;

    // Positioning
    protected float relativeX;                   // 0.0 to 1.0 relative pos
    protected float relativeY;                   // 0.0 to 1.0 relative pos
    protected float currentX;                    // current x pos of top middle of text
    protected float currentY;                    // current y pos of top middle of text

    // Attributes
    protected String message;                    // message for the notification
    protected final float HOVER_TIME;            // time the text stays still for
    protected final float TOTAL_TIME;            // total time a notification is on screen
    protected final float TRANSITION_TIME;       // total time spent transitioning
    protected float timeLeft;                    // the current time left for a notification
    protected float oldAlpha;                    // used for holding the oldAlpha value when drawing - useful for fading

    // Status flags
    protected boolean finishedDrawing;           // true when drawing for this notification is done


    // --- Constructors --- //
    /**
     * Notification object:
     * @param x pos of top middle relative to the screen, 0 to 1
     * @param y pos of top middle relative to the screen, 0 to 1
     * @param message text for the notification to display with its methods
     * @param hover_time time that the notification remains on screen in full view
     * @param total_time the total time that a notification exists for
     * @param game a local reference to Main object
     */
    public Notification(float x, float y, String message, float hover_time, float total_time, Main game) throws IllegalArgumentException {
        if ( x > 1 || x < 0 || y > 1 || y < 0) throw new IllegalArgumentException("X and Y cannot be > 1 or < 0");
        this.game = game;
        this.message = message;

        tinyFont = game.getTinyFont();
        smallFont = game.getSmallFont();
        warningFont = game.getWarningFont();
        bigFont = game.getBigFont();
        layout = game.getLayout();

        TRANSITION_TIME = total_time - hover_time;
        HOVER_TIME = hover_time;
        TOTAL_TIME = total_time;

        relativeX = x;
        relativeY = y;

        currentX = getCurrentX();
        currentY = getCurrentY();


        timeLeft = TOTAL_TIME;
        finishedDrawing = false;
    }

    /**
     * Notification object without message:
     * @param x pos of top middle relative to the screen, 0 to 1
     * @param y pos of top middle relative to the screen, 0 to 1
     * @param hover_time time that the notification remains on screen in full view
     * @param total_time the total time that a notification exists for
     * @param game a local reference to Main object
     * @throws IllegalArgumentException when pos not in range > 0 and < 1
     */
    public Notification(float x, float y, float hover_time, float total_time, Main game) throws IllegalArgumentException {
        if ( x > 1 || x < 0 || y > 1 || y < 0) throw new IllegalArgumentException("X and Y cannot be > 1 or < 0");
        this.game = game;

        tinyFont = game.getTinyFont();
        smallFont = game.getSmallFont();
        warningFont = game.getWarningFont();
        bigFont = game.getBigFont();
        layout = game.getLayout();

        TRANSITION_TIME = total_time - hover_time;
        HOVER_TIME = hover_time;
        TOTAL_TIME = total_time;

        relativeX = x;
        relativeY = y;

        currentX = getCurrentX();
        currentY = getCurrentY();


        timeLeft = TOTAL_TIME;
        finishedDrawing = false;
    }


    // --- Methods --- //
    /**
     * Common functionality for all notification implementations.
     * Sets current x and y relative to the screen, decrements timer and keeps oldAlpha
     * stored in variable - which is useful for resting it at the end of drawing for fade implementations
     * @param delta time since last render call
     * @param batch current draw batch - can be null
     * @param shapeRenderer may or may not be used in certain notification implementations - can be null
     */
    public void draw(float delta, ShapeRenderer shapeRenderer, SpriteBatch batch) {
        currentX = getCurrentX();
        currentY = getCurrentY();
        timeLeft -= delta;
    }

    // --- Gets and setters --- //
    /**
     * Sets currentX,Y on absolute position on screen - is not moved by window rescaling
     */
    public boolean isFinishedDrawing() { return finishedDrawing; }
    public float getCurrentX() {return relativeX * Gdx.graphics.getWidth(); }
    public float getCurrentY() {return relativeY * Gdx.graphics.getHeight(); }
    public void setRelativeX(float x) {
        if (x > 1 || x < 0) throw new IllegalArgumentException("X must be > 0 and < 1");
        relativeX = x;}
    public void setRelativeY(float y) {
        if (y > 1 || y < 0) throw new IllegalArgumentException("X must be > 0 and < 1");
        relativeY = y;}
}
