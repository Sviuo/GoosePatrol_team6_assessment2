package io.github.goosegame.Util;

import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import io.github.goosegame.Entity;
import io.github.goosegame.GameScreen;
import io.github.goosegame.WorldObject;

import java.util.ArrayList;

public class TiledOperations {
    protected static final TiledMap map = GameScreen.campusMap;
    protected static final TiledMapTileLayer waterLayer = (TiledMapTileLayer) map.getLayers().get("Water");
    protected static final TiledMapTileLayer rockLayer = (TiledMapTileLayer) map.getLayers().get("Rocks");
    protected static final TiledMapTileLayer treeLayer = (TiledMapTileLayer) map.getLayers().get("Trees");
    protected static final TiledMapTileLayer buildingLayer = (TiledMapTileLayer) map.getLayers().get("Buildings");

    /**
     * Checks at least 1 tile in hotbox for property
     * @param obj object to check for
     * @param property layer property
     * @return true/false
     */
    public static boolean propertyApplies(Object obj, String property) {
        ArrayList<ArrayList<Integer>> tiles = getTiles(obj);

        for (ArrayList<Integer> pos : tiles) {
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
        ArrayList<ArrayList<Integer>> tiles = getTiles(obj);

        for (ArrayList<Integer> pos : tiles) {
            if (!hasProperty(property, pos.get(0), pos.get(1))) return false;
        }

        return true;
    }



    /**
     * Checks if a tile has a property - converts from position to world units inside
     * @param property property to check for
     * @param x screen pos of tile
     * @param y screen pos of tile
     * @return has property
     */
    public static boolean hasProperty(String property, float x, float y) {
        int n_x = (int) (x/5);
        int n_y = (int) (y/5);

        TiledMapTileLayer.Cell cell;

        switch (property) {
            case "water" -> {
                cell = waterLayer.getCell(n_x, n_y);
                return cell != null && cell.getTile().getProperties().containsKey("waterPresent");
            }
            case "rock" -> {
                cell = rockLayer.getCell(n_x, n_y);
                return cell != null && cell.getTile().getProperties().containsKey("rockPlaceable");
            }
            case "tree" -> {
                cell = treeLayer.getCell(n_x, n_y);
                return cell != null && cell.getTile().getProperties().containsKey("treePlaceable");
            }
            case "building" -> {
                cell = buildingLayer.getCell(n_x, n_y);
                return cell != null && cell.getTile().getProperties().containsKey("buildingPresent");
            }
        }
        return false;
    }

    /**
     * Returns a lists of all the co-ordinate pairs of tiles inside an objects hitbox
     * @param obj object we want the tiles of
     * @return list of lists containing co-ordinate pairs
     * @throws IllegalArgumentException when obj is not of type Entity or WorldObject
     */
    public static ArrayList<ArrayList<Integer>> getTiles(Object obj) throws IllegalArgumentException{
        ArrayList<ArrayList<Integer>> output = new ArrayList<>();
        if (obj instanceof Entity entity) {
            for (int i = (int) (entity.getCentreX() - entity.getHitbox_radius()); i <= (int) (entity.getCentreX() + entity.getHitbox_radius()); ++i) {
                for (int j = (int) (entity.getCentreY() - entity.getHitbox_radius()); j <= (int) (entity.getCentreY() + entity.getHitbox_radius()); ++j) {
                    ArrayList<Integer> pair = new ArrayList<>(2);
                    pair.add(i);
                    pair.add(j);
                    output.add(pair);
                }
            }
        } else if (obj instanceof WorldObject worldObject) {
            for (int i = (int) (worldObject.getCentreX() - worldObject.getHitbox_radius()); i <= (int) (worldObject.getCentreX() + worldObject.getHitbox_radius()); ++i) {
                for (int j = (int) (worldObject.getCentreY() - worldObject.getHitbox_radius()); j <= (int) (worldObject.getCentreY() + worldObject.getHitbox_radius()); ++j) {
                    ArrayList<Integer> pair = new ArrayList<>(2);
                    pair.add(i);
                    pair.add(j);
                    output.add(pair);
                }
            }
        } else {
            throw new IllegalArgumentException("\nInvalid type - Object passed was not instanceof WorldObject or Entity.\n");
        }
        return output;
    }
}
