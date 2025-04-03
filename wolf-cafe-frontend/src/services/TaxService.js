import axios from "axios";
import { getToken } from "./AuthService";

axios.interceptors.request.use(function (config) {
  config.headers['Authorization'] = getToken()
  return config;
}, function (error) {
  // Do something with request error
  return Promise.reject(error);
});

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

export const submitTax = (taxrate) => {
  return axios.post(REST_API_BASE_URL, taxrate, {
    headers: getAuthHeaders()
  })
  .then(response => response.data)
  .catch(error => {
    throw error;
  });
};