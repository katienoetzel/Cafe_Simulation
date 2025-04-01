package edu.ncsu.csc326.wolfcafe.dto;

import java.util.HashMap;
import java.util.Map;

import edu.ncsu.csc326.wolfcafe.entity.Ingredient;

/**
 * Used to transfer Recipe data between the client and server. This class will
 * serve as the response in the REST API.
 */
public class RecipeDto {

    /** Recipe Id */
    private Long                       id;

    /** Recipe name */
    private String                     name;

    /** Recipe price */
    private Integer                    price;

    /** Recipe ingredients */
    private final Map<String, Integer> ingredients;

    /**
     * Default constructor for Recipe.
     */
    public RecipeDto () {
        this.ingredients = new HashMap<String, Integer>();

    }

    /**
     * Creates recipe from field values.
     *
     * @param id
     *            recipe's id
     * @param name
     *            recipe's name
     * @param price
     *            recipe's price
     * @param ingredients
     *            recipe's ingredients
     */
    public RecipeDto ( final Long id, final String name, final Integer price, final Map<String, Integer> ingredients ) {
        super();
        this.id = id;
        this.name = name;
        this.price = price;
        this.ingredients = ingredients;
    }

    /**
     * Gets the recipe id.
     *
     * @return the id
     */
    public Long getId () {
        return id;
    }

    /**
     * Recipe id to set.
     *
     * @param id
     *            the id to set
     */
    public void setId ( final Long id ) {
        this.id = id;
    }

    /**
     * Gets recipe's name
     *
     * @return the name
     */
    public String getName () {
        return name;
    }

    /**
     * Recipe name to set.
     *
     * @param name
     *            the name to set
     */
    public void setName ( final String name ) {
        this.name = name;
    }

    /**
     * Gets the recipe's price
     *
     * @return the price
     */
    public Integer getPrice () {
        return price;
    }

    /**
     * Prices value to set.
     *
     * @param price
     *            the price to set
     */
    public void setPrice ( final Integer price ) {
        this.price = price;
    }

    /**
     * Adds an ingredient to the recipe
     *
     * @param ingredient
     *            The ingredient to add
     */
    public void addIngredient ( final Ingredient ingredient ) {
        ingredients.put( ingredient.getName(), ingredient.getAmount() );

    }

    /**
     * Removes an ingredient from the recipe
     *
     * @param ingredient
     *            The ingredient to remove
     */
    public void removeIngredient ( final Ingredient ingredient ) {
        ingredients.remove( ingredient.getName(), ingredient.getAmount() );

    }

    /**
     * Gets list of recipe ingredients
     *
     * @return Returns list of ingredients
     *
     */
    public Map<String, Integer> getIngredients () {
        return ingredients;
    }

    /**
     * Gets amount of a specified ingredient
     *
     * @param name
     *            name of ingredient
     * @return amount of ingredient
     */
    public int getAmount ( final String name ) {
        return ingredients.get( name );
    }

}
