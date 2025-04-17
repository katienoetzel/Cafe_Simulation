import axios from "axios"
import { getToken } from "./AuthService";

/** Base URL for the Inventory API - Correspond to methods in Backend's InventoryController. */
const REST_API_BASE_URL = "http://localhost:8080/api/inventory"

const getAuthHeaders = () => ({
  'Content-Type': 'application/json',
  'Authorization': `Bearer ${getToken()}`
});

/** GET Inventory - returns all inventory */
export const getInventory = () => axios.get(REST_API_BASE_URL, {
    headers: getAuthHeaders()
  })

/** PUT Inventory - updates the inventory */
export const updateInventory = (inventory) => axios.put(REST_API_BASE_URL, inventory, {
    headers: getAuthHeaders()
  })