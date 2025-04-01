import axios from "axios"
import { getToken } from "./AuthService"; 
/** Base URL for the MakeRecipe API - Correspond to methods in Backend's MakeRecipeController. */
const REST_API_BASE_URL = "http://localhost:8080/api/makeOrder"

/** POST MakeRecipe - makes the given recipe with the given payment. Returns the change. */
export const submitOrder = (orderData) => {
    try {
        const response = axios.post(REST_API_BASE_URL, orderData, {
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${getToken()}`
            }
        });
        return response.data;
    } catch (error) {
        console.error('Error submitting order:', error);
        throw error;
    }
}

export const fulfillOrder = (id) => axios.put(REST_API_BASE_URL + "/" + id, {
    headers: { 
        'Content-Type' : 'application/json' 
    }
})

export const pickupOrder = (id) => axios.get(REST_API_BASE_URL + "/" + id, {
    headers: { 
        'Content-Type' : 'application/json' 
    }
})
