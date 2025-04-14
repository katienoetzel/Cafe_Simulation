/**
 *
 */
package edu.ncsu.csc326.wolfcafe.repositories;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import edu.ncsu.csc326.wolfcafe.entity.Recipe;
import edu.ncsu.csc326.wolfcafe.repository.RecipeRepository;

/**
 * Tests Recipe repository
 */
@DataJpaTest
@AutoConfigureTestDatabase ( replace = Replace.NONE )
class RecipeRepositoryTest {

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

        final Map<String, Integer> ingredients1 = new HashMap<String, Integer>();
        ingredients1.put( "Coffee Beans", 5 );
        ingredients1.put( "Milk", 9 );
        ingredients1.put( "Sugar", 14 );
        ingredients1.put( "Chocolate", 23 );
        final Map<String, Integer> ingredients2 = new HashMap<String, Integer>();
        ingredients2.put( "Coffee Beans", 15 );
        ingredients2.put( "Milk", 10 );
        ingredients2.put( "Sugar", 10 );
        ingredients2.put( "Chocolate", 13 );
        final Recipe recipe1 = new Recipe( 1L, "Coffee", 200.0, ingredients1 );
        final Recipe recipe2 = new Recipe( 2L, "Latte", 100.0, ingredients2 );

        recipeRepository.save( recipe1 );
        recipeRepository.save( recipe2 );
    }

    @Test
    public void testGetRecipeByName () {
        final Optional<Recipe> recipe = recipeRepository.findByName( "Coffee" );
        final Recipe actualRecipe = recipe.get();
        assertAll( "Recipe contents", () -> assertEquals( "Coffee", actualRecipe.getName() ),
                () -> assertEquals( 200, actualRecipe.getPrice() ) );

        // Latte recipe testing
        final Optional<Recipe> recipe2 = recipeRepository.findByName( "Latte" );
        final Recipe actualRecipe2 = recipe2.get();
        assertAll( "Recipe contents", () -> assertEquals( "Latte", actualRecipe2.getName() ),
                () -> assertEquals( 100, actualRecipe2.getPrice() ) );

    }

    @Test
    public void testGetRecipeByNameInvalid () {
        final Optional<Recipe> recipe = recipeRepository.findByName( "Unknown" );
        assertTrue( recipe.isEmpty() );
    }

    @Test
    public void testAddIngredients () {
        final Map<String, Integer> ingredients1 = new HashMap<String, Integer>();
        ingredients1.put( "Coffee", 5 );
        ingredients1.put( "Milk", 9 );
        ingredients1.put( "Sugar", 14 );
        ingredients1.put( "Chocolate", 23 );
        final Recipe recipe1 = new Recipe( 1L, "Coffee", 500.0, ingredients1 );

        final Recipe savedRecipe = recipeRepository.save( recipe1 );
        final Optional<Recipe> retrievedRecipe = recipeRepository.findById( savedRecipe.getId() );
        assertAll( "Recipe contents", () -> assertEquals( savedRecipe.getId(), retrievedRecipe.get().getId() ),
                () -> assertEquals( "Coffee", retrievedRecipe.get().getName() ),
                () -> assertEquals( 500, retrievedRecipe.get().getPrice() ),
                () -> assertEquals( 4, retrievedRecipe.get().getIngredients().size() ) );

        assertEquals( 5, retrievedRecipe.get().getIngredients().get( "Coffee" ) );
        assertEquals( 9, retrievedRecipe.get().getIngredients().get( "Milk" ) );
        assertEquals( 14, retrievedRecipe.get().getIngredients().get( "Sugar" ) );
        assertEquals( 23, retrievedRecipe.get().getIngredients().get( "Chocolate" ) );

    }

}
