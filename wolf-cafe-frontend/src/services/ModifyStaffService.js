import axios from "axios"
import { getToken } from "./AuthService";

/** Base URL for the Inventory API - Correspond to methods in Backend's AdminController. */
const REST_API_BASE_URL = "http://localhost:8080/api/admin"

const getAuthHeaders = () => ({
  'Content-Type': 'application/json',
  'Authorization': `Bearer ${getToken()}`
});

/** GET Staff - returns all staff */
export const getStaff = () => axios.get(REST_API_BASE_URL + "/staff", {
    headers: getAuthHeaders()
  })
  
  /** POST Staff - creates new staff*/
  export const createStaff = (staff) => axios.get(REST_API_BASE_URL + "/staff", staff, {
      headers: getAuthHeaders()
    })
  
  /** GET Customers - returns all customers */
  export const getCustomers = () => axios.get(REST_API_BASE_URL + "/customers", {
      headers: getAuthHeaders()
    })

/** PUT User - updates the user */
export const editUser = (user) => axios.put(REST_API_BASE_URL + "/user", user, {
    headers: getAuthHeaders()
  })

/** DELETE User - deletes the user */
export const deleteUser = (id) => axios.delete(BASE_REST_API_URL + '/' + id, {
      headers: getAuthHeaders()
    })