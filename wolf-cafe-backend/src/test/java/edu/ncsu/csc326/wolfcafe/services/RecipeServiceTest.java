/**
 *
 */
package edu.ncsu.csc326.wolfcafe.services;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import edu.ncsu.csc326.wolfcafe.dto.RecipeDto;
import edu.ncsu.csc326.wolfcafe.exception.ResourceNotFoundException;
import edu.ncsu.csc326.wolfcafe.repository.RecipeRepository;
import edu.ncsu.csc326.wolfcafe.service.RecipeService;

/**
 * Tests the RecipeServiceTest class
 *
 * @author Zack Brooks (zobrook2) Katie Noetzel (klnoetze)
 */
@SpringBootTest
public class RecipeServiceTest {

    @Autowired
    private RecipeService    recipeService;

    /** Reference to recipe repository */
    @Autowired
    private RecipeRepository recipeRepository;

    /**
     * Sets up the test case.
     *
     * @throws java.lang.Exception
     *             if error
     */
    @BeforeEach
    public void setUp () throws Exception {
        recipeRepository.deleteAll();
    }

    /**
     * Test method for
     * {@link edu.ncsu.csc326.coffee_maker.services.RecipeService#createRecipe(edu.ncsu.csc326.coffee_maker.dto.RecipeDto)}.
     */
    @Test
    @Transactional
    public void testCreateRecipe () {
        final Map<String, Integer> ingredients = new HashMap<String, Integer>();
        ingredients.put( "spice", 2 );
        ingredients.put( "green tea", 3 );
        final RecipeDto recipeDto = new RecipeDto( 1L, "Mocha", 200.0, ingredients );
        final RecipeDto savedRecipe = recipeService.createRecipe( recipeDto );
        assertAll( "Recipe contents", () -> assertTrue( savedRecipe.getId() > 1L ),
                () -> assertEquals( "Mocha", savedRecipe.getName() ),
                () -> assertEquals( 200.0, savedRecipe.getPrice() ) );

        final RecipeDto retrievedRecipe = recipeService.getRecipeById( savedRecipe.getId() );
        assertAll( "Recipe contents", () -> assertEquals( savedRecipe.getId(), retrievedRecipe.getId() ),
                () -> assertEquals( "Mocha", retrievedRecipe.getName() ),
                () -> assertEquals( 200.0, retrievedRecipe.getPrice() ) );
    }

    /**
     * Test method for
     * {@link edu.ncsu.csc326.coffee_maker.services.RecipeService#isDuplicateName(java.lang.String)}.
     */
    @Test
    public void testIsDuplicateName () {
        final Map<String, Integer> ingredients = new HashMap<String, Integer>();
        ingredients.put( "spice", 2 );
        ingredients.put( "green tea", 3 );
        final RecipeDto recipeDto = new RecipeDto( 0L, "Coffee", 50.0, ingredients );
        final RecipeDto savedRecipe1 = recipeService.createRecipe( recipeDto );

        assertEquals( savedRecipe1.getId(), recipeService.getRecipeByName( "Coffee" ).getId() );
        assertEquals( savedRecipe1.getName(), recipeService.getRecipeByName( "Coffee" ).getName() );

        assertTrue( recipeService.isDuplicateName( "Coffee" ) );
        assertFalse( recipeService.isDuplicateName( "Mocha" ) );
    }

    /**
     * Test method for
     * {@link edu.ncsu.csc326.coffee_maker.services.RecipeService#getAllRecipes()}.
     */
    @Test
    public void testGetAllRecipes () {
        List<RecipeDto> recipeList = recipeService.getAllRecipes();
        assertEquals( 0.0, recipeList.size() );
        final Map<String, Integer> ingredients = new HashMap<String, Integer>();
        ingredients.put( "spice", 2 );
        ingredients.put( "green tea", 3 );
        final RecipeDto recipeDto1 = new RecipeDto( 0L, "Coffee", 50.0, ingredients );
        final RecipeDto recipeDto2 = new RecipeDto( 1L, "Milk", 50.0, ingredients );
        final RecipeDto savedRecipe1 = recipeService.createRecipe( recipeDto1 );
        final RecipeDto savedRecipe2 = recipeService.createRecipe( recipeDto2 );
        recipeList = recipeService.getAllRecipes();
        assertEquals( recipeList.get( 0 ).getId(), savedRecipe1.getId() );
        assertEquals( recipeList.get( 1 ).getId(), savedRecipe2.getId() );
        assertEquals( 2, recipeList.size() );
        final RecipeDto recipeDto3 = new RecipeDto( 2L, "Mocha", 50.0, ingredients );
        final RecipeDto savedRecipe3 = recipeService.createRecipe( recipeDto3 );
        recipeList = recipeService.getAllRecipes();
        assertEquals( recipeList.get( 0 ).getId(), savedRecipe1.getId() );
        assertEquals( recipeList.get( 1 ).getId(), savedRecipe2.getId() );
        assertEquals( recipeList.get( 2 ).getId(), savedRecipe3.getId() );
        assertEquals( 3, recipeList.size() );
    }

    /**
     * Test method for
     * {@link edu.ncsu.csc326.coffee_maker.services.RecipeService#updateRecipe(java.lang.Long, edu.ncsu.csc326.coffee_maker.dto.RecipeDto)}.
     */
    @Test
    public void testUpdateRecipe () {
        final Map<String, Integer> ingredients = new HashMap<String, Integer>();
        ingredients.put( "spice", 2 );
        ingredients.put( "green tea", 3 );
        final RecipeDto recipeDto1 = new RecipeDto( 0L, "Coffee", 50.0, ingredients );
        final RecipeDto savedRecipe1 = recipeService.createRecipe( recipeDto1 );
        final RecipeDto recipeDto3 = new RecipeDto( 2L, "Mocha", 50.0, ingredients );

        final RecipeDto retrievedRecipe = recipeService.getRecipeById( savedRecipe1.getId() );
        assertAll( "Recipe contents", () -> assertEquals( savedRecipe1.getId(), retrievedRecipe.getId() ),
                () -> assertEquals( "Coffee", retrievedRecipe.getName() ),
                () -> assertEquals( 50.0, retrievedRecipe.getPrice() ) );

        recipeService.updateRecipe( savedRecipe1.getId(), recipeDto3 );

        final RecipeDto retrievedRecipe2 = recipeService.getRecipeById( savedRecipe1.getId() );
        assertAll( "Recipe contents", () -> assertEquals( savedRecipe1.getId(), retrievedRecipe2.getId() ),
                () -> assertEquals( "Mocha", retrievedRecipe2.getName() ),
                () -> assertEquals( 50.0, retrievedRecipe2.getPrice() ) );
    }

    /**
     * Test method for
     * {@link edu.ncsu.csc326.coffee_maker.services.RecipeService#deleteRecipe(java.lang.Long)}.
     */
    @Test
    public void testDeleteRecipe () {
        List<RecipeDto> recipeList = recipeService.getAllRecipes();
        assertEquals( 0.0, recipeList.size() );
        final Map<String, Integer> ingredients = new HashMap<String, Integer>();
        ingredients.put( "spice", 2 );
        ingredients.put( "green tea", 3 );
        final RecipeDto recipeDto1 = new RecipeDto( 0L, "Coffee", 50.0, ingredients );
        final RecipeDto recipeDto2 = new RecipeDto( 1L, "Milk", 50.0, ingredients );
        final RecipeDto savedRecipe1 = recipeService.createRecipe( recipeDto1 );
        final RecipeDto savedRecipe2 = recipeService.createRecipe( recipeDto2 );
        recipeList = recipeService.getAllRecipes();
        assertEquals( recipeList.get( 0 ).getId(), savedRecipe1.getId() );
        assertEquals( recipeList.get( 1 ).getId(), savedRecipe2.getId() );
        assertEquals( 2, recipeList.size() );

        final Long id2 = recipeDto2.getId();
        assertEquals( 1L, id2 );
        assertEquals( savedRecipe2.getId(), recipeService.getRecipeById( savedRecipe2.getId() ).getId() );
        recipeService.deleteRecipe( savedRecipe2.getId() );
        recipeList = recipeService.getAllRecipes();
        assertEquals( 1, recipeList.size() );
        assertEquals( recipeList.get( 0 ).getId(), savedRecipe1.getId() );

        try {
            recipeService.deleteRecipe( savedRecipe2.getId() );
            fail( "Expected exception" );
        }
        catch ( final Exception e ) {
            assertTrue( e instanceof ResourceNotFoundException );
        }

        recipeService.deleteRecipe( savedRecipe1.getId() );
        recipeList = recipeService.getAllRecipes();
        assertEquals( 0.0, recipeList.size() );

    }

}
