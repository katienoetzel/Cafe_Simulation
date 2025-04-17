package edu.ncsu.csc326.wolfcafe.dto;

import java.util.HashMap;
import java.util.Map;

/**
 * Used to transfer Inventory data between the client and server. This class
 * will serve as the response in the REST API.
 */
public class InventoryDto {

    /** id for inventory entry */
    private Long                 id;
    /** Map of the ingredients and their amounts */
    private Map<String, Integer> ingredients;

    /**
     * Default InventoryDto constructor.
     */
    public InventoryDto () {

    }

    /**
     * Creates an InventoryDto with all fields
     *
     * @param id
     *            inventory's id
     * @param ingredients,
     *            the ingredients or null (for empty)
     */
    public InventoryDto ( final Long id, final Map<String, Integer> ingredients ) {
        super();
        setId( id );
        setIngredients( ingredients );
    }

    /**
     * Gets the inventory id.
     *
     * @return the id
     */
    public Long getId () {
        return id;
    }

    /**
     * Inventory id to set.
     *
     * @param id
     *            the id to set
     */
    public void setId ( final Long id ) {
        this.id = id;
    }

    /**
     * Returns the current number of units in the inventory of the specified
     * ingredient, or 0 if there are none.
     *
     * @param ingredientName
     *            the name of the ingredient
     * @return amount of the ingredient
     */
    public Integer getAmount ( final String ingredientName ) {
        final Integer amount = ingredients.get( ingredientName );
        if ( amount != null ) {
            return amount;
        }
        return 0;
    }

    /**
     * Sets the current number of units in the inventory of the specified
     * ingredient.
     *
     * @param ingredientName
     *            the name of the ingredient
     * @param amount
     *            amount of the ingredient
     */
    public void setAmount ( final String ingredientName, final int amount ) {
        if ( amount >= 0 ) {
            ingredients.put( ingredientName, amount );
        }
    }

    /**
     * Sets the ingredients in the inventory to the specified map. If null,
     * creates an empty map.
     *
     * @param ingredients
     *            the ingredients to set
     */
    public void setIngredients ( final Map<String, Integer> ingredients ) {
        if ( ingredients != null ) {
            this.ingredients = ingredients;
        }
        else {
            this.ingredients = new HashMap<String, Integer>();
        }
    }

    /**
     * Returns the ingredients in the inventory as a map.
     *
     * @return the map of ingredients
     */
    public Map<String, Integer> getIngredients () {
        return ingredients;
    }

    /**
     * Deletes an item from the inventory
     *
     * @param itemName
     *            name of item to remove
     */
    public void removeItem ( final String itemName ) {
        ingredients.remove( itemName );

    }

}
