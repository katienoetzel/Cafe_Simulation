import { useEffect, useState } from 'react'
import { getInventory, updateInventory } from '../services/InventoryService'

/** Creates the page for viewing and updating the inventory. */
const InventoryComponent = () => {
	
	//current inventory ingredients
	const [ingredients, setIngredients] = useState([])
	
	//error text
    const [errors, setErrors] = useState("")
	
	//success text
	const [successText, setSuccessText] = useState("")
	
	//modified inventory
	const[updatedIngredients, setUpdatedIngredients] = useState([] )
	
	//gets inventory data from api, sets ingredients and updated ingredients to initial inventory ingredients values
    useEffect(() => {
        getInventory().then((response) => {
			console.log(response.data)
			const ingredientsArray = Object.entries(response.data.ingredients).map(([name, amount]) => ({
				ingredientName: name,
				amount
			}))
			setIngredients(ingredientsArray)
			setUpdatedIngredients(ingredientsArray)
			console.log(ingredients)
        }).catch(error => {
            console.error(error)
        })
    }, [])
	
	//if an ingredient amount textbox is changed, changes the corresponding ingredient amount in updated ingredient
	const handleAmountChange = (newName, newAmount) => {
		
		const updateAmountIngredient = updatedIngredients.map((ingredient) =>
				ingredient.ingredientName === newName
					? { ...ingredient, amount: Number(newAmount) }
						: ingredient
					)
		setUpdatedIngredients(updateAmountIngredient)
	}
	
	//changes ingredients to match updatedIngredients and sends the updated inventory to the api
    function modifyInventory(e) {
        e.preventDefault()

        if (validateForm()) {
			setErrors("")
			setSuccessText("Inventory has been updated!")
			const inventory = {id:1, ingredients:Object.fromEntries(updatedIngredients.map(({ ingredientName, amount }) => [ingredientName, amount]))}
            console.log(inventory)

            updateInventory(inventory).then((response) => {
                console.log(response.data)
            }).catch(error => {
                console.error(error)
            })
        }
    }
	
	//checks if the amounted entered are valid, displays an error message if any are not
    function validateForm() {
        let valid = true
		
		const inventory = {id:1, updatedIngredients}
		console.log(inventory)
		for (const ingredient of updatedIngredients) {
			if (ingredient.amount < 0) {
				valid = false;
				setSuccessText("")
				setErrors("All ingredient amounts must be positive integers. Inventory was not updated." )
				return valid;
			}
		}
		setIngredients(updatedIngredients)
		

        return valid
    }


    return (
	    <div className="container">
	        <h2 className="text-center">Inventory</h2>
			{/* table for ingredients, current amount, and new amount textbox */}
	        <table className="table table-striped table-bordered">
	            <thead>
	                <tr>
	                    <th>Ingredient</th>
	                    <th>Amount</th>
	                    <th>New Amount</th>
	                </tr>
	            </thead>
	            <tbody>
	                {
						
	                    ingredients.map(({ ingredientName, amount }) => (
	                    <tr key={ingredientName}>
	                        <td>{ingredientName}</td>
							<td>{amount}</td>
	                        <td>
							    <input 
							       	type="number"
							        name="ingredientNewAmount"
									id="newAmount"
									defaultValue={amount}
						        	onChange={(e) => handleAmountChange(ingredientName, e.target.value)}
							     >
							     </input>
	                        </td>
	                    </tr>))
	                }
	            </tbody>
	        </table>
			{/* button to modify inventory */}
			<button className="btn btn-success" onClick={modifyInventory}>Update Inventory</button>
			{/* displays error message if there is one */}
	
				<div className="text-danger mb-2">
					{<div>{errors}</div>}
				</div>

				{/* displays success message if inventory was updated */}
				<div className="text-success mb-2">
					{<div>{successText}</div>}
				</div>
		
	    </div>
	)
}

export default InventoryComponent