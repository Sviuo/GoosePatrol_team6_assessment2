package io.github.goosegame.Screens;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import io.github.goosegame.Entities.Collider;
import io.github.goosegame.Entities.Entity;
import io.github.goosegame.Entities.Goose;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Items.InventorySlot;
import io.github.goosegame.Items.Item;
import io.github.goosegame.Main;
import io.github.goosegame.Entities.EntityTable;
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
import io.github.goosegame.WorldObjects.WorldObject;


public class GameScreen extends ScreenAdapter {
    // Constants
    public static float SCREEN_WIDTH;                       // Screen Width
    public static float SCREEN_HEIGHT;                      // Screen height
    public static float WORLD_HEIGHT;                       // world height
    public static float WORLD_WIDTH;                        // world width
    public static float WORLD_CENTRE_X;                     // half world width
    public static float WORLD_CENTRE_Y;                     // half world height

    // Object amounts and scales
    private final int INVENTORY_AMOUNT = 5;           // number of inventory spaces
    private final float WORLD_OBJECTS_SCALE = 1f;     // scales size of worldObjects
    private final float PLAYER_SCALE = 1.2f;         // scales size of player
    private final float GOOSE_SCALE = 0.55f;          // scales size of geese
    private final int MAX_GEESE = 100;                // max number of geese to instantiated
    private final int ROCK_AMOUNT = 20;               // number of rocks to be drawn
    private final int TREE_AMOUNT = 30;               // number of trees to be drawn
    private final float VIEWPORT_ZOOM = 4;            // how zoomed in the viewport is - 1 = whole screen

    // Render objects
    private SpriteBatch batch;                      // used for batch drawing
    private BitmapFont font;                        // font
    private ShapeRenderer shapeRenderer;            // shape render - used for batch drawing shapes
    public static FitViewport viewport;             // game view
    private OrthogonalTiledMapRenderer renderer;    // used to render the .tsx file

    // Assets
    private static final TiledMap campusMap = new TmxMapLoader().load("Tiled/Campus.tmx");                                 // background tiled map
    private final TextureRegion megaphoneTexture = new TextureRegion(new Texture("Items/megaphone.png"));                // megaphone texture
    private final TextureRegion gooseTexture = new TextureRegion(new Texture("Entities/goose.png"));                     // goose texture
    private final TextureRegion rockTexture = new TextureRegion(new Texture("WorldObjects/rock.png"));                   // rock texture
    private final TextureRegion treeTexture = new TextureRegion(new Texture("WorldObjects/tree.png"));                   // tree texture
    private final TextureRegion seedTexture = new TextureRegion(new Texture("Items/seeds.png"));                         // seed texture

    // Camera type to follow the player instead of staying still.
    private OrthographicCamera camera;                        // main camera
    private OrthographicCamera uiCamera;                      // UI camera

    // Contains all the world objects.
    private Array<Collider> worldCollision;                            // all colliders for buildings
    private final Array<WorldObject> worldObjects = new Array<>();     // all placed worldObjects - i.e. trees and rocks
    private final Array<Item> items = new Array<>();                   // all game items - not just inventory
    private final Array<InventorySlot> invSlots = new Array<>();       // inventory slots - linked to an index 1-max
    private final Array<Goose> geese = new Array<>();                  // all geese
    private final Array<Entity> entities = new Array<>();              // all none-Collider entities
    private Player player;                                             // player object
    private final Main game;                                           // Main object - used for game.setScreen, allows screens

    // Collision Lookup tables
    public static EntityTable entityTable;

    // time keeping
    private float gameTimer;                                            // time left of the game
    private float nextGoose = 0;                                        // time till next goose
    private final float GOOSE_INTERVAL = 1f;                            // goose spawn interval
    private final float GRACE = 3f;                                     // time before geese spawn
    private float graceEnd;                                             // time stamp where grace ends gameTimer - grace

    // status flags
    private boolean paused;                                            // true paused, false not paused
    public static final boolean DEBUG = true;                          // should be used whenever adding debug lines to allow easy disabling

    public GameScreen(Main game) {
        this.game = game;
    }

    /* 1920x1080.
    * this is called every time the window is set.*/
    @Override
    public void show() {
        // populating array with rocks and trees
        for (int i = 0; i < ROCK_AMOUNT; ++i) {
            worldObjects.add(new Rock(rockTexture, WORLD_OBJECTS_SCALE));
        }
        for (int i = 0; i < TREE_AMOUNT; ++i) {
            worldObjects.add(new Tree(treeTexture, WORLD_OBJECTS_SCALE));
        }

        // Create inventory slots
        for (int i = 0; i < INVENTORY_AMOUNT; ++i) {
            invSlots.add(new InventorySlot(i+1));
        }

        // instantiate player
        player = new Player(PLAYER_SCALE, geese, worldObjects, items, invSlots);

        TiledOperations.initialise(campusMap, player, geese, worldObjects);
        ObjectOperations.initialise(player, geese, worldObjects);

        WORLD_HEIGHT = TiledOperations.layer_h * TiledOperations.tile_h;
        WORLD_WIDTH = TiledOperations.layer_w * TiledOperations.tile_w;
        WORLD_CENTRE_X = WORLD_WIDTH/2f;
        WORLD_CENTRE_Y = WORLD_HEIGHT/2f;
        SCREEN_HEIGHT = Gdx.graphics.getHeight();
        SCREEN_WIDTH = Gdx.graphics.getWidth();
        worldCollision = TiledOperations.tileColliders("building");

        // set positions after TiledOperation and ObjectOperations initialized
        player.setCentreX(WORLD_CENTRE_X);
        player.setCentreY(WORLD_CENTRE_Y);
        for (WorldObject obj : worldObjects) {
            ObjectOperations.placeObject(obj);
        }

        entityTable = new EntityTable(player, geese, worldCollision);

        batch = new SpriteBatch();
        font = new BitmapFont();
        shapeRenderer = new ShapeRenderer();
        renderer = new OrthogonalTiledMapRenderer(campusMap, 1f);

        // Readies camera
        camera = new OrthographicCamera();
        viewport = new FitViewport(WORLD_WIDTH/VIEWPORT_ZOOM, WORLD_HEIGHT/VIEWPORT_ZOOM, camera);
        viewport.apply();

        // Readies UI camera
        uiCamera = new OrthographicCamera();
        uiCamera.setToOrtho(false, Gdx.graphics.getWidth(),
                Gdx.graphics.getHeight());

        // Give startup seed to player's inventory slot
        Seeds seeds = new Seeds(seedTexture, GameScreen.WORLD_CENTRE_X, GameScreen.WORLD_CENTRE_Y, player, geese);
        Megaphone megaphone = new Megaphone(megaphoneTexture, GameScreen.WORLD_CENTRE_X, GameScreen.WORLD_CENTRE_Y, player, geese);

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
        graceEnd = gameTimer - GRACE;
        paused = true;
    }

    /**
     *  Contains update calls for all objects and collisions between them
     *  @param delta is divided by 2 - time since last render call
     */
    public boolean update(float delta) {
        // updating timers
        gameTimer -= delta;
        nextGoose -= delta;

        // easy way to group all none collider entities
        entities.clear();
        entityTable.getAllNoneColliders(entities);

        // update items and entities
        for (Item item : items)
            item.update(delta);

        for (Entity entity : entities) {
            entity.update(delta);
            // Game-over when you got caught by a goose(if the hitbox contacts the goose)
            if (entity instanceof Goose && entity.overlaps(player) && !DEBUG) {
                game.setScreen(new GameOverScreen(game, "You were caught by a goose!"));
                dispose();
                return false;
            }
        }

        // rebuild table before collisions - collisions will
        entityTable.rebuild(player, geese);

        // checks all entities 'near' each goose
        // colliders shove harder. Goose-on-goose collision is softer
        Array<Entity> near = new Array<>();
        for (Goose goose : geese) {
            entityTable.getNearby(goose, near);
            for (int i = 0; i < near.size; ++i) {
                Entity other = near.get(i);

                if (other instanceof Collider && goose.overlaps(other))
                    ObjectOperations.separate(goose, other, 2f);
                else if (other instanceof Goose && goose != other && goose.overlaps(other))
                    // softer collision for geese or they freak out - lots and lots of chain reaction collisions happening
                    ObjectOperations.separate(goose, other, 0.1f);
            }
        }
        // checks all entities 'near' the player
        // colliders shove the player. The player shoves geese.
        // (we don't want the player shoving colliders)
        entityTable.getNearby(player, near);
        for (int i = 0; i < near.size; ++i) {
            Entity other = near.get(i);

            if (other instanceof Collider && player.overlaps(other))
                ObjectOperations.separate(player, other, 2f);
            if (other instanceof Goose)
                ObjectOperations.separate(other, player, 1f);
        }
        return true;
    }

    /* Called once a frame.*/
    @Override
    public void render(float delta){

        // reset screen
        Gdx.gl.glClearColor(39 / 255f, 110 / 255f, 58 / 255f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // checks if escape was pressed and inverts pause state
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE))
            paused = !paused;

        if (gameTimer <= graceEnd) {
            if (nextGoose <= 0 && geese.size <= MAX_GEESE) {
                nextGoose = GOOSE_INTERVAL;
                Goose goose = new Goose(GOOSE_SCALE, player, geese, worldObjects);
                ObjectOperations.placeObjectOffScreen(goose);
                geese.add(goose);
            }
        }

        // update all objects when not paused
        if (!paused) {
            if (!update(delta)) return;
        }

        // readies camera on the player
        // clamps camera values - camera detaches near world border to allow player to visit border
        float vp_width = viewport.getWorldWidth()/2f;
        float vp_height = viewport.getWorldHeight()/2f;
        float clampedX = com.badlogic.gdx.math.MathUtils.clamp(
            player.getCentreX(),
            0 + vp_width,
            WORLD_WIDTH - vp_width);

        float clampedY = com.badlogic.gdx.math.MathUtils.clamp(player.getCentreY(),
            0 + vp_height,
            WORLD_HEIGHT - vp_height);

        camera.position.set(clampedX, clampedY, 0.0f);
        camera.update();

        renderer.setView(camera);
        renderer.render();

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
            item.drawPlacedEffect(shapeRenderer, delta);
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



        // Iterate through each world object and draw it.
        for (WorldObject obj : worldObjects) {
            if (!ObjectOperations.isOffScreen(obj)) obj.draw(batch);
        }

        player.draw(batch);

        // Iterates through and draws all goose objects in geese.
        for (Goose goose : geese) {
            if (!ObjectOperations.isOffScreen(goose)) goose.draw(batch);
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
            for (Item item : items) item.drawIcon(batch);

            font.getData().setScale(2f);

            float text_x = SCREEN_WIDTH * 0.01f;
            float text_y = SCREEN_HEIGHT * 0.99f - font.getLineHeight();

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
        for (Entity entity : entities) entity.dispose();
        for (Item item : items) item.dispose();
        for (WorldObject obj : worldObjects) obj.dispose();
        batch.dispose();
        font.dispose();
        shapeRenderer.dispose();
        rockTexture.getTexture().dispose();
        treeTexture.getTexture().dispose();
        campusMap.dispose();
        renderer.dispose();
        player.dispose();
    }
}
