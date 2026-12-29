package io.github.goosegame.Util;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import io.github.goosegame.Main;

public class InputTextBox extends Button{
    private String currentInput;              // current string of inputted characters
    private int MAX_CHARS;                    // max number of character allowed
    private float BASE_WIDTH;                 // unscaled width
    private float BASE_HEIGHT;                // unscaled height

    private float cursorBlinkTimer;           // used to make the cursor blink based on a timer
    private float cursorX;                    // typing cursor to show the user that they are typing
    private  float cursorY;                   // only x changes as input grows

    private boolean selected;                 // true when activated, false when activated again to deselect

    private TextInputListener inputListener;  // listens for input when enabled

    public InputTextBox(float x, float y, float border, Color color, float width, float height, int max_chars, Main game) {
        super(x, y, border, color, null, game);
        BASE_WIDTH = width;
        BASE_HEIGHT = height;
        MAX_CHARS = max_chars;

        this.width = BASE_WIDTH * ScreenUtil.screenScale();
        this.height = BASE_HEIGHT * ScreenUtil.screenScale();

        cursorY = currentY + border;
        cursorX = currentX + border;

        inputListener = new TextInputListener(MAX_CHARS);
    }

    @Override
    public void update(float mouseX, float mouseY, float delta) {
        updateCurrentX();
        updateCurrentY();

        width = BASE_WIDTH * ScreenUtil.screenScale();
        height = BASE_HEIGHT * ScreenUtil.screenScale();
        border = BASE_BORDER * ScreenUtil.screenScale();

        cursorY = currentY + border;
        cursorX = currentX + border - width/2f;

        activated(mouseX, mouseY);
        if (isActivated())
            selected = !selected;

        if (selected) {
            cursorBlinkTimer += delta;
            if (!inputListener.isWritingEnabled())
                inputListener.toggleWriting();
        } else {
            cursorBlinkTimer = 0;
            if (inputListener.isWritingEnabled())
                inputListener.toggleWriting();
        }
    }

    @Override
    public void draw(ShapeRenderer shapeRenderer, SpriteBatch batch) {
        // Gets up to date textbox entry
        currentInput = inputListener.getText();
        layout.setText(smallFont, currentInput);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        shapeRenderer.setColor(color);
        if (hovering) shapeRenderer.setColor(
            Math.min(1f, color.r + 0.2f),
            Math.min(1f, color.g + 0.2f),
            Math.min(1f, color.b + 0.2f),
            color.a
        );
        shapeRenderer.rect(currentX - width/2f, currentY, width, height);

        if (selected && ((int)cursorBlinkTimer) % 2 == 0) {
            float drawCursorX = cursorX + layout.width;
            shapeRenderer.setColor(1f,1f,1f, 0.7f);
            shapeRenderer.rect(drawCursorX, cursorY, width/100f, height - border*2f);
        }

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();
        smallFont.draw(batch, layout, currentX + border - width/2f , currentY + height/2f + layout.height/2f );
        batch.end();
    }

    public String getCurrentInput() {return currentInput; }
    public TextInputListener getInputListener() {return inputListener; }
    public boolean isSelected() {return selected; }

}
