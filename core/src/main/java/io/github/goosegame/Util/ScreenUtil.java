package io.github.goosegame.Util;

import com.badlogic.gdx.Gdx;

public final class ScreenUtil {
    private ScreenUtil() {
    }

    public static float screenScale() {
        return Math.min(Gdx.graphics.getHeight() / 1080f, Gdx.graphics.getWidth() / 1920f);
    }

    public static void toggleFullScreen(int windowWidth, int windowHeight) {
        if (Gdx.graphics.isFullscreen()) {
            Gdx.graphics.setWindowedMode(windowWidth/2, windowHeight/2);
        } else {
            Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
        }
    }
}
