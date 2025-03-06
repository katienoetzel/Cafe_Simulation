package edu.ncsu.csc326.coffee_maker.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.ncsu.csc326.coffee_maker.dto.IngredientDto;
import edu.ncsu.csc326.coffee_maker.services.IngredientService;

/**
 * Controller for the CoffeeMaker application's ingredients.
 */
@CrossOrigin("*")
@RestController
@RequestMapping("/api/ingredients")
public class IngredientController {
	
	/** ingredient service */
	@Autowired
	private IngredientService ingredientService;

	/**
	 * REST API method to provide POST access to Ingredient model
	 * @param ingredientDto
	 * 					The valid Ingredient to create
	 * @return ResponseEntity, indicating success if the Ingredient was added, or an error
	 */
	@PostMapping
	public ResponseEntity<IngredientDto> createIngredient(@RequestBody IngredientDto ingredientDto) {
		if (ingredientService.isDuplicateName(ingredientDto.getName())) {
			return new ResponseEntity<>(ingredientDto, HttpStatus.CONFLICT);
		} else if (ingredientDto.getAmount() < 1) {
			return new ResponseEntity<>(ingredientDto, HttpStatus.BAD_REQUEST);
		}
		IngredientDto savedIngredientDto = ingredientService.createIngredient(ingredientDto);
		return ResponseEntity.ok(savedIngredientDto);
	}
	
	
	/**
     * REST API method to provide GET access to all ingredients in the system
     *
     * @return JSON representation of all ingredients
     */
    @GetMapping
    public List<IngredientDto> getIngredients () {
        return ingredientService.getAllIngredients();
    }
	
	
	
}