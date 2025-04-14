package edu.ncsu.csc326.wolfcafe.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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
import edu.ncsu.csc326.wolfcafe.dto.InventoryDto;
import edu.ncsu.csc326.wolfcafe.dto.ItemDto;
import edu.ncsu.csc326.wolfcafe.dto.OrderDto;
import edu.ncsu.csc326.wolfcafe.dto.RecipeDto;
import edu.ncsu.csc326.wolfcafe.dto.TaxDto;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
class MakeOrderControllerTest {

    @Autowired
    private MockMvc       mvc;

    @Autowired
    private EntityManager entityManager;

    private RecipeDto     mochaRecipe;

    private RecipeDto     latteRecipe;

    private ItemDto       cokeItem;

    private ItemDto       waterBottleItem;

    void setUpTax () throws Exception {
        final TaxDto tax = new TaxDto();
        tax.setRate( 10 );
        mvc.perform( get( "/api/tax" ) ).andExpect( status().isOk() ).andExpect( jsonPath( "$.rate" ).value( 0 ) );

        mvc.perform( put( "/api/tax" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( tax ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$.rate" ).value( "10.0" ) );
        mvc.perform( get( "/api/tax" ) ).andExpect( status().isOk() ).andExpect( jsonPath( "$.rate" ).value( 10.0 ) );
    }

    @BeforeEach
    @WithMockUser ( username = "staff", roles = { "STAFF", "ADMIN" } )
    void setUp () throws Exception {
        entityManager.createNativeQuery( "SET FOREIGN_KEY_CHECKS = 0" ).executeUpdate();
        entityManager.createNativeQuery( "TRUNCATE TABLE inventory" ).executeUpdate();
        entityManager.createNativeQuery( "TRUNCATE TABLE recipes" ).executeUpdate();
        entityManager.createNativeQuery( "TRUNCATE TABLE recipe_ingredients" ).executeUpdate();
        entityManager.createNativeQuery( "TRUNCATE TABLE orders" ).executeUpdate();
        entityManager.createNativeQuery( "TRUNCATE TABLE order_items" ).executeUpdate();
        entityManager.createNativeQuery( "TRUNCATE TABLE order_recipes" ).executeUpdate();
        entityManager.createNativeQuery( "SET FOREIGN_KEY_CHECKS = 1" ).executeUpdate();

        final Map<String, Integer> mochaIng = new HashMap<String, Integer>();
        mochaIng.put( "Creamer", 2 );
        mochaIng.put( "Coffee", 3 );
        mochaRecipe = new RecipeDto( 0L, "MochaDrink", 200.0, mochaIng );

        final Map<String, Integer> latteIng = new HashMap<String, Integer>();
        latteIng.put( "Milk", 4 );
        latteIng.put( "Coffee", 4 );
        latteRecipe = new RecipeDto( 1L, "Latte", 100.0, latteIng );

        cokeItem = new ItemDto();
        cokeItem.setName( "Coke" );
        cokeItem.setPrice( 50.0 );
        waterBottleItem = new ItemDto();
        waterBottleItem.setName( "Water bottle" );
        waterBottleItem.setPrice( 40.0 );

    }

    @Test
    @WithMockUser ( username = "customer", roles = { "STAFF", "CUSTOMER", "ADMIN" } )
    @Transactional
    void testSubmitAndFulfillValidOrder () throws Exception {
        setUpTax();
        mvc.perform( post( "/api/recipes" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( mochaRecipe ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$.name" ).value( "MochaDrink" ) )
                .andExpect( jsonPath( "$.price" ).value( "200.0" ) );
        final String result = mvc.perform( get( "/api/recipes/{name}", "MochaDrink" ) ).andDo( print() )
                .andExpect( status().isOk() ).andReturn().getResponse().getContentAsString();
        assertTrue( result.contains( "MochaDrink" ) );

        mvc.perform( post( "/api/recipes" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( latteRecipe ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$.name" ).value( "Latte" ) )
                .andExpect( jsonPath( "$.price" ).value( "100.0" ) );
        // result = mvc.perform( get( "/api/recipes/{name}", "MochaDrink" )
        // ).andDo( print() ).andExpect( status().isOk() )
        // .andReturn().getResponse().getContentAsString();
        // assertTrue( result.contains( "MochaDrink" ) );
        // create items --------------------------------------------

        mvc.perform( post( "/api/items" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( cokeItem ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isCreated() ).andExpect( jsonPath( "$.name" ).value( "Coke" ) )
                .andExpect( jsonPath( "$.price" ).value( "50.0" ) );
        mvc.perform( post( "/api/items" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( waterBottleItem ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isCreated() ).andExpect( jsonPath( "$.name" ).value( "Water bottle" ) )
                .andExpect( jsonPath( "$.price" ).value( "40.0" ) );

        // fill inventory ----------------------------

        mvc.perform( get( "/api/inventory" ) ).andExpect( status().isOk() );

        final Map<String, Integer> ingredients = new HashMap<String, Integer>();
        ingredients.put( "Coffee", 17 );
        ingredients.put( "Milk", 10 );
        ingredients.put( "Sugar", 15 );
        ingredients.put( "Creamer", 6 );
        ingredients.put( "Coke", 2 );
        ingredients.put( "Water bottle", 1 );
        final InventoryDto updatedInventory = new InventoryDto( 1L, ingredients );

        mvc.perform( put( "/api/inventory" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( updatedInventory ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$.ingredients.Coffee" ).value( "17" ) )
                .andExpect( jsonPath( "$.ingredients.Milk" ).value( "10" ) )
                .andExpect( jsonPath( "$.ingredients.Sugar" ).value( "15" ) )
                .andExpect( jsonPath( "$.ingredients.Creamer" ).value( "6" ) );

        // create order ------------

        final HashMap<String, Integer> recipes = new HashMap<>();
        // recipes.put( "MochaDrink", 3 );
        recipes.put( "Latte", 2 );
        final HashMap<String, Integer> items = new HashMap<>();
        items.put( "Coke", 1 );
        items.put( "Water bottle", 1 );
        final OrderDto order = new OrderDto( 1L, items, recipes, 890, 15, 1 );

        mvc.perform( post( "/api/makeOrder" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( order ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$.payment" ).value( "890.0" ) )
                .andExpect( jsonPath( "$.id" ).value( "1" ) );

        // try to pickup order before complete

        String response = mvc
                .perform( get( "/api/makeOrder/{id}", order.getId() ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isBadRequest() ).andReturn().getResponse().getContentAsString();

        assertEquals( "Your order has not yet been completed.", response );

        // now fulfill the order

        response = mvc
                .perform( put( "/api/makeOrder/{id}", order.getId() ).contentType( MediaType.APPLICATION_JSON )
                        .content( TestUtils.asJsonString( order ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andReturn().getResponse().getContentAsString();
        assertEquals( "522.15", response );

        // now pickup order
        response = mvc.perform( get( "/api/makeOrder/{id}", order.getId() ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andReturn().getResponse().getContentAsString();
        assertEquals( "Your order was completed! Your change: 522.15", response );

        mvc.perform( get( "/api/inventory" ) ).andExpect( status().isOk() )
                .andExpect( jsonPath( "$.ingredients.Coffee" ).value( "9" ) )
                .andExpect( jsonPath( "$.ingredients.Milk" ).value( "2" ) )
                .andExpect( jsonPath( "$.ingredients.Sugar" ).value( "15" ) )
                .andExpect( jsonPath( "$.ingredients.Creamer" ).value( "6" ) )
                .andExpect( jsonPath( "$.ingredients.Coke" ).value( "1" ) )
                .andExpect( jsonPath( "$.ingredients.['Water bottle']" ).value( "0" ) );

    }

    @Test
    @Transactional
    @WithMockUser ( username = "staff", roles = { "CUSTOMER", "STAFF", "ADMIN" } )
    void testSubmitAndFulfillInvalidOrderInventory () throws Exception {
        // final String result = mvc.perform( get( "/api/recipes" ) ).andExpect(
        // status().isOk() ).andReturn()
        // .getResponse().getContentAsString();
        // if ( result.contains( "\"name\":\"Mocha\"" ) ) { // Simple string
        // check
        // // mvc.perform( delete( "/api/recipes/Mocha" ) ).andExpect(
        // // status().isOk() );
        // try {
        // mvc.perform( delete( "/api/recipes/Mocha" ) );
        // }
        // catch ( final ResourceNotFoundException e ) {
        // }
        // }
        setUpTax();

        mvc.perform( post( "/api/recipes" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( latteRecipe ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$.name" ).value( "Latte" ) )
                .andExpect( jsonPath( "$.price" ).value( "100.0" ) );

        mvc.perform( post( "/api/recipes" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( mochaRecipe ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$.name" ).value( "MochaDrink" ) )
                .andExpect( jsonPath( "$.price" ).value( "200.0" ) );
        // create items --------------------------------------------

        mvc.perform( post( "/api/items" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( cokeItem ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isCreated() ).andExpect( jsonPath( "$.name" ).value( "Coke" ) )
                .andExpect( jsonPath( "$.price" ).value( "50.0" ) );
        mvc.perform( post( "/api/items" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( waterBottleItem ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isCreated() ).andExpect( jsonPath( "$.name" ).value( "Water bottle" ) )
                .andExpect( jsonPath( "$.price" ).value( "40.0" ) );

        // fill inventory ----------------------------
        final InventoryDto expectedInventory = new InventoryDto( 1L, null );

        mvc.perform( get( "/api/inventory" ) )
                .andExpect( content().string( TestUtils.asJsonString( expectedInventory ) ) )
                .andExpect( status().isOk() );

        final Map<String, Integer> ingredients = new HashMap<String, Integer>();
        ingredients.put( "Coffee", 12 );
        ingredients.put( "Milk", 10 );
        ingredients.put( "Sugar", 15 );
        ingredients.put( "Creamer", 20 );
        ingredients.put( "Coke", 2 );
        ingredients.put( "Water bottle", 1 );
        final InventoryDto updatedInventory = new InventoryDto( 1L, ingredients );

        mvc.perform( put( "/api/inventory" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( updatedInventory ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$.ingredients.Coffee" ).value( "12" ) )
                .andExpect( jsonPath( "$.ingredients.Milk" ).value( "10" ) )
                .andExpect( jsonPath( "$.ingredients.Sugar" ).value( "15" ) )
                .andExpect( jsonPath( "$.ingredients.Creamer" ).value( "20" ) );

        // create the order --------------------------------------

        final HashMap<String, Integer> recipes = new HashMap<>();
        recipes.put( "MochaDrink", 3 );
        recipes.put( "Latte", 2 );
        final HashMap<String, Integer> items = new HashMap<>();
        items.put( "Coke", 2 );
        items.put( "Water bottle", 1 );
        final OrderDto order = new OrderDto( 1L, items, recipes, 890, 0, 0 );

        mvc.perform( post( "/api/makeOrder" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( order ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$.payment" ).value( "890.0" ) )
                .andExpect( jsonPath( "$.id" ).value( "1" ) );

        // now fulfill the order
        String response = mvc
                .perform( put( "/api/makeOrder/{id}", order.getId() ).contentType( MediaType.APPLICATION_JSON )
                        .content( TestUtils.asJsonString( order ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isBadRequest() ).andReturn().getResponse().getContentAsString();
        assertEquals( "890.0", response );

        // now pickup order
        response = mvc.perform( get( "/api/makeOrder/{id}", order.getId() ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andReturn().getResponse().getContentAsString();
        assertEquals( "Your order was not successful because of insufficient payment or inventory.", response );

        mvc.perform( get( "/api/inventory" ) ).andExpect( status().isOk() )
                .andExpect( jsonPath( "$.ingredients.Coffee" ).value( "12" ) )
                .andExpect( jsonPath( "$.ingredients.Milk" ).value( "10" ) )
                .andExpect( jsonPath( "$.ingredients.Sugar" ).value( "15" ) )
                .andExpect( jsonPath( "$.ingredients.Creamer" ).value( "20" ) );

    }

    @Test
    @Transactional
    void testPickupCompleteOrder () {

    }

    @Test
    @Transactional
    void testPickupIncompleteOrder () {

    }

    @Test
    @Transactional
    void testPickupFailedORder () {

    }

}
