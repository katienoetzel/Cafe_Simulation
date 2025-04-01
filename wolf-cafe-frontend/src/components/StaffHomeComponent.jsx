import React from 'react'
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'

const StaffHomeComponent = () => {
	const navigator = useNavigate()
  	const handleButtonClick = (pageNumber) => {
    	if (pageNumber == 1) {
			//may need to modify recipes component to add navigation to add/edit
			navigator('/recipes')
		}
		//make fulfill orders component
		else if (pageNumber == 2) {
			navigator('/fulfill-orders')
		}
		else if (pageNumber == 3) {
			navigator('/add-item')
		}
		else {
			navigator('/inventory')
		}
  	};

  return (
    <div style={styles.container}>
      <h1 style={styles.title}>Welcome to Wolfcafe!</h1>
      <div style={styles.buttonGrid}>
        <button style={styles.button} onClick={() => handleButtonClick(1)}>
          Modify Recipes
        </button>
        <button style={styles.button} onClick={() => handleButtonClick(2)}>
          Fulfill Orders
        </button>
        <button style={styles.button} onClick={() => handleButtonClick(3)}>
          Modify Items
        </button>
        <button style={styles.button} onClick={() => handleButtonClick(4)}>
          Add Inventory
        </button>
      </div>
    </div>
  );
};

const styles = {
  container: {
    display: 'flex',
    flexDirection: 'column',
    alignItems: 'center',
    justifyContent: 'center',
    height: '100vh',
    width: '100vw',
    backgroundColor: '#f5f5f5',
  },
  title: {
    marginBottom: '2rem',
    color: '#333',
  },
  buttonGrid: {
    display: 'grid',
    gridTemplateColumns: 'repeat(2, 1fr)',
    gap: '20px',
    maxWidth: '600px',
    width: '100%',
    padding: '0 20px',
  },
  button: {
    padding: '15px 25px',
    fontSize: '1rem',
    borderRadius: '5px',
    border: 'none',
    backgroundColor: '#4285f4',
    color: 'white',
    cursor: 'pointer',
    transition: 'background-color 0.3s',
    boxShadow: '0 2px 5px rgba(0,0,0,0.2)',
  },
};


export default StaffHomeComponent;