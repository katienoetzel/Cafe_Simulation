import React from 'react'
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'

const AdminHomeComponent = () => {
	
	const navigator = useNavigate()
	const handleButtonClick = (pageNumber) => {
		if (pageNumber == 1) {
			navigator('/modify-staff')
		}
		else if (pageNumber == 2) {
			navigator('/modify-customers')
		}
		else {
			navigator('/tax')
		}
  	};

	return (
	    <div style={styles.container}>
		<div style={styles.header}>
	      <h1 style={styles.title}>Welcome to Wolfcafe!</h1>
		  </div>
		  <div style={styles.content}>
	      <div style={styles.buttonGrid}>
	        {/* First row with 2 buttons */}
	        <div style={styles.buttonRow}>
				<button style={styles.button} onClick={() => handleButtonClick(1)}>
			          Modify Staff
			    </button>
			    <button style={styles.button} onClick={() => handleButtonClick(2)}>
			          Modify Customers
			    </button>
			</div>
			<div style={styles.buttonRow}>
			    <button style={styles.button} onClick={() => handleButtonClick(3)}>
			          Set Tax Rate
			    </button>
	        </div>
	      </div>
		  </div>
	    </div>
	  );
	};

const styles = {
  container: {
    display: 'flex',
    flexDirection: 'column',
    height: '100vh',
    width: '100vw',
    backgroundColor: '#f5f5f5',
  },
  header: {
    padding: '30px 0',
    textAlign: 'center',
    width: '100%',
  },
  title: {
	color: '#333',
	    fontSize: '2.5rem',
	    margin: 0,
  },
  content: {
     display: 'flex',
     flexDirection: 'column',
     alignItems: 'center',
     gap:'40px',
     flex: 1,
     width: '100%',
   },
  buttonGrid: {
    display: 'grid',
    flexDirection: 'column',
    gap: '20px',
    maxWidth: '600px',
    width: '100%',
    padding: '0 20px',
  },
  buttonRow: {
    display: 'flex',
    justifyContent: 'center',
    gap: '20px',
    width: '100%',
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


export default AdminHomeComponent;