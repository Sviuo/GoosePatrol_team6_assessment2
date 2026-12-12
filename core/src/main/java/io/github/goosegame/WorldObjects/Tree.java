package io.github.goosegame.WorldObjects;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.github.goosegame.Screens.GameScreen;

public class Tree extends WorldObject {

    private int size;
    private static final float BASE_RADIUS = 14f;
    private final Texture tree_bob_sheet = new Texture("WorldObjects/tree_bob.png");

    /**
     * Creates tree at (0,0)
     * @param scale scales tree - scales hitbox too
     */
    public Tree(float scale) {
        super(GameScreen.WORLD_CENTRE_X,
            GameScreen.WORLD_CENTRE_Y,
            BASE_RADIUS, scale,
            true);
        addAnimationTexture(tree_bob_sheet, 1, 4, 4, "bob");
    }

    @Override
    public void update(float delta) {
        TextureRegion x = animationManager.animate(delta, "bob");
        if (x != null)
            setDrawnTexture(x);
    }
}
