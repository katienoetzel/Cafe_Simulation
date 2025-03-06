
package edu.ncsu.csc326.coffee_maker.dto;


/**
 * Used to transfer Ingredient data between the client and server.  
 * This class will serve as the response in the REST API.
 */
public class IngredientDto {
	
	/** id for ingredient entry */
    private Long    id;
    
    /** name of Ingredient */
    private String name;
    
    /** amount of ingredient */
    private int amount;
    
    /**
     * Empty constructor for Hibernate
     */
    public IngredientDto () {
        // Intentionally empty so that Hibernate can instantiate
        // Inventory object.
    }

	/**
	 * Constructs an IngredientDto object from field values.
	 * @param id the Ingredient id
	 * @param name the Ingredient name
	 * @param amount the Ingredient amount
	 */
	public IngredientDto(Long id, String name, int amount) {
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