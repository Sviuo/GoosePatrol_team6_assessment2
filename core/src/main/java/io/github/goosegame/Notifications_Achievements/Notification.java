package io.github.goosegame.Notifications_Achievements;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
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

    // Positioning
    protected float originX;                     // origin x pos of top middle of text
    protected float originY;                     // origin y pos of top middle of text
    protected float currentX;                    // current x pos of top middle of text
    protected float currentY;                    // current y pos of top middle of text

    // Attributes
    protected String message;                    // message for the notification
    protected final float HOVER_TIME;            // time the text stays still for
    protected final float TOTAL_TIME;            // total time a notification is on screen
    protected float timeLeft;                    // the current time left for a notification

    // Status flags
    protected boolean finishedDrawing;           // true when drawing for this notification is done


    // --- Constructors --- //
    /**
     * Notification object:
     * @param x top middle of text x pos
     * @param y top middle of text y pos
     * @param message text for the notification to display with its methods
     * @param hover_time time that the notification remains on screen in full view
     * @param total_time the total time that a notification exists for
     * @param game a local reference to Main object
     */
    public Notification(float x, float y, String message, float hover_time, float total_time, Main game) {
        this.game = game;
        this.message = message;

        smallFont = game.getSmallFont();
        warningFont = game.getWarningFont();
        bigFont = game.getBigFont();
        layout = game.getLayout();

        HOVER_TIME = hover_time;
        TOTAL_TIME = total_time;

        currentX = x;
        currentY = y;
        originX = x;
        originY = y;

        timeLeft = TOTAL_TIME;
        finishedDrawing = false;
    }

    /**
     * Notification object:
     * @param message text for the notification to display with its methods
     * @param hoverTimer time that the notification remains on screen in full view
     * @param total_time the total time that a notification exists for
     * @param game a local reference to Main object
     */
    public Notification(String message, float hoverTimer, float total_time, Main game) {
        this.game = game;

        smallFont = game.getSmallFont();
        warningFont = game.getWarningFont();
        bigFont = game.getBigFont();
        layout = game.getLayout();

        this.message = message;
        this.HOVER_TIME = hoverTimer;
        TOTAL_TIME = total_time;

        timeLeft = TOTAL_TIME;
        finishedDrawing = false;
    }


    // --- Methods --- //
    /**
     * Draws notification and sets finishedDrawing flag when done
     * @param delta time since last render call
     * @param batch current draw batch
     */
    public void draw(float delta, SpriteBatch batch) {
        // Gets and then resets old color to avoid issues later
        float oldAlpha = smallFont.getColor().a;
        timeLeft -= delta;

        // Sets color to fade out after hoverTime
        if (TOTAL_TIME - HOVER_TIME >= timeLeft && timeLeft > 0) {
            smallFont.getColor().a = timeLeft / (TOTAL_TIME - HOVER_TIME);
        }

        // If timeLeft < 0 drawing finished flag set, else draw
        if (timeLeft <= 0) {
            finishedDrawing = true;
        }
        else {
            layout.setText(smallFont, message);
            smallFont.draw(batch, layout, currentX - layout.width/2f, currentY - layout.height/2f);
        }

        // Set back to old alpha
        smallFont.getColor().a = oldAlpha;
    }

    // --- Gets and setters --- //
    /**
     * Sets currentX,Y and OriginX,Y
     */
    public void setPosition(float x, float y) {
        currentX = x;
        currentY = y;
        originX = x;
        originY = y;
    }
    public boolean isFinishedDrawing() { return finishedDrawing; }
    public float getOriginX() {return originX; }
    public float getOriginY() {return originY; }
    public float getCurrentX() {return currentX; }
    public float getCurrentY() {return currentY; }
    public void setCurrentX(float x) {currentX = x;}
    public void setCurrentY(float y) {currentY = y;}
}
