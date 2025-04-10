import axios from "axios";
import { getToken } from "./AuthService";


const REST_API_BASE_URL = "http://localhost:8080/api/tax";

const getAuthHeaders = () => ({
  'Content-Type': 'application/json',
  'Authorization': `Bearer ${getToken()}`
});

export const getTax = () => {
  return axios.get(REST_API_BASE_URL, {
    headers: getAuthHeaders()
  })
  .then(response => response.data)
  .catch(error => {
    throw error;
  });
};

export const submitTax = (rate) => {
	const taxDto = { rate: rate, id: 1 };
  return axios.put(REST_API_BASE_URL, taxDto, {
    headers: getAuthHeaders()
  })
  .then(response => response.data)
  .catch(error => {
    throw error;
  });
};