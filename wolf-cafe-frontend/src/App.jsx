import './App.css'
import {BrowserRouter, Routes, Route, Navigate} from 'react-router-dom'
import HeaderComponent from './components/HeaderComponent'
import FooterComponent from './components/FooterComponent'
import ListItemsComponent from './components/ListItemsComponent'
import ItemComponent from './components/ItemComponent'
import RegisterComponent from './components/RegisterComponent'
import LoginComponent from './components/LoginComponent'
import AdminHomeComponent from './components/AdminHomeComponent'
import ChefHomeComponent from './components/ChefHomeComponent'
import ManagerHomeComponent from './components/ManagerHomeComponent'
import AddStaffComponent from './components/AddStaffComponent' 
import ModifyCustomersComponent from './components/ModifyCustomersComponent'
import ModifyStaffComponent from './components/ModifyStaffComponent'
import TaxRateComponent from './components/TaxRateComponent'

import CustomerMakeOrderComponent from './components/CustomerMakeOrderComponent'

import { isUserLoggedIn } from './services/AuthService'
import ListRecipesComponent from './components/ListRecipesComponent'
import ListOrderComponent from './components/ListOrderComponent'
import ListOrderHistoryComponent from './components/ListOrderHistoryComponent'
import EditRecipeComponent from './components/EditRecipeComponent'
import RecipeComponent from './components/RecipeComponent'
import InventoryComponent from './components/InventoryComponent' // Make sure this component exists
import AddIngredientComponent from './components/IngredientsComponent' // Make sure this component exists
import CustomerWaitingPage from './components/CustomerWaitPage';

function App() {

  function AuthenticatedRoute({children}) {
    const isAuth = isUserLoggedIn()
	if (isAuth) {
	  return children
	}
	return <Navigate to='/' />
  }

  return (
    <>
      <BrowserRouter>
	  <HeaderComponent />
	  <Routes>
	  	<Route path='/' element={<LoginComponent />}></Route>
		<Route path='/register' element={<RegisterComponent />}></Route>
		<Route path='/login' element={<LoginComponent />}></Route>
		
		<Route path='/items' element={<AuthenticatedRoute><ListItemsComponent /></AuthenticatedRoute>}></Route>
		<Route path='/admin-home' element={<AuthenticatedRoute><AdminHomeComponent /></AuthenticatedRoute>}></Route>
		<Route path='/chef-home' element={<AuthenticatedRoute><ChefHomeComponent /></AuthenticatedRoute>}></Route>
		<Route path='/manager-home' element={<AuthenticatedRoute><ManagerHomeComponent /></AuthenticatedRoute>}></Route>
		<Route path='/add-item' element={<AuthenticatedRoute><ItemComponent /></AuthenticatedRoute>}></Route>
		<Route path='/update-item/:id' element={<AuthenticatedRoute><ItemComponent /></AuthenticatedRoute>}></Route>
		<Route path='/fulfillOrder' element={<AuthenticatedRoute><ListOrderComponent /></AuthenticatedRoute>}></Route>
		<Route path='/orderHistory' element={<AuthenticatedRoute><ListOrderHistoryComponent/></AuthenticatedRoute>}></Route>
		
		<Route path='/modify-customers' element={<AuthenticatedRoute><ModifyCustomersComponent /></AuthenticatedRoute>}></Route>
		<Route path='/add-staff' element={<AuthenticatedRoute><AddStaffComponent /></AuthenticatedRoute>}></Route>
		<Route path='/modify-staff' element={<AuthenticatedRoute><ModifyStaffComponent /></AuthenticatedRoute>}></Route>
		<Route path='/tax' element={<AuthenticatedRoute><TaxRateComponent /></AuthenticatedRoute>}></Route>

		<Route path='/fulfillOrder' element={<ListOrderComponent />}></Route>
		<Route path='/makeOrder/:id' element={<CustomerWaitingPage />}></Route>
		<Route path='/makeOrder' element={<AuthenticatedRoute><CustomerMakeOrderComponent /></AuthenticatedRoute>}></Route>
		<Route path='/recipes' element = { <ListRecipesComponent /> }></Route>
		<Route path='/add-recipe' element = { <RecipeComponent /> }></Route>
		<Route path='/inventory' element = { <InventoryComponent /> }></Route>
		<Route path='/add-ingredient' element = { <AddIngredientComponent />}></Route>
		<Route path='/edit-recipe/:incomingName' element = { <EditRecipeComponent /> }></Route>

	  </Routes>
	  <FooterComponent />
	  </BrowserRouter>
    </>
  )
}

export default App
