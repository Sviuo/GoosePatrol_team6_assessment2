package io.github.goosegame;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import io.github.goosegame.Screens.MainMenuScreen;
import io.github.goosegame.Util.TextUtil;

/**
 * Start Point of the game.
 * All assets are loaded here to avoid loading them in later. This includes font variations.
 * This approach also allows for easy house-keeping and avoids memory leaks as there is only 1 copy of each texture.
 */
public class Main extends Game {

    public static final boolean DEBUG = false;

    // --- Entity textures --- //
    // Goose
    private Texture gooseToward;
    private Texture gooseAway;
    private Texture gooseLeft;
    private Texture gooseRight;

    // Player
    private Texture playerIdle;
    private Texture playerToward;
    private Texture playerAway;
    private Texture playerLeft;
    private Texture playerRight;

    // --- World object textures --- //
    // Rock
    private Texture rockBob;
    // Tree
    private Texture treeBob;

    // --- Item textures and regions --- //
    // Megaphone
    private Texture megaphoneTexture;
    private TextureRegion megaphoneRegion;
    // Seeds
    private Texture seedsTexture;
    private Texture openSeedsTexture;
    private TextureRegion seedsRegion;
    private TextureRegion openSeedsRegion;

    // Map
    private TiledMap campusMap;

    // Fonts + text objects
    // Layout
    private GlyphLayout layout;
    // Titles
    private BitmapFont bigFont;
    // UI and instructions
    private BitmapFont smallFont;
    // Very small UI elements
    private BitmapFont tinyFont;
    // Used for alerts about game functionality for the user
    private BitmapFont warningFont;

    @Override
    public void create() {
        // Load each asset once
        gooseToward = new Texture("Entities/goose_towards.png");
        gooseAway = new Texture("Entities/goose_away.png");
        gooseLeft = new Texture("Entities/goose_walk_left.png");
        gooseRight = new Texture("Entities/goose_walk_right.png");

        playerIdle = new Texture("Entities/player_idle.png");
        playerToward = new Texture("Entities/player_towards.png");
        playerAway = new Texture("Entities/player_away.png");
        playerLeft = new Texture("Entities/player_walk_left.png");
        playerRight = new Texture("Entities/player_walk_right.png");

        rockBob = new Texture("WorldObjects/rock_bob.png");
        treeBob = new Texture("WorldObjects/tree_bob.png");

        megaphoneTexture = new Texture("Items/megaphone.png");
        seedsTexture = new Texture("Items/seeds.png");
        openSeedsTexture = new Texture("Items/openseeds.png");
        megaphoneRegion = new TextureRegion(megaphoneTexture);
        seedsRegion = new TextureRegion(seedsTexture);
        openSeedsRegion = new TextureRegion(openSeedsTexture);

        campusMap = new TmxMapLoader().load("Tiled/Campus.tmx");

        // Generating Fonts
        FreeTypeFontGenerator generator = TextUtil.createGenerator("TTFont.ttf");
        layout = new GlyphLayout();
        bigFont = TextUtil.getFont(generator, Color.WHITE, 100);
        smallFont = TextUtil.getFont(generator, Color.WHITE, 35);
        tinyFont = TextUtil.getFont(generator, Color.WHITE, 24);
        warningFont = TextUtil.getFont(generator, Color.RED, 30);
        generator.dispose();

        // Set first Screen
        setScreen(new MainMenuScreen(this));
    }

    /**
     * Switches to the next screen and disposes the old one.
     */
    public void switchScreen(com.badlogic.gdx.Screen nextScreen) {
        com.badlogic.gdx.Screen oldScreen = getScreen();
        setScreen(nextScreen);
        if (oldScreen != null && oldScreen != nextScreen) {
            oldScreen.dispose();
        }
    }

    // --- Asset Getters --- //
    public Texture getGooseToward() { return gooseToward; }
    public Texture getGooseAway() { return gooseAway; }
    public Texture getGooseLeft() { return gooseLeft; }
    public Texture getGooseRight() { return gooseRight; }

    public Texture getPlayerIdle() { return playerIdle; }
    public Texture getPlayerToward() { return playerToward; }
    public Texture getPlayerAway() { return playerAway; }
    public Texture getPlayerLeft() { return playerLeft; }
    public Texture getPlayerRight() { return playerRight; }

    public Texture getRockBob() { return rockBob; }
    public Texture getTreeBob() { return treeBob; }

    public TextureRegion getMegaphoneRegion() { return megaphoneRegion; }
    public TextureRegion getSeedsRegion() { return seedsRegion; }
    public TextureRegion getOpenSeedsRegion() { return openSeedsRegion; }

    public TiledMap getCampusMap() { return campusMap; }

    public GlyphLayout getLayout() {return layout;}

    public BitmapFont getBigFont() { return bigFont; }
    public BitmapFont getSmallFont() { return smallFont; }
    public BitmapFont getTinyFont() { return tinyFont; }
    public BitmapFont getWarningFont() {return warningFont; }

    @Override
    public void dispose() {
        super.dispose();
        if (getScreen() != null) {
            getScreen().dispose();
        }

        gooseToward.dispose();
        gooseAway.dispose();
        gooseLeft.dispose();
        gooseRight.dispose();

        playerIdle.dispose();
        playerToward.dispose();
        playerAway.dispose();
        playerLeft.dispose();
        playerRight.dispose();

        rockBob.dispose();
        treeBob.dispose();

        megaphoneTexture.dispose();
        seedsTexture.dispose();
        openSeedsTexture.dispose();

        campusMap.dispose();

        bigFont.dispose();
        smallFont.dispose();
        tinyFont.dispose();
        warningFont.dispose();
    }
}
