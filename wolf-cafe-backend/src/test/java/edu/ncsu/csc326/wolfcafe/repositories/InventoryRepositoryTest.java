package edu.ncsu.csc326.wolfcafe.repositories;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import edu.ncsu.csc326.wolfcafe.entity.Inventory;
import edu.ncsu.csc326.wolfcafe.repository.InventoryRepository;
import jakarta.persistence.EntityManager;

/**
 * Tests InventoryRepository. Uses the real database - not an embedded one.
 */
@DataJpaTest
@AutoConfigureTestDatabase ( replace = Replace.NONE )
public class InventoryRepositoryTest {

    /** Reference to inventory repository */
    @Autowired
    private InventoryRepository inventoryRepository;

    /** Reference to EntityManager */
    @Autowired
    private TestEntityManager   testEntityManager;

    /** Reference to inventory */
    private Inventory           inventory;

    /**
     * Sets up the test case. We assume only one inventory row.
     *
     * @throws java.lang.Exception
     *             if error
     */
    @BeforeEach
    public void setUp () throws Exception {
        final EntityManager entityManager = testEntityManager.getEntityManager();
        entityManager.createNativeQuery( "ALTER TABLE inventory AUTO_INCREMENT = 1" ).executeUpdate();
        inventoryRepository.deleteAll();

        // Make sure that Inventory always has an id of 1L.
        final Map<String, Integer> ingredients = new HashMap<String, Integer>();
        ingredients.put( "Coffee", 20 );
        ingredients.put( "Orange", 14 );
        ingredients.put( "Sugar", 32 );
        ingredients.put( "Chocolate", 10 );
        inventory = new Inventory( 1L, ingredients );
        inventoryRepository.save( inventory );
    }

    /**
     * Test saving the inventory and retrieving from the repository.
     */
    @Test
    public void testSaveAndGetInventory () {
        final Inventory fetchedInventory = inventoryRepository.findById( 1L ).get();
        assertAll( "Inventory contents", () -> assertEquals( 1L, fetchedInventory.getId() ),
                () -> assertEquals( 20, fetchedInventory.getIngredient( "Coffee" ) ),
                () -> assertEquals( 10, fetchedInventory.getIngredient( "Chocolate" ) ),
                () -> assertEquals( 32, fetchedInventory.getIngredient( "Sugar" ) ),
                () -> assertEquals( 14, fetchedInventory.getIngredient( "Orange" ) ) );
    }

    /**
     * Tests updating the inventory
     */
    @Test
    public void testUpdateInventory () {
        final Inventory fetchedInventory = inventoryRepository.findById( 1L ).get();
        fetchedInventory.setIngredient( "Coffee", 13 );
        fetchedInventory.setIngredient( "Milk", 14 );
        fetchedInventory.setIngredient( "Sugar", 27 );
        fetchedInventory.setIngredient( "Chocolate", 23 );

        final Inventory updatedInventory = inventoryRepository.save( fetchedInventory );
        assertAll( "Inventory contents", () -> assertEquals( 1L, updatedInventory.getId() ),
                () -> assertEquals( 13, fetchedInventory.getIngredient( "Coffee" ) ),
                () -> assertEquals( 23, fetchedInventory.getIngredient( "Chocolate" ) ),
                () -> assertEquals( 27, fetchedInventory.getIngredient( "Sugar" ) ),
                () -> assertEquals( 14, fetchedInventory.getIngredient( "Orange" ) ),
                () -> assertEquals( 14, fetchedInventory.getIngredient( "Milk" ) ) );
    }
}
