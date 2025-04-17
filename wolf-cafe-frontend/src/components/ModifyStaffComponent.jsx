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
	const [editFormData, setEditFormData] = useState({
		name: '',
		position: '',
		username: '',
		email: ''
	});

	useEffect(() => {
		listStaff()
	}, [])

	function listStaff() {
		getStaff().then((response) => {
			setStaffMembers(response.data)
		}).catch(error => {
			console.error(error)
		})
	}



	const handleEditClick = (staff) => {
		setEditingId(staff.id);
		setEditFormData({
			name: staff.name,
			position: staff.position,
			username: staff.username,
			email: staff.email
		});
	};

	const handleEditFormChange = (e) => {
		const { name, value } = e.target;
		setEditFormData({
			...editFormData,
			[name]: value
		});
	};

	const handleSaveClick = () => {
		role = ""
		if (editFormData.position == "Chef") {
			role = "ROLE_CHEF"
		}
		else if (editFormData == "Manager") {
			role = "ROLE_MANAGER"
		}
		else {
			setErrors("Position must be Chef or Manager")
			return
		}
		
		const updatedStaff = staffMembers.map(staff => {
			if (staff.id === editingId) {
				return {
					...staff,
					name: editFormData.name,
					position: editFormData.position,
					username: editFormData.username,
					email: editFormData.email
				};
			}
			return staff;
		});
		editUser(updatedStaff);
		setEditingId(null);
	};

	const handleDeleteClick = () => {
		deleteUser(editingId)
		setEditingId(null);
	};

	return (
		<div style={styles.container}>
			<h1 style={styles.title}>Modify Staff</h1>

			<table style={styles.table}>
				<thead>
					<tr>
						<th style={styles.th}>Name</th>
						<th style={styles.th}>Position</th>
						<th style={styles.th}>Username</th>
						<th style={styles.th}>Email</th>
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
											name="position"
											value={editFormData.position}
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
									<td style={styles.td}>{staff.name}</td>
									<td style={styles.td}>{staff.position}</td>
									<td style={styles.td}>{staff.username}</td>
									<td style={styles.td}>{staff.email}</td>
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
		textAlign: 'left',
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