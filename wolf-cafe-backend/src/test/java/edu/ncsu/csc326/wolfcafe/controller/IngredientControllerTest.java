package edu.ncsu.csc326.wolfcafe.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import edu.ncsu.csc326.wolfcafe.dto.IngredientDto;
import edu.ncsu.csc326.wolfcafe.repository.IngredientRepository;
import edu.ncsu.csc326.wolfcafe.TestUtils;

/**
 * Tests the IngredientController class
 */
@SpringBootTest
@AutoConfigureMockMvc
public class IngredientControllerTest {
	
	/** Mock MVC for testing controller */
	@Autowired
	private MockMvc mvc;
	
	/** Reference to ingredient repository */
    @Autowired
    private IngredientRepository ingredientRepository;

	
	/**
     * Sets up the test case.
     *
     * @throws java.lang.Exception
     *             if error
     */
    @BeforeEach
    public void setUp () throws Exception {
        ingredientRepository.deleteAll();
    }

	/**
	 * Tests createIngredient() with valid input
	 * @throws Exception exception
	 */
	@Test
	@Transactional
	@WithMockUser(username = "staff", roles = "STAFF")
	void testCreateIngredientValid() throws Exception {
		IngredientDto ingredient1 = new IngredientDto(1L, "Coffee", 5);
		
		mvc.perform(post("/api/ingredients")
			.contentType(MediaType.APPLICATION_JSON)
			.content(TestUtils.asJsonString(ingredient1))
			.accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.amount").value("5"))
			.andExpect(jsonPath("$.name").value("Coffee"));
	}
	
	/**
	 * Tests createIngredient() with invalid unit
	 * @throws Exception exception
	 */
	@Test
	@Transactional
	@WithMockUser(username = "staff", roles = "STAFF")
	void testCreateIngredientInvalidUnit() throws Exception {
		IngredientDto ingredient1 = new IngredientDto(1L, "Pumpkin", 0);
		
		mvc.perform(post("/api/ingredients")
			.contentType(MediaType.APPLICATION_JSON)
			.content(TestUtils.asJsonString(ingredient1))
			.accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isBadRequest());
	}
	
	/**
	 * Tests createIngredient() with duplicate name
	 * @throws Exception exception
	 */
	@Test
	@Transactional
	@WithMockUser(username = "staff", roles = "STAFF")
	void testCreateIngredientDuplicateName() throws Exception {
IngredientDto ingredient1 = new IngredientDto(1L, "Coffee", 5);
		
		mvc.perform(post("/api/ingredients")
			.contentType(MediaType.APPLICATION_JSON)
			.content(TestUtils.asJsonString(ingredient1))
			.accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.amount").value("5"))
			.andExpect(jsonPath("$.name").value("Coffee"));
		
		mvc.perform(post("/api/ingredients")
				.contentType(MediaType.APPLICATION_JSON)
				.content(TestUtils.asJsonString(ingredient1))
				.accept(MediaType.APPLICATION_JSON))
				.andExpect(status().isConflict());
		
	}
	
	/**
	 * Tests getIngredients()
	 * @throws Exception exception
	 */
	@Test
	@Transactional
	@WithMockUser(username = "staff", roles = "STAFF")
	void testGetIngredients() throws Exception {
		IngredientDto ingredient1 = new IngredientDto(null, "Coffee", 5);
		
		mvc.perform(post("/api/ingredients")
			.contentType(MediaType.APPLICATION_JSON)
			.content(TestUtils.asJsonString(ingredient1))
			.accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.amount").value("5"))
			.andExpect(jsonPath("$.name").value("Coffee"));
		
        ingredient1 = new IngredientDto(null, "Sugar", 5);
		
		mvc.perform(post("/api/ingredients")
			.contentType(MediaType.APPLICATION_JSON)
			.content(TestUtils.asJsonString(ingredient1))
			.accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.amount").value("5"))
			.andExpect(jsonPath("$.name").value("Sugar"));
		
		mvc.perform(get("/api/ingredients"))
			.andExpect(status().isOk())
//			.andExpect(jsonPath("$.size()").value(2))
			.andExpect(jsonPath("$[0].name").value("Coffee"))
			.andExpect(jsonPath("$[1].name").value("Sugar"));
	}

}