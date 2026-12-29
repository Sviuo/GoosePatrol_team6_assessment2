package io.github.goosegame.Util;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Entities.Entity;
import io.github.goosegame.Entities.Goose;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.WorldObjects.WorldObject;

public class ObjectTable {
    private final Array<WorldObject> static_objects;               // static world objects (colliders, rocks, trees)
    private final Array<Entity> other_entities;                    // dynamic entities (player, geese)
    private final Array<WorldObject>[] static_cells;               // static world objects sorted by cell
    private final Array<Entity>[] entity_cells;                    // dynamic entities sorted by cell
    private final Array<Array<Entity>> used_cells;                 // tracks only cells populated last rebuild for fast clearing

    private final int rows;                                        // height of grid in cells
    private final int cols;                                        // width of grid in cells
    private final float cellSize;                                  // size of 'buckets' we use - affects performance a lot

    private float largestStaticHitbox;                             // largest static object hitbox so wide objects aren't missed
    private float largestHitbox;                                   // largest dynamic entity hitbox


    /**
     * Takes params and creates a table with all the static and non-static bodies
     * in a specified area. This area is split into cells and those cells can be addressed
     * in a flat array by their y*cols + x position.
     * @param rows number rows
     * @param cols number of columns
     * @param cellSize size of each cell in pixels - relative to the map
     * @param player player entity/body
     * @param geese array of all geese entities/bodies
     * @param staticObjects array of static objects worldObjects/bodies
     * @throws IllegalArgumentException if any values are out of range
     */
    @SuppressWarnings("unchecked")
    // Compiler cant check that all members of an array are what we claim them to be
    // we don't put anything else in the arrays other than what we say so we can ignore this
    public ObjectTable(int rows, int cols, float cellSize, Player player, Array<Goose> geese, Array<WorldObject> staticObjects) throws IllegalArgumentException {
        if (rows <= 0 || cols <= 0 || cellSize <= 0f) throw new IllegalArgumentException("rows, cols, and cellSize must be positive");

        this.rows = rows;
        this.cols = cols;
        this.cellSize = cellSize;

        int staticCapacity = staticObjects != null ? staticObjects.size : 0;
        other_entities = new Array<>();
        static_objects = new Array<>(true, staticCapacity);
        used_cells = new Array<>(false, 64);

        // Creates flat arrays that express the map in grid form
        static_cells = new Array[rows * cols];
        entity_cells = new Array[rows * cols];

        // Creates all the empty buckets for each cell
        for (int i = 0; i < entity_cells.length; ++i) {
            static_cells[i] = new Array<>(false, 4);
            entity_cells[i] = new Array<>(false, 4);
        }

        // Static world objects are only mapped once
        other_entities.addAll(geese);
        if (player != null) {
            other_entities.add(player);
        }
        if (staticObjects != null) {
            static_objects.addAll(staticObjects);
        }

        mapStaticObjects();
        populate();
    }

    /**
     * Clears and rebuilds the table
     */
    public void rebuild(Player player, Array<Goose> geese) {
        other_entities.clear();
        other_entities.addAll(geese);
        if (player != null) {
            other_entities.add(player);
        }

        populate();
    }

    /**
     * Fills static_cells array. Indexed by (y * cols) + x
     */
    private void mapStaticObjects() {
        // Finds the largest hotbox of all the static objects
        largestStaticHitbox = 0f;
        for (WorldObject obj : static_objects) {
            if (obj.getHitbox_radius() > largestStaticHitbox) {
                largestStaticHitbox = obj.getHitbox_radius();
            }

            int cx = getCellX(obj);
            int cy = getCellY(obj);
            if (!isInBounds(cx, cy)) continue;

            static_cells[getPosIndex(cx, cy)].add(obj);
        }
    }


    /**
     * Clears only previously used cells and repopulates entity_cells
     */
    private void populate() {
        // Clears used cells
        for (int i = 0; i < used_cells.size; ++i) {
            used_cells.get(i).clear();
        }
        used_cells.clear();

        // Finds the largest hitbox of all entities
        largestHitbox = 0f;
        for (Entity entity : other_entities) {
            if (entity.getHitbox_radius() > largestHitbox) {
                largestHitbox = entity.getHitbox_radius();
            }

            int cx = getCellX(entity);
            int cy = getCellY(entity);
            if (!isInBounds(cx, cy)) continue;

            Array<Entity> cell = entity_cells[getPosIndex(cx, cy)];
            if (cell.isEmpty()) {
                used_cells.add(cell);
            }
            cell.add(entity);
        }
    }

    /**
     * Checks what Bodies are 'near' a passed body and adds
     * all bodies nearby to the passed array.
     * @param body body we are checking
     * @param nearby array of bodies
     */
    public void getNearby(Body body, Array<Body> nearby) {
        if (!nearby.isEmpty()) {
            nearby.clear();
        }

        int centreX = getCellX(body);
        int centreY = getCellY(body);
        float maxOtherHitbox = Math.max(largestHitbox, largestStaticHitbox);
        int range = MathUtils.ceil((maxOtherHitbox + body.getHitbox_radius()) / cellSize);

        for (int x = centreX - range; x <= centreX + range; ++x) {
            for (int y = centreY - range; y <= centreY + range; ++y) {
                if (!isInBounds(x, y)) continue;

                int index = getPosIndex(x, y);
                nearby.addAll(entity_cells[index]);
                nearby.addAll(static_cells[index]);
            }
        }
    }

    /**
     * Adds all nearby bodies within a circular region to the passed 'nearby' array
     * @param x centre of the region x pos
     * @param y centre of the region y pos
     * @param search_radius radius to search within
     * @param nearby the array that gets checked
     */
    public void getNearby(float x, float y, float search_radius, Array<Body> nearby) {
        if (!nearby.isEmpty()) {
            nearby.clear();
        }

        int centreX = MathUtils.floor(x / cellSize);
        int centreY = MathUtils.floor(y / cellSize);
        int range = Math.max(0, MathUtils.ceil(search_radius / cellSize));

        for (int i = centreX - range; i <= centreX + range; ++i) {
            for (int j = centreY - range; j <= centreY + range; ++j) {
                if (!isInBounds(i, j)) continue;

                int index = getPosIndex(i, j);
                nearby.addAll(entity_cells[index]);
                nearby.addAll(static_cells[index]);
            }
        }
    }

    /**
     * Adds all nearby non-static entities within a circular region to passed array
     * @param x centre of the region x pos
     * @param y centre of the region y pos
     * @param search_radius radius to search within
     * @param nearby the array that gets checked
     */
    public void getNearbyEntities(float x, float y, float search_radius, Array<Entity> nearby) {
        if (!nearby.isEmpty()) {
            nearby.clear();
        }

        int centreX = MathUtils.floor(x / cellSize);
        int centreY = MathUtils.floor(y / cellSize);
        int range = Math.max(0, MathUtils.ceil(search_radius / cellSize));

        for (int i = centreX - range; i <= centreX + range; ++i) {
            for (int j = centreY - range; j <= centreY + range; ++j) {
                if (!isInBounds(i, j)) continue;

                nearby.addAll(entity_cells[getPosIndex(i, j)]);
            }
        }
    }

    /**
     * Adds bodies to passed array, if not valid position then no bodies are passed
     * @param x world x pos
     * @param y world y pos
     * @param bodies Body array
     */
    public void getBodiesAt(float x, float y, Array<Body> bodies) {
        int cx = MathUtils.floor(x / cellSize);
        int cy = MathUtils.floor(y / cellSize);
        if (!isInBounds(cx, cy)) return;

        int index = getPosIndex(cx, cy);
        bodies.addAll(static_cells[index]);
        bodies.addAll(entity_cells[index]);}

    public void getAllContents(Array<Body> bodies) {
        bodies.addAll(static_objects);
        bodies.addAll(other_entities);
    }

    public void getAllNonStatic(Array<Entity> entities) {
        entities.addAll(other_entities);
    }

    public float getCellSize() {
        return cellSize;
    }

    private int getPosIndex(int x, int y) {
        return y*cols + x;
    }

    private int getCellX(Body body){
        return MathUtils.floor(body.getHitboxCentreX() / cellSize);
    }

    private int getCellY(Body body){
        return MathUtils.floor(body.getHitboxCentreY() / cellSize);
    }

    private boolean isInBounds(int x, int y){
        return (x >= 0 && y >= 0 &&
            x < cols && y < rows);
    }
}
