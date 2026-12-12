package io.github.goosegame.Entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Animation.AnimationManager;
import io.github.goosegame.Animation.Animator;
import io.github.goosegame.Items.InventorySlot;
import io.github.goosegame.Items.Item;
import io.github.goosegame.Screens.GameScreen;
import io.github.goosegame.Util.ObjectOperations;
import io.github.goosegame.Util.TiledOperations;
import io.github.goosegame.WorldObjects.WorldObject;

public class Player extends Entity {

    private int itemsUsed;

    // Item arrays
    private final Array<Item> items;
    private final Array<InventorySlot> invSlots;

    // Sprite sheets
    private final Texture idle_sheet = new Texture("Entities/player_idle.png");
    private final Texture toward_sheet = new Texture("Entities/player_towards.png");
    private final Texture away_sheet = new Texture("Entities/player_away.png");
    private final Texture left_sheet = new Texture("Entities/player_walk_left.png");
    private final Texture right_sheet = new Texture("Entities/player_walk_right.png");

    // Animations
    private final AnimationManager animationManager = new AnimationManager(this);

    // Player attributes
    private static final float BASE_RADIUS = 10f;       // base radius - is scaled by constructor
    private static final float SLOWED_MULTI = 0.7f;      // slowness multiplier
    private static final float SPEED = 100f;             // base speed

    private float speed;                                 // current speed

    // --- Constructors --- //

    /**
     * Default start pos is (0,0)
     * @param scale scale of player - scales hitbox too
     */
    public Player(float scale, Array<Goose> geese, Array<WorldObject> worldObjects, Array<Item> allItems, Array<InventorySlot> slots) {
        super(0, 0, BASE_RADIUS, scale, null, geese, worldObjects);
        items = allItems;
        invSlots = slots;
        speed = SPEED;

        animationManager.add(new Animator(toward_sheet, 1, 4, 6 , "forward"));
        animationManager.add(new Animator(idle_sheet, 1, 2, 2, "idle"));
        animationManager.add(new Animator(away_sheet, 1, 4, 6, "away"));
        animationManager.add(new Animator(left_sheet, 1, 4, 6, "left"));
        animationManager.add(new Animator(right_sheet, 1, 4, 6, "right"));
    }

    // --- Methods --- //
    public void update(float delta) {
        speed = SPEED; // reset speed

        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            tryPickupItems();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) {
            if (invSlots.get(0).getItem() == null) {
                return;
            }
            invSlots.get(0).getItem().useItem();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) {
            if (invSlots.get(1).getItem() == null) {
                return;
            }
            invSlots.get(1).getItem().useItem();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) {
            if (invSlots.get(2).getItem() == null) {
                return;
            }
            invSlots.get(2).getItem().useItem();
        }

        // updates velocity based on arrow keys. Doesn't increase velocity when at world boundary.
        velocity.set(0,0);
        if (Gdx.input.isKeyPressed(Input.Keys.UP))
            if (getCentreY()+(getHeight()/2f) < GameScreen.WORLD_HEIGHT) {
                velocity.y += 1;
            }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN))
            if (getCentreY()-(getHeight()/2f) > 0) {
                velocity.y -= 1;
            }
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT))
            if (getCentreX()-(getWidth()/2f) > 0) {
                velocity.x -= 1;
            }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT))
            if (getCentreX()+(getWidth()/2f) < GameScreen.WORLD_WIDTH) {
                velocity.x += 1;
            }

        if (velocity.x > 0) {
            animationManager.animate(delta, "right");
        } else if (velocity.x < 0) {
            animationManager.animate(delta, "left");
        } else if (velocity.y > 0) {
            animationManager.animate(delta, "away");
        } else if (velocity.y < 0) {
            animationManager.animate(delta, "forward");
        }
        else{
            animationManager.animate(delta, "idle");
        }


        velocity.nor();
        // only triggers when player is completely surrounded by water
        if (TiledOperations.propertyAppliesAbsolute(this, "water")) {
            speed *= SLOWED_MULTI;
        }

        hitbox.x += velocity.x * speed * delta;
        hitbox.y += velocity.y * speed * delta;

        // not many world objects so we just check all of them
        for (int i = 0; i < worldObjects.size; ++i) {
            if (this.overlaps(worldObjects.get(i)) && worldObjects.get(i).isCollidable()) ObjectOperations.separate(this, worldObjects.get(i), 1f);
        }

        clampToWorld();
    }

    public void addItemUsed() {
        itemsUsed += 1;
    }

    public int getItemUsedCount() {
        return itemsUsed;
    }

    private void tryPickupItems() {
        for (Item item : items) {
            if (!(item.distFromPlayer(this) < 60 && item.getState() == 1)) {
               continue;
            }
            for (InventorySlot invSlot : invSlots) {
                if (invSlot.getItem() == null) {
                    invSlot.setItem(item);
                    item.setState(0);
                    item.setInventorySlot(invSlot);
                    break;
                }
            }
        }
    }

    @Override
    public void dispose() {
        texture.getTexture().dispose();
    }


}
