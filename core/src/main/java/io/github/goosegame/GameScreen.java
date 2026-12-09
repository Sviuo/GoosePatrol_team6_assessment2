package io.github.goosegame;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import io.github.goosegame.Entities.Collider;
import io.github.goosegame.Entities.Goose;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Util.ObjectOperations;
import io.github.goosegame.Util.TiledOperations;
import io.github.goosegame.WorldObjects.Rock;
import io.github.goosegame.WorldObjects.Tree;
import io.github.goosegame.Items.Seeds;
import io.github.goosegame.Items.Megaphone;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;


public class GameScreen extends ScreenAdapter {
    //Constants
    public static float WORLD_HEIGHT = 1080;               // world height
    public static float WORLD_WIDTH = 1920;                // world width
    public static float WORLD_CENTRE_X = WORLD_WIDTH/2f;   // half world width
    public static float WORLD_CENTRE_Y = WORLD_HEIGHT/2f;  // half world height

    public int INVENTORY_AMOUNT = 5;           // number of inventory spaces
    public float WORLD_OBJECTS_SCALE = 1f;     // scales size of worldObjects
    public float PLAYER_SCALE = 0.03f;         // scales size of player
    public float GOOSE_SCALE = 0.6f;           // scales size of geese
    public int GEESE_AMOUNT = 30;              // number of geese to be drawn
    public int ROCK_AMOUNT = 20;               // number of rocks to be drawn
    public int TREE_AMOUNT = 30;               // number of trees to be drawn

    // Render objects
    private SpriteBatch batch;                      // used for batch drawing
    private BitmapFont font;                        // font
    private ShapeRenderer shapeRenderer;            // shape render - used for batch drawing shapes
    private FitViewport viewport;                   // game view
    private OrthogonalTiledMapRenderer renderer;    // used to render the .tsx file

    // Assets
    public static TiledMap campusMap;                                                         // background tiled map
    private final Texture megaphoneTexture = new Texture("megaphone.png");         // megaphone texture
    private final Texture playerTexture = new Texture("player.png");               // player texture
    private final Texture gooseTexture = new Texture("goose.png");                 // goose texture
    private final Texture rockTexture = new Texture("rock.png");                   // rock texture
    private final Texture treeTexture = new Texture("tree.png");                   // tree texture
    private final Texture seedTexture = new Texture("seeds.png");                  // seed texture


    // Camera type to follow the player instead of staying still.
    private OrthographicCamera camera;                        // main camera
    private OrthographicCamera uiCamera;                      // UI camera

    // Contains all the world objects.
    private Array<Collider> worldCollision;                      // all colliders for buildings
    private final Array<WorldObject> worldObjects = new Array<>();     // all placed worldObjects - i.e trees and rocks
    private final Array<Item> items = new Array<>();                   // all game items - not just inventory
    private final Array<InventorySlot> invSlots = new Array<>();       // inventory slots - linked to an index 1-max
    private final Array<Goose> geese = new Array<>();                  // all geese
    private Player player;                                             // player object
    private final Main game;                                           // Main object - used for game.setScreen, allows screens

    // time keeping
    private float gameTimer;                                           // time left of the game

    // status flags
    private boolean paused;                                            // true paused, false not paused
    private final boolean DEBUG = true;                                    // should be used whenever adding debug lines to allow easy disabling

    public GameScreen(Main game) {
        this.game = game;
    }

    /* 1920x1080.
    * this is called every time the window is set.*/
    @Override
    public void show() {
        campusMap = new TmxMapLoader().load("Tiled/Campus.tmx");
        worldCollision = TiledOperations.tileColliders("building");
        batch = new SpriteBatch();
        font = new BitmapFont();
        shapeRenderer = new ShapeRenderer();
        renderer = new OrthogonalTiledMapRenderer(campusMap, 1f);

        // populating arrays
        player = new Player(playerTexture,GameScreen.WORLD_CENTRE_X, GameScreen.WORLD_CENTRE_Y, PLAYER_SCALE);

        for (int i = 0; i < GEESE_AMOUNT; ++i) {
            geese.add(new Goose(gooseTexture, GOOSE_SCALE));
        }
        for (int i = 0; i < ROCK_AMOUNT; ++i) {
            worldObjects.add(new Rock(rockTexture, WORLD_OBJECTS_SCALE));
        }
        for (int i = 0; i < TREE_AMOUNT; ++i) {
            worldObjects.add(new Tree(treeTexture, WORLD_OBJECTS_SCALE));
        }

        // Repositions Geese and worldObjects
        // checks over all world objects and geese and the player for legal spawn position
        for (Goose goose : geese) {
            ObjectOperations.placeObject(goose, geese, worldObjects, player);
        }
        for (WorldObject obj : worldObjects) {
            ObjectOperations.placeObject(obj, geese, worldObjects, player);
        }

        // Create inventory slots
        for (int i = 0; i < INVENTORY_AMOUNT; ++i) {
            invSlots.add(new InventorySlot(i+1));
        }

        // Readies camera
        camera = new OrthographicCamera();
        viewport = new FitViewport(WORLD_WIDTH/3f, WORLD_HEIGHT/3f, camera);
        viewport.apply();

        // Readies UI camera
        uiCamera = new OrthographicCamera();
        uiCamera.setToOrtho(false, Gdx.graphics.getWidth(),
                Gdx.graphics.getHeight());

        // Give startup seed to player's inventory slot
        Seeds seeds = new Seeds(seedTexture, GameScreen.WORLD_CENTRE_X, GameScreen.WORLD_CENTRE_Y);
        Megaphone megaphone = new Megaphone(megaphoneTexture, GameScreen.WORLD_CENTRE_X, GameScreen.WORLD_CENTRE_Y);

        items.add(seeds);
        items.add(megaphone);

        // Setting state to 0 - initial items
        invSlots.get(0).setItem(seeds);
        seeds.setState(0);
        seeds.setInventorySlot(invSlots.get(0));
        invSlots.get(1).setItem(megaphone);
        megaphone.setState(0);
        megaphone.setInventorySlot(invSlots.get(1));

        // Setting/Resetting pause state and timer
        gameTimer = 300f;
        paused = true;
    }

    /* Updates entities and other things reliant on delta */
    public void update(float delta) {
        float half_delta = delta/2f;

        gameTimer -= half_delta;

        player.update(half_delta, worldObjects, geese, items, invSlots);

        for (Item item : items) {
            item.update(half_delta, geese, player);
        }

        for (Goose goose : geese) {
            goose.update(half_delta, worldObjects, geese, player);

            // Game-over when you got caught by a goose(if the hitbox contacts the goose)
            if (goose.overlaps(player) && !DEBUG) {
                game.setScreen(new GameOverScreen(game, "You were caught by a goose!"));
                dispose();
            }
            goose.clampToWorld();
        }
        // updates colliders post movement
        for (Collider collider : worldCollision) {
            collider.update(half_delta, geese, player);
        }

        player.clampToWorld();
        // clamps needed after collider update so they cant push things out of bounds
    }

    /* Called once a frame.*/
    @Override
    public void render(float delta){
        // reset screen
        Gdx.gl.glClearColor(39 / 255f, 110 / 255f, 58 / 255f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // checks if escape was pressed and inverts pause state
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            paused = !paused;
        }

        // update all objects when not paused
        if (!paused) {
            update(delta);
            update(delta);
        }

        // readies camera on the player
        // clamps camera values - camera detaches near world border to allow player to visit border
        float clampedX = com.badlogic.gdx.math.MathUtils.clamp(player.getCentreX(),
            0 + viewport.getWorldWidth()/2f,
            WORLD_WIDTH - viewport.getWorldWidth()/2f);

        float clampedY = com.badlogic.gdx.math.MathUtils.clamp(player.getCentreY(),
            0 + viewport.getWorldHeight()/2f,
            WORLD_HEIGHT - viewport.getWorldHeight()/2f);


        camera.position.set(clampedX, clampedY, 0.0f);
        camera.update();

        renderer.setView(camera);
        renderer.render();;


        batch.setProjectionMatrix(viewport.getCamera().combined);
        camera.update();

        // win
        if (gameTimer <= 0) {
            game.setScreen(new WinScreen(game, "Survived 5 minutes!"));
            dispose();
            return;
        }

        shapeRenderer.setProjectionMatrix(camera.combined);
        Gdx.gl.glLineWidth(3);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);

        // Iterates through and draws any placed items
        for (Item item : items) {
            item.drawPlaced(geese, shapeRenderer, delta);
        }
        shapeRenderer.end();

        Gdx.gl.glLineWidth(1);


        // drawing world objects + entities
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        // Iterates through and draws all items on the ground
        for (Item item : items) {
            item.drawItem(batch);
        }

        player.draw(batch);

        // Iterate through each world object and draw it.
        for (WorldObject obj : worldObjects) {
            obj.draw(batch);
        }

        // Iterates through and draws all goose objects in geese.
        for (Goose goose : geese) {
            goose.draw(batch);
        }
        // Closes the batch
        batch.end();


        // -- debugging --
        // draws hitboxes for geese, player and worldObjects
        if (DEBUG) {
            shapeRenderer.setProjectionMatrix(camera.combined);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            for (WorldObject obj : worldObjects) obj.drawHitbox(shapeRenderer);
            for (Goose goose : geese) goose.drawHitbox(shapeRenderer);
            for (Collider collider : worldCollision) collider.drawHitbox(shapeRenderer);
            player.drawHitbox(shapeRenderer);
            shapeRenderer.end();
        }

        // --- Draw UI --- //
        batch.setProjectionMatrix(uiCamera.combined);
        shapeRenderer.setProjectionMatrix(uiCamera.combined);

        // draws inventory 'slots' - black boxes
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        for (InventorySlot invSlot : invSlots) {
            invSlot.drawSlot(shapeRenderer);
        }
        shapeRenderer.end();

        batch.begin();

        if (!paused) {
            // draws inventory icons for items
            for (Item item : items) item.invSlot.drawIcon(batch);

            font.getData().setScale(2f);

            float text_x = Gdx.graphics.getWidth() * 0.01f;
            float text_y = Gdx.graphics.getHeight() * 0.99f - font.getLineHeight();

            font.draw(batch, "Time Remaining: " + (int) gameTimer, text_x, text_y);
            font.draw(batch, "Items Used: " + player.getItemUsedCount(), text_x, text_y - font.getLineHeight() - 10);
        }

        if (paused) {
            Gdx.gl.glClearColor(39 / 255f, 110 / 255f, 58 / 255f, 1);
            Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
            font.getData().setScale(3);
            font.draw(batch, "PAUSED", 500, 500);

            font.getData().setScale(1.5f);
            font.draw(batch, "Press ESC to resume", 480, 300);
            font.draw(batch, "Use arrow keys to move", 480, 260);
            font.draw(batch, "Use number keys to use items", 480, 220);
            font.draw(batch, "Avoid the geese!", 480, 180);
        }
        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);

        uiCamera.setToOrtho(false, width, height);
        uiCamera.update();
    }

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
        shapeRenderer.dispose();
        gooseTexture.dispose();
        playerTexture.dispose();
        rockTexture.dispose();
        treeTexture.dispose();
        seedTexture.dispose();
        megaphoneTexture.dispose();
        campusMap.dispose();
    }
}
