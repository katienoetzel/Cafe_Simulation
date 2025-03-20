/**
 * 
 */
package edu.ncsu.csc326.wolfcafe.services;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import edu.ncsu.csc326.wolfcafe.dto.IngredientDto;
import edu.ncsu.csc326.wolfcafe.exception.ResourceNotFoundException;
import edu.ncsu.csc326.wolfcafe.service.IngredientService;
import jakarta.transaction.Transactional;

/**
 * Tests for IngredientService 
 */
@SpringBootTest
public class IngredientServiceTest {
	
	@Autowired
	private IngredientService ingredientService;

	@BeforeEach
	public void setUp() throws Exception {
		ingredientService.deleteAllIngredients();
	}

	/**
	 * Test method for createIngredient()
	 */
	@Test
	@Transactional
	public void testCreateIngredient() {
		
		IngredientDto ingredient1 = new IngredientDto(1L, "Coffee", 5);
				
		IngredientDto createdIngredient1 = ingredientService.createIngredient(ingredient1);
		assertAll("Ingredient contents",
				() -> assertEquals("Coffee", createdIngredient1.getName()),
				() -> assertEquals(5, createdIngredient1.getAmount()));
		
		IngredientDto ingredient2 = new IngredientDto(2L, "pumpkin spice", 10);
		IngredientDto createdIngredient2 = ingredientService.createIngredient(ingredient2);
		assertAll("Ingredient contents",
				() -> assertEquals("pumpkin spice", createdIngredient2.getName()),
				() -> assertEquals(10, createdIngredient2.getAmount()));
	}
	
	/**
	 * Test method for getIngredientById()
	 */
	@Test
	@Transactional
	public void testGetIngredientById() {
		
		IngredientDto ingredient1 = new IngredientDto(1L, "Coffee", 5);
				
		IngredientDto createdIngredient1 = ingredientService.createIngredient(ingredient1);
		IngredientDto fetchedIngredient1 = ingredientService.getIngredientById(createdIngredient1.getId());
		assertAll("Ingredient contents",
				() -> assertEquals("Coffee", fetchedIngredient1.getName()),
				() -> assertEquals(5, fetchedIngredient1.getAmount()));
		
		IngredientDto ingredient2 = new IngredientDto(2L, "pumpkin spice", 10);
		IngredientDto createdIngredient2 = ingredientService.createIngredient(ingredient2);
		IngredientDto fetchedIngredient2 = ingredientService.getIngredientById(createdIngredient2.getId());
		assertAll("Ingredient contents",
				() -> assertEquals("pumpkin spice", fetchedIngredient2.getName()),
				() -> assertEquals(10, fetchedIngredient2.getAmount()));
	}
	
	/**
	 * Test method for getAllIngredients()
	 */
	@Test
	@Transactional
	public void testGetAllIngredients() {
		List<IngredientDto> ingredients = ingredientService.getAllIngredients();
		assertEquals(0, ingredients.size());
		
		final IngredientDto ingredient1 = new IngredientDto(1L, "Coffee", 5);
		final IngredientDto ingredient2 = new IngredientDto(2L, "pumpkin spice", 10);
		final IngredientDto createdIngredient1 = ingredientService.createIngredient(ingredient1);
		final IngredientDto createdIngredient2 = ingredientService.createIngredient(ingredient2);
		
		ingredients = ingredientService.getAllIngredients();
		assertEquals( ingredients.get( 0 ).getId(), createdIngredient1.getId() );
		assertEquals( ingredients.get( 1 ).getId(), createdIngredient2.getId() );
		assertEquals( 2, ingredients.size() );
	}
	
	/**
	 * Test method for deleteIngredient()
	 */
	@Test
	@Transactional
	public void testDeleteIngredient() {
		List<IngredientDto> ingredients = ingredientService.getAllIngredients();
		assertEquals(0, ingredients.size());
		
		final IngredientDto ingredient1 = new IngredientDto(1L, "Coffee", 5);
		final IngredientDto ingredient2 = new IngredientDto(2L, "pumpkin spice", 10);
		final IngredientDto createdIngredient1 = ingredientService.createIngredient(ingredient1);
		final IngredientDto createdIngredient2 = ingredientService.createIngredient(ingredient2);
		
		ingredients = ingredientService.getAllIngredients();
		assertEquals( 2, ingredients.size() );
		
		ingredientService.deleteIngredient( createdIngredient1.getId() );
		ingredients = ingredientService.getAllIngredients();

		assertEquals( 1, ingredients.size() );
		assertEquals( ingredients.get(0).getId(), createdIngredient2.getId() );
		
		try {
            ingredientService.deleteIngredient( createdIngredient1.getId() );
            fail( "Should receive exception" );
        }
        catch ( final Exception e ) {
            assertTrue( e instanceof ResourceNotFoundException );
        }
		
		ingredientService.deleteIngredient( createdIngredient2.getId() );
		ingredients = ingredientService.getAllIngredients();
		assertEquals( 0, ingredients.size() );
		
	}
	
	/**
	 * Test method for deleteAllIngredients()
	 */
	@Test
	@Transactional
	public void testDeleteAllIngredients() {
		List<IngredientDto> ingredients = ingredientService.getAllIngredients();
		assertEquals(0, ingredients.size());
		
		final IngredientDto ingredient1 = new IngredientDto(1L, "Coffee", 5);
		final IngredientDto ingredient2 = new IngredientDto(2L, "pumpkin spice", 10);
		final IngredientDto createdIngredient1 = ingredientService.createIngredient(ingredient1);
		final IngredientDto createdIngredient2 = ingredientService.createIngredient(ingredient2);
		
		ingredients = ingredientService.getAllIngredients();
		assertEquals( ingredients.get( 0 ).getId(), createdIngredient1.getId() );
		assertEquals( ingredients.get( 1 ).getId(), createdIngredient2.getId() );
		assertEquals( 2, ingredients.size() );
		
		ingredientService.deleteAllIngredients();
		ingredients = ingredientService.getAllIngredients();

		assertEquals( 0, ingredients.size() );
		
	}
	
	/**
	 * Test method for isDuplicateName()
	 */
	@Test
	@Transactional
	public void testIsDuplicateName() {
		final IngredientDto ingredientDto = new IngredientDto(1L, "Coffee", 5);
		final IngredientDto savedIngredient1 = ingredientService.createIngredient(ingredientDto);
		
		assertEquals( savedIngredient1.getId(), ingredientService.getIngredientByName( "Coffee" ).getId() );
        assertEquals( savedIngredient1.getName(), ingredientService.getIngredientByName( "Coffee" ).getName() );

        assertTrue( ingredientService.isDuplicateName( "Coffee" ) );
        assertFalse( ingredientService.isDuplicateName( "Mocha" ) );
	}

}