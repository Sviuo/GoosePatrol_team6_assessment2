package io.github.goosegame.Screens;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import io.github.goosegame.Items.*;
import io.github.goosegame.Notifications_Achievements.AchievementTracker;
import io.github.goosegame.Util.*;
import io.github.goosegame.WorldObjects.Collider;
import io.github.goosegame.Entities.Entity;
import io.github.goosegame.Entities.Goose;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Main;
import io.github.goosegame.WorldObjects.Rock;
import io.github.goosegame.WorldObjects.Tree;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import io.github.goosegame.WorldObjects.WorldObject;


public class GameScreen extends Screen {
    // Constants
    private final float PICKUP_RADIUS = 18f;          // pickup radius
    private final float PICKUP_DRAW_SIZE = 20f;       // size of pickup items
    private final float CELL_SIZE = 64f;              // size of ObjectTable cells in pixels - changing this will break how the colliders work
    private final float VIEWPORT_ZOOM = 4.5f;         // how zoomed in the viewport is
    private float viewportHeight;                     // portion of world visible
    private float viewportWidth;                      // portion of world visible
    private float worldHeight;                        // world height - total map
    private float worldWidth;                         // world width - total map
    private float worldCentreX;                       // half world width
    private float worldCentreY;                       // half world height

    // Object amounts and scales
    private final int INVENTORY_AMOUNT = 6;           // number of inventory spaces
    private final float WORLD_OBJECTS_SCALE = 1f;     // scales size of worldObjects
    private final float PLAYER_SCALE = 1.2f;          // scales size of player
    private final float GOOSE_SCALE = 0.7f;           // scales size of geese
    private final int GEESE_TO_DISPERSE = 200;        // number of geese needed to be dispersed to win
    private final int MAX_GEESE = 200;                // max number of geese to instantiated at ony one time
    private final int ROCK_AMOUNT = 30;               // number of rocks to be drawn
    private final int TREE_AMOUNT = 25;               // number of trees to be drawn
    private final int SEED_PICKUPS = 8;
    private final int MEGAPHONE_PICKUPS = 8;
    private final int AIR_BLASTER_PICKUPS = 15;
    private final int TELEPORTER_PICKUPS = 5;
    private final int COIN_PICKUPS = 10;

    // Drawing assist
    private final Array<Body> drawOrder = new Array<>();                  // used for drawing Bodies in order. Higher up the screen = drawn earlier

    // Objects
    private final GameMap gameMap;                                        // used to operate on a TiledMap
    private OrthogonalTiledMapRenderer renderer;                          // used to render the .tsx file
    private final int padding = 15;                                       // used for Ui spacing
    private final OrthographicCamera uiCamera = new OrthographicCamera(); // used for Ui view

    // Contains all the world objects.
    private final AchievementTracker achievementTracker;
    private final PickupManager pickupManager;                            // deals with all map pickups
    private Array<Collider> worldCollision;                               // all colliders for buildings
    private final Array<WorldObject> worldObjects;                        // all placed worldObjects - i.e. trees and rocks
    private final Inventory inventory;                                    // Expresses all items in inventory - attaches amounts and methods to items
    private final Array<Goose> geese;                                     // all geese
    private final Array<Entity> entities;                                 // all none-Collider entities
    private final Array<Body> near;                                       // used to contain nearby bodies for game logic
    private Player player;                                                // player object
    private  ObjectTable objectTable;

    // Time keeping
    private float elapsedTime;
    private int geeseDispersed = 0;                                     // current number of geese dispersed
    private float gameTimer = 0;                                        // time left of the game
    private float nextGoose = 0;                                        // time till next goose
    private final float GOOSE_INTERVAL = 0.6f;                          // goose spawn interval
    private final float GRACE = 3f;                                     // time before geese spawn
    private final float graceEnd;                                       // time stamp where grace ends gameTimer - grace

    // Status flags
    private boolean paused;                                            // true paused, false not paused
    private boolean start = true;                                      // A flag to check if the game has just started - this allows the first pause screen to be black to allow drawing to take place

    public GameScreen(Main game) {
        super(game);

        // Instantiate Objects with no dependencies
        TiledMap campusMap = game.getCampusMap();
        gameMap = new GameMap(campusMap);
        achievementTracker = game.getAchievementTracker();
        pickupManager = new PickupManager();
        worldObjects = new Array<>();
        worldCollision = new Array<>();
        geese = new Array<>();
        entities = new Array<>();
        near = new Array<>();

        achievementTracker.reset();

        // Initializing variables based off of objects
        worldWidth = gameMap.getWorldWidth();
        worldHeight = gameMap.getWorldHeight();
        viewportWidth = worldWidth / VIEWPORT_ZOOM;
        viewportHeight = worldHeight / VIEWPORT_ZOOM;
        worldCentreX = worldWidth / 2f;
        worldCentreY = worldHeight / 2f;

        // Instantiate objects reliant on late defined variables
        inventory = new Inventory(INVENTORY_AMOUNT, game);
        player = new Player(worldCentreX + 10f, worldCentreY + 35f, PLAYER_SCALE, worldWidth, worldHeight, inventory, game.getPlayerIdle(), game.getPlayerToward(), game.getPlayerAway(), game.getPlayerLeft(), game.getPlayerRight(), game);

        // Edge colliders for buildings
        float colliderRadius = Math.max(gameMap.getTileWidth(), gameMap.getTileHeight()) / 2f;
        for (Vector2 pos : gameMap.getEdgePositions("buildings")) worldCollision.add(new Collider(pos.x, pos.y, colliderRadius));

        // Gets random and valid spawns for rocks and trees
        Array<Vector2> rockSpawns = getLayerPositions("rocks");
        Array<Vector2> treeSpawns = getLayerPositions("trees");
        rockSpawns.shuffle();
        treeSpawns.shuffle();

        // Static world objects using shared textures from Main
        for (int i = 0; i < ROCK_AMOUNT; ++i) {
            Rock rock = new Rock(WORLD_OBJECTS_SCALE, game.getRockBob());
            if (placeWorldObject(rock, rockSpawns)) {
                worldObjects.add(rock);
            }
        }
        for (int i = 0; i < TREE_AMOUNT; ++i) {
            Tree tree = new Tree(WORLD_OBJECTS_SCALE, game.getTreeBob());
            if (placeWorldObject(tree, treeSpawns)) {
                worldObjects.add(tree);
            }
        }


        // Lookup table for static Objects
        Array<WorldObject> staticObjects = new Array<>(worldCollision.size + worldObjects.size);
        staticObjects.addAll(worldCollision);
        staticObjects.addAll(worldObjects);
        int cols = MathUtils.ceil(worldWidth / CELL_SIZE);
        int rows = MathUtils.ceil(worldHeight / CELL_SIZE);
        objectTable = new ObjectTable(rows, cols, CELL_SIZE, player, geese, staticObjects);

        // Starting inventory items
        inventory.addItem(createAirblaster(), 2);
        inventory.addItem(createSeeds(), 3);
        inventory.addItem(createMegaphone(), 3);
        inventory.addItem(createCoin(), 5);
        inventory.addItem(createTeleporter(), 1);


        // Map pickups
        for (int i = 0; i < SEED_PICKUPS; ++i) {
            pickupManager.spawnRandom(
                PICKUP_RADIUS, PICKUP_DRAW_SIZE, 1,
                createSeeds(),
                gameMap, objectTable, player
            );
        }
        for (int i = 0; i < MEGAPHONE_PICKUPS; ++i) {
            pickupManager.spawnRandom(
                PICKUP_RADIUS, PICKUP_DRAW_SIZE, 1,
                createMegaphone(),
                gameMap, objectTable, player
            );
        }
        for (int i = 0; i < AIR_BLASTER_PICKUPS; ++i) {
            pickupManager.spawnRandom(
                PICKUP_RADIUS, PICKUP_DRAW_SIZE, 1,
                createAirblaster(),
                gameMap, objectTable, player
            );
        }
        for (int i = 0; i < TELEPORTER_PICKUPS; ++i) {
            pickupManager.spawnRandom(
                PICKUP_RADIUS, PICKUP_DRAW_SIZE, 1,
                createTeleporter(),
                gameMap, objectTable, player
            );
        }
        for (int i = 0; i < COIN_PICKUPS; ++i) {
            pickupManager.spawnRandom(
                PICKUP_RADIUS, PICKUP_DRAW_SIZE, 1,
                createCoin(),
                gameMap, objectTable, player
            );
        }

        // Map renderer and camera setup
        renderer = new OrthogonalTiledMapRenderer(campusMap, 1f);
        mainCamera.setToOrtho(false, viewportWidth, viewportHeight);
        mainCamera.update();
        viewport = new ExtendViewport(viewportWidth, viewportHeight, mainCamera);

        // Resets dispersed geese
        geeseDispersed = 0;

        // Time keeping reset
        elapsedTime = 0f;
        gameTimer = 300f;
        graceEnd = gameTimer - GRACE;
        paused = true;
    }

    /**
     * Called whenever this becomes the active screen
     */
    @Override
    public void show() {
        // not in use right now. Contains code that should be reset every time this is made the active screen
        // This is useful if we want to return to the current screen with all objects and assets intact still
    }

    /**
     *  Contains update calls for all objects and collisions between them
     *  @param delta time since last render call
     */
    public boolean update(float delta) {
        // Updating timers
        gameTimer -= delta;
        nextGoose -= delta;
        elapsedTime += delta;

        // Updates Entities array with entities we want to update
        entities.clear();
        objectTable.getAllNonStatic(entities);

        // Adds new goose to Geese every GOOSE_INTERVAL seconds after grace ends
        if (gameTimer <= graceEnd && nextGoose <= 0f && geese.size < MAX_GEESE) {
            nextGoose = GOOSE_INTERVAL;
            Goose goose = new Goose(0f, 0f, GOOSE_SCALE, worldWidth, worldHeight, player, game.getGooseToward(), game.getGooseAway(), game.getGooseLeft(), game.getGooseRight());
            spawnGooseOffScreen(goose);
            geese.add(goose);
        }

        // Sets slowed state based on if player on water or not - reduces score by 10 for going in the water.
        // Only reduces score when initially entering the water
        boolean inWater = gameMap.layerAppliesAbsolute(player, "water");
        if (!player.isSlowed() && inWater)
            player.addEventScore(-10);
        player.setSlowed(inWater);

        // Update Items, Entities and worldObjects
        inventory.update(delta);
        for (WorldObject obj : worldObjects)
            obj.update(delta);
        for (Entity entity : entities) {
            entity.update(delta);
            // Game-over when you got caught by a goose(if the hitbox contacts the goose)
            // CHECKED FOR GEESE TO BE DISPERSED HERE - based off whatever condition needed
            if (entity instanceof Goose goose) {
                goose.setOffScreen(ObjectOperations.isOffScreen(goose, mainCamera));

                // If scared and offScreen remove and increment dispersed
                if (goose.isScared() && ObjectOperations.isOffScreen(goose, mainCamera)) {
                    geese.removeValue(goose, true);
                    incrementDispersedGeese();
                }

                // Game-over when caught by a goose
                if (goose.overlaps(player) && !Main.DEBUG) {
                    game.switchScreen(new GameOverScreen(game, "A goose caught you"));
                    return false;
                }
                // Relocate geese that have been stuck while off-screen
                if (goose.isStuck() && ObjectOperations.isOffScreen(goose, mainCamera)) {
                    spawnGooseOffScreen(goose);
                    goose.unstuck();
                }
            }
        }

        // Rebuild table before collisions - collisions will cause the table to be inaccurate
        objectTable.rebuild(player, geese);

        // --- COLLISION --- //
        // Checks all entities 'near' each goose
        // Colliders shove harder. Goose-on-goose collisions are softer to avoid messy looking collisions when there's lots of geese
        for (Goose goose : geese) {
            objectTable.getNearby(goose, near);
            for (int i = 0; i < near.size; ++i) {
                Body other = near.get(i);
                if (other instanceof WorldObject obj && obj.isCollidable() && goose.overlaps(obj))
                    ObjectOperations.separate(goose, obj, 2f);
                else if (other instanceof Goose && goose != other && goose.overlaps(other))
                    // softer collision for geese or they freak out - lots and lots of chain reaction collisions happening
                    ObjectOperations.separate(goose, other, 0.1f);
            }
        }

        // Checks all entities 'near' the player
        // Colliders shove the player. The player shoves geese.
        // (we don't want the player shoving colliders as it will make them move)
        objectTable.getNearby(player, near);
        for (int i = 0; i < near.size; ++i) {
            Body other = near.get(i);
            if (other instanceof WorldObject obj && obj.isCollidable() && player.overlaps(obj))
                ObjectOperations.separate(player, obj, 2f);
            if (other instanceof Goose)
                ObjectOperations.separate(other, player, 1f);
        }

        pickupManager.update(delta, player, inventory, game);

        drawOrder.clear();

        // Adds all Bodies that have textures to array and sorts them based on their Y value - highest Y value first
        for (Goose goose : geese) if (!ObjectOperations.isOffScreen(goose, mainCamera)) drawOrder.add(goose);
        drawOrder.add(player);
        for (WorldObject obj : worldObjects) if (!ObjectOperations.isOffScreen(obj, mainCamera)) drawOrder.add(obj);
        drawOrder.sort((a, b) -> Float.compare(b.getY(), a.getY()));


        return true;
    }

    /* Called once a frame.
    * A point to make about how and why some draw methods are inconsistent:
    *  - some draw methods for objects are not drawn in a batch that starts in game screen.
    *    This goes for any method that takes both shape renderer and batch.
    *    This stops any funny business with shape renderer clearing batch
    *    cache and vice versa.
    * ----------
    * - Calling Shape renderer and batch .begin at the same time causes massive issues.
    *   This is because they both flush each-others batch to the GPU whenever .begin is called.
    *   To avoid this we use the approach as described above. Also, just do draw batches in chunks where possible.
    * ----------
    * - Along this same idea, be very careful of returning early in any method involving drawing.
    *   It's easy to forget to .end the batch you started - this will cause a very easy to identify crash
    *   but when the draw calls are nested it can be hard to follow along.
    * */
    @Override
    public void render(float delta){
        // We clamp delta to defend against frame spikes and drops.
        float clampedDelta = Math.min(delta, 0.1f);

        ScreenUtils.clear(0.2f, 0.5f, 0.3f, 1);
        screenFunctionality();

        // time out loss
        if (gameTimer <= 0) {
            game.switchScreen(new GameOverScreen(game, "You Ran Out of Time."));
            return;
        }

        // win
        if (geeseDispersed >= GEESE_TO_DISPERSE) {
            if (game.getLeaderboard().beatsEntry(player.getScore(), (int)elapsedTime))
                game.switchScreen(new EnterScoreScreen(game, player.getScore(), (int)elapsedTime));
            else game.switchScreen(new WinScreen(game, "The Remaining Geese Were Terrified and Ran Away"));
            return;
        }

        // checks if P was pressed and inverts pause state
        if (InputControls.pausePressed()) {
            start = false;      // flags manual pause
            paused = !paused;   // flips state
        }


        // update all objects when not paused
        if (!paused) {
            if (!update(clampedDelta)) return;
        }

        // Centers camera on player and clamps camera to map boundary
        float h_width = mainCamera.viewportWidth/2f;
        float h_height = mainCamera.viewportHeight/2f;
        float minX = Math.min(h_width, worldCentreX);
        float maxX = Math.max(worldWidth - h_width, worldCentreX);
        float minY = Math.min(h_height, worldCentreY);
        float maxY = Math.max(worldHeight - h_height, worldCentreY);
        float clampedX = com.badlogic.gdx.math.MathUtils.clamp(
            player.getCentreX(),
            minX,
            maxX);

        float clampedY = com.badlogic.gdx.math.MathUtils.clamp(
            player.getCentreY(),
            minY,
            maxY);

        // Updates camera with clamped position
        mainCamera.position.set(clampedX, clampedY, 0.0f);
        mainCamera.update();

        // Renders world map
        viewport.apply();
        renderer.setView(mainCamera);
        renderer.render();

        // Sets projection matrices associated with the mainCamera
        batch.setProjectionMatrix(mainCamera.combined);
        shapeRenderer.setProjectionMatrix(mainCamera.combined);

        // Current items
        Array<Item> heldItems = inventory.getItems();

        // Draws circles for item 'PlacedEffects'
        Gdx.gl.glLineWidth(3);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        if (heldItems != null) {
            for (int i = 0; i < heldItems.size; ++i) {
                Item item = heldItems.get(i);
                if (item != null) item.drawPlacedEffect(shapeRenderer, clampedDelta);
            }
        }
        shapeRenderer.end();


        // --- Draw Objects --- //
        // Draws map pickup items
        batch.begin();
        pickupManager.draw(clampedDelta, batch, mainCamera);

        // Draws Placed items
        if (heldItems != null) {
            for (int i = 0; i < heldItems.size; ++i) {
                Item item = heldItems.get(i);
                if (item != null) item.drawItem(batch);
            }
        }

        // Draws Bodies in order they are on screen
        for (Body body : drawOrder) {
            body.draw(clampedDelta, batch);
        }

        batch.end();

        // -- debugging --
        // draws hitboxes for geese, player and worldObjects
        if (Main.DEBUG) {
            Gdx.gl.glLineWidth(1);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            for (WorldObject obj : worldObjects) obj.drawHitbox(shapeRenderer);
            for (Goose goose : geese) goose.drawHitbox(shapeRenderer);
            for (Collider collider : worldCollision) collider.drawHitbox(shapeRenderer);
            player.drawHitbox(shapeRenderer);
            pickupManager.drawHitboxes(shapeRenderer, mainCamera);
            shapeRenderer.end();
        }

        // Sets camera to uiCamera and updates projection
        batch.setProjectionMatrix(uiCamera.combined);
        shapeRenderer.setProjectionMatrix(uiCamera.combined);

        // --- Draw UI --- //
        // Shape renderer UI
        inventory.drawSlots(shapeRenderer, batch);

        // Code for a dummy achievement for testing
//        if (Gdx.input.isKeyPressed(Input.Keys.E)) {
//            game.getAchievementTracker().completeAchievement("Test");
//        }

        // Draws all pickup notifications
        pickupManager.drawNotifications(clampedDelta, shapeRenderer, batch);
        player.drawNotifications(clampedDelta, batch);
        game.getAchievementTracker().draw(clampedDelta, batch, shapeRenderer);

        // Adds any heldScore to player
        player.addAchieveScore(game.getAchievementTracker().claimHeldScore());

        // Batch UI
        batch.begin();
        layout.setText(smallFont, "Time Remaining: " + (int) gameTimer);
        smallFont.draw(batch, layout, padding, WINDOW_HEIGHT - padding);
        layout.setText(smallFont, "Geese Dispersed: " + geeseDispersed + " / " + GEESE_TO_DISPERSE);
        smallFont.draw(batch, layout, padding, WINDOW_HEIGHT - padding - layout.height * 2);
        layout.setText(smallFont, "Score: " + player.getScore());
        smallFont.draw(batch, layout, padding, WINDOW_HEIGHT - padding - layout.height * 4);

        batch.end();

        // Paused Overlay
        if (paused) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(0f, 0f, 0f, start ? 1f : 0.4f);
            shapeRenderer.rect(0f, 0f, WINDOW_WIDTH, WINDOW_HEIGHT);
            shapeRenderer.end();
            Gdx.gl.glDisable(GL20.GL_BLEND);

            batch.begin();
            layout.setText(bigFont, "PAUSED");
            bigFont.draw(batch, layout, WINDOW_WIDTH / 2f - layout.width / 2f, WINDOW_HEIGHT / 2f + 50f + layout.height);
            layout.setText(smallFont, "Press P to resume");
            smallFont.draw(batch, layout, WINDOW_WIDTH / 2f - layout.width / 2f, WINDOW_HEIGHT / 2f + 50f - layout.height);
            layout.setText(smallFont, "Use arrow keys / WASD to move");
            smallFont.draw(batch, layout, WINDOW_WIDTH / 2f - layout.width / 2f, WINDOW_HEIGHT / 2f + 50f - layout.height * 3f);
            layout.setText(smallFont, "Use number keys to use items");
            smallFont.draw(batch, layout, WINDOW_WIDTH / 2f - layout.width / 2f, WINDOW_HEIGHT / 2f + 50f - layout.height * 5f);
            batch.end();
        }
    }

    /**
     * Increments geese dispersed by 1
     */
    public void incrementDispersedGeese() { geeseDispersed ++;}

    /**
     * Creates a seed item
     * @return seed
     */
    private Seeds createSeeds() {
        return new Seeds(
            worldCentreX, worldCentreY, player, inventory, objectTable,
            game.getSeedsRegion(), game.getOpenSeedsRegion()
        );
    }

    /**
     * Creates a megaphone item
     * @return Megaphone
     */
    private Megaphone createMegaphone() {
        return new Megaphone(
            worldCentreX, worldCentreY, player, inventory, objectTable,
            game.getMegaphoneRegion()
        );
    }

    /**
     * Creates an Airblaster item
     * @return Air blaster
     */
    private Airblaster createAirblaster() {
        Airblaster blaster = new Airblaster(
            worldCentreX, worldCentreY, player, inventory, objectTable,
            game.getAirblasterRegion(), game.getAirProjectileRegion()
        );
        blaster.setCamera(mainCamera);
        return blaster;
    }


    /**
     * Creates a Coin item
     * @return Coin
     */
    private Coin createCoin() {
        return new Coin(
            worldCentreX, worldCentreY, player, inventory, objectTable,
            game.getCoinRegion());
    }

    /**
     * Creates a teleporter item
     * @return teleporter
     */
    private Teleporter createTeleporter() {
        return new Teleporter(
            worldCentreX, worldCentreY, player, inventory, objectTable,
            game.getTeleporterRegion());
    }

    /**
     * Generates a list of all non-empty tiles in a layer
     * @param layerName layer to check
     * @return Vector2 array representing co-ordinates
     */
    private Array<Vector2> getLayerPositions(String layerName) {
        Array<Vector2> positions = new Array<>();
        if (!gameMap.hasLayer(layerName)) {
            return positions;
        }
        TiledMapTileLayer layer = gameMap.getLayer(layerName);
        float tw = layer.getTileWidth();
        float th = layer.getTileHeight();

        for (int y = 0; y < layer.getHeight(); ++y) {
            for (int x = 0; x < layer.getWidth(); ++x) {
                if (layer.getCell(x, y) != null) {
                    positions.add(new Vector2(x * tw + tw / 2f, y * th + th / 2f));
                }
            }
        }
        return positions;
    }


    /**
     * Spawns a given worldObject somewhere random within valid areas within map layers
     * @param obj worldObject to spawn
     * @param spawnPositions array of co-ordinates for valid placement
     */
    private boolean placeWorldObject(WorldObject obj, Array<Vector2> spawnPositions) {
        float marginX = obj.getWidth() / 2f;
        float marginY = obj.getHeight() / 2f;

        while (spawnPositions.size > 0) {
            Vector2 spot = spawnPositions.pop();
            if (spot.x < marginX || spot.x > worldWidth - marginX || spot.y < marginY || spot.y > worldHeight - marginY) {
                continue;
            }

            obj.setCentreX(spot.x);
            obj.setCentreY(spot.y);

            if (gameMap.layerApplies(obj, "buildings") || gameMap.layerApplies(obj, "water") || obj.overlaps(player)) {
                continue;
            }

            boolean overlapsExisting = false;
            for (int i = 0; i < worldObjects.size; ++i) {
                if (obj.overlaps(worldObjects.get(i))) {
                    overlapsExisting = true;
                    break;
                }
            }
            if (overlapsExisting) {
                continue;
            }

            return true;
        }
        return false;
    }

    /**
     * Spawns a given goose somewhere off-Screen.
     * Caps the attempts in case of failure so doesn't cause game to hang
     * @param goose goose to spawn
     */
    private void spawnGooseOffScreen(Goose goose) {
        float radius = goose.getHitbox_radius();
        for (int attempt = 0; attempt < 50; ++attempt) {
            float x = MathUtils.random(radius, worldWidth - radius);
            float y = MathUtils.random(radius, worldHeight - radius);
            if (!ObjectOperations.isOffScreen(x, y, radius, mainCamera)) {
                continue;
            }

            goose.setCentreX(x);
            goose.setCentreY(y);

            if (gameMap.layerApplies(goose, "buildings")) {
                continue;
            }

            boolean blocked = false;
            objectTable.getNearby(goose, near);
            for (int i = 0; i < near.size; ++i) {
                Body other = near.get(i);
                if (other instanceof WorldObject obj && obj.isCollidable() && goose.overlaps(obj)) {
                    blocked = true;
                    break;
                }
            }
            if (!blocked) {
                return;
            }
        }

        goose.setCentreX(MathUtils.randomBoolean() ? radius : worldWidth - radius);
        goose.setCentreY(MathUtils.random(radius, worldHeight - radius));
    }


    /**
     * Called when window resize - adjusts Ui scaling so it stays consistent across resolutions
     * @param width new width
     * @param height new height
     */
    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        super.resize(width, height);
        inventory.resize(ScreenUtil.screenScale());
        uiCamera.setToOrtho(false, width, height);
        uiCamera.update();
    }

    // renderer is the only gameScreen unique object
    @Override
    public void dispose() {
        super.dispose();
        renderer.dispose();
    }
}
