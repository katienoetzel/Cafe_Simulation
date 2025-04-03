import React, { useState } from 'react';

function ModifyCustomersComponent() {
  // Initial customer data
  const initialCustomers = [
    { id: 1, name: 'John Johnson', username: 'johnjohnson', email: 'john@mail.com', password: 'password123' },
    { id: 2, name: 'Rick Sanchez', username: 'sanchez', email: 'sanchez@mail.com', password: 'picklerick123' }
  ];

  const [customers, setCustomers] = useState(initialCustomers);
  const [editingId, setEditingId] = useState(null);
  const [editFormData, setEditFormData] = useState({
    name: '',
    username: '',
    email: '',
    password: ''
  });

  // Handle edit button click
  const handleEditClick = (customer) => {
    setEditingId(customer.id);
    setEditFormData({
      name: customer.name,
      username: customer.username,
      email: customer.email,
      password: customer.password
    });
  };

  // Handle form input changes
  const handleEditFormChange = (e) => {
    const { name, value } = e.target;
    setEditFormData({
      ...editFormData,
      [name]: value
    });
  };

  // Save edited customer
  const handleSaveClick = () => {
    const updatedCustomers = customers.map(customer => {
      if (customer.id === editingId) {
        return { ...customer, ...editFormData };
      }
      return customer;
    });

    setCustomers(updatedCustomers);
    setEditingId(null);
  };

  // Cancel editing
  const handleCancelClick = () => {
    setEditingId(null);
  };

  // Delete a customer
  const handleDeleteClick = (customerId) => {
    const updatedCustomers = customers.filter(customer => customer.id !== customerId);
    setCustomers(updatedCustomers);
  };

  // Style objects
  const containerStyle = {
    display: 'flex',
    flexDirection: 'column',
    alignItems: 'center',
    width: '100%'
  };

  const tableStyle = {
    borderCollapse: 'collapse',
    width: '80%',
    margin: '20px 0',
    boxShadow: '0 0 10px rgba(0, 0, 0, 0.1)'
  };

  const thStyle = {
    backgroundColor: '#f2f2f2',
    padding: '12px',
    textAlign: 'left',
    borderBottom: '1px solid #ddd'
  };

  const tdStyle = {
    padding: '10px',
    borderBottom: '1px solid #ddd',
	gap: '5px',  // Adds vertical spacing between buttons
	alignItems: 'flex-start', // Aligns buttons to the left
  };
  const verticalButtonGroup = {
      display: 'flex',
      flexDirection: 'column',
      gap: '5px',  // Adds vertical spacing between buttons
      alignItems: 'flex-start', // Aligns buttons to the left
    };

  const buttonStyle = {
	backgroundColor: '#4285f4',
	color: 'white',
	border: 'none',
	padding: '4px 8px',
	width:'60px',
	borderRadius: '4px',
	cursor: 'pointer',
	transition: 'background-color 0.3s'
  };

  return (
    <div style={containerStyle}>
      <h1>Modify Customers</h1>
      <table style={tableStyle}>
        <thead>
          <tr>
            <th style={thStyle}>Name</th>
            <th style={thStyle}>Username</th>
            <th style={thStyle}>Email</th>
            <th style={thStyle}>Password</th>
            <th style={thStyle}>Actions</th>
          </tr>
        </thead>
        <tbody>
          {customers.map(customer => (
            <tr key={customer.id}>
              {editingId === customer.id ? (
                <>
                  <td style={tdStyle}>
                    <input
                      type="text"
                      name="name"
                      value={editFormData.name}
                      onChange={handleEditFormChange}
                    />
                  </td>
                  <td style={tdStyle}>
                    <input
                      type="text"
                      name="username"
                      value={editFormData.username}
                      onChange={handleEditFormChange}
                    />
                  </td>
                  <td style={tdStyle}>
                    <input
                      type="email"
                      name="email"
                      value={editFormData.email}
                      onChange={handleEditFormChange}
                    />
                  </td>
                  <td style={tdStyle}>
                    <input
                      type="text"
                      name="password"
                      value={editFormData.password}
                      onChange={handleEditFormChange}
                    />
                  </td>
                  <td style={tdStyle}>
				  <div style={verticalButtonGroup}>
                    <button style={buttonStyle} onClick={handleSaveClick}>Save</button>
                    <button style={buttonStyle} onClick={handleCancelClick}>Cancel</button>
				</div>
                  </td>
                </>
              ) : (
                <>
                  <td style={tdStyle}>{customer.name}</td>
                  <td style={tdStyle}>{customer.username}</td>
                  <td style={tdStyle}>{customer.email}</td>
                  <td style={tdStyle}>{customer.password}</td>
                  <td style={tdStyle}>
				  <div style={verticalButtonGroup}>
                    <button style={buttonStyle} onClick={() => handleEditClick(customer)}>Edit</button>
                    <button style={buttonStyle} onClick={() => handleDeleteClick(customer.id)}>Delete</button>
					</div>
                  </td>
                </>
              )}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default ModifyCustomersComponent;