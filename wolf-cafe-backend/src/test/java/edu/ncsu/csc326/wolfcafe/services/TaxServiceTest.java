package edu.ncsu.csc326.wolfcafe.services;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import edu.ncsu.csc326.wolfcafe.dto.TaxDto;
import edu.ncsu.csc326.wolfcafe.repository.TaxRepository;
import edu.ncsu.csc326.wolfcafe.service.TaxService;
import jakarta.persistence.EntityManager;

/**
 * Tests TaxServiceImpl.
 * 
 */
@SpringBootTest
class TaxServiceTest {
	
	/** Reference to TaxService (and TaxServiceImpl). */
    @Autowired
    private TaxService    taxService;

    /** Reference to EntityManager */
    @Autowired
    private EntityManager       entityManager;

    /** Reference to tax repository */
    @Autowired
    private TaxRepository taxRepository;
    
    /**
     * Sets up the test case. We assume only one tax row. Because
     * tax is treated as a singleton (only one row), we must truncate for
     * auto increment on the id to work correctly.
     *
     * @throws java.lang.Exception
     *             if error
     */
    @BeforeEach
    public void setUp () throws Exception {
        entityManager.createNativeQuery( "SET FOREIGN_KEY_CHECKS = 0" ).executeUpdate();
        entityManager.createNativeQuery( "TRUNCATE tax" ).executeUpdate();
        taxRepository.deleteAll();
    }

    /**
     * Tests createTax()
     */
	@Test
    @Transactional
	void testCreateTax() {
		TaxDto taxDto = new TaxDto();
        taxDto.setRate(7.5);
        TaxDto createdTaxDto = taxService.createTax(taxDto);

        assertNotNull(createdTaxDto);
        assertEquals(7.5, createdTaxDto.getRate());
	}

	/**
	 * Tests getTax()
	 */
	@Test
    @Transactional
	void testGetTax() {
		TaxDto taxDto = new TaxDto();
        taxDto.setRate(5.0);
        taxService.createTax(taxDto);

        TaxDto retrievedTaxDto = taxService.getTax();
        assertNotNull(retrievedTaxDto);
        assertEquals(5.0, retrievedTaxDto.getRate());
	}

	/**
	 * Tests updateTax()
	 */
	@Test
	@Transactional
	void testUpdateTax() {
		TaxDto taxDto = taxService.getTax();
		
		taxDto.setRate(7.5);
		
		final TaxDto updatedTaxDto = taxService.updateTax(taxDto);
		
		assertEquals(7.5, updatedTaxDto.getRate());
	}

}
