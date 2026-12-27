package io.github.goosegame.Util;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import io.github.goosegame.Main;

public class Button {

    protected float currentX;
    protected float currentY;
    protected float relativeX;
    protected float relativeY;

    protected float width;
    protected float height;
    protected float BASE_BORDER;
    protected Color color;
    protected String text;

    protected float border;

    protected final BitmapFont smallFont;
    protected final GlyphLayout layout;

    protected boolean activated = false;
    protected boolean hovering = false;

    /**
     * Creates a button object
     * @param x relative pos to the screen 0.0 to 1.0
     * @param y relative pos to the screen 0.0 to 1.0
     * @param border distance from edge of the button the text
     * @param color color of the button
     * @param text text to go on the button
     * @param game local reference to Main
     */
    public Button(float x, float y, float border, Color color, String text, Main game) {
        this.relativeX = x;
        this.relativeY = y;
        this.color = color;
        this.text = text;
        BASE_BORDER = border;

        currentX = Gdx.graphics.getWidth() * relativeX;
        currentY = Gdx.graphics.getHeight() * relativeY;

        this.border = BASE_BORDER * ScreenUtil.screenScale();

        layout = game.getLayout();
        smallFont = game.getSmallFont();

        if (text != null) {
            layout.setText(smallFont, text);

            width = layout.width + this.border * 2;
            height = layout.height + this.border * 2;
        }
    }

    /**
     * Updates variables associated with button object
     * @param mouseX current pos of mouse on screen
     * @param mouseY current pos of mouse on screen
     * @param delta time since last render call
     */
    public void update(float mouseX, float mouseY, float delta) {
        updateCurrentX();
        updateCurrentY();

        layout.setText(smallFont, text);
        border = BASE_BORDER * ScreenUtil.screenScale();

        width = layout.width + border * 2;
        height = layout.height + border * 2;

        activated(mouseX, mouseY);
    }

    /**
     * @param x pos
     * @param y pos
     * @return returns true if given point within button bounds
     */
    public boolean contains(float x, float y) {
        if (this.currentX + width/2f + border > x && this.currentX - width/2f - border < x
            && this.currentY+ height + border*2f > y && this.currentY < y) {
            hovering = true;
            return true;
        }
        hovering = false;
        return false;
    }

    /**
     * sets activated when conditions met
     */
    public void activated(float mouseX, float mouseY) {
        activated = contains(mouseX, mouseY) && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);
    }

    /**
     * Draws a button with a simple design with text on top
     * @param shapeRenderer shape renderer object
     * @param batch current draw batch
     */
    public void draw(ShapeRenderer shapeRenderer, SpriteBatch batch) {
        layout.setText(smallFont, text);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        if (hovering) {
            shapeRenderer.setColor(
                Math.min(1f, color.r + 0.2f),
                Math.min(1f, color.g + 0.2f),
                Math.min(1f, color.b + 0.2f),
                color.a
            );
        } else {
            shapeRenderer.setColor(color);
        }
        shapeRenderer.rect(currentX - layout.width / 2f - border, currentY, width, height);
        shapeRenderer.end();

        batch.begin();
        smallFont.draw(batch, layout, currentX - layout.width/2f, currentY + layout.height + border);
        batch.end();
    }

    // --- Getters and Setters --- //

    /**
     * Sets new relative pos
     * @param x relative pos to the screen 0.0 to 1.0
     * @param y relative pos to the screen 0.0 to 1.0
     */
    public void newPos(float x, float y) {
        this.relativeX = x;
        this.relativeY = y;
    }

    public void updateCurrentX() {currentX = Gdx.graphics.getWidth() * relativeX; }
    public void updateCurrentY() {currentY = Gdx.graphics.getHeight() * relativeY; }

    public void setRelativeX(float relativeX) {this.relativeX = relativeX;}
    public void setRelativeY(float relativeY) {this.relativeY = relativeY;}
    public boolean isActivated() {
        return activated;
    }
    public float getWidth() {
        return width;
    }
    public float getHeight() {return height;}
}
