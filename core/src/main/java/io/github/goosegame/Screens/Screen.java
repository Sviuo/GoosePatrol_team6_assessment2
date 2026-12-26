package io.github.goosegame.Screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.goosegame.Main;
import io.github.goosegame.Util.InputControls;
import io.github.goosegame.Util.ScreenUtil;
import io.github.goosegame.Util.TextUtil;

/**
 * Screen Implementation to provide common functionality to all our Screens
 */
public abstract class Screen extends ScreenAdapter {
    protected final ShapeRenderer shapeRenderer;             // Screens Shape renderer
    protected final GlyphLayout layout;                      // Used to help layout well centered text
    protected final SpriteBatch batch;                       // Screens draw batch
    protected final Main game;                               // local reference to Main
    protected Viewport viewport;                             // Screens Viewport
    protected OrthographicCamera mainCamera;                 // mainCamera - not attached to viewport by default

    protected final BitmapFont smallFont;                    // Used for smaller text like UI
    protected final BitmapFont bigFont;                      // Used for things like the game title on the main menu
    protected final BitmapFont warningFont;                  // Used when warning the player. Used in WarningNotification

    protected float WINDOW_HEIGHT;                           // Height of the window in pixels - refreshed every time resize is called
    protected float WINDOW_WIDTH;                            // Width of window in pixels - refreshed every time resize is called

    protected float mouseX;                                  // mouse x pos on screen
    protected float mouseY;                                  // mouse y pos on screen

    public Screen(Main game) {
        this.game = game;

        // Gets fonts and text objects
        bigFont = game.getBigFont();
        smallFont = game.getSmallFont();
        warningFont = game.getWarningFont();
        layout = game.getLayout();

        // Sets viewport and camera to have a 16:9 aspect ratio
        mainCamera = new OrthographicCamera(16, 9);
        viewport = new ExtendViewport(16, 9);

        // Initialize objects
        shapeRenderer = new ShapeRenderer();
        batch = new SpriteBatch();


        // Gets starting height and width
        WINDOW_HEIGHT = Gdx.graphics.getHeight();
        WINDOW_WIDTH = Gdx.graphics.getWidth();
    }

    @Override
    public void show() {
        resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    /**
     * Called in render loop of screens that should have:
     * F11 - FullScreen  ESC - Quit
     */
    public void screenFunctionality() {
        if (InputControls.escapePressed()) {
            Gdx.app.exit();
        }
        if (InputControls.fullscreenPressed()) {
            ScreenUtil.toggleFullScreen((int) WINDOW_WIDTH, (int) WINDOW_HEIGHT);
        }
    }

    /**
     * For now just clears screen and sets up the camera.
     * Doesn't need to be supered
     * @param delta time since last render call
     */
    @Override
    public void render(float delta) {
        screenFunctionality();
        ScreenUtils.clear(0.2f, 0.5f, 0.3f, 1);
        mainCamera.setToOrtho(false, WINDOW_WIDTH, WINDOW_HEIGHT);
        viewport.setCamera(mainCamera);
        batch.setProjectionMatrix(viewport.getCamera().combined);
        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);

        // Inverts mouse Y as getY gives the mouse Y relative to the top of the screen not the bottom
        mouseX = Gdx.input.getX();
        mouseY = WINDOW_HEIGHT - Gdx.input.getY();
    }

    /**
     * Called when the window is resized. Updates related values and objects
     * @param width new width
     * @param height new height
     */
    @Override
    public void resize(int width, int height) {
        if(width <= 0 || height <= 0) return;

        viewport.update(width, height);
        WINDOW_HEIGHT = height;
        WINDOW_WIDTH = width;

        float scale = ScreenUtil.screenScale();
        TextUtil.scaleFont(bigFont, scale);
        TextUtil.scaleFont(smallFont, scale);
        TextUtil.scaleFont(warningFont, scale);
    }

    /**
     * Called when screen is no longer in use. Disposes all disposable
     * attributes of this Screen object that aren't handled by Main
     */
    @Override
    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
    }

    // Getters
    public Viewport getViewport() {return viewport;}
    public float getWINDOW_HEIGHT() {return WINDOW_HEIGHT;}
    public float getWINDOW_WIDTH() {return WINDOW_WIDTH;}
    public OrthographicCamera getMainCamera() {return mainCamera;}
}
