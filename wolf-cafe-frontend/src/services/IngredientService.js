import axios from "axios"

/** Base URL for the Ingredient API - Correspond to methods in Backend's IngredientController. */
const REST_API_BASE_URL = "http://localhost:8080/api/ingredients"

/** POST Inventory - returns all inventory */
export const createIngredient = (ingredient) => axios.post(REST_API_BASE_URL, ingredient)

/** GET Ingredients - returns all ingredients */
export const getIngredients = () => axios.get(REST_API_BASE_URL)
