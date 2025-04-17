package edu.ncsu.csc326.wolfcafe.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;

import edu.ncsu.csc326.wolfcafe.dto.InventoryDto;
import edu.ncsu.csc326.wolfcafe.dto.ItemDto;
import edu.ncsu.csc326.wolfcafe.dto.OrderDto;
import edu.ncsu.csc326.wolfcafe.dto.RecipeDto;
import edu.ncsu.csc326.wolfcafe.dto.TaxDto;
import edu.ncsu.csc326.wolfcafe.repository.InventoryRepository;
import edu.ncsu.csc326.wolfcafe.service.InventoryService;
import edu.ncsu.csc326.wolfcafe.service.ItemService;
import edu.ncsu.csc326.wolfcafe.service.MakeOrderService;
import edu.ncsu.csc326.wolfcafe.service.RecipeService;
import edu.ncsu.csc326.wolfcafe.service.TaxService;
import jakarta.transaction.Transactional;

@SpringBootTest
class MakeOrderServiceTest {

    private OrderDto            order;

    private RecipeDto           mocha;

    private ItemDto             waterBottle;

    private ItemDto             coke;

    private RecipeDto           latte;

    @Autowired
    private MakeOrderService    makeOrderService;

    @Autowired
    private RecipeService       recipeService;

    @Autowired
    private ItemService         itemService;

    @Autowired
    private InventoryRepository invenRepo;

    @Autowired
    private InventoryService    inventoryService;

    @Autowired
    private TaxService          taxService;

    @BeforeEach
    @WithMockUser ( username = "admin", roles = "ADMIN" )
    void setUp () throws Exception {
        if ( invenRepo != null ) {

            invenRepo.deleteAll();
        }

        final Map<String, Integer> mochaIng = new HashMap<String, Integer>();
        mochaIng.put( "Spice", 2 );
        mochaIng.put( "Coffee", 3 );
        final RecipeDto mochaRecipe = new RecipeDto( 0L, "MochaCoffee", 200.0, mochaIng );

        final Map<String, Integer> latteIng = new HashMap<String, Integer>();
        latteIng.put( "Milk", 4 );
        latteIng.put( "Coffee", 4 );
        final RecipeDto latteRecipe = new RecipeDto( 1L, "Latte", 100.0, latteIng );

        final ItemDto cokeItem = new ItemDto();
        cokeItem.setName( "Coke" );
        cokeItem.setPrice( 50.0 );
        cokeItem.setAmount( 10 );
        final ItemDto waterBottleItem = new ItemDto();
        waterBottleItem.setName( "Water bottle" );
        waterBottleItem.setPrice( 40.0 );
        waterBottleItem.setAmount( 10 );

        mocha = recipeService.createRecipe( mochaRecipe );
        latte = recipeService.createRecipe( latteRecipe );
        coke = itemService.addItem( cokeItem );
        waterBottle = itemService.addItem( waterBottleItem );

        final TaxDto initialTax = new TaxDto();
        initialTax.setRate( 0 );
        taxService.createTax( initialTax );

    }

    @Test
    @Transactional
    void makeOrderValidWithChange () {
        // set up the inventory

        final Map<String, Integer> inventoryItems = new HashMap<String, Integer>();
        inventoryItems.put( "Milk", 4 );
        inventoryItems.put( "Coffee", 10 );
        inventoryItems.put( "Spice", 4 );
        inventoryItems.put( "Water bottle", 2 );
        inventoryItems.put( "Coke", 4 );

        InventoryDto inventoryDto = new InventoryDto( 1L, inventoryItems );

        // create the Order object
        final Map<String, Integer> items = new HashMap<String, Integer>();
        items.put( "Water bottle", 1 );
        items.put( "Coke", 3 );
        final Map<String, Integer> recipes = new HashMap<String, Integer>();
        recipes.put( "MochaCoffee", 2 );
        recipes.put( "Latte", 1 );

        order = new OrderDto( 1L, items, recipes, 1000.0, 0, 0 );
        inventoryDto = inventoryService.createInventory( inventoryDto );

        assertEquals( 310, makeOrderService.fulfillOrder( inventoryDto, order ) );

        final InventoryDto actualInventory = inventoryService.getInventory();

        final Map<String, Integer> expectedInventory = new HashMap<String, Integer>();
        expectedInventory.put( "Milk", 0 );
        expectedInventory.put( "Coffee", 0 );
        expectedInventory.put( "Spice", 0 );
        expectedInventory.put( "Water bottle", 1 );
        expectedInventory.put( "Coke", 1 );
        assertEquals( expectedInventory, actualInventory.getIngredients() );
    }

    @Test
    @Transactional
    void makeOrderValidNoChange () {
        // set up the inventory

        final Map<String, Integer> inventoryItems = new HashMap<String, Integer>();
        inventoryItems.put( "Milk", 4 );
        inventoryItems.put( "Coffee", 7 );
        inventoryItems.put( "Spice", 2 );
        inventoryItems.put( "Water bottle", 2 );
        inventoryItems.put( "Coke", 4 );

        InventoryDto inventoryDto = new InventoryDto( 1L, inventoryItems );

        // create the Order object
        final Map<String, Integer> items = new HashMap<String, Integer>();
        items.put( "Water bottle", 1 );
        items.put( "Coke", 3 );
        final Map<String, Integer> recipes = new HashMap<String, Integer>();
        recipes.put( "MochaCoffee", 1 );
        recipes.put( "Latte", 1 );

        order = new OrderDto( 1L, items, recipes, 490.0, 0, 0 );
        inventoryDto = inventoryService.createInventory( inventoryDto );

        assertEquals( 0, makeOrderService.fulfillOrder( inventoryDto, order ) );
    }

    @Test
    @Transactional
    void makeOrderNotEnoughRecipeInventory () {
        // set up the inventory

        final Map<String, Integer> inventoryItems = new HashMap<String, Integer>();
        inventoryItems.put( "Milk", 3 );
        inventoryItems.put( "Coffee", 7 );
        inventoryItems.put( "Spice", 2 );
        inventoryItems.put( "Water bottle", 2 );
        inventoryItems.put( "Coke", 4 );

        final InventoryDto inventoryDto = new InventoryDto( 1L, inventoryItems );

        // create the Order object
        final Map<String, Integer> items = new HashMap<String, Integer>();
        items.put( "Water bottle", 1 );
        items.put( "Coke", 3 );
        final Map<String, Integer> recipes = new HashMap<String, Integer>();
        recipes.put( "MochaCoffee", 1 );
        recipes.put( "Latte", 1 );

        order = new OrderDto( 1L, items, recipes, 490, 0, 0 );
        final InventoryDto savedInventory = inventoryService.createInventory( inventoryDto );

        final Exception e = assertThrows( IllegalArgumentException.class,
                () -> makeOrderService.fulfillOrder( savedInventory, order ) );
        assertEquals( "Insufficient inventory.", e.getMessage() );

        final InventoryDto actualInventory = inventoryService.getInventory();

        final Map<String, Integer> expectedInventory = new HashMap<String, Integer>();
        expectedInventory.put( "Milk", 3 );
        expectedInventory.put( "Coffee", 7 );
        expectedInventory.put( "Spice", 2 );
        expectedInventory.put( "Water bottle", 2 );
        expectedInventory.put( "Coke", 4 );
        assertEquals( expectedInventory, actualInventory.getIngredients() );
    }

    @Test
    @Transactional
    void makeOrderNotEnoughItemInventory () {
        // set up the inventory

        final Map<String, Integer> inventoryItems = new HashMap<String, Integer>();
        inventoryItems.put( "Milk", 4 );
        inventoryItems.put( "Coffee", 7 );
        inventoryItems.put( "Spice", 2 );
        inventoryItems.put( "Water bottle", 2 );
        inventoryItems.put( "Coke", 2 );

        final InventoryDto inventoryDto = new InventoryDto( 1L, inventoryItems );

        // create the Order object
        final Map<String, Integer> items = new HashMap<String, Integer>();
        items.put( "Water bottle", 1 );
        items.put( "Coke", 3 );
        final Map<String, Integer> recipes = new HashMap<String, Integer>();
        recipes.put( "MochaCoffee", 1 );
        recipes.put( "Latte", 1 );

        order = new OrderDto( 1L, items, recipes, 490, 0, 0 );
        final InventoryDto savedInventory = inventoryService.createInventory( inventoryDto );

        final Exception e = assertThrows( IllegalArgumentException.class,
                () -> makeOrderService.fulfillOrder( savedInventory, order ) );
        assertEquals( "Insufficient inventory.", e.getMessage() );

        final InventoryDto actualInventory = inventoryService.getInventory();

        final Map<String, Integer> expectedInventory = new HashMap<String, Integer>();
        expectedInventory.put( "Milk", 4 );
        expectedInventory.put( "Coffee", 7 );
        expectedInventory.put( "Spice", 2 );
        expectedInventory.put( "Water bottle", 2 );
        expectedInventory.put( "Coke", 2 );
        assertEquals( expectedInventory, actualInventory.getIngredients() );
    }

    @Test
    @Transactional
    void makeOrderNotEnoughPayment () {
        // set up the inventory

        final Map<String, Integer> inventoryItems = new HashMap<String, Integer>();
        inventoryItems.put( "Milk", 4 );
        inventoryItems.put( "Coffee", 7 );
        inventoryItems.put( "Spice", 2 );
        inventoryItems.put( "Water bottle", 2 );
        inventoryItems.put( "Coke", 4 );

        final InventoryDto inventoryDto = new InventoryDto( 1L, inventoryItems );

        // create the Order object
        final Map<String, Integer> items = new HashMap<String, Integer>();
        items.put( "Water bottle", 1 );
        items.put( "Coke", 3 );
        final Map<String, Integer> recipes = new HashMap<String, Integer>();
        recipes.put( "MochaCoffee", 1 );
        recipes.put( "Latte", 1 );

        order = new OrderDto( 1L, items, recipes, 489, 0, 0 );
        final InventoryDto savedInventory = inventoryService.createInventory( inventoryDto );

        final Exception e = assertThrows( IllegalArgumentException.class,
                () -> makeOrderService.fulfillOrder( savedInventory, order ) );
        assertEquals( "Insufficient payment.", e.getMessage() );

        final InventoryDto actualInventory = inventoryService.getInventory();

        final Map<String, Integer> expectedInventory = new HashMap<String, Integer>();
        expectedInventory.put( "Milk", 4 );
        expectedInventory.put( "Coffee", 7 );
        expectedInventory.put( "Spice", 2 );
        expectedInventory.put( "Water bottle", 2 );
        expectedInventory.put( "Coke", 4 );
        assertEquals( expectedInventory, actualInventory.getIngredients() );

    }

}
