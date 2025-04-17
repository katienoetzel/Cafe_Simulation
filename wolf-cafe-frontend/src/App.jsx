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
import { 
  isUserLoggedIn, 
  isAdminUser as checkAdmin, 
  isChefUser as checkChef, 
  isManagerUser as checkManager, 
  isCustomerUser as checkCustomer 
} from './services/AuthService'
import ListRecipesComponent from './components/ListRecipesComponent'
import ListOrderComponent from './components/ListOrderComponent'
import ListOrderHistoryComponent from './components/ListOrderHistoryComponent'
import EditRecipeComponent from './components/EditRecipeComponent'
import RecipeComponent from './components/RecipeComponent'
import InventoryComponent from './components/InventoryComponent'
import AddIngredientComponent from './components/IngredientsComponent'
import CustomerWaitingPage from './components/CustomerWaitPage';

function App() {
  
  function AdminRoute({ children }) {
    const isAuth = isUserLoggedIn();
    const isAdmin = checkAdmin();
    
    if (isAuth && isAdmin) {
      return children;
    }
    return <Navigate to="/" />;
  }

  function ChefRoute({ children }) {
    const isAuth = isUserLoggedIn();
    const isChef = checkChef();
    
    if (isAuth && isChef) {
      return children;
    }
    return <Navigate to="/" />;
  }

  function ManagerRoute({ children }) {
    const isAuth = isUserLoggedIn();
    const isManager = checkManager();
    
    if (isAuth && isManager) {
      return children;
    }
    return <Navigate to="/" />;
  }

  function CustomerRoute({ children }) {
    const isAuth = isUserLoggedIn();
    const isCustomer = checkCustomer();
    
    if (isAuth && isCustomer) {
      return children;
    }
    return <Navigate to="/" />;
  }


  return (
    <>
      <BrowserRouter>
        <HeaderComponent />
        <Routes>
          {/* Public routes */}
          <Route path='/' element={<LoginComponent />}></Route>
          <Route path='/register' element={<RegisterComponent />}></Route>
          <Route path='/login' element={<LoginComponent />}></Route>
          
          {/* Admin-only routes */}
          <Route path='/admin-home' element={<AdminRoute><AdminHomeComponent /></AdminRoute>}></Route>
          <Route path='/add-staff' element={<AdminRoute><AddStaffComponent /></AdminRoute>}></Route>
          <Route path='/modify-staff' element={<AdminRoute><ModifyStaffComponent /></AdminRoute>}></Route>
          <Route path='/modify-customers' element={<AdminRoute><ModifyCustomersComponent /></AdminRoute>}></Route>
          <Route path='/tax' element={<AdminRoute><TaxRateComponent /></AdminRoute>}></Route>

          {/* Manager-only routes */}
          <Route path='/manager-home' element={<ManagerRoute><ManagerHomeComponent /></ManagerRoute>}></Route>
          <Route path='/items' element={<ManagerRoute><ListItemsComponent /></ManagerRoute>}></Route>
          <Route path='/add-item' element={<ManagerRoute><ItemComponent /></ManagerRoute>}></Route>
          <Route path='/update-item/:id' element={<ManagerRoute><ItemComponent /></ManagerRoute>}></Route>
          <Route path='/orderHistory' element={<ManagerRoute><ListOrderHistoryComponent /></ManagerRoute>}></Route>
          <Route path='/inventory' element={<ManagerRoute><InventoryComponent /></ManagerRoute>}></Route>
          <Route path='/add-ingredient' element={<ManagerRoute><AddIngredientComponent /></ManagerRoute>}></Route>

          {/* Chef-only routes */}
          <Route path='/chef-home' element={<ChefRoute><ChefHomeComponent /></ChefRoute>}></Route>
          <Route path='/fulfillOrder' element={<ChefRoute><ListOrderComponent /></ChefRoute>}></Route>
          <Route path='/recipes' element={<ChefRoute><ListRecipesComponent /></ChefRoute>}></Route>
          <Route path='/add-recipe' element={<ChefRoute><RecipeComponent /></ChefRoute>}></Route>
          <Route path='/edit-recipe/:incomingName' element={<ChefRoute><EditRecipeComponent /></ChefRoute>}></Route>

          {/* Customer-only routes */}
          <Route path='/makeOrder' element={<CustomerRoute><CustomerMakeOrderComponent /></CustomerRoute>}></Route>
          <Route path='/makeOrder/:id' element={<CustomerRoute><CustomerWaitingPage /></CustomerRoute>}></Route>
        </Routes>
        <FooterComponent />
      </BrowserRouter>
    </>
  )
}

export default App