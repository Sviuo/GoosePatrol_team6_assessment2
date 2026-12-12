package io.github.goosegame.WorldObjects;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.github.goosegame.Screens.GameScreen;

public class Tree extends WorldObject {

    private int size;
    private static final float BASE_RADIUS = 14f;
    private static final TextureRegion treeTexture = new TextureRegion(new Texture("WorldObjects/tree.png"));

    /**
     * Tree object
     * @param n_x x pos
     * @param n_y y pos
     * @param scale scales tree - scales hitbox too
     */
    public Tree(float n_x, float n_y, float scale) {
        super(n_x, n_y, BASE_RADIUS, scale, true);
        setTexture(treeTexture);
    }

    /**
     * Creates tree at (0,0)
     * @param scale scales tree - scales hitbox too
     */
    public Tree(float scale) {
        super(GameScreen.WORLD_CENTRE_X,
            GameScreen.WORLD_CENTRE_Y,
            BASE_RADIUS, scale,
            true);
        setTexture(treeTexture);
    }
    @Override
    public void dispose() {
        texture.getTexture().dispose();
    }
}
