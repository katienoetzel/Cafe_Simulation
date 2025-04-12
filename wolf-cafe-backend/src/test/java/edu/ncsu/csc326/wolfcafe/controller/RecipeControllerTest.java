package edu.ncsu.csc326.wolfcafe.controller;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import edu.ncsu.csc326.wolfcafe.TestUtils;
import edu.ncsu.csc326.wolfcafe.dto.RecipeDto;
import edu.ncsu.csc326.wolfcafe.repository.RecipeRepository;
import edu.ncsu.csc326.wolfcafe.service.RecipeService;
import jakarta.transaction.Transactional;

/**
 * Tests the RecipeController class
 *
 * @author Katie Noetzel (klnoetze)
 */
@SpringBootTest
@AutoConfigureMockMvc
public class RecipeControllerTest {
    /** Mock MVC for testing controller */
    @Autowired
    private MockMvc          mvc;

    /** Reference to recipe service class */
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
     * Tests the getRecipe method
     *
     * @throws Exception
     */
    @Test
    @Transactional
    @WithMockUser ( username = "staff", roles = "STAFF" )
    public void testGetRecipe () throws Exception {
        final String recipe = mvc.perform( get( "/api/recipes" ) ).andDo( print() ).andExpect( status().isOk() )
                .andReturn().getResponse().getContentAsString();
        assertFalse( recipe.contains( "Mocha" ) );
        final Map<String, Integer> ingredients = new HashMap<String, Integer>();
        ingredients.put( "spice", 2 );
        ingredients.put( "green tea", 3 );
        final RecipeDto recipeDto = new RecipeDto( 0L, "Mocha", 200.0, ingredients );
        mvc.perform( post( "/api/recipes" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( recipeDto ) ).accept( MediaType.APPLICATION_JSON ) ).andDo( print() )
                .andExpect( status().isOk() );
        final String result = mvc.perform( get( "/api/recipes/{name}", "Mocha" ) ).andDo( print() )
                .andExpect( status().isOk() ).andReturn().getResponse().getContentAsString();
        assertTrue( result.contains( "Mocha" ) );

    }

    /**
     * tests the createRecipe method
     *
     * @throws Exception
     */
    @Test
    @WithMockUser ( username = "staff", roles = "STAFF" )
    public void testCreateRecipe () throws Exception {
        final Map<String, Integer> ingredients = new HashMap<String, Integer>();
        ingredients.put( "spice", 2 );
        ingredients.put( "green tea", 3 );
        final RecipeDto recipeDto = new RecipeDto( 0L, "Mocha", 200.0, ingredients );

        mvc.perform( post( "/api/recipes" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( recipeDto ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$.name" ).value( "Mocha" ) )
                .andExpect( jsonPath( "$.price" ).value( "200.0" ) );
        final String recipe = mvc.perform( get( "/api/recipes" ) ).andDo( print() ).andExpect( status().isOk() )
                .andReturn().getResponse().getContentAsString();
        assertTrue( recipe.contains( "Mocha" ) );
    }

    /**
     * tests the createRecipe method for not allowing duplicate names
     *
     * @throws Exception
     */
    @Test
    @Transactional
    @WithMockUser ( username = "staff", roles = "STAFF" )
    public void testCreateRecipeDupeName () throws Exception {
        final Map<String, Integer> ingredients = new HashMap<String, Integer>();
        ingredients.put( "spice", 2 );
        ingredients.put( "green tea", 3 );
        final RecipeDto recipeDto = new RecipeDto( 0L, "Mocha", 200.0, ingredients );

        mvc.perform( post( "/api/recipes" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( recipeDto ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$.name" ).value( "Mocha" ) )
                .andExpect( jsonPath( "$.price" ).value( "200.0" ) );

        mvc.perform( post( "/api/recipes" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( recipeDto ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isConflict() ).andExpect( jsonPath( "$.name" ).value( "Mocha" ) ).andReturn()
                .getResponse().getContentAsString();
    }

    /**
     * tests the editRecipe method
     *
     * @throws Exception
     */
    @Test
    @Transactional
    @WithMockUser ( username = "staff", roles = "STAFF" )
    public void testEditRecipe () throws Exception {
        final Map<String, Integer> ingredients = new HashMap<String, Integer>();
        ingredients.put( "spice", 2 );
        ingredients.put( "green tea", 3 );
        final RecipeDto recipeDto = new RecipeDto( 0L, "Mocha", 200.0, ingredients );

        final String response = mvc
                .perform( post( "/api/recipes" ).contentType( MediaType.APPLICATION_JSON )
                        .content( TestUtils.asJsonString( recipeDto ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$.name" ).value( "Mocha" ) )
                .andExpect( jsonPath( "$.price" ).value( "200.0" ) ).andReturn().getResponse().getContentAsString();
        final int index = response.indexOf( "id\":" );
        final String id = response.substring( index + 4, response.indexOf( ",", index ) );
        ingredients.remove( "green tea" );
        ingredients.put( "red tea", 4 );
        final RecipeDto recipeDtoEdit = new RecipeDto( Long.valueOf( Integer.parseInt( id ) ), "Mocha", 200.0,
                ingredients );

        final String recipe = mvc
                .perform( put( "/api/recipes/{name}", recipeDtoEdit.getName() )
                        .contentType( MediaType.APPLICATION_JSON ).content( TestUtils.asJsonString( recipeDtoEdit ) )
                        .accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$.name" ).value( "Mocha" ) ).andReturn()
                .getResponse().getContentAsString();
        assertTrue( recipe.contains( "red tea" ) );
    }

    /**
     * Tests the deleteRecipe method
     *
     * @throws Exception
     */
    @Test
    @Transactional
    @WithMockUser ( username = "staff", roles = "STAFF" )
    public void testDeleteRecipe () throws Exception {
        final Map<String, Integer> ingredients = new HashMap<String, Integer>();
        ingredients.put( "spice", 2 );
        ingredients.put( "green tea", 3 );
        final RecipeDto recipeDto = new RecipeDto( 0L, "Mocha", 200.0, ingredients );
        final RecipeDto savedRecipe1 = recipeService.createRecipe( recipeDto );
        final Long id = savedRecipe1.getId();
        final String responseTwo = mvc.perform( delete( "/api/recipes/{id}", id ) ).andExpect( status().isOk() )
                .andReturn().getResponse().getContentAsString();

        assertTrue( responseTwo.contains( "Recipe deleted successfully." ) );

    }
}
