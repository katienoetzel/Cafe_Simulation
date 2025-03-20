import { useEffect, useState } from 'react'
import { createIngredient, getIngredients} from '../services/IngredientService'
import { useNavigate } from 'react-router-dom'

const IngredientsComponent = () => {
	
	//new ingredient name
	const [ingredientName, setIngredientName] = useState("")
	
	//new ingredient amount
	const [ingredientAmount, setIngredientAmount] = useState("")
	
	//all current ingredients
	const [allIngredients, setAllIngredients] = useState([])
	
	
	//error text for name
	const [errorName, setErrorName] = useState("")
	
	//error text for amount
	const [errorAmount, setErrorAmount] = useState("")

	//success text
	const [successText, setSuccessText] = useState("")
	
	//navigator
	const navigator = useNavigate()
	
	
	
	useEffect(() => {
		getIngredients().then((response) => {
			console.log(response.data)
			setAllIngredients(response.data || [])
		}).catch(error => {
			console.error("Error fetching ingredients: ",error)})
	  }, []);
	
	 
	function sleep(ms) {
		return new Promise(resolve => setTimeout(resolve, ms))
	} 
	 
	function addIngredient(e) {
		e.preventDefault()
		setErrorAmount("")
		setErrorName("")
		setSuccessText("")

	    if (validateForm()) {
			setSuccessText("Ingredient has been created!")
			const newIngredient = {name: ingredientName, amount: ingredientAmount}
            console.log(newIngredient)

	        createIngredient(newIngredient).then((response) => {
		        console.log(response.data)
				sleep(1500).then(()=> {location.reload(true)})
	        }).catch(error => {
	        	console.error(error)
	        })
			
			
	    }
		
	}
	
	//checks if the amounted entered are valid, displays an error message if any are not
	function validateForm (){

	    let valid = true
		
		if (ingredientAmount < 0 || ingredientAmount === "") {
			valid = false;
			setErrorAmount("Amount must be a postive integer")
		}
		
		for (const ingredient of allIngredients) {
			if (ingredient.name === ingredientName) {
				valid = false
				setErrorName("This ingredient already exists." )

			}
		}
		

	    return valid
	}
	
	return (
	        <div className="container">
	            <br /><br />
	            <div className="row">
	                <div className="card col-md-6 offset-md-3">
	                    <h2 className="text-center">Ingredients</h2>
	
	                    <div className="card-body">
							<form>
								<div className="form-group mb-2">
									<label className="form-label">Ingredient Name</label>
									<input
										type="text"
										name="newIngredientName"
										placeholder="What is the ingredient name?"
										className="form-control"
										value={ingredientName}
										onChange={(e) => setIngredientName(e.target.value)}
									>
									</input>
									
								</div>
							
								<div className="form-group mb-2">
									<label className="form-label">Ingredient Amount</label>
									<input
										type="number"
										name="newIngredientAmount"
										placeholder="What is the amount?"
										className="form-control"
										value={ingredientAmount}
										onChange={(e) => setIngredientAmount(e.target.value)}
									>
									</input>
									
								</div>
							    <button className="btn btn-success"onClick={(e) => addIngredient(e)}>Create Ingredient</button>
								{/* displays error message if there is one */}
								<div className="text-danger mb-2">
									{<div>{errorAmount}</div>}
									{<div>{errorName}</div>}
								</div>

								{/* displays success message if ingredient was created */}
								<div className="text-success mb-2">
									{<div>{successText}</div>}
								</div>
								
							</form>
	                    </div>
	                </div>
	            </div>
	        </div>
	    )
}


export default IngredientsComponent