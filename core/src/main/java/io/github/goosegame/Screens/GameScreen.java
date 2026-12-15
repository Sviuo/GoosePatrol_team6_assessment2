package io.github.goosegame.Screens;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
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
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.WorldObjects.WorldObject;


public class GameScreen extends Screen {
    // Constants
    private static final float VIEWPORT_ZOOM = 4;           // how zoomed in the viewport is
    public static float VIEWPORT_HEIGHT;                    // portion of world visible
    public static float VIEWPORT_WIDTH;                     // portion of world visible
    public static float WORLD_HEIGHT;                       // world height - total map
    public static float WORLD_WIDTH;                        // world width - total map
    public static float WORLD_CENTRE_X;                     // half world width
    public static float WORLD_CENTRE_Y;                     // half world height

    // Object amounts and scales
    private final int INVENTORY_AMOUNT = 5;           // number of inventory spaces
    private final float WORLD_OBJECTS_SCALE = 1f;     // scales size of worldObjects
    private final float PLAYER_SCALE = 1.2f;          // scales size of player
    private final float GOOSE_SCALE = 0.7f;           // scales size of geese
    private final int MAX_GEESE = 100;                // max number of geese to instantiated
    private final int ROCK_AMOUNT = 20;               // number of rocks to be drawn
    private final int TREE_AMOUNT = 30;               // number of trees to be drawn

    // Render objects
    private OrthogonalTiledMapRenderer renderer;      // used to render the .tsx file

    // Assets
    private static TiledMap campusMap;                 // background tiled map

    // UI Positional values
    private final int padding = 15;

    // Additional UI camera
    private final OrthographicCamera uiCamera = new OrthographicCamera();

    // Contains all the world objects.
    private Array<Collider> worldCollision;                            // all colliders for buildings
    private final Array<WorldObject> worldObjects = new Array<>();     // all placed worldObjects - i.e. trees and rocks
    private final Array<Item> items = new Array<>();                   // all game items - not just inventory
    private final Array<InventorySlot> invSlots = new Array<>();       // inventory slots - linked to an index 1-max
    private final Array<Goose> geese = new Array<>();                  // all geese
    private final Array<Entity> entities = new Array<>();              // all none-Collider entities
    private Player player;                                             // player object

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
    private boolean start = true;                                      // A flag to check if the game has just started - this allows the first pause screen to be black to allow drawing to take place
    public static final boolean DEBUG = false;                         // should be used whenever adding debug lines to allow easy disabling

    public GameScreen(Main game) {
        super(game);
    }

    /* 1920x1080.
    * this is called every time the window is set.*/
    @Override
    public void show() {
        campusMap = new TmxMapLoader().load("Tiled/Campus.tmx");

        // Populating worldObjects array - (0, 0) initial location
        for (int i = 0; i < ROCK_AMOUNT; ++i) {
            worldObjects.add(new Rock(WORLD_OBJECTS_SCALE));
        }
        for (int i = 0; i < TREE_AMOUNT; ++i) {
            worldObjects.add(new Tree(WORLD_OBJECTS_SCALE));
        }

        // Create inventory slots
        for (int i = 0; i < INVENTORY_AMOUNT; ++i) {
            invSlots.add(new InventorySlot(i+1));
        }

        // Instantiate player
        player = new Player(PLAYER_SCALE, geese, worldObjects, items, invSlots, this);

        // Initialize Utility classes
        TiledOperations.initialise(campusMap, player, geese, worldObjects);    // Contains Map operations
        ObjectOperations.initialise(player, geese, worldObjects);              // Contains Object Operations

        // Initialize Map + Screen values
        WORLD_HEIGHT = TiledOperations.layer_h * TiledOperations.tile_h;
        WORLD_WIDTH = TiledOperations.layer_w * TiledOperations.tile_w;
        VIEWPORT_HEIGHT = WORLD_HEIGHT/VIEWPORT_ZOOM;
        VIEWPORT_WIDTH = WORLD_WIDTH/VIEWPORT_ZOOM;
        WORLD_CENTRE_X = WORLD_WIDTH/2f;
        WORLD_CENTRE_Y = WORLD_HEIGHT/2f;

        // Populates worldCollision with Colliders placed at the edge of "building" tiles
        worldCollision = TiledOperations.tileColliders("building", this);

        // Set positions of objects and player
        // Center of map slightly overlaps a building so spawn player offset a little
        player.setCentreX(WORLD_CENTRE_X + 10);
        player.setCentreY(WORLD_CENTRE_Y + 35);
        for (WorldObject obj : worldObjects) {
            ObjectOperations.placeObject(obj);
        }

        // Initialize EntityTable - How we optimize collisions
        entityTable = new EntityTable(player, geese, worldCollision);

        // Initialize Tiled map Renderer
        renderer = new OrthogonalTiledMapRenderer(campusMap, 1f);

        // Readies cameras
        mainCamera.setToOrtho(false, VIEWPORT_WIDTH, VIEWPORT_HEIGHT);
        mainCamera.update();
        uiCamera.setToOrtho(false, VIEWPORT_WIDTH, VIEWPORT_HEIGHT);
        uiCamera.update();

        // Sets Viewport
        super.viewport = new FitViewport(16, 9);

        // Creates initial item objects
        Seeds seeds = new Seeds(WORLD_CENTRE_X, WORLD_CENTRE_Y, player, geese);
        Megaphone megaphone = new Megaphone(WORLD_CENTRE_X, WORLD_CENTRE_Y, player, geese);

        // Add to items array
        items.add(seeds);
        items.add(megaphone);

        // Links Items to Inventory slots and vice versa - set states to 0 (initial items)
        for (int i = 0; i < items.size; ++i) {
            items.get(i).setState(0);
            invSlots.get(i).setItem(items.get(i));
            items.get(i).setInventorySlot(invSlots.get(i));
        }

        // Resetting time keeping and status flags
        gameTimer = 300f;
        graceEnd = gameTimer - GRACE;
        paused = true;
    }

    /**
     *  Contains update calls for all objects and collisions between them
     *  @param delta is divided by 2 - time since last render call
     */
    public boolean update(float delta) {
        // Updating timers
        gameTimer -= delta;
        nextGoose -= delta;

        // Updates Entities array with entities we want to update
        entities.clear();
        entityTable.getAllNoneColliders(entities);

        // Adds new goose to Geese every GOOSE_INTERVAL seconds after grace ends
        if (gameTimer <= graceEnd) {
            if (nextGoose <= 0 && geese.size <= MAX_GEESE) {
                nextGoose = GOOSE_INTERVAL;
                Goose goose = new Goose(GOOSE_SCALE, player, geese, worldObjects, this);
                ObjectOperations.placeObjectOffScreen(goose);
                geese.add(goose);
            }
        }

        // Update Items, Entities and worldObjects
        for (Item item : items)
            item.update(delta);
        for (WorldObject obj : worldObjects)
            obj.update(delta);
        for (Entity entity : entities) {
            entity.update(delta);
            // Game-over when you got caught by a goose(if the hitbox contacts the goose)
            if (entity instanceof Goose && entity.overlaps(player) && !DEBUG) {
                game.setScreen(new GameOverScreen(game, "A goose caught you"));
                dispose();
                return false;
            }
        }

        // Rebuild table before collisions - collisions will cause the table to be inaccurate
        entityTable.rebuild(player, geese);

        // --- COLLISION --- //
        // Checks all entities 'near' each goose
        // Colliders shove harder. Goose-on-goose collisions are softer to avoid messy looking collisions when there's lots of geese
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

        // Checks all entities 'near' the player
        // Colliders shove the player. The player shoves geese.
        // (we don't want the player shoving colliders as it will make them move)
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
        ScreenUtils.clear(0.2f, 0.5f, 0.3f, 1);
        screenFunctionality(null);

        // win
        if (gameTimer <= 0) {
            game.setScreen(new WinScreen(game, "Survived 5 minutes!"));
            dispose();
            return;
        }

        // checks if P was pressed and inverts pause state
        if (Gdx.input.isKeyJustPressed(Input.Keys.P)) {
            start = false;      // flags manual pause
            paused = !paused;   // flips state
        }


        // update all objects when not paused
        if (!paused) {
            if (!update(delta)) return;
        }

        // Centers camera on player and clamps camera to map boundary
        float h_width = VIEWPORT_WIDTH/2f;
        float h_height = VIEWPORT_HEIGHT/2f;
        float clampedX = com.badlogic.gdx.math.MathUtils.clamp(
            player.getCentreX(),
            0 + h_width,
            WORLD_WIDTH - h_width);

        float clampedY = com.badlogic.gdx.math.MathUtils.clamp(
            player.getCentreY(),
            0 + h_height,
            WORLD_HEIGHT - h_height);

        // Updates camera with clamped position
        mainCamera.position.set(clampedX, clampedY, 0.0f);
        mainCamera.update();

        // Renders world map
        renderer.setView(mainCamera);
        renderer.render();

        // Sets projection matrices associated with the mainCamera
        viewport.setCamera(mainCamera);
        batch.setProjectionMatrix(viewport.getCamera().combined);
        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);

        // Draws circles for item 'PlacedEffects'
        Gdx.gl.glLineWidth(3);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        for (Item item : items) {
            item.drawPlacedEffect(shapeRenderer, delta);
        }
        shapeRenderer.end();


        // --- Draw Objects --- //
        batch.begin();
        // Draws Placed items
        for (Item item : items) {
            item.drawItem(batch);
        }
        // Draws all geese on Screen
        for (Goose goose : geese) {
            if (!ObjectOperations.isOffScreen(goose, this)) goose.draw(batch);
        }
        player.draw(batch);
        // Draws all worldObjects on screen
        for (WorldObject obj : worldObjects) {
            if (!ObjectOperations.isOffScreen(obj, this)) obj.draw(batch);
        }
        batch.end();

        // -- debugging --
        // draws hitboxes for geese, player and worldObjects
        if (DEBUG) {
            Gdx.gl.glLineWidth(1);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            for (WorldObject obj : worldObjects) obj.drawHitbox(shapeRenderer);
            for (Goose goose : geese) goose.drawHitbox(shapeRenderer);
            for (Collider collider : worldCollision) collider.drawHitbox(shapeRenderer);
            player.drawHitbox(shapeRenderer);
            shapeRenderer.end();
        }

        // Sets camera to uiCamera and updates projection
        viewport.setCamera(uiCamera);
        batch.setProjectionMatrix(viewport.getCamera().combined);
        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);

        // --- Draw UI --- //
        // Shape renderer UI
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (InventorySlot invSlot : invSlots) {
            invSlot.drawSlot(shapeRenderer);
        }
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        // Batch UI
        batch.begin();
        for (Item item : items) item.drawIcon(batch);
        layout.setText(smallFont, "Time Remaining: " + (int) gameTimer);
        smallFont.draw(batch, layout, padding, WINDOW_HEIGHT - padding);
        layout.setText(smallFont, "Items Used: " + player.getItemUsedCount());
        smallFont.draw(batch, layout, padding, WINDOW_HEIGHT - padding - layout.height * 2);
        batch.end();

        // Paused Overlay
        if (paused) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

            if (start) shapeRenderer.setColor(0,0,0, 1f);
            else shapeRenderer.setColor(0, 0,0, 0.4f);

            shapeRenderer.rect(0, 0, WORLD_WIDTH, WORLD_HEIGHT);

            shapeRenderer.end();
            Gdx.gl.glDisable(GL20.GL_BLEND);
        }

        // Paused text
        if (paused) {
            batch.begin();
            layout.setText(bigFont, "PAUSED");
            bigFont.draw(batch, layout, WINDOW_WIDTH /2f - layout.width/2f, WINDOW_HEIGHT/2f + 50f + layout.height);
            layout.setText(smallFont, "Press P to resume" );
            smallFont.draw(batch, layout, WINDOW_WIDTH /2f - layout.width/2f, WINDOW_HEIGHT/2f + 50f - layout.height);
            layout.setText(smallFont, "Use arrow keys to move" );
            smallFont.draw(batch, layout, WINDOW_WIDTH /2f - layout.width/2f, WINDOW_HEIGHT/2f + 50f - layout.height*3);
            layout.setText(smallFont, "Use number keys to use items");
            smallFont.draw(batch, layout, WINDOW_WIDTH /2f - layout.width/2f, WINDOW_HEIGHT/2f + 50f - layout.height*5);
            layout.setText(smallFont, "Use number keys to use items" );
            smallFont.draw(batch, layout, WINDOW_WIDTH /2f - layout.width/2f, WINDOW_HEIGHT/2f + 50f - layout.height*7);
            layout.setText(smallFont, "Use number keys to use items");
            batch.end();
        }

    }


    @Override
    public void resize(int width, int height) {
        super.resize(width, height);

        uiCamera.setToOrtho(false, width, height);
        uiCamera.update();
    }

    @Override
    public void dispose() {
        super.dispose();
        for (Entity entity : entities) entity.dispose();
        for (Item item : items) item.dispose();
        for (WorldObject obj : worldObjects) obj.dispose();
        campusMap.dispose();
        player.dispose();
    }
}
