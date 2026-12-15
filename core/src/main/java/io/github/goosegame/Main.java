package io.github.goosegame;

import com.badlogic.gdx.Game;
import io.github.goosegame.Screens.MainMenuScreen;

public class Main extends Game {

    public static final boolean DEBUG = true;

    @Override
    public void create() {
        setScreen(new MainMenuScreen(this));
    }
}
