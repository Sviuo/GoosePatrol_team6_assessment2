package io.github.goosegame.Screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.goosegame.Main;
import io.github.goosegame.Util.InputControls;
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

    protected float WINDOW_HEIGHT;                           // Height of the window in pixels - refreshed every time resize is called
    protected float WINDOW_WIDTH;                            // Width of window in pixels - refreshed every time resize is called


    public Screen(Main game) {
        // Sets fonts sizes and colors
        bigFont = TextUtil.getFont(Color.WHITE, 100);
        smallFont = TextUtil.getFont(Color.WHITE, 35);

        // Sets viewport and camera to have a 16:9 aspect ratio
        mainCamera = new OrthographicCamera(16, 9);
        viewport = new FitViewport(16, 9);

        // Initialize objects
        shapeRenderer = new ShapeRenderer();
        batch = new SpriteBatch();
        layout = new GlyphLayout();

        // Gets starting height and width
        WINDOW_HEIGHT = Gdx.graphics.getHeight();
        WINDOW_WIDTH = Gdx.graphics.getWidth();

        this.game = game;
    }

    /**
     * Called in render loop of screens that should have:
     * F11 - FullScreen , ESC - Quit and optionally: Enter - 'nextScreen'
     * @param nextScreen nullable - optional screen to go to when Enter is pressed
     */
    public void screenFunctionality(ScreenAdapter nextScreen) {
        InputControls.screenInputs(game, this, nextScreen, viewport, true, true);
    }

    /**
     * For now just clears screen and sets up the camera.
     * Doesn't need to be supered
     * @param delta time since last render call
     */
    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.2f, 0.5f, 0.3f, 1);
        mainCamera.setToOrtho(false, WINDOW_WIDTH, WINDOW_HEIGHT);
        viewport.setCamera(mainCamera);
        batch.setProjectionMatrix(viewport.getCamera().combined);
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
        WINDOW_HEIGHT = Gdx.graphics.getHeight();
        WINDOW_WIDTH = Gdx.graphics.getWidth();

        // Adjusts text scale - so at small window sizes the text isn't huge
        float textScale = Math.min(WINDOW_HEIGHT/1080, WINDOW_WIDTH/1920);

        bigFont.getData().setScale(textScale);
        smallFont.getData().setScale(textScale);
    }

    /**
     * Called when screen is no longer in use. Disposes all disposable
     * attributes of this Screen object.
     * --
     * Ideally Should be Overridden and super.dispose()
     * should be called first.
     */
    @Override
    public void dispose() {
        batch.dispose();
        smallFont.dispose();
        bigFont.dispose();
        shapeRenderer.dispose();
    }

    // Getters
    public Viewport getViewport() {return viewport;}
    public float getWINDOW_HEIGHT() {return WINDOW_HEIGHT;}
    public float getWINDOW_WIDTH() {return WINDOW_WIDTH;}
    public OrthographicCamera getMainCamera() {return mainCamera;}
}
