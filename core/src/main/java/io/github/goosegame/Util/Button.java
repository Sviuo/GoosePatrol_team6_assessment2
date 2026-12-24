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

    protected float x;
    protected float y;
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

    public Button(float x, float y, float border, Color color, String text, Main game) {
        this.x = x;
        this.y = y;
        this.color = color;
        this.text = text;
        this.BASE_BORDER = border;

        layout = game.getLayout();
        smallFont = game.getSmallFont();

        layout.setText(smallFont, text);

        width = layout.width + border*2;
        height = layout.height + border*2;
    }

    public void update(float mouseX, float mouseY, float delta) {
        border = BASE_BORDER * ScreenUtil.screenScale();
        activated(mouseX, mouseY);
    }

    /**
     * @param x pos of bottom left corner
     * @param y pos of bottom left corner
     * @return returns yes if given point within button bounds
     */
    public boolean contains(float x, float y) {
        if (this.x + width > x && this.x < x
            && this.y + height > y && this.y < y) {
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
        width = layout.width + border * 2;
        height = layout.height + border * 2;

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        if (hovering) shapeRenderer.setColor(color.r+0.2f, color.g+0.2f, color.b +0.2f, color.a);
        else shapeRenderer.setColor(color.r+0.1f, color.g+0.1f, color.b+0.1f, color.a);
        shapeRenderer.rect(x, y, width, height);

        if (hovering) shapeRenderer.setColor(color.r+0.1f, color.g+0.1f, color.b +0.1f, color.a);
        else shapeRenderer.setColor(color);
        shapeRenderer.rect(x + border, y + border, width - border *2, height - border *2);
        shapeRenderer.end();


        batch.begin();
        smallFont.draw(batch, layout, x + border, y + layout.height + border);
        batch.end();
    }

    // --- Getters and Setters --- //
    public void newPos(float x, float y) {
        this.x = x;
        this.y = y;
    }
    public void setX(float x) {this.x = x;}
    public void setY(float y) {this.y = y;}
    public float getX() {return x;}
    public float getY() {return y;}
    public boolean isActivated() {
        return activated;
    }
    public float getWidth() {
        return width;
    }
    public float getHeight() {return height;}
}
