package edu.ncsu.csc326.wolfcafe.entity;

import java.util.HashMap;
import java.util.Map;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Inventory for the coffee maker. Inventory is a Data Access Object (DAO) is
 * tied to the database using Hibernate libraries. InventoryRepository provides
 * the methods for database CRUD operations.
 */
@Entity
public class Inventory {

    /** id for inventory entry */
    @Id
    @GeneratedValue ( strategy = GenerationType.IDENTITY )
    private Long                 id;

    /** Map of the ingredients and their amounts */
    @ElementCollection
    private Map<String, Integer> ingredients;

    /**
     * Empty constructor for Hibernate
     */
    public Inventory () {
        // Intentionally empty so that Hibernate can instantiate
        // Inventory object.
    }

    /**
     * Creates an Inventory with all fields
     *
     * @param id
     *            inventory's id
     * @param ingredients,
     *            the ingredients or null (for empty)
     */
    public Inventory ( final Long id, final Map<String, Integer> ingredients ) {
        super();
        setId( id );
        if ( ingredients != null ) {
            setIngredients( ingredients );
        }
        else {
            setIngredients( new HashMap<String, Integer>() );
        }
    }

    /**
     * Returns the ID of the entry in the DB
     *
     * @return long
     */
    public Long getId () {
        return id;
    }

    /**
     * Set the ID of the Inventory (Used by Hibernate)
     *
     * @param id
     *            the ID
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
     * Sets the ingredients in the inventory to the specified map.
     *
     * @param ingredients
     *            the ingredients to set
     */
    public void setIngredients ( final Map<String, Integer> ingredients ) {
        this.ingredients = ingredients;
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
     */
    public void removeItem ( final String itemName ) {
        ingredients.remove( itemName );

    }
}
