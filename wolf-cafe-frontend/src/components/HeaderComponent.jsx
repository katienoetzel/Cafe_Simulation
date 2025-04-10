import React from 'react'
import { NavLink } from 'react-router-dom'
import { useNavigate } from 'react-router-dom'
import { isUserLoggedIn, logout } from '../services/AuthService'

const HeaderComponent = () => {
	
	const isAuth = isUserLoggedIn()

	function handleLogout() {
	    logout()
	    navigator('/login')
	}

    const navigator = useNavigate()

  return (
    <div>
        <header>
            <nav className='navbar navbar-expand-md navbar-dark bg-dark'>
                <div>
                    <a href='http://localhost:3000' className='navbar-brand'>
                        WolfCafe
                    </a>
                </div>
                <div className='collapse navbar-collapse'>
					<ul className='navbar-nav'>
					{
						isAuth &&
						<li className='nav-item'>
							<NavLink to='/items' className='nav-link'>Items</NavLink>
						</li>
						
					}
					{
						isAuth &&
						<li className='nav-item'>
							<NavLink to='/makeorder' className='nav-link'>Order</NavLink>
						</li>
					}
					{
												<li className='nav-item'>
													<NavLink to='/fulfillOrder' className='nav-link'>Fulfill</NavLink>
												</li>
					}
					
					<li className="nav-item">
					  <NavLink className="nav-link" to="/inventory">Inventory</NavLink>
					</li>
					<li className="nav-item">
					  <NavLink className="nav-link" to="/recipes">Recipes</NavLink>
					</li>
					<li className="nav-item"> {/*adding an add ingredient page */}
						<NavLink className="nav-link" to="/add-ingredient">Add Ingredient</NavLink>
					</li>
					</ul>
				</div>
				<ul className='navbar-nav'>
                    {
                        !isAuth && 
                        <li className='nav-item'>
                            <NavLink to='/register' className='nav-link'>Register</NavLink>
                        </li>
                    }
                    {
                        !isAuth &&
                        <li className='nav-item'>
                            <NavLink to='/login' className='nav-link'>Login</NavLink>
                        </li>
                    } 
                    {
                        isAuth &&
                        <li className='nav-item'>
                            <NavLink to='/login' className='nav-link' onClick={handleLogout}>Logout</NavLink>
                        </li>
                    }
					
                </ul>
            </nav>
        </header>
    </div>
  )
}

export default HeaderComponent