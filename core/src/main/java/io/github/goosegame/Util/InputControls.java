package io.github.goosegame.Util;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

/**
 * Gets inputs as to not need messy longer references to Gdx libraries
 * Slightly redundant.
 */
public class InputControls {
    public static boolean enterPressed() {
        return Gdx.input.isKeyJustPressed(Input.Keys.ENTER);
    }

    public static boolean escapePressed() {
        return Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE);
    }

    public static boolean fullscreenPressed() {
        return Gdx.input.isKeyJustPressed(Input.Keys.F11);
    }

    public static boolean pausePressed() {
        return Gdx.input.isKeyJustPressed(Input.Keys.P);
    }
}
