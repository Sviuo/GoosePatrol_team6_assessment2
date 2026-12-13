package io.github.goosegame.Util;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.goosegame.Main;

// Checks and executes sets of inputs
public class InputControls {
    /**
     * Set of inputs to check for. All parameters are nullable
     * @param game current game - Main object - used when pressing enter to switch to nextScreen
     * @param screen current screen - needed for all
     * @param nextScreen next screen - needed if you want 'ENTER' to go to next screen
     * @param viewport current viewport - needed if you want 'F11' for fullScreen
     * @param fullScreenF11 enables 'F11' to fullscreen
     * @param escToQuite enables 'ESC' to quit
     */
    public static void screenInputs(Main game, ScreenAdapter screen, ScreenAdapter nextScreen, Viewport viewport, boolean fullScreenF11, boolean escToQuite) {
        if (escToQuite && screen != null) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE))
                screen.dispose();
        }
        if (fullScreenF11 && viewport != null) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.F11))
                ScreenUtil.toggleFullScreen(viewport.getScreenWidth(), viewport.getScreenHeight());
        }
        if (nextScreen != null && game != null) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                game.setScreen(nextScreen);
            }
        }

    }
}
