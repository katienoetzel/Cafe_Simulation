import { useEffect, useState } from 'react'
import { NavLink } from 'react-router-dom'
import { useNavigate } from 'react-router-dom'
import { isAdminUser, isChefUser, isCustomerUser, isManagerUser, isUserLoggedIn, logout } from '../services/AuthService'

const HeaderComponent = () => {

	const isAuth = isUserLoggedIn()

	const [role, setRole] = useState("")

	const [home, setHome] = useState("")

	useEffect(() => {
		let roleTemp = sessionStorage.getItem("role")
		if (roleTemp == "ROLE_ADMIN") {
			setHome("/admin-home")
			setRole("Admin")
		}
		else if (roleTemp == "ROLE_CHEF") {
			setHome("/chef-home")
			setRole("Chef")
		}
		else if (roleTemp == "ROLE_MANAGER") {
			setHome("/manager-home")
			setRole("Manager")
		}
		else if (roleTemp == "ROLE_CUSTOMER") {
			setHome("/makeOrder")
			setRole("Customer")
		}
		else {
			navigator('/login')
		}
	}, [])

	function handleLogout() {
		logout()
		setRole("")
		navigator('/login')
	}

	const navigator = useNavigate()

	return (
		<div>
			<header>
				<nav className='navbar navbar-expand-md navbar-dark bg-dark'>
					<div>
						<a href={home} className='navbar-brand'>
							WolfCafe
						</a>
					</div>
					<div className='collapse navbar-collapse' style={{ color: "white" }}>
						{role}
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