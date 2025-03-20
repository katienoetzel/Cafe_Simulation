package edu.ncsu.csc326.wolfcafe.services;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import edu.ncsu.csc326.wolfcafe.dto.InventoryDto;
import edu.ncsu.csc326.wolfcafe.repository.InventoryRepository;
import edu.ncsu.csc326.wolfcafe.service.InventoryService;
import jakarta.persistence.EntityManager;

/**
 * Tests InventoryServiceImpl.
 */
@SpringBootTest
public class InventoryServiceTest {

    /** Reference to InventoryService (and InventoryServiceImpl). */
    @Autowired
    private InventoryService    inventoryService;

    /** Reference to EntityManager */
    @Autowired
    private EntityManager       entityManager;

    /** Reference to inventory repository */
    @Autowired
    private InventoryRepository inventoryRepository;

    /**
     * Sets up the test case. We assume only one inventory row. Because
     * inventory is treated as a singleton (only one row), we must truncate for
     * auto increment on the id to work correctly.
     *
     * @throws java.lang.Exception
     *             if error
     */
    @BeforeEach
    public void setUp () throws Exception {
        entityManager.createNativeQuery( "SET FOREIGN_KEY_CHECKS = 0" ).executeUpdate();
        entityManager.createNativeQuery( "TRUNCATE inventory" ).executeUpdate();
        inventoryRepository.deleteAll();
    }

    /**
     * Tests InventoryService.createInventory().
     */
    @Test
    @Transactional
    public void testCreateInventory () {
        final Map<String, Integer> ingredients = new HashMap<String, Integer>();
        ingredients.put( "Coffee", 5 );
        ingredients.put( "Orange", 9 );
        ingredients.put( "Sugar", 14 );
        ingredients.put( "Chocolate", 23 );
        final InventoryDto inventoryDto = new InventoryDto( 1L, ingredients );

        final InventoryDto createdInventoryDto = inventoryService.createInventory( inventoryDto );
        // Check contents of returned InventoryDto
        assertAll( "InventoryDto contents", () -> assertEquals( 1L, createdInventoryDto.getId() ),
                () -> assertEquals( 5, createdInventoryDto.getIngredient( "Coffee" ) ),
                () -> assertEquals( 9, createdInventoryDto.getIngredient( "Orange" ) ),
                () -> assertEquals( 14, createdInventoryDto.getIngredient( "Sugar" ) ),
                () -> assertEquals( 23, createdInventoryDto.getIngredient( "Chocolate" ) ) );
    }

    /**
     * Tests InventoryService.updateInventory()
     */
    @Test
    @Transactional
    public void testUpdateInventory () {
        final InventoryDto inventoryDto = inventoryService.getInventory();

        inventoryDto.setIngredient( "Coffee", 35 );
        inventoryDto.setIngredient( "Milk", 17 );
        inventoryDto.setIngredient( "Sugar", 12 );
        inventoryDto.setIngredient( "Chocolate", 14 );

        final InventoryDto updatedInventoryDto = inventoryService.updateInventory( inventoryDto );
        assertAll( "InventoryDto contents", () -> assertEquals( 1L, updatedInventoryDto.getId() ),
                () -> assertEquals( 35, updatedInventoryDto.getIngredient( "Coffee" ) ),
                () -> assertEquals( 17, updatedInventoryDto.getIngredient( "Milk" ) ),
                () -> assertEquals( 12, updatedInventoryDto.getIngredient( "Sugar" ) ),
                () -> assertEquals( 14, updatedInventoryDto.getIngredient( "Chocolate" ) ) );
    }
}
