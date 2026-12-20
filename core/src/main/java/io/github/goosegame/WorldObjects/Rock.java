package io.github.goosegame.WorldObjects;
import com.badlogic.gdx.graphics.Texture;

public class Rock extends WorldObject {

    private static final float BASE_RADIUS = 14f;


    public Rock(float scale, Texture rock_bob_sheet) {
        super(0, 0, BASE_RADIUS, scale, true);
        addAnimationTexture(rock_bob_sheet, 1, 4, 4, "bob");
        animate(0f, "bob");
    }

    @Override
    public void update(float delta) {
        animate(delta, "bob");
    }
}
