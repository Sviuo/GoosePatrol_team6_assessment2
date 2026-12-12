package io.github.goosegame.WorldObjects;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.github.goosegame.Screens.GameScreen;

public class Tree extends WorldObject {

    private int size;
    private static final float BASE_RADIUS = 14f;

    /**
     * Tree object
     * @param texture tree texture
     * @param n_x x pos
     * @param n_y y pos
     * @param scale scales tree - scales hitbox too
     */
    public Tree(TextureRegion texture, float n_x, float n_y, float scale) {
        super(texture, n_x, n_y, BASE_RADIUS, scale, true);
    }

    /**
     * Creates tree at (0,0)
     * @param texture tree texture
     * @param scale scales tree - scales hitbox too
     */
    public Tree(TextureRegion texture, float scale) {
        super(texture,
            GameScreen.WORLD_CENTRE_X,
            GameScreen.WORLD_CENTRE_Y,
            BASE_RADIUS, scale,
            true);
    }
    @Override
    public void dispose() {
        texture.getTexture().dispose();
    }
}
