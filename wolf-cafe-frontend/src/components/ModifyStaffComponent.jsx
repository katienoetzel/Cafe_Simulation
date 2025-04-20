import React from 'react'
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom';
import { getStaff, deleteUser, editUser } from '../services/ModifyStaffService'

const ModifyStaffComponent = () => {
	const navigate = useNavigate();
	const [staffMembers, setStaffMembers] = useState([])
	const [editingId, setEditingId] = useState(null);
	//error text
	const [errors, setErrors] = useState("")
	const [finalId, setFinalId] = useState(0)
	const [newroless, setNewRoless] = useState([{
		id: 0,
		name: ''
	}]);
	const [editFormData, setEditFormData] = useState({
		name: '',
		username: '',
		email: '',
		password: ''
	});

	useEffect(() => {
		listStaff()
	}, [])

	function listStaff() {
		getStaff().then((response) => {
			setStaffMembers(response.data),
			console.log(response.data)
		}).catch(error => {
			console.error(error)
		})
		
	}
	function getRole(name) {
		if (name == "ROLE_CHEF") {
			return "Chef"
		}
		else {
			return "Manager"
		}
	}



	const handleEditClick = (staff) => {
		setEditingId(staff.id);
		setEditFormData({
			name: staff.name,
			username: staff.username,
			email: staff.email,
			password: staff.password
		});
		setFinalId(staff.id)
		setNewRoless(staff.roles)
	};

	const handleEditFormChange = (e) => {
		const { name, value } = e.target;
		if (name == "roles") {
			const newRoles = [...newroless]
			if (value == "Chef") {
				newRoles[0] = { id: 2, name: "ROLE_CHEF" }
				setNewRoless(newRoles)
			}
			else if (value == "Manager") {
				newRoles[0] = { id: 3, name: "ROLE_MANAGER" }
				setNewRoless(newRoles)
			}
			return

		}
		else {
			setEditFormData({
				...editFormData,
				[name]: value
			});
		}

	};

	const handleSaveClick = () => {
		const updatedStaff = {
			id: finalId,
			name: editFormData.name,
			username: editFormData.username,
			email: editFormData.email,
			password: editFormData.password,
			roles: newroless
		}
		console.log(updatedStaff)
		editUser(updatedStaff).then((response) => {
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
			<h1 style={styles.title}>Modify Staff</h1>

			<table style={styles.table}>
				<thead>
					<tr>
						<th style={styles.th}>Name</th>
						<th style={styles.th}>Username</th>
						<th style={styles.th}>Email</th>
						<th style={styles.th}>Role</th>
						<th style={styles.th}>Actions</th>
					</tr>
				</thead>
				<tbody>
					{staffMembers.map((staff) => (
						<tr key={staff.id}>
							{editingId === staff.id ? (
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
										<input
											type="text"
											name="roles"
											defaultValue={getRole(newroless[0].name)}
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

									<td style={styles.td}>{staff.name}</td>
									<td style={styles.td}>{staff.username}</td>
									<td style={styles.td}>{staff.email}</td>
									{staff.roles.map((role) => (

										<td key={role.id} style={styles.td}>{getRole(role.name)}</td>
									))}

									<td style={styles.td}>
										<button onClick={() => handleEditClick(staff)} style={styles.actionButton}>
											Edit
										</button>
									</td>
								</>
							)}
						</tr>
					))}
				</tbody>
			</table>

			<button
				onClick={() => navigate('/add-staff')}
				style={styles.addButton}
			>
				Add Staff
			</button>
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

export default ModifyStaffComponent;