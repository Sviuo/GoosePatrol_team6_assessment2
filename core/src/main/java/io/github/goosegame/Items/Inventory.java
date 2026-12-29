package io.github.goosegame.Items;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Null;
import io.github.goosegame.Main;
import io.github.goosegame.Util.TextUtil;


/**
 * Class to express and to draw the players inventory
 */
public class Inventory {
    // Drawing constants
    // All need updating to change with screensize
    private Color slotColor;                        // slot color
    private Color borderColor;                      // inventory border color
    private int BORDER;                             // border around edge of screen
    private int SLOT_SIZE;                          // Size of square slot
    private int slot_x;                             // Starting x value for where the slots are drawn
    private int slot_y;                             // Starting y value for where the slots are drawn
    private int SPACING;                            // Spacing between slots

    // Inventory constants
    private final int MAX_AMOUNT = 30;                                     // Default MAX just to create the room - Items can have individual Maximums
    private final int MAX_SLOTS = 10;                                      // Max Inventory slots

    Main game;

    private final Array<Item> items = new Array<>(true, MAX_SLOTS);       // Items currently held
    protected GlyphLayout layout;
    protected BitmapFont tinyFont;


    public Inventory(int slots, Main game) throws IllegalArgumentException{
        this.game = game;
        slotColor = game.getBannerColor();
        borderColor = game.getBorderColor();

        // Each item can have MAX_AMOUNT for each copy of the item
        if (slots > MAX_SLOTS || slots < 1)
            throw new IllegalArgumentException("Slots cannot be >MAX_SLOTS or <1\n");

        for (int i = 0; i < slots; ++i) {
            items.add(null);
        }

        tinyFont = game.getTinyFont();
        layout = new GlyphLayout();
        resize(1f);
    }

    /**
     * Resizes Inventory elements
     * @param screenScale scale to resize with based on screen
     */
    public void resize(float screenScale) {
        BORDER = (int) (18 * screenScale);
        SLOT_SIZE = (int) (120f * screenScale);
        slot_x = BORDER;
        slot_y = BORDER;
        SPACING = SLOT_SIZE + BORDER;
        TextUtil.scaleFont(tinyFont, screenScale);
    }

    /**
     * Checks if any floor items have expired and need to be removed
     * @param delta time since last render call
     */
    public void update(float delta) {
        for (int i = 0; i < items.size; ++i) {
            Item item = items.get(i);
            if (item == null) continue;

            if (!item.isOnFloor() && item.getAmount() <= 0) {
                items.set(i, null);
            } else {
                item.update(delta);
            }
        }
    }


    // --- INVENTORY OPERATIONS --- //

    /**
     * Removes a number of specified item from inventory. Returns the number successfully removed
     * @param item item to remove
     * @param number amount to remove
     * @return number removed
     * @throws IllegalArgumentException if item null or number not positive integer
     */
    public int removeItem(Item item, int number) throws IllegalArgumentException {
        if (item == null || number <= 0) throw new IllegalArgumentException("Item cannot be null and amount must be a positive integer\n");
        int index = getIndex(item);
        if (index == -1) return 0;
        Item currentItem = getItemAt(index);


        int removed = number;
        if (currentItem.getAmount() <= number) {
            removed = currentItem.getAmount();
            currentItem.setAmount(0);
            if (!currentItem.isOnFloor())
                items.set(index, null);
        } else {
            currentItem.setAmount(currentItem.getAmount() - number);
        }

        return removed;
    }

    /**
     * Adds item to inventory. Checks if it can stack and if the amount of that item has reach its maximum.
     * Also checks the parameters are valid. If adding copies take the items amount over its max -
     * The extra copies will be ignored and not added.
     *
     * @param item         item to add
     * @param copies       number of that item to add
     * @return copies accepted and added
     */
    public int addItem(Item item, int copies) {
        int roomLeft;
        if (item == null || copies <= 0) return 0;
        if (item.getMAX_AMOUNT() <= 0 || MAX_AMOUNT < item.getMAX_AMOUNT())
            throw new IllegalArgumentException("Item has an illegal Maximum\n");

        boolean stacks = item.isStackable();
        if (!stacks && copies > 1) return 0;

        if (stacks) {
            int index = getIndex(item);
            if (index != -1) {
                Item currentItem = items.get(index);
                roomLeft = amountTillFull(currentItem);
                if (copies <= roomLeft )
                    return setItem(index, currentItem, copies);
                return 0;
            }
        }

        int index = emptySlot();
        if (index != -1) {
            return setItem(index, item, copies);
        }

        return 0;
    }

    /**
     * Takes parameters and sets arrays with values. Assumes the item has already been checked and can
     * be placed at the index without issue.
     *
     * @param index        inventory position
     * @param item         item to be set
     * @param amount       amount of item to be added to inventory
     * @return number of copies accepted
     */
    private int setItem(int index, Item item,  int amount) {
        int MAX = item.getMAX_AMOUNT();
        int oldAmount = item.getAmount();
        int total = Math.min(MAX, oldAmount + amount);

        // Set amount and add item
        item.setAmount(total);
        items.set(index, item);

        return total - oldAmount;
    }

    /**
     * Checks if that passed item exists in inventory
     *
     * @param item item to bec checked
     * @return true if item exists in inventory
     */
    public boolean itemInInventory(Item item) throws IllegalArgumentException{
        if (item == null) throw new IllegalArgumentException("Item cannot be null");
        for (int i = 0; i < items.size; ++i) {
            if (items.get(i) != null && item.getClass().equals(items.get(i).getClass()))
                return true;
        }
        return false;
    }

    /**
     * @return the index of the first empty slot. Returns -1 if no empty slot
     */
    public int emptySlot() {
        for (int i = 0; i < items.size; ++i) {
            if (items.get(i) == null) {
                return i;
            }
        }
        return -1;
    }


    /**
     * Helper function - Gets internal index of item
     * @param item index of this item is returned
     * @return index for use in item array or amount array, return -1 if failed
     */
    private int getIndex(Item item) {
        for (int i = 0; i < items.size; ++i) {
            if (items.get(i) != null && item.getClass().equals(items.get(i).getClass())) {
                return i;
            }
        }
        return -1;
    }

    /**
     * @param item the item we are checking
     * @return number of items until the slot is full - may return negatives but shouldn't be able to with the current code
     */
    public int amountTillFull(Item item) {return item.getMAX_AMOUNT() - item.getAmount();}


    /**
     * Returns item if there is one at slot
     * @param slot index in items
     * @return item
     */
    @Null
    public Item getItemAt(int slot) {
        return items.get(slot);
    }

    public Array<Item> getItems() {
        return items;
     }

    public int getSlotCount() {
        return items.size;
    }

    public boolean hasMaxAmount(Item item) {return item.getAmount() >= item.getMAX_AMOUNT(); }

    // --- DRAW METHODS --- //

    /**
     * Draws all inventory slots and Item icons
     * @param shapeRenderer to draw slots
     * @param batch to draw icons and perhaps text denoting how many of an item are left
     */
    public void drawSlots(ShapeRenderer shapeRenderer, SpriteBatch batch) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        // Draws Slots
        shapeRenderer.setColor(slotColor);
        for (int i = 0; i < items.size; ++i) {
            shapeRenderer.rect(slot_x + (i * SPACING), slot_y, SLOT_SIZE, SLOT_SIZE);
        }
        shapeRenderer.end();

        Gdx.gl.glLineWidth(5);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        // Draws Slot borders
        shapeRenderer.setColor(borderColor);
        for (int i = 0; i < items.size; ++i) {
            shapeRenderer.rect(slot_x + (i * SPACING), slot_y, SLOT_SIZE, SLOT_SIZE);
        }
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();
        // Draws Slot icons and text showing the amount of each item
        for (int i = 0; i < items.size; ++i) {
            Item item = items.get(i);
            if (item == null || item.getAmount() <= 0 || item.getTexture() == null) continue;

            batch.draw(item.getTexture(), slot_x + (i * SPACING), slot_y, SLOT_SIZE, SLOT_SIZE);
            if (tinyFont != null) {
                layout.setText(tinyFont, "x" + item.getAmount());
                tinyFont.draw(
                    batch,
                    layout,
                    slot_x + (i * SPACING) + BORDER/2f,
                    slot_y + layout.height + BORDER/2f
                );
            }
        }

        batch.end();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < items.size; ++i) {
            if (items.get(i) == null) continue;
            Item item = items.get(i);
            float ratio = item.getRatioCooldown();
            if (item.getAmount() > 0) {
                shapeRenderer.setColor(ratio, 1f - ratio, 0f, 0.5f);
                shapeRenderer.rect(slot_x + (i * SPACING), slot_y, SLOT_SIZE, SLOT_SIZE * ratio);
            }
        }
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
        // Test cooldown slider works and is red -> yellow -> green
    }
}
