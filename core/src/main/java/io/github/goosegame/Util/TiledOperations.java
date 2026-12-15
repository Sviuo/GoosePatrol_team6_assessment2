package io.github.goosegame.Util;

import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Entities.Collider;
import io.github.goosegame.Entities.Goose;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Entities.Entity;
import io.github.goosegame.Items.Inventory;
import io.github.goosegame.Screens.Screen;
import io.github.goosegame.WorldObjects.WorldObject;

import java.util.ArrayList;


/**
 * A class containing useful methods for using the tiled map. The tiled map is made up of a few different layers:
 * ----------------
 *  -- Imager layer
 *  -- rockLayer
 *  -- treeLayer
 *  -- buildingLayer
 *  -- waterLayer
 *  --------------
 * Each layer apart from the image layer has a set of tiles that have a property EG) - some tiles on the water layer have the 'waterPresent' property.
 *  - A layer contains only 1 type of property and all tiles that don't have the property will be set to 'null' for that property.
 * This makes checking the property easy as we just check if the cell on that layer is null or not, which isn't TOO expensive.
 *  -Our tiled map is 5X smaller than our 1920x1080 image - this makes all the 'visible pixels' on the map addressable as the image is upscaled and the pixels aren't 1:1
 */
public class TiledOperations {
    protected static TiledMap map;
    protected static TiledMapTileLayer waterLayer;
    protected static TiledMapTileLayer rockLayer;
    protected static TiledMapTileLayer treeLayer;
    protected static TiledMapTileLayer buildingLayer ;

    public static float tile_w;
    public static float tile_h;
    public static int layer_w ;
    public static int layer_h;

    private static Player player;
    private static Array<Goose> geese;
    private static Array<WorldObject> worldObjects;
    private static Inventory inventory;

    public static void initialise(TiledMap campusMap, Player p, Array<Goose> g, Array<WorldObject> wObj, Inventory i) {
        map = campusMap;

        rockLayer = (TiledMapTileLayer) map.getLayers().get("Rocks");
        waterLayer = (TiledMapTileLayer) map.getLayers().get("Water");
        treeLayer = (TiledMapTileLayer) map.getLayers().get("Trees");
        buildingLayer = (TiledMapTileLayer) map.getLayers().get("Buildings");

        tile_w = waterLayer.getTileWidth();
        tile_h = waterLayer.getTileHeight();
        layer_w = waterLayer.getWidth();
        layer_h = waterLayer.getHeight();

        inventory = i;
        player = p;
        geese = g;
        worldObjects = wObj;
    }


    /**
     * Gets an array of collider objects for all edge tiles in a layer
     * @param property the property we want the edges of
     * @return array of collider objects
     */
    public static Array<Collider> tileColliders(String property, Screen screen) {
        Array<Collider> colliders = new Array<>();
        TiledMapTileLayer layer = getLayer(property);

        for (int y = 0; y < layer_h; ++y) {
            for (int x = 0; x < layer_w; ++x) {
                if (layer.getCell(x,y) == null) continue;
                if (isEdge(layer, x, y)){
                    colliders.add(new Collider(x*tile_w + tile_w/2f, y*tile_h + tile_h/2f, 3f, player, geese, worldObjects, inventory, screen));
                }
            }
        }
        return colliders;
    }

    /**
     * Checks at least 1 tile in hotbox has the property
     * @param obj object to check for
     * @param property layer property
     * @return true/false
     */
    public static boolean propertyApplies(Object obj, String property) {
        for (ArrayList<Integer> pos : getTiles(obj)) {
            if (hasProperty(property, pos.get(0), pos.get(1))) return true;
        }
        return false;
    }

    /**
     * Checks all tiles in hotbox have property
     * @param obj object to check for
     * @param property layer property
     * @return true/false
     */
    public static boolean propertyAppliesAbsolute(Object obj, String property) {
        for (ArrayList<Integer> pos : getTiles(obj)) {
            if (!hasProperty(property, pos.get(0), pos.get(1))) return false;
        }

        return true;
    }


    /**
     * Checks if a tile has a property - converts from position to tiled units inside (/5 to get tiled units)
     * @param property property to check for
     * @param x screen pos of tile
     * @param y screen pos of tile
     * @return has property
     */
    public static boolean hasProperty(String property, int x, int y) {

        TiledMapTileLayer layer = getLayer(property);
        return layer.getCell(x, y) != null;

    }

    /**
     * Returns a lists of all the co-ordinate pairs of tiles inside an objects hitbox
     * @param obj object we want the tiles of
     * @return list of lists containing co-ordinate pairs
     * @throws IllegalArgumentException when obj is not of type Entity or WorldObject
     */
    public static ArrayList<ArrayList<Integer>> getTiles(Object obj) throws IllegalArgumentException{
        float x;
        float y;
        float radius;

        ArrayList<ArrayList<Integer>> output = new ArrayList<>();

        if (obj instanceof Entity entity) {
            x = entity.getCentreX();
            y = entity.getCentreY();
            radius = entity.getHitbox_radius();
        } else if (obj instanceof WorldObject worldObject) {
            x = worldObject.getCentreX();
            y = worldObject.getCentreY();
            radius = worldObject.getHitbox_radius();
        } else {
            throw new IllegalArgumentException("\nInvalid type - Object passed was not instanceof WorldObject or Entity.\n");
        }

        for (int i = (int) (x/tile_w - radius/tile_w); i <= (int) (x/tile_w + radius/tile_w); ++i) {
            for (int j = (int) (y/tile_h - radius/tile_h); j <= (int) (y/tile_h + radius/tile_h); ++j) {
                ArrayList<Integer> pair = new ArrayList<>(2);
                pair.add(i);
                pair.add(j);
                output.add(pair);
            }
        }
        return output;
    }


    /**
     *  An edge is a tile that has at least one null tile surrounding it.
     *  Checks all neighbors and only returns true if at least 1 neighbor is null
     *  - (doesn't have the same property meaning it's an edge tile)
     * @param layer the current layer
     * @param x pos of tile
     * @param y pos of tile
     * @return true if deemed an 'edge'
     */
    public static boolean isEdge(TiledMapTileLayer layer, int x, int y) {
        return (
            layer.getCell(x-1, y-1) == null || layer.getCell(x+1, y+1) == null ||
            layer.getCell(x-1, y) == null || layer.getCell(x, y-1) == null ||
            layer.getCell(x+1, y) == null || layer.getCell(x, y+1) == null ||
            layer.getCell(x+1, y-1) == null || layer.getCell(x-1, y+1) == null
        );
    }


    private static TiledMapTileLayer getLayer(String property) {
        switch (property) {
            case "water" -> {
                return waterLayer;
            }
            case "rock" -> {
                return rockLayer;
            }
            case "tree" -> {
                return treeLayer;
            }
            case "building" -> {
                return buildingLayer;
            }
        }
        throw new IllegalArgumentException();
    }


}
