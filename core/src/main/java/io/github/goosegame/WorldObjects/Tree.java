package io.github.goosegame.WorldObjects;
import com.badlogic.gdx.graphics.Texture;

public class Tree extends WorldObject {

    private static final float BASE_RADIUS = 14f;

    /**
     * Creates tree at (0,0)
     * @param scale scales tree - scales hitbox too
     */
    public Tree(float scale, Texture tree_bob_sheet) {
        super(0, 0, BASE_RADIUS, scale, true);
        addAnimationTexture(tree_bob_sheet, 1, 4, 4, "bob");
        animate(0f, "bob");
    }

    @Override
    public void update(float delta) {
        animate(delta, "bob");
    }
}
