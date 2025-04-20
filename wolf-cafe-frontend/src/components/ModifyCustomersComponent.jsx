import React from 'react'
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom';
import { getCustomers, deleteUser, editUser } from '../services/ModifyStaffService'

const ModifyCustomersComponent = () => {
	const navigate = useNavigate();
	const [customers, setCustomers] = useState([])
	const [editingId, setEditingId] = useState(null);
	//error text
	const [errors, setErrors] = useState("")
	const [finalId, setFinalId] = useState(0)
	const [editFormData, setEditFormData] = useState({
		name: '',
		username: '',
		email: '',
		password: ''
	});

	useEffect(() => {
		listCustomers()
	}, [])

	function listCustomers() {
		getCustomers().then((response) => {
			setCustomers(response.data),
				console.log(response.data)
		}).catch(error => {
			console.error(error)
		})

	}



	const handleEditClick = (customer) => {
		setEditingId(customer.id);
		setEditFormData({
			name: customer.name,
			username: customer.username,
			email: customer.email,
			password: customer.password
		});
		setFinalId(customer.id)
	};

	const handleEditFormChange = (e) => {
		const { name, value } = e.target;
		setEditFormData({
			...editFormData,
			[name]: value
		})

	};

	const handleSaveClick = () => {
		const updatedCustomer = {
			id: finalId,
			name: editFormData.name,
			username: editFormData.username,
			email: editFormData.email,
			password: editFormData.password,
			roles: [{id: 4, name: "ROLE_CUSTOMER"}]
		}
		console.log(updatedCustomer)
		editUser(updatedCustomer).then((response) => {
			console.log(response.data)
		}).catch(error => {
			console.error(error)
		})
		setEditingId(null);
		location.reload();
	};

	const handleDeleteClick = () => {
		deleteUser(editingId)
		location.reload()
		setEditingId(null);
	};

	return (
		<div style={styles.container}>
			<h1 style={styles.title}>Modify Customers</h1>

			<table style={styles.table}>
				<thead>
					<tr>
						<th style={styles.th}>Name</th>
						<th style={styles.th}>Username</th>
						<th style={styles.th}>Email</th>
						<th style={styles.th}>Actions</th>
					</tr>
				</thead>
				<tbody>
					{customers.map((customer) => (
						<tr key={customer.id}>
							{editingId === customer.id ? (
								<>
									<td style={styles.td}>
										<input
											type="text"
											name="name"
											value={editFormData.name}
											onChange={handleEditFormChange}
											style={styles.input}
										/>
									</td>
									<td style={styles.td}>
										<input
											type="text"
											name="username"
											value={editFormData.username}
											onChange={handleEditFormChange}
											style={styles.input}
										/>
									</td>
									<td style={styles.td}>
										<input
											type="text"
											name="email"
											value={editFormData.email}
											onChange={handleEditFormChange}
											style={styles.input}
										/>
									</td>
									<td style={styles.td}>
										<div style={styles.verticalButtonGroup}>
											<button onClick={handleSaveClick} style={styles.actionButton}>
												Save
											</button>
											<button onClick={handleDeleteClick} style={{ ...styles.actionButton }}>
												Delete
											</button>
										</div>
									</td>
								</>
							) : (
								<>

									<td style={styles.td}>{customer.name}</td>
									<td style={styles.td}>{customer.username}</td>
									<td style={styles.td}>{customer.email}</td>
									<td style={styles.td}>
										<button onClick={() => handleEditClick(customer)} style={styles.actionButton}>
											Edit
										</button>
									</td>
								</>
							)}
						</tr>
					))}
				</tbody>
			</table>
		</div>
	);
};

const styles = {
	container: {
		padding: '20px',
		maxWidth: '1000px',
		margin: '0 auto',
	},
	title: {
		textAlign: 'center',
		color: '#333',
		marginBottom: '30px',
	},
	table: {
		width: '100%',
		borderCollapse: 'collapse',
		marginBottom: '20px',
		boxShadow: '0 2px 5px rgba(0,0,0,0.1)',
	},
	th: {
		backgroundColor: '#61728f',
		color: 'white',
		padding: '12px',
		textAlign: 'center'
	},
	td: {
		padding: '12px',
		borderBottom: '1px solid #ddd',
	},
	input: {
		width: '90%',
		padding: '8px',
		borderRadius: '4px',
		border: '1px solid #ddd',
	},
	verticalButtonGroup: {
		display: 'flex',
		flexDirection: 'column',
		gap: '5px',  // Adds vertical spacing between buttons
		alignItems: 'flex-start', // Aligns buttons to the left
	},
	actionButton: {

		backgroundColor: '#4285f4',
		color: 'white',
		border: 'none',
		padding: '4px 8px',
		width: '60px',
		borderRadius: '4px',
		cursor: 'pointer',
		transition: 'background-color 0.3s',
	},
	addButton: {
		backgroundColor: '#4285f4',
		color: 'white',
		border: 'none',
		padding: '12px 20px',
		borderRadius: '4px',
		cursor: 'pointer',
		fontSize: '16px',
		display: 'block',
		margin: '0 auto',
		transition: 'background-color 0.3s',
	},
};

export default ModifyCustomersComponent;