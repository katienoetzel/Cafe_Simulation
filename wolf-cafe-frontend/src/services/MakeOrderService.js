import axios from "axios";
import { getToken } from "./AuthService";

const REST_API_BASE_URL = "http://localhost:8080/api/makeOrder";

const getAuthHeaders = () => ({
  'Content-Type': 'application/json',
  'Authorization': `Bearer ${getToken()}`
});

export const submitOrder = (orderData) => {
  return axios.post(REST_API_BASE_URL, orderData, {
    headers: getAuthHeaders()
  })
  .then(response => response.data)
  .catch(error => {
    throw error;
  });
};


export const pickupOrder = (id) => {
  return axios.get(`${REST_API_BASE_URL}/${id}`, {
    headers: getAuthHeaders()
  })
  .then(response => response.data)
  .catch(error => {
    throw error;
  });
};

export const listOrders = () => {
	return axios.get(REST_API_BASE_URL, {
		headers: getAuthHeaders()
	}).then(response => response.data)
	  .catch(error => {
	    throw error;
	  });
};

export const fulfillOrder = (id) => {
	return axios.put(`${REST_API_BASE_URL}/${id}`, id, {
	    headers: getAuthHeaders()
	  })
	  .then(response => response.data)
	  .catch(error => {
	    throw error;
	  });
}