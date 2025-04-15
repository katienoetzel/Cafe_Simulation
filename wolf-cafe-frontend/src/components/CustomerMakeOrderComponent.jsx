import React, { useEffect, useState } from 'react';
import { listRecipes } from '../services/RecipesService';
import { submitOrder } from '../services/MakeOrderService';
import { getAllItems } from '../services/ItemService';
import { getTax } from '../services/TaxService';
import { useNavigate } from 'react-router-dom';

const CustomerMakeOrderComponent = () => {
    const navigate = useNavigate();
    const [products, setProducts] = useState([]);
    const [selectedProduct, setSelectedProduct] = useState(null);
    const [quantity, setQuantity] = useState(1);
    const [orderItems, setOrderItems] = useState([]);
    const [amtPaid, setAmtPaid] = useState(0);
    const [errors, setErrors] = useState({ general: "" });
    const [orderTotal, setOrderTotal] = useState(0);
    const [subtotal, setSubtotal] = useState(0);
    const [tipPercentage, setTipPercentage] = useState(15);
    const [customTip, setCustomTip] = useState('');
    const [isCustomTip, setIsCustomTip] = useState(false);
    const [taxRate, setTaxRate] = useState(0);

    useEffect(() => {
        fetchProducts();
        fetchTaxRate();
    }, []);

    useEffect(() => {
        calculateSubtotal();
    }, [orderItems]);

    useEffect(() => {
        updateOrderTotal();
    }, [subtotal, tipPercentage, customTip, taxRate]);

    async function fetchTaxRate() {
        try {
            const response = await getTax();
			
            setTaxRate(response.rate || 0);
        } catch (error) {
            console.error("Error fetching tax rate:", error);
            setErrors({ general: "Failed to load tax rate" });
        }
    }

    async function fetchProducts() {
        try {
            const [recipesResponse, itemsResponse] = await Promise.all([
                listRecipes(),
                getAllItems()
            ]);
            
            const combinedProducts = [
                ...recipesResponse.data.map(r => ({ 
                    ...r, 
                    type: 'recipe'
                })),
                ...itemsResponse.data.map(i => ({ 
                    ...i, 
                    type: 'item'
                }))
            ];
            
            setProducts(combinedProducts);
        } catch (error) {
            console.error("Error fetching products:", error);
            setErrors({ general: "Failed to load products" });
        }
    }

    function calculateSubtotal() {
        const total = orderItems.reduce((sum, item) => {
            return sum + (item.product.price * item.quantity);
        }, 0);
        setSubtotal(total);
    }

    function addToOrder() {
        if (!selectedProduct || quantity < 1) return;

        const existingItemIndex = orderItems.findIndex(
            item => item.product.id === selectedProduct.id
        );

        if (existingItemIndex >= 0) {
            const updatedItems = [...orderItems];
            updatedItems[existingItemIndex].quantity += quantity;
            setOrderItems(updatedItems);
        } else {
            setOrderItems([...orderItems, {
                product: selectedProduct,
                quantity: quantity
            }]);
        }

        setSelectedProduct(null);
        setQuantity(1);
    }

    function removeFromOrder(index) {
        const updatedItems = [...orderItems];
        updatedItems.splice(index, 1);
        setOrderItems(updatedItems);
    }

    function updateOrderTotal() {
        const taxAmount = subtotal * (taxRate / 100);
        
        let tipAmount = 0;
        if (isCustomTip) {
            tipAmount = parseFloat(customTip) || 0;
        } else {
            tipAmount = subtotal * (tipPercentage / 100);
        }

        setOrderTotal(subtotal + taxAmount + tipAmount);
    }

    function validateForm() {
        let valid = true;
        const errorsCopy = { ...errors };

        if (amtPaid < orderTotal) {
            errorsCopy.general = `Amount paid must be at least $${orderTotal.toFixed(2)}.`;
            valid = false;
        } else if (amtPaid < 0) {
            errorsCopy.general = "Amount paid must be a positive number.";
            valid = false;
        }

        setErrors(errorsCopy);
        return valid;
    }

    async function submitCustomerOrder() {
        if (!validateForm()) return;
        if (orderItems.length === 0) {
            setErrors({ general: "Please add items to your order" });
            return;
        }

        try {
            // Calculate tip amount
            const tipAmount = isCustomTip 
                ? parseFloat(customTip) || 0
                : subtotal * (tipPercentage / 100);

            // Separate recipes and items
            const recipes = {};
            const items = {};

            orderItems.forEach(item => {
                if (item.product.type === 'recipe') {
                    recipes[item.product.name] = item.quantity;
                } else {
                    items[item.product.name] = item.quantity;
                }
            });

            // Create order DTO
            const order = {
                items: items,
                recipes: recipes,
                payment: Math.round(amtPaid * 100), // Convert to cents
                tipRate: isCustomTip ? 0 : tipPercentage / 100, // Store as decimal
                flatTip: isCustomTip ? parseFloat(customTip) || 0 : 0
            };

            const response = await submitOrder(order);
            navigate(`/makeorder/${response.id}`);
        } catch (error) {
            console.error(error);
            const errorsCopy = { ...errors };
            if (error.response?.status === 409) {
                errorsCopy.general = "Insufficient funds to pay.";
            } else if (error.response?.status === 400) {
                errorsCopy.general = "Insufficient inventory.";
            } else {
                errorsCopy.general = "Failed to submit order. Please try again.";
            }
            setErrors(errorsCopy);
        }
    }

    function handleTipChange(e) {
        if (e.target.value === 'custom') {
            setIsCustomTip(true);
        } else {
            setIsCustomTip(false);
            setTipPercentage(parseInt(e.target.value));
        }
    }

    return (
        <div className="container">
            <h2 className="text-center">Create Your Order</h2>
            {errors.general && (
                <div className="alert alert-danger">{errors.general}</div>
            )}
            
            {/* Current Order Summary */}
            <div className="card mb-4">
                <div className="card-header">
                    <h4>Your Order</h4>
                </div>
                <div className="card-body">
                    {orderItems.length === 0 ? (
                        <p>No items in order yet</p>
                    ) : (
                        <table className="table">
                            <thead>
                                <tr>
                                    <th>Product</th>
                                    <th>Quantity</th>
                                    <th>Price</th>
                                    <th>Subtotal</th>
                                    <th>Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                {orderItems.map((item, index) => (
                                    <tr key={`${item.product.id}-${index}`}>
                                        <td>{item.product.name}</td>
                                        <td>{item.quantity}</td>
                                        <td>${item.product.price.toFixed(2)}</td>
                                        <td>${(item.product.price * item.quantity).toFixed(2)}</td>
                                        <td>
                                            <button 
                                                className="btn btn-danger btn-sm"
                                                onClick={() => removeFromOrder(index)}
                                            >
                                                Remove
                                            </button>
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    )}
                </div>
            </div>

            {/* Product Selection */}
            <div className="card mb-4">
                <div className="card-header">
                    <h4>Add Products</h4>
                </div>
                <div className="card-body">
                    <div className="row">
                        <div className="col-md-6">
                            <div className="form-group mb-2">
                                <label className="form-label">Select Product</label>
                                <select
                                    className="form-control"
                                    value={selectedProduct?.id || ''}
                                    onChange={(e) => {
                                        const productId = e.target.value;
                                        const product = products.find(p => p.id == productId);
                                        setSelectedProduct(product || null);
                                    }}
                                >
                                    <option value="">-- Select a product --</option>
                                    {products.map(product => (
                                        <option key={`${product.type}-${product.id}`} value={product.id}>
                                            {product.name} (${product.price.toFixed(2)}) - {product.type}
                                        </option>
                                    ))}
                                </select>
                            </div>
                        </div>
                        <div className="col-md-4">
                            <div className="form-group mb-2">
                                <label className="form-label">Quantity</label>
                                <input
                                    type="number"
                                    min="1"
                                    className="form-control"
                                    value={quantity}
                                    onChange={(e) => setQuantity(parseInt(e.target.value) || 1)}
                                />
                            </div>
                        </div>
                        <div className="col-md-2 d-flex align-items-end">
                            <button 
                                className="btn btn-primary"
                                onClick={addToOrder}
                                disabled={!selectedProduct}
                            >
                                Add to Order
                            </button>
                        </div>
                    </div>
                </div>
            </div>

            {/* Payment Section */}
            <div className="card">
                <div className="card-header">
                    <h4>Payment</h4>
                </div>
                <div className="card-body">
                    <div className="row mb-3">
                        <div className="col-md-6">
                            <div className="form-group">
                                <label className="form-label">Subtotal</label>
                                <input
                                    type="text"
                                    className="form-control"
                                    value={`$${subtotal.toFixed(2)}`}
                                    readOnly
                                />
                            </div>
                        </div>
                        <div className="col-md-6">
                            <div className="form-group">
                                <label className="form-label">Tax ({taxRate}%)</label>
                                <input
                                    type="text"
                                    className="form-control"
                                    value={`$${(subtotal * (taxRate / 100)).toFixed(2)}`}
                                    readOnly
                                />
                            </div>
                        </div>
                    </div>
                    <div className="row mb-3">
                        <div className="col-md-6">
                            <div className="form-group">
                                <label className="form-label">Tip</label>
                                <select
                                    className="form-control"
                                    value={isCustomTip ? 'custom' : tipPercentage}
                                    onChange={handleTipChange}
                                >
                                    <option value="15">15%</option>
                                    <option value="20">20%</option>
                                    <option value="25">25%</option>
                                    <option value="custom">Custom Amount</option>
                                </select>
                                {isCustomTip && (
                                    <input
                                        type="number"
                                        min="0"
                                        step="0.01"
                                        className="form-control mt-2"
                                        placeholder="Enter tip amount"
                                        value={customTip}
                                        onChange={(e) => setCustomTip(e.target.value)}
                                    />
                                )}
                            </div>
                        </div>
                        <div className="col-md-6">
                            <div className="form-group">
                                <label className="form-label">Tip Amount</label>
                                <input
                                    type="text"
                                    className="form-control"
                                    value={`$${(isCustomTip ? parseFloat(customTip) || 0 : subtotal * (tipPercentage / 100)).toFixed(2)}`}
                                    readOnly
                                />
                            </div>
                        </div>
                    </div>
                    <div className="row mb-3">
                        <div className="col-md-6">
                            <div className="form-group">
                                <label className="form-label">Order Total</label>
                                <input
                                    type="text"
                                    className="form-control"
                                    value={`$${orderTotal.toFixed(2)}`}
                                    readOnly
                                />
                            </div>
                        </div>
                        <div className="col-md-6">
                            <div className="form-group">
                                <label className="form-label">Amount Paid</label>
                                <input
                                    type="number"
                                    min={orderTotal}
                                    step="0.01"
                                    className={`form-control ${errors.general ? "is-invalid" : ""}`}
                                    value={amtPaid}
                                    onChange={(e) => setAmtPaid(parseFloat(e.target.value) || 0)}
                                />
                            </div>
                        </div>
                    </div>
                    <div className="row mb-3">
                        <div className="col-md-6">
                            <div className="form-group">
                                <label className="form-label">Change</label>
                                <input
                                    type="text"
                                    className="form-control"
                                    value={`$${Math.max(0, amtPaid - orderTotal).toFixed(2)}`}
                                    readOnly
                                />
                            </div>
                        </div>
                    </div>
                    <div className="row">
                        <div className="col-md-12">
                            <button
                                className="btn btn-success btn-block"
                                onClick={submitCustomerOrder}
                                disabled={orderItems.length === 0}
                            >
                                Submit Order
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default CustomerMakeOrderComponent;