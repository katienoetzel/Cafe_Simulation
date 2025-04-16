import React from 'react'
import { useEffect, useState } from 'react'
import { getItemById, saveItem, updateItem } from '../services/ItemService'
import { useNavigate, useParams } from 'react-router-dom'

const TodoComponent = () => {

    const [name, setName] = useState('')
	const [price, setPrice] = useState('')

	const [amount, setAmount] = useState('')
    const { id } = useParams()

    const navigate = useNavigate()

    useEffect(() => {
        if(id) {
            getItemById(id).then((response) => {
                console.log(response.data)
                setName(response.data.name)
				setPrice(response.data.price)

				setAmount(response.data.amount)
            }).catch(error => {
                console.error(error)
            })
        }
    }, [id])

    function saveOrUpdateItem(e) {
        e.preventDefault()
		
		if (name === "") {
			alert("Name cannot be empty.");
			return;
		}
		
		const parsedPrice = parseFloat(price);
		   if (isNaN(parsedPrice)) {
		       alert("Price must be a valid number.");
		       return;
		   }
		let parsedAmount = null;

		   // Validate amount as a positive integer
		if (pageTitle() === "Add Item") {
			parsedAmount = parseInt(amount);
			if (isNaN(parsedAmount) || parsedAmount <= 0) {
				alert("Amount must be a number greater than 0.");
				return;
			}
		}
		   
		
        const item = {name, price, amount}
        console.log(item)

        if (id) {
            updateItem(id, item).then((response) => {
                console.log(response.data)
                navigate('/items')
            }).catch(error => {
                console.error(error)
            })
        } else {
            saveItem(item).then((response) => {
                console.log(response.data)
                navigate('/items')
            }).catch(error => {
                console.error(error)
            })
        }
    }

    function pageTitle() {
        if (id) {
            return <h2 className='text-center'>Update Item</h2>
        } else {
            return <h2 className='text-center'>Add Item</h2>
        }
    }

  return (
    <div className='container'>
        <br /> <br />
        <div className='row'>
            <div className='card col-md-6 offset-md-3 offset-md-3'>
                { pageTitle() }
                
                <div className='card-body'>
                    <form>
                        <div className='form-group mb-2'>
                            <label className='form-label'>Item Name:</label>
                            <input 
                                type='text'
                                className='form-control'
                                placeholder='Enter Item Name'
                                name='name'
                                value={name}
                                onChange={(e) => setName(e.target.value)}
                            >
                            </input>
                        </div>

                        <div className='form-group mb-2'>
                            <label className='form-label'>Item Price:</label>
							<input 
                                type='text'
                                className='form-control'
                                placeholder='Enter Item Price'
                                name='price'
                                value={price}
                                onChange={(e) => setPrice(e.target.value)}
                            >
                            </input>
                        </div>
						
						{ pageTitle() === "Add Item" && ( <div className='form-group mb-2'>
						                            <label className='form-label'>Item Amount:</label>
													<input 
						                                type='text'
						                                className='form-control'
						                                placeholder='Enter Item Amount'
						                                name='amount'
						                                value={amount}
						                                onChange={(e) => setAmount(e.target.value)}
						                            >
						                            </input>
						                        </div> )}

                        <button type='submit' className='btn btn-success' onClick={(e) => saveOrUpdateItem(e)}>Submit</button>
                    </form>
                </div>
            </div>
        </div>
    </div>
  )
}

export default TodoComponent