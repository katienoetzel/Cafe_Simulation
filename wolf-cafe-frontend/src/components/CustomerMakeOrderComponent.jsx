import React, { useEffect, useState } from 'react';
import { listRecipes } from '../services/RecipesService';
import { submitOrder, pickupOrder } from '../services/MakeOrderService';
import { getAllItems } from '../services/ItemService';

const CustomerMakeOrderComponent = () => {
    const [products, setProducts] = useState([]); // Combined items and recipes
    const [selectedProduct, setSelectedProduct] = useState(null);
    const [quantity, setQuantity] = useState(1);
    const [orderItems, setOrderItems] = useState([]);
    const [amtPaid, setAmtPaid] = useState(0);
    const [change, setChange] = useState(0);
    const [errors, setErrors] = useState({ general: "" });
    const [orderTotal, setOrderTotal] = useState(0);

    useEffect(() => {
        fetchProducts();
    }, []);

    async function fetchProducts() {
        try {
            const [recipesResponse, itemsResponse] = await Promise.all([
                listRecipes(),
                getAllItems()
            ]);
            
            // Combine recipes and items into a single products array
            const combinedProducts = [
                ...recipesResponse.data.map(r => ({ ...r, type: 'recipe' })),
                ...itemsResponse.data.map(i => ({ ...i, type: 'item' }))
            ];
            
            setProducts(combinedProducts);
        } catch (error) {
            console.error("Error fetching products:", error);
            setErrors({ general: "Failed to load products" });
        }
    }

    function addToOrder() {
        if (!selectedProduct || quantity < 1) return;

        const existingItemIndex = orderItems.findIndex(
            item => item.product.id === selectedProduct.id
        );

        if (existingItemIndex >= 0) {
            // Update quantity if product already in order
            const updatedItems = [...orderItems];
            updatedItems[existingItemIndex].quantity += quantity;
            setOrderItems(updatedItems);
        } else {
            // Add new product to order
            setOrderItems([...orderItems, {
                product: selectedProduct,
                quantity: quantity
            }]);
        }

        // Reset selection
        setSelectedProduct(null);
        setQuantity(1);
        updateOrderTotal();
    }

    function removeFromOrder(index) {
        const updatedItems = [...orderItems];
        updatedItems.splice(index, 1);
        setOrderItems(updatedItems);
        updateOrderTotal();
    }

    function updateOrderTotal() {
        const total = orderItems.reduce((sum, item) => {
            return sum + (item.product.price * item.quantity);
        }, 0);
        setOrderTotal(total);
    }

    function validateForm() {
        let valid = true;
        const errorsCopy = { ...errors };

        if (amtPaid < orderTotal) {
            errorsCopy.general = "Amount paid must be at least the order total.";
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
            // Prepare order object
            const order = {
                orderItems: orderItems.map(item => ({
                    productId: item.product.id,
                    productType: item.product.type,
                    quantity: item.quantity
                })),
                amountPaid: amtPaid
            };

            const response = await submitOrder(order);
            setChange(response.data.change);
            setOrderItems([]);
            setOrderTotal(0);
            setAmtPaid(0);
            setErrors({ general: "" });
            
            // Optionally show success message
            alert("Order submitted successfully!");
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

    function getGeneralErrors() {
        if (errors.general) {
            return <div className="p-3 mb-2 bg-danger text-white">{errors.general}</div>;
        }
        return null;
    }

    return (
        <div className="container">
            <h2 className="text-center">Create Your Order</h2>
            {getGeneralErrors()}
            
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
                            <tfoot>
                                <tr>
                                    <th colSpan="3">Total</th>
                                    <th>${orderTotal.toFixed(2)}</th>
                                    <th></th>
                                </tr>
                            </tfoot>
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
                    <div className="row">
                        <div className="col-md-6">
                            <div className="form-group mb-2">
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
                            <div className="form-group mb-2">
                                <label className="form-label">Amount Paid</label>
                                <input
                                    type="number"
                                    min="0"
                                    step="0.01"
                                    className={`form-control ${errors.general ? "is-invalid" : ""}`}
                                    value={amtPaid}
                                    onChange={(e) => setAmtPaid(parseFloat(e.target.value) || 0)}
                                />
                            </div>
                        </div>
                    </div>
                    <div className="row">
                        <div className="col-md-6">
                            <div className="form-group mb-2">
                                <label className="form-label">Change Due</label>
                                <input
                                    type="text"
                                    className="form-control"
                                    value={`$${change.toFixed(2)}`}
                                    readOnly
                                />
                            </div>
                        </div>
                        <div className="col-md-6 d-flex align-items-end">
                            <button
                                className="btn btn-success"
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