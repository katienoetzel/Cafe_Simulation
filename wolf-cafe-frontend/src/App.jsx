import './App.css'
import {BrowserRouter, Routes, Route, Navigate} from 'react-router-dom'
import HeaderComponent from './components/HeaderComponent'
import FooterComponent from './components/FooterComponent'
import ListItemsComponent from './components/ListItemsComponent'
import ItemComponent from './components/ItemComponent'
import RegisterComponent from './components/RegisterComponent'
import LoginComponent from './components/LoginComponent'
import StaffHomeComponent from './components/StaffHomeComponent'
import AdminHomeComponent from './components/AdminHomeComponent'

import ListRecipesComponent from './components/ListRecipesComponent'
import RecipeComponent from './components/RecipeComponent'
import InventoryComponent from './components/InventoryComponent'
import MakeRecipeComponent from './components/MakeRecipeComponent'
import IngredientsComponent from './components/IngredientsComponent'
import EditRecipeComponent from './components/EditRecipeComponent'

import { isUserLoggedIn } from './services/AuthService'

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
		<Route path='/staff-home' element={<AuthenticatedRoute><StaffHomeComponent /></AuthenticatedRoute>}></Route>
		<Route path='/admin-home' element={<AuthenticatedRoute><AdminHomeComponent /></AuthenticatedRoute>}></Route>
		<Route path='/add-item' element={<AuthenticatedRoute><ItemComponent /></AuthenticatedRoute>}></Route>
		<Route path='/update-item/:id' element={<AuthenticatedRoute><ItemComponent /></AuthenticatedRoute>}></Route>
		
		<Route path='/recipes' element = { <ListRecipesComponent /> }></Route>
		<Route path='/add-recipe' element = { <RecipeComponent /> }></Route>
	 	<Route path='/inventory' element = { <InventoryComponent /> }></Route>
        <Route path='/make-recipe' element = { <MakeRecipeComponent /> }></Route>
		<Route path='/ingredients' element = { <IngredientsComponent /> }></Route>
		<Route path='/edit-recipe/:incomingName' element = { <EditRecipeComponent /> }></Route>
	  </Routes>
	  <FooterComponent />
	  </BrowserRouter>
    </>
  )
}

export default App
