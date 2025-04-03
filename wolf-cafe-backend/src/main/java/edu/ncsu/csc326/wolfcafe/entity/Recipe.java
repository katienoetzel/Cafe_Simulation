package edu.ncsu.csc326.wolfcafe.entity;

import java.util.HashMap;
import java.util.Map;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Recipe for the coffee maker. Recipe is a Data Access Object (DAO) is tied to
 * the database using Hibernate libraries. RecipeRepository provides the methods
 * for database CRUD operations.
 */
@Entity
@Table ( name = "recipes" )
public class Recipe {

    /** Recipe id */
    @Id
    @GeneratedValue ( strategy = GenerationType.IDENTITY )
    private Long                 id;

    /** Recipe name */
    private String               name;

    /** Recipe price */
    private Integer              price;

    /** Recipe's ingredients */
    @ElementCollection
    private Map<String, Integer> ingredients;

    /**
     * Creates a default recipe for the coffee maker.
     */
    public Recipe () {
        this.name = "";
        this.ingredients = new HashMap<String, Integer>();
    }

    /**
     * Creates a recipe with all the fields
     *
     * @param id
     *            the id of the recipe
     * @param name
     *            the name of the recipe
     * @param price
     *            the price of the recipe
     * @param ingredients
     *            the ingredients of the recipe
     */
    public Recipe ( final Long id, final String name, final Integer price, final Map<String, Integer> ingredients ) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.ingredients = ingredients;
    }

    /**
     * Get the ID of the Recipe
     *
     * @return the ID
     */
    public Long getId () {
        return id;
    }

    /**
     * Set the ID of the Recipe (Used by Hibernate)
     *
     * @param id
     *            the ID
     */
    @SuppressWarnings ( "unused" )
    private void setId ( final Long id ) {
        this.id = id;
    }

    /**
     * Returns name of the recipe.
     *
     * @return Returns the name.
     */
    public String getName () {
        return name;
    }

    /**
     * Sets the recipe name.
     *
     * @param name
     *            The name to set.
     */
    public void setName ( final String name ) {
        this.name = name;
    }

    /**
     * Returns the price of the recipe.
     *
     * @return Returns the price.
     */
    public Integer getPrice () {
        return price;
    }

    /**
     * Sets the recipe price.
     *
     * @param price
     *            The price to set.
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
     * Gets list of recipe ingredients
     *
     * @return Returns list of ingredients
     *
     */
    public Map<String, Integer> getIngredients () {
        return ingredients;
    }

    /**
     * Sets the map of recipe ingredients
     *
     * @param ingredients
     *            the ingredients to set
     */
    public void setIngredients ( final Map<String, Integer> ingredients ) {
        this.ingredients = ingredients;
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
