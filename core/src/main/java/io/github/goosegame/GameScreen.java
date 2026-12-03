package io.github.goosegame;

import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Texture;
import io.github.goosegame.WorldObjects.Rock;
import io.github.goosegame.WorldObjects.Tree;

import io.github.goosegame.Items.Seeds;
import io.github.goosegame.Items.Megaphone;

import com.badlogic.gdx.graphics.OrthographicCamera;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.utils.viewport.FitViewport;


import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;



// Screen requires show, render, resize, pause, resume, hide, dispose
public class GameScreen extends ScreenAdapter {

    private SpriteBatch batch;
    private BitmapFont font;
    private ShapeRenderer shapeRenderer;

    private final Texture playerTexture = new Texture("player.png");
    private final Texture gooseTexture = new Texture("goose.png");
    private final Texture rockTexture = new Texture("rock.png");
    private final Texture treeTexture = new Texture("tree.png");
    private final Texture megaphoneTexture = new Texture("megaphone.png");
    private final Texture seedTexture = new Texture("seeds.png");

    private FitViewport viewport;

    private float gameTimer;

    // Camera type to follow the player instead of staying still. Meets requirement.
    private OrthographicCamera camera;
    private OrthographicCamera uiCamera;

    // Contains all the world object classes.
    private Array<WorldObject> worldObjects = new Array<>();
    private Array<Item> items = new Array<>();
    private Array<InventorySlot> invSlots = new Array<>();
    private Array<Goose> geese = new Array<>();

    private Player player;

    private boolean paused;

    private Main game;

    public GameScreen(Main game) {
        this.game = game;
    }

    /* Called when the game first opens.
    Loads required tools from gdx, and creates player and world objects.
    Also readies camera to a predefined 1280x720. */
    @Override
    public void show() {
        batch = new SpriteBatch();
        font = new BitmapFont();
        shapeRenderer = new ShapeRenderer();

        player = new Player(playerTexture, 0, 0, 30, 0.1f);
        geese.add(new Goose(gooseTexture, 200, 300, 30, 1f));
        geese.add(new Goose(gooseTexture, 300, 300, 30, 1f));
        geese.add(new Goose(gooseTexture, 400, 250, 30, 1f));
        geese.add(new Goose(gooseTexture, 600, 300, 30, 1f));

        // Creates world objects
        worldObjects.add(new Tree(treeTexture, 300, 200, 70));
        worldObjects.add(new Tree(treeTexture, 50, 600, 55));
        worldObjects.add(new Tree(treeTexture, 450, 350, 80));
        worldObjects.add(new Rock(rockTexture, -200, 300, 40));


        // Create inventory slots
        invSlots.add(new InventorySlot(1));
        invSlots.add(new InventorySlot(2));
        invSlots.add(new InventorySlot(3));


        // Readies camera
        camera = new OrthographicCamera();
        viewport = new FitViewport(1280, 720, camera);
        viewport.apply();

        // Readies UI camera
        uiCamera = new OrthographicCamera();
        uiCamera.setToOrtho(false, Gdx.graphics.getWidth(),
                Gdx.graphics.getHeight());

        gameTimer = 300f;
        paused = false;

        // Give startup seed to player's inventory slot
        Seeds seeds = new Seeds(seedTexture, 0, 0);
        Megaphone megaphone = new Megaphone(megaphoneTexture, 0, 0);

        items.add(seeds);
        items.add(megaphone);

        invSlots.get(0).setItem(seeds);
        seeds.setState(0);
        seeds.setInventorySlot(invSlots.get(0));

        invSlots.get(1).setItem(megaphone);
        megaphone.setState(0);
        megaphone.setInventorySlot(invSlots.get(1));
    }

    public boolean update(float delta) {
        // Update player and camera position.
        gameTimer -= delta;
        player.update(delta, worldObjects, geese, items, invSlots);

        for (Goose goose : geese) {
            goose.update(delta, worldObjects, geese, player);

            // Game-over when you got caught by a goose(if the hitbox contacts the goose)
            if (goose.overlaps(player)) {
                game.setScreen(new GameOverScreen(game, "You were caught by a goose!"));
                dispose();
                return false;
            }
        }
        return true;
    }
        /* Called once a frame.
        Clears the screen, updates player position and draws all world objects.
        */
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
                if(!update(delta)) {
                    return;
                }
            }

            camera.position.set(player.getCentreX(), player.getCentreY(), 0);
            camera.update();

            // Win
            if (gameTimer <= 0) {
                game.setScreen(new WinScreen(game, "Survived 5 minutes!"));
                dispose();
                return;
            }

            shapeRenderer.setProjectionMatrix(camera.combined);
            Gdx.gl.glLineWidth(3);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            batch.setProjectionMatrix(camera.combined);
            batch.begin();


            // Iterate through each world object and draw it.
            for (Goose goose : geese) {
                goose.targetedItem = null;
            }

            // Iterates through and draws any placed items
            for (Item item : items) {

                item.drawPlaced(geese, shapeRenderer, batch, delta);

            }

            // Closes the batch
            shapeRenderer.end();
            batch.end();

            Gdx.gl.glLineWidth(1);

            // Draws some text in a batch
            batch.setProjectionMatrix(camera.combined);
            batch.begin();

            font.getData().setScale(1f);
            font.draw(batch, "Goose Game", 50, 300);
            font.draw(batch, "Use arrow keys to move", 50, 260);
            font.draw(batch, "Use number keys to use items", 50, 220);
            font.draw(batch, "Avoid the geese!", 50, 180);

            batch.end();


            // Using shape renderer to draw world objects
            shapeRenderer.setProjectionMatrix(camera.combined);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);


            shapeRenderer.end();


            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            batch.begin();

            // Iterate through each world object and draw it.
            for (WorldObject obj : worldObjects) {
                obj.draw(batch);
            }

            for (Item item : items) {
                item.drawItem(batch);
            }

            player.draw(batch);

            for (Goose goose : geese) {
                goose.draw(batch);
            }


            // Closes the batch
            shapeRenderer.end();
            batch.end();

            // Draw UI
            batch.setProjectionMatrix(uiCamera.combined);
            shapeRenderer.setProjectionMatrix(uiCamera.combined);

            batch.begin();
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);

            for (InventorySlot invSlot : invSlots) {
                invSlot.draw(batch, shapeRenderer);
            }

            font.getData().setScale(2f);

            float text_x = Gdx.graphics.getWidth() * 0.01f;

            float text_y = Gdx.graphics.getHeight() * 0.99f - font.getLineHeight();

            font.draw(batch, "Time Remaining: " + (int) gameTimer, text_x, text_y);
            font.draw(batch, "Items Used: " + player.getItemUsedCount(), text_x, text_y - font.getLineHeight() - 10);

            if (paused) {
                font.getData().setScale(3);
                font.draw(batch, "PAUSED", 500, 400);

                font.getData().setScale(1.5f);
                font.draw(batch, "Press ESC to resume", 480, 340);
            }

            batch.end();
            shapeRenderer.end();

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
    }
}
