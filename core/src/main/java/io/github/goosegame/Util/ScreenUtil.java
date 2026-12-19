package io.github.goosegame.Util;

import com.badlogic.gdx.Gdx;

public final class ScreenUtil {

    private static int lastWindowWidth = 1280;
    private static int lastWindowHeight = 720;

    private ScreenUtil() {
    }

    public static float screenScale() {
        return Math.min(Gdx.graphics.getHeight() / 1080f, Gdx.graphics.getWidth() / 1920f);
    }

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
