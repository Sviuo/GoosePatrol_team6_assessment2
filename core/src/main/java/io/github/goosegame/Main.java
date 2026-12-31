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
import io.github.goosegame.LeaderboardHandling.Leaderboard;
import io.github.goosegame.Notifications_Achievements.Achievement;
import io.github.goosegame.Notifications_Achievements.AchievementTracker;
import io.github.goosegame.Screens.MainMenuScreen;
import io.github.goosegame.Util.TextUtil;

/**
 * Start Point of the game.
 * All assets are loaded here to avoid loading them in later. This includes font variations.
 * This approach also allows for easy house-keeping and avoids memory leaks as there is only 1 copy of each texture.
 */
public class Main extends Game {

    public static final boolean DEBUG = false;

    // --- Objects --- //
    private Texture trophyTexture;
    private AchievementTracker achievementTracker;
    private Leaderboard leaderboard;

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
    // Teleporter
    private Texture teleporterTexture;
    private TextureRegion teleporterRegion;
    // Coin
    private Texture coinTexture;
    private TextureRegion coinRegion;
    // Air Blaster
    private Texture airblasterTexture;
    private Texture airProjectileTexture;
    private TextureRegion airblasterRegion;
    private TextureRegion airProjectileRegion;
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


    // --- UI and Text --- //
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
    // Color for panels
    private Color bannerColor;
    // Color for panel borders
    private Color borderColor;

    @Override
    public void create() {
        // New AchievementTracker object and achievement additions
        trophyTexture = new Texture("trophy.png");
        achievementTracker = new AchievementTracker(this);
        achievementTracker.add(new Achievement("Test", "This is just a test to see how the achievement implementation works as of right now and also how long the description can be.",
            100, trophyTexture ));

        // Leaderboard
        leaderboard = new Leaderboard();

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

        airblasterTexture = new Texture("Items/air_blaster.png");
        airProjectileTexture = new Texture("Items/air_projectile.png");
        coinTexture = new Texture("Items/coin.png");
        teleporterTexture = new Texture("Items/teleporter.png");
        megaphoneTexture = new Texture("Items/megaphone.png");
        seedsTexture = new Texture("Items/seeds.png");
        openSeedsTexture = new Texture("Items/openseeds.png");

        megaphoneRegion = new TextureRegion(megaphoneTexture);
        seedsRegion = new TextureRegion(seedsTexture);
        openSeedsRegion = new TextureRegion(openSeedsTexture);
        airblasterRegion = new TextureRegion(airblasterTexture);
        airProjectileRegion = new TextureRegion(airProjectileTexture);
        coinRegion = new TextureRegion(coinTexture);
        teleporterRegion = new TextureRegion(teleporterTexture);

        campusMap = new TmxMapLoader().load("Tiled/Campus.tmx");

        // Generating Fonts
        FreeTypeFontGenerator generator = TextUtil.createGenerator("TTFont.ttf");
        layout = new GlyphLayout();
        bigFont = TextUtil.getFont(generator, Color.WHITE, 100, 6f, Color.BLACK);
        smallFont = TextUtil.getFont(generator, Color.WHITE, 34, 4f, Color.BLACK);
        tinyFont = TextUtil.getFont(generator, Color.WHITE, 25, 2f, Color.BLACK);
        warningFont = TextUtil.getFont(generator, Color.RED, 34, 4f, Color.BLACK);
        generator.dispose();

        // Colors
        bannerColor = new Color(0.4f, 0.4f, 0.4f, 0.4f);
        borderColor = new Color(0.2f, 0.2f, 0.2f, 0.4f);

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
    public TextureRegion getTeleporterRegion() {return teleporterRegion;}
    public TextureRegion getCoinRegion() {return coinRegion; }
    public TextureRegion getAirblasterRegion() {return airblasterRegion; }
    public TextureRegion getAirProjectileRegion() {return airProjectileRegion; }

    public TiledMap getCampusMap() { return campusMap; }

    public GlyphLayout getLayout() {return layout; }

    public Leaderboard getLeaderboard() {return leaderboard; }

    public AchievementTracker getAchievementTracker() {return achievementTracker;}

    public BitmapFont getBigFont() { return bigFont; }
    public BitmapFont getSmallFont() { return smallFont; }
    public BitmapFont getTinyFont() { return tinyFont; }
    public BitmapFont getWarningFont() {return warningFont; }

    public Color getBannerColor() {return bannerColor; }
    public Color getBorderColor() {return borderColor; }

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

        trophyTexture.dispose();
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
