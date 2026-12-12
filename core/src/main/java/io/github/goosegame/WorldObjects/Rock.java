package io.github.goosegame.WorldObjects;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.github.goosegame.Screens.GameScreen;

public class Rock extends WorldObject {

    private int size;
    private static final float BASE_RADIUS = 14f;
    private final Texture rock_bob_sheet = new Texture("WorldObjects/rock_bob.png");


    public Rock(float scale) {
        super(GameScreen.WORLD_CENTRE_X,
            GameScreen.WORLD_CENTRE_Y,
            BASE_RADIUS, scale,
            true);
        addAnimationTexture(rock_bob_sheet, 1, 4, 4, "bob");
    }

    @Override
    public void update(float delta) {
        TextureRegion x = animationManager.animate(delta, "bob");
        if (x != null)
            setDrawnTexture(x);
    }
}
