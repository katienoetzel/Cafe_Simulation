package edu.ncsu.csc326.coffee_maker.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Ingredient for the coffee maker. Ingredient is a Data Access Object (DAO) is tied to the database using
 * Hibernate libraries. IngredientRepository provides the methods for database CRUD operations.
 */
@Entity
public class Ingredient {
	
	/** id for ingredient entry */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long    id;
    
    /** name of Ingredient */
    private String name;
    
    /** amount of ingredient */
    private int amount;
    
    /**
     * Empty constructor for Hibernate
     */
    public Ingredient () {
        // Intentionally empty so that Hibernate can instantiate
        // Inventory object.
    }

	/**
	 * Constructor for Ingredient object.
	 * @param id the Ingredient id
	 * @param name the Ingredient name
	 * @param amount the Ingredient amount
	 */
	public Ingredient(Long id, String name, int amount) {
		super();
		this.id = id;
		this.name = name;
		this.amount = amount;
	}

	/**
	 * @return the name
	 */
	public String getName() {
		return name;
	}

	/**
	 * @param name the name to set
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * @return the amount
	 */
	public int getAmount() {
		return amount;
	}

	/**
	 * @param amount the amount to set
	 */
	public void setAmount(int amount) {
		this.amount = amount;
	}

	/**
	 * @return the id
	 */
	public Long getId() {
		return id;
	}

	/**
	 * @param id the id to set
	 */
	public void setId(Long id) {
		this.id = id;
	}

	
    
	
    
    

}