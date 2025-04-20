package edu.ncsu.csc326.wolfcafe.services;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import edu.ncsu.csc326.wolfcafe.dto.ItemDto;
import edu.ncsu.csc326.wolfcafe.exception.ResourceNotFoundException;
import edu.ncsu.csc326.wolfcafe.repository.InventoryRepository;
import edu.ncsu.csc326.wolfcafe.repository.ItemRepository;
import edu.ncsu.csc326.wolfcafe.service.ItemService;

/**
 * Tests the ItemService classes
 */
@SpringBootTest
class ItemServiceTest {

    @Autowired
    private ItemService         itemService;

    /** Reference to recipe repository */
    @Autowired
    private ItemRepository      itemRepository;

    /** Reference to InventoryService (and InventoryServiceImpl). */
    // @Autowired
    // private InventoryService inventoryService;

    /** Reference to inventory repository */
    @Autowired
    private InventoryRepository inventoryRepository;

    /**
     * Sets up the test case.
     *
     * @throws java.lang.Exception
     *             if error
     */
    @BeforeEach
    public void setUp () throws Exception {
        itemRepository.deleteAll();

        inventoryRepository.deleteAll();
    }

    /**
     * Test method for getting all items
     */
    @Test
    public void testGetAllItems () {
        List<ItemDto> itemList = itemService.getAllItems();
        assertEquals( 0.0, itemList.size() );
        final ItemDto i1 = new ItemDto( 0L, "Water", 1.0, 10 );
        final ItemDto returnedI1 = itemService.addItem( i1 );
        final ItemDto i2 = new ItemDto( 1L, "Milk", 2.0, 10 );
        final ItemDto returnedI2 = itemService.addItem( i2 );
        itemList = itemService.getAllItems();
        assertEquals( itemList.get( 0 ).getId(), returnedI1.getId() );
        assertEquals( itemList.get( 1 ).getId(), returnedI2.getId() );
        assertEquals( 2, itemList.size() );
        final ItemDto i3 = new ItemDto( 2L, "Orange", 5.0, 10 );
        final ItemDto returnedI3 = itemService.addItem( i3 );
        itemList = itemService.getAllItems();
        assertEquals( itemList.get( 0 ).getId(), returnedI1.getId() );
        assertEquals( itemList.get( 1 ).getId(), returnedI2.getId() );
        assertEquals( itemList.get( 2 ).getId(), returnedI3.getId() );
        assertEquals( 3, itemList.size() );
    }

    /**
     * Test method for updating item
     */
    @Test
    @Transactional
    public void testUpdateItem () {
        final ItemDto i1 = new ItemDto( 0L, "Cheese", 1.0, 10 );
        final ItemDto returnedI1 = itemService.addItem( i1 );
        final ItemDto i2 = new ItemDto( 1L, "Sponge", 2.0, 10 );

        final ItemDto retrievedItem = itemService.getItem( returnedI1.getId() );
        assertAll( "Item contents", () -> assertEquals( returnedI1.getId(), retrievedItem.getId() ),
                () -> assertEquals( "Cheese", retrievedItem.getName() ),
                () -> assertEquals( 1.0, retrievedItem.getPrice() ) );

        /**
         * final Map<String, Integer> ingredients = new HashMap<String,
         * Integer>(); ingredients.put( i1.getName(), 33 ); final InventoryDto
         * inventoryDto = new InventoryDto( 1L, ingredients );
         *
         * inventoryService.createInventory( inventoryDto );
         */
        itemService.updateItem( returnedI1.getId(), i2 );

        final ItemDto retrievedItem2 = itemService.getItem( returnedI1.getId() );
        assertAll( "Item contents", () -> assertEquals( returnedI1.getId(), retrievedItem2.getId() ),
                () -> assertEquals( "Sponge", retrievedItem2.getName() ),
                () -> assertEquals( 2.0, retrievedItem2.getPrice() ) );
    }

    /**
     * Test method for deleting item
     */
    @Test
    public void testDeleteItem () {
        List<ItemDto> itemList = itemService.getAllItems();
        assertEquals( 0.0, itemList.size() );
        final ItemDto i1 = new ItemDto( 0L, "Water", 1.0, 10 );
        final ItemDto returnedI1 = itemService.addItem( i1 );
        final ItemDto i2 = new ItemDto( 1L, "Milk", 2.0, 10 );
        final ItemDto returnedI2 = itemService.addItem( i2 );
        itemList = itemService.getAllItems();
        assertEquals( itemList.get( 0 ).getId(), returnedI1.getId() );
        assertEquals( itemList.get( 1 ).getId(), returnedI2.getId() );
        assertEquals( 2, itemList.size() );

        final Long id2 = i2.getId();
        assertEquals( 1L, id2 );
        assertEquals( returnedI2.getId(), itemService.getItem( returnedI2.getId() ).getId() );
        itemService.deleteItem( returnedI2.getId() );
        itemList = itemService.getAllItems();
        assertEquals( 1, itemList.size() );
        assertEquals( itemList.get( 0 ).getId(), returnedI1.getId() );

        try {
            itemService.deleteItem( returnedI2.getId() );
            fail( "Expected exception" );
        }
        catch ( final Exception e ) {
            assertTrue( e instanceof ResourceNotFoundException );
        }

        itemService.deleteItem( returnedI1.getId() );
        itemList = itemService.getAllItems();
        assertEquals( 0.0, itemList.size() );

    }

}
