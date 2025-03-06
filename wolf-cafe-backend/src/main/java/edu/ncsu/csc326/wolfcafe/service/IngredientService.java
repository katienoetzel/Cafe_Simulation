package edu.ncsu.csc326.coffee_maker.services;

import edu.ncsu.csc326.coffee_maker.dto.IngredientDto;

import java.util.List;

/**
 * Interface defining the ingredient behaviors.
 */
public interface IngredientService {
	
	/**
	 * Creates the ingredient.
	 * @param ingredientDto inventory to create
	 * @return updated ingredient after creation
	 */
	IngredientDto createIngredient(IngredientDto ingredientDto);
	
	/**
	 * Retrieves IngredientDto by given id
	 * @param ingredientId id of ingredient
	 * @return IngredientDto belonging to id
	 */
	IngredientDto getIngredientById(Long ingredientId);
	
	/**
	 * List of all ingredients in system
	 * @return list of IngredientDto(s)
	 */
	List<IngredientDto> getAllIngredients();
	
	/**
	 * Removes ingredient from system
	 * @param ingredientId id of ingredient to remove
	 */
	void deleteIngredient(Long ingredientId);
	
	/**
	 * Removes all ingredients from system
	 */
	void deleteAllIngredients();

	/**
	 * Returns the ingredient with the given name
	 *
	 * @param ingredientName
	 *            ingredient's name
	 * @return the ingredient with the given name.
	 * @throws ResourceNotFoundException
	 *             if the ingredient doesn't exist
	 */
	IngredientDto getIngredientByName(String ingredientName);

	/**
	 * Returns true if the ingredient already exists in the database.
	 *
	 * @param ingredientName
	 *            ingredient's name to check
	 * @return true if already in the database
	 */
	boolean isDuplicateName(String ingredientName);

}