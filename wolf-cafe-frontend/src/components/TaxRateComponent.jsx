import React, { useState, useEffect } from 'react';
import { getTax, submitTax } from '../services/TaxService'

function TaxRateComponent() {
  const [taxRate, setTax] = useState(0); // Initialize with 0
  const [isEditing, setIsEditing] = useState(false);
  const [newTaxRate, setNewTaxRate] = useState(0); // Initialize with 0 instead of []
  
  useEffect(() => {
    getTax().then((response) => {
      //const rate = response.data.rate || 0; // Ensure we have a number
      setTax(response.rate);
	  console.log(taxRate);
      setNewTaxRate(taxRate);
	  console.log(response);
    }).catch(error => {
      console.error(error);
      // Set defaults if API fails
      setTax(0);
      setNewTaxRate(0);
    });
  }, []);
  
  const handleEditClick = () => {
    setIsEditing(true);
    setNewTaxRate(taxRate);
  };

  const handleSaveClick = () => {
    const finalTax = {id:1, rate:newTaxRate};
    setTax(finalTax);
	console.log(finalTax);
    submitTax(finalTax).then((response) => {
    }).catch(error => {
      console.error(error);
    });
    setIsEditing(false);
	location.reload();
  };

  const handleCancelClick = () => {
    setIsEditing(false);
  };

  const handleInputChange = (e) => {
    setNewTaxRate(parseFloat(e.target.value) || 0);
  };

  // Style objects (unchanged)
  const containerStyle = {
    display: 'flex',
    flexDirection: 'column',
    alignItems: 'center',
    height: '100vh',
    textAlign: 'center',
    padding: '20px'
  };

  const headerStyle = {
    fontSize: '2rem',
    margin: '40px 0 20px 0',
    textAlign: 'center'
  };

  const rateStyle = {
    fontSize: '1.5rem',
    margin: '20px 0'
  };

  const inputStyle = {
    padding: '8px',
    fontSize: '1rem',
    margin: '10px 0',
    width: '100px',
    textAlign: 'center'
  };

  const buttonStyle = {
    padding: '8px 16px',
    margin: '0 5px',
    fontSize: '1rem',
    cursor: 'pointer',
    color: 'white',
    backgroundColor: '#4285f4',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
    transition: 'background-color 0.3s'
  };

  return (
    <div style={containerStyle}>
      <h1 style={headerStyle}>Tax Rate</h1>
      
      {isEditing ? (
        <>
          <div style={rateStyle}>
            New Tax Rate: 
            <input
              type="number"
              value={newTaxRate}
              onChange={handleInputChange}
              style={inputStyle}
              step="0.1"
              min="0"
              max="100"
            />
            %
          </div>
          <div>
            <button style={buttonStyle} onClick={handleSaveClick}>Save</button>
            <button style={buttonStyle} onClick={handleCancelClick}>Cancel</button>
          </div>
        </>
      ) : (
        <>
          <div style={rateStyle}>Current Tax Rate: {taxRate}%</div>
          <button style={buttonStyle} onClick={handleEditClick}>Edit Tax Rate</button>
        </>
      )}
    </div>
  );
}

export default TaxRateComponent;