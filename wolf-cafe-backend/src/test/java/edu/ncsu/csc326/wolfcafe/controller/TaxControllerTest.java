package edu.ncsu.csc326.wolfcafe.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import edu.ncsu.csc326.wolfcafe.TestUtils;
import edu.ncsu.csc326.wolfcafe.dto.TaxDto;
import edu.ncsu.csc326.wolfcafe.entity.Tax;
import edu.ncsu.csc326.wolfcafe.repository.TaxRepository;
import edu.ncsu.csc326.wolfcafe.service.TaxService;
import jakarta.persistence.EntityManager;
/**
 * Tests for TaxController
 */
@SpringBootTest
@AutoConfigureMockMvc
class TaxControllerTest {
	
	/** Mock MVC for testing controller */
    @Autowired
    private MockMvc             mvc;

    /** Reference to EntityManager */
    @Autowired
    private EntityManager       entityManager;

    /** Reference to tax service */
    @Autowired
    private TaxService taxService;
    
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
     * Tests the GET /api/tax endpoint.
     *
     * @throws Exception
     *             if issue when running the test.
     */
    @Test
    @Transactional
    @WithMockUser(username = "admin", roles = "ADMIN")
	void testGetTax() throws Exception {
    	
    	mvc.perform(get("/api/tax"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.rate").value(0.0));
    	
    	final Tax expectedTax = new Tax( 1L, 5.2 );
    	taxRepository.save(expectedTax);
    	
    	mvc.perform(get("/api/tax"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.rate").value(5.2));
	}

    /**
     * Tests the PUT /api/tax endpoint.
     *
     * @throws Exception
     *             if issue when running the test.
     */
    @Test
    @Transactional
    @WithMockUser(username = "admin", roles = "ADMIN")
	void testUpdateTax() throws Exception {
    	final TaxDto initialTax = new TaxDto(  );
    	initialTax.setRate(5.2);
    	taxService.createTax(initialTax);
        
    	final TaxDto updatedTax = new TaxDto(  );
    	updatedTax.setRate( 10.3 );

    	mvc.perform( put( "/api/tax" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( updatedTax ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$.rate" ).value( "10.3" ) );
        
	}

}
