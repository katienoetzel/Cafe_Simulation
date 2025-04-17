import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { createStaff} from '../services/ModifyStaffService'


const AddStaffComponent = () => {
  const navigate = useNavigate();
  const [formData, setFormData] = useState({
    name: '',
	username: '',
    email:'',
    password:'',
    role:''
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
	const register = {name, username, email, password, role:"ROLE_CUSTOMER"}
	if (formData.role == "Chef") {
		register.role = "ROLE_CHEF"
	}
	else if (formData.role == "Manager") {
		register.role =ROLE_MANAGER
	}
	createStaff(register).then((response) => {
	                console.log(response.data)
	                navigate('/items')
	            }).catch(error => {
	                console.error(error)
	            })

    navigate('/admin-home')
    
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
          <label htmlFor="position" style={styles.label}>Position:</label>
          <input
            type="text"
            id="position"
            name="position"
            value={formData.position}
            onChange={handleInputChange}
            style={styles.input}
            required
          />
        </div>
        
        <div style={styles.formGroup}>
          <label htmlFor="payRate" style={styles.label}>Pay Rate ($):</label>
          <input
            type="number"
            id="payRate"
            name="payRate"
            value={formData.payRate}
            onChange={handleInputChange}
            style={styles.input}
            step="0.01"
            min="0"
            required
          />
        </div>
        
        <div style={styles.formGroup}>
          <label htmlFor="hours" style={styles.label}>Hours:</label>
          <input
            type="number"
            id="hours"
            name="hours"
            value={formData.hours}
            onChange={handleInputChange}
            style={styles.input}
            min="0"
            max="80"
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