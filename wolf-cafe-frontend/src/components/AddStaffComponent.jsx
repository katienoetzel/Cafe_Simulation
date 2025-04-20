import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { createStaff } from '../services/ModifyStaffService'


const AddStaffComponent = () => {
	//error text
	const [errors, setErrors] = useState("")
	const navigate = useNavigate();
	const [formData, setFormData] = useState({
		name: '',
		username: '',
		email: '',
		password: '',
		role: ''
	});
	const [isSubmitting, setIsSubmitting] = useState(false);

	const handleInputChange = (e) => {
		const { name, value } = e.target;
		setFormData({
			...formData,
			[name]: value
		});
	};

	const handleSubmit = async (e) => {
		e.preventDefault();
		setIsSubmitting(true);
		let role = ""
		const name = formData.name
		const username = formData.username
		const email = formData.email
		const password = formData.password
		if (formData.role == "Chef") {
			role = "ROLE_CHEF";
		}
		else if (formData.role == "Manager") {
			role = "ROLE_MANAGER";
		}
		else {
			console.error("Role must be Manager or Chef")
			setErrors("Role must be Manager or Chef")
			return
		}
		const register = { name, username, email, password, role }

		createStaff(register).then((response) => {
			console.log(response.data)
			navigate('/modify-staff')
		}).catch(error => {
			console.error(error)
			setIsSubmitting(false)
			setErrors("This staff member already exists")
		})



	};

	return (
		<div style={styles.container}>
			<h1 style={styles.title}>Add Staff</h1>

			<form onSubmit={handleSubmit} style={styles.form}>
				<div style={styles.formGroup}>
					<label htmlFor="name" style={styles.label}>Name:</label>
					<input
						type="text"
						id="name"
						name="name"
						value={formData.name}
						onChange={handleInputChange}
						style={styles.input}
						required
					/>
				</div>

				<div style={styles.formGroup}>
					<label htmlFor="username" style={styles.label}>Username:</label>
					<input
						type="text"
						id="username"
						name="username"
						value={formData.username}
						onChange={handleInputChange}
						style={styles.input}
						required
					/>
				</div>

				<div style={styles.formGroup}>
					<label htmlFor="email" style={styles.label}>Email:</label>
					<input
						type="text"
						id="email"
						name="email"
						value={formData.email}
						onChange={handleInputChange}
						style={styles.input}
						required
					/>
				</div>

				<div style={styles.formGroup}>
					<label htmlFor="password" style={styles.label}>Password:</label>
					<input
						type="text"
						id="password"
						name="password"
						value={formData.password}
						onChange={handleInputChange}
						style={styles.input}
						required
					/>
				</div>
				<div style={styles.formGroup}>
					<label htmlFor="role" style={styles.label}>Position (Chef or Manager):</label>
					<input
						type="text"
						id="role"
						name="role"
						value={formData.role}
						onChange={handleInputChange}
						style={styles.input}
						required
					/>
				</div>

				<button
					type="submit"
					style={styles.submitButton}
					disabled={isSubmitting}
				>
					{isSubmitting ? 'Adding...' : 'Add Staff'}
				</button>
				<div className="text-danger mb-2">
					{<div>{errors}</div>}
				</div>
			</form>
		</div>
	);
};

const styles = {
	container: {
		padding: '20px',
		maxWidth: '500px',
		margin: '0 auto',
	},
	title: {
		textAlign: 'center',
		color: '#333',
		marginBottom: '30px',
	},
	form: {
		display: 'flex',
		flexDirection: 'column',
		gap: '20px',
	},
	formGroup: {
		display: 'flex',
		flexDirection: 'column',
		gap: '5px',
	},
	label: {
		fontWeight: 'bold',
		color: '#555',
	},
	input: {
		padding: '10px',
		borderRadius: '4px',
		border: '1px solid #ddd',
		fontSize: '16px',
	},
	submitButton: {
		backgroundColor: '#4285f4',
		color: 'white',
		border: 'none',
		padding: '12px 20px',
		borderRadius: '4px',
		cursor: 'pointer',
		fontSize: '16px',
		marginTop: '10px',
		transition: 'background-color 0.3s',
		':hover': {
			backgroundColor: '#A0522D',
		},
		':disabled': {
			backgroundColor: '#CCCCCC',
			cursor: 'not-allowed',
		},
	},
};

export default AddStaffComponent;