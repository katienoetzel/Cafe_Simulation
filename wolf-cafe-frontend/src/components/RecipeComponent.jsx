import { useState } from 'react'
import { createRecipe } from '../services/RecipesService'
import { useNavigate } from 'react-router-dom'

/** Form to create a new recipe. */
const RecipeComponent = () => {

    const [name, setName] = useState("")
    const [price, setPrice] = useState("")
	
	const [ingredientName, setIngredientName] = useState("");
	const [amount, setAmount] = useState("");
	const [ingredientsList, setIngredientsList] = useState(	[ {ingredientName: "New Ingredient", amount: ""} ] );

    const navigator = useNavigate()
    const [errors, setErrors] = useState({
        general: "",
        name: "",
        price: "",
        ingredients: ""
    })
	
	const handleSelect = (event) => {
		setIngredientName("");
		setAmount("");
		if (event.target.value == "New Ingredient") {
			document.getElementById("name-input").hidden = false;
			return;
		}
		document.getElementById("name-input").hidden = true;
		setIngredientName(event.target.value);
		for (let i = 0; i < ingredientsList.length; i++) {
			if (ingredientsList[i].ingredientName == event.target.value) {
				setAmount(ingredientsList[i].amount);
				return;
			}
		}
	};
	
	const handleName = (event) => {
		setIngredientName(event.target.value);
	}
	
	
	const handleAmount = (event) => {
		setAmount(event.target.value);
	}
	
	const handleUpdateIngredient = (event) => {
		event.preventDefault();
		if (ingredientName == "" || amount == "" || parseInt(amount) != amount || parseInt(amount) < 1) {
			const errorsCopy = {... errors};
			errorsCopy.ingredients = "Invalid ingredient information."
			setErrors(errorsCopy);
			return;
		}
		const errorsCopy = {};
		setErrors(errorsCopy);
		for (let i = 0; i < ingredientsList.length; i++) {
			if (ingredientsList[i].ingredientName == ingredientName) {
				ingredientsList[i].amount = amount;
				setIngredientsList(ingredientsList);
				refreshSelect();
				return;
			}
		}
		ingredientsList.push({ingredientName: ingredientName, amount: amount});
		setIngredientsList(ingredientsList);
		refreshSelect();
	}
	
	const handleRemoveIngredient = (event) => {
		event.preventDefault();
		if (ingredientName != "") {
			const errorsCopy = {};
			setErrors(errorsCopy);
			for (let i = 0; i < ingredientsList.length; i++) {
				if (ingredientsList[i].ingredientName == ingredientName) {
					const newArray = ingredientsList.filter((item, index) => index !== i);
					setIngredientsList(newArray);
					refreshSelect();
					return;
				}
			}
		} else {
			const errorsCopy = {... errors};
			errorsCopy.ingredients = "Ingredient does not exist."
			setErrors(errorsCopy);
		}
	}
	
	function refreshSelect() {
		setAmount("");
		setIngredientName("");
		document.getElementById("select").selectedIndex = 0;
		document.getElementById("name-input").hidden = false;
	}

    function saveRecipe(e) {
        e.preventDefault();

        if (validateForm()) {
			let ingredientsFinal = new Map();
			for (let i = 1; i < ingredientsList.length; i++) {
				ingredientsFinal.set(ingredientsList[i].ingredientName, ingredientsList[i].amount);
			}
			let ingredients = Object.fromEntries(ingredientsFinal); 
            const recipe = {name, price, ingredients}
            console.log(recipe)

            createRecipe(recipe).then((response) => {
                console.log(response.data)
                navigator("/recipes")
            }).catch(error => {
                console.error(error)
                const errorsCopy = {... errors}
                if (error.response.status == 507) {
                    errorsCopy.general = "Recipe list is at capacity."
                } 
                if (error.response.status == 409) {
                    errorsCopy.general = "Duplicate recipe name."
                }
				if (error.response.status == 400) {
					errorsCopy.general = "Invalid recipe."
				}

                setErrors(errorsCopy)
            })
        }
    }

    function validateForm() {
        let valid = true
        
        const errorsCopy = {... errors}

        if (name.trim()) {
            errorsCopy.name = ""
        } else {
            errorsCopy.name = "Name is required."
            valid = false
        }
		if (parseInt(price) == price && parseInt(price) > 0) {
			errorsCopy.price = ""
		} else {
			errorsCopy.price = "Price must be a positive integer."
	        valid = false
		}
        

        setErrors(errorsCopy)

        return valid
    }

    function getGeneralErrors() {
        if (errors.general) {
            return <div className="p-3 mb-2 bg-danger text-white">{errors.general}</div>
        }
    }

    return (
        <div className="container">
            <br /><br />
            <div className="row">
                <div className="card col-md-6 offset-md-3">
                    <h2 className="text-center">Add Recipe</h2>

                    <div className="card-body">
                        { getGeneralErrors() }
                        <form>
                            <div className="form-group mb-2">
                                <label className="form-label">Recipe Name</label>
                                <input 
                                    type="text"
                                    name="recipeName"
                                    placeholder="Enter Recipe Name"
                                    value={name}
                                    onChange={(e) => setName(e.target.value)}
                                    className={`form-control ${errors.name ? "is-invalid":""}`}
                                >
                                </input>
                                {errors.name && <div className="invalid-feedback">{errors.name}</div>}
                            </div>

                            <div className="form-group mb-2">
                                <label className="form-label">Recipe Price</label>
                                <input 
                                    type="text"
                                    name="recipePrice"
                                    placeholder="Enter Recipe Price (as an integer)"
                                    value={price}
                                    onChange={(e) => setPrice(e.target.value)}
                                    className={`form-control ${errors.price ? "is-invalid":""}`}
                                >
                                </input>
								{errors.price && <div className="invalid-feedback">{errors.price}</div>}
                            </div>
							
							<div className="form-group mb-2">
							    <label className="form-label">Select Ingredient</label>
								<div>				
							    	<select id="select" amount={amount} onChange={handleSelect}>
										{ingredientsList.map((ingredient) => (
							 			<option amount={ingredient.amount}>{ingredient.ingredientName}</option>
							    		))}
							    	</select>
								</div>
							</div>
							
							<div className="form-group mb-2" id="name-input">
								<label className="form-label">Enter New Ingredient Name</label>
								<input 
									type="text"
									name="newIngredientName"
									placeholder="Enter Ingredient Name"
									value={ingredientName}
									onChange={handleName}
									className={`form-control ${errors.ingredients ? "is-invalid":""}`}
									>
								</input>
								{errors.ingredients && <div className="invalid-feedback">{errors.ingredients}</div>}
							</div>
														
							<div className="form-group mb-2">
								<label className="form-label">Enter Amount {ingredientName}</label>
								<input 
							        type="text"
							        name="ingredientAmount"
							        placeholder="Enter Ingredient Amount (as an integer)"
							        value={amount}
									onChange={handleAmount}
							        className={`form-control ${errors.ingredients ? "is-invalid":""}`}
							    >
								</input>
								{errors.ingredients && <div className="invalid-feedback">{errors.ingredients}</div>}
							</div>
							
							<div>
								<button className="btn btn-warning" onClick={handleUpdateIngredient}>Set Ingredient</button>
								<button className="btn btn-danger" onClick={handleRemoveIngredient}>Remove Ingredient</button>
							</div>
							
                            <button className="btn btn-success" onClick={(e) => saveRecipe(e)}>Submit</button>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    )

}

export default RecipeComponent