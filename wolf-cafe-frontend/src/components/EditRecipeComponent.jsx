import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import { useNavigate } from 'react-router-dom'

import { editRecipe } from '../services/RecipesService'
import { getRecipe } from '../services/RecipesService'
import { getIngredients } from '../services/IngredientService'


const EditRecipeComponent = () => {
	
	const [price, setPrice] = useState("")
	const [id, setId] = useState("")
	const [ingredients, setIngredients] = useState([])
	const [allIngredients, setAllIngredients] = useState([])
	const [selectedAddIngredient, setSelectedAddIngredient] = useState("")
	const [selectedRemoveIngredient, setSelectedRemoveIngredient] = useState("")
	const [amount, setAmount] = useState("")
	const navigator = useNavigate()


	const [errors, setErrors] = useState({
	        general: "",
	        price: "",
	        ingredients: ""
	    })
		
		useEffect(() => {
		  setErrors({ general: "", price: "", ingredients: "" });
		}, []);
	
	const { incomingName } = useParams()
			
			useEffect(() => {
				console.log(incomingName)
				if(incomingName) {
					getRecipe(incomingName).then((response) => {
						console.log("here")
						console.log(response.data)
						setId(response.data.id)
						setPrice(response.data.price)
						
						// convert ingredients map into array
						const ingredientsArray = Object.entries(response.data.ingredients).map(([name, amount]) => ({
							ingredientName: name,
							amount
						}));
						
						setIngredients(ingredientsArray)
					}).catch(error => {
						console.error("Error fetching recipe: ", error)});
						
					getIngredients().then((response) => {
						console.log(response.data)
						setAllIngredients(response.data || []);
					}).catch(error => {
						console.error("Error fetching ingredients: ",error)});
				} else {
					console.log("not here")
				}
			}, [incomingName]);
			
			// handle ingredient amount change
			const handleAmountChange = (e, ingredientName) => {
				const updatedIngredients = ingredients.map((ingredient) =>
					ingredient.ingredientName === ingredientName
					  ? { ...ingredient, amount: Number(e.target.value) }
					  : ingredient
				)
				setIngredients(updatedIngredients)
			}
			
			
			// validate price input as positive integer
			const validatePrice = (price) => {
				return /^[1-9]\d*$/.test(price);
			};
			
			const saveRecipe = async (e) => {
				e.preventDefault();
				setErrors({ general: "", name: "", price: "", ingredients: "" });
				
				// validate price
				if (!validatePrice(price)) {
					setErrors((prevErrors) => ({ ...prevErrors, price: "Price must be a positive integer." }));
					return;
				}
				
				// validate ingredient units
				for (const ingredient of ingredients) {
					if (!validatePrice(ingredient.amount)) {
					    setErrors((prevErrors) => ({ ...prevErrors, ingredients: "All ingredient units must be positive integers." }));
					    return;
					}
				}
				
				let updatedIngredients = [...ingredients];
				
				// add ingredient
				if (selectedAddIngredient) {
					if (!validatePrice(amount)) {
						setErrors((prevErrors) => ({ ...prevErrors, ingredients: "All ingredient units must be positive integers." }));
						return;
					}
					
					const ingredient = allIngredients.find((ing) => ing.name === selectedAddIngredient);
					updatedIngredients = [
						...updatedIngredients,
						{ ingredientName: ingredient.name, amount: Number(amount) }
					];
					
						
					setSelectedAddIngredient('');
					setAmount('');
				}
				
				
				// remove ingredient
				if (selectedRemoveIngredient) {
					if (updatedIngredients.length <= 1) {
						setErrors((prevErrors) => ({ ...prevErrors, ingredients: "Recipe must have at least one ingredient." }))
						return
					}
					updatedIngredients = updatedIngredients.filter(
						(ingredient) => ingredient.ingredientName !== selectedRemoveIngredient
					);
					setSelectedRemoveIngredient('');
				}
				
								
				save(updatedIngredients);
				
			}
			
			const save = async (updatedIngredients) => {
				

				const updatedRecipe = {
									id,
									name: incomingName,
									price: Number(price),
									ingredients: Object.fromEntries(updatedIngredients.map(({ ingredientName, amount }) => [ingredientName, amount]))
								};
								
								console.log(updatedRecipe);
								
								editRecipe(incomingName, updatedRecipe).then((response) => {
									console.log(response.data)
									navigator("/recipes")
								}).catch(error => {
									console.error(error);
									
								})
								
			}
		
	
	return (
	    <div className='container'>
			<div className='row'>
		    	<div className='card col-md-6 offset-md-3 offset-md-3'>
					<h2 className="text-center">Edit Recipe {incomingName}</h2>
					<div className="card-body">
						<form>
							
							<div className="form-group mb-2">
								<label className="form-label">Recipe Price</label>
								<input
									type="text"
									className="form-control"
									placeholder="Enter Recipe Price"
									name='price'
									value={price}
									onChange={(e) => setPrice(e.target.value)}
								>
								</input>
							</div>
							
							{/* current recipe ingredients */}
							<div className="form-group mb-2">
								<label className="form-label">Ingredients</label>
									<ul className="list-group">
								         {ingredients.map(({ ingredientName, amount }) => (
								              <li key={ingredientName} className="list-group-item d-flex justify-content-between">
											      <div>		      
								                      <span>{ingredientName} - </span>
													  <input
													      type="number"
														  className="form-control d-inline-block w-auto"
														  value={amount}
														  onChange={(e) => handleAmountChange(e, ingredientName)}
													  />
											  	  </div>
								              </li>
								         ))}
								    </ul>
							</div>
							
							{/* add ingredient dropdown */}
							<div className="form-group mb-2">
								<label className="form-label">Add Ingredient</label>
								<select
									className='form-control'
									value={selectedAddIngredient}
									onChange={(e) => setSelectedAddIngredient(e.target.value)}
									>
									<option value=''>Select Ingredient</option>
									{allIngredients.filter(ingredient => 
									      !ingredients.find(ing => ing.ingredientName === ingredient.name))
									    .map(ingredient => (
										<option key={ingredient.name} value={ingredient.name}>
										{ingredient.name}
										</option>
									))}
								</select>
								<input
									type='number'
									className='form-control mt-2'
									placeholder='Enter Amount'
									value={amount}
									onChange={(e) => setAmount(e.target.value)}
								/>
								
							</div>	
													
							{/* remove ingredient dropdown */}
							<div className='form-group mb-2'>
								<label className='form-label'>Remove Ingredient</label>
								<select
									className='form-control'
									value={selectedRemoveIngredient}
									onChange={(e) => setSelectedRemoveIngredient(e.target.value)}
								>
									<option value=''>Select Ingredient</option>
									{ingredients.map(({ ingredientName }) => (
										<option key={ingredientName} value={ingredientName}>
											{ingredientName}
										</option>
									))}
								</select>
								
							</div>
							
							{/* submit button */}
							<button className="btn btn-success" onClick={(e) => saveRecipe(e)}>Submit</button>
							
							{(errors.general || errors.price || errors.ingredients) && (
							  <div className="text-danger mb-2">
							    {errors.general && <div>{errors.general}</div>}
							    {errors.price && <div>{errors.price}</div>}
							    {errors.ingredients && <div>{errors.ingredients}</div>}
							  </div>
							)}

						</form>
					</div>
				</div>
			</div>	
		</div>
	  )
}

export default EditRecipeComponent