package io.github.goosegame.Util;

import com.badlogic.gdx.Gdx;

/**
 * Utility for things to do with screens or the window the game in played in
 */
public final class ScreenUtil {

    private static int lastWindowWidth = 1280;
    private static int lastWindowHeight = 720;

    private ScreenUtil() {
    }

    /**
     * Used to find a reasonable scale for things on screen that should -
     * change size with the window
     * @return scale amount as a float, of the smallest dimension
     *      as a ratio of width:1080 to  height:1920
     */
    public static float screenScale() {
        return Math.min(Gdx.graphics.getHeight() / 1080f, Gdx.graphics.getWidth() / 1920f);
    }


    /**
     * Toggles fullscreen mode on and off. When it's toggled on, it saves
     * the current windowed mode width and height for later when it is toggled off.
     * @param windowWidth current width of the window
     * @param windowHeight current height of the window
     */
    public static void toggleFullScreen(int windowWidth, int windowHeight) {
        if (Gdx.graphics.isFullscreen()) {
            Gdx.graphics.setWindowedMode(Math.max(1, lastWindowWidth), Math.max(1, lastWindowHeight));
        } else {
            lastWindowWidth = windowWidth;
            lastWindowHeight = windowHeight;
            Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
        }
    }
}
