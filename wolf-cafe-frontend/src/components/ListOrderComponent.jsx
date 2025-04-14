
import React, { useEffect, useState } from 'react';
import { listOrders, fulfillOrder } from '../services/MakeOrderService';

const StaffOrderFulfillment = () => {
    const [orders, setOrders] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');
    const [successMessage, setSuccessMessage] = useState('');

    useEffect(() => {
        fetchOrders();
        
        // Set up a polling interval to refresh orders every 30 seconds
        const intervalId = setInterval(fetchOrders, 30000);
        
        // Clean up interval on component unmount
        return () => clearInterval(intervalId);
    }, []);

    const fetchOrders = async () => {
        try {
            setLoading(true);
            setError('');
            const response = await listOrders();
            
            // Filter to only show incomplete orders
            const incompleteOrders = response.filter(order => !order.completed);
            setOrders(incompleteOrders);
        } catch (err) {
            console.error("Error fetching orders:", err);
            if (err.response?.status === 401) {
                setError('Authentication error: You need to be logged in as staff to view orders');
            } else {
                setError('Failed to fetch orders. Please try again later.');
            }
        } finally {
            setLoading(false);
        }
    };

    const handleFulfill = async (orderId) => {
        if (window.confirm('Are you sure you want to fulfill this order?')) {
            try {
                setLoading(true);
                setError('');
                setSuccessMessage('');
                
                // The backend expects a PUT request with no body
                // as per the MakeOrderController implementation
                const change = await fulfillOrder(orderId);
                
                setSuccessMessage(`Order #${orderId} fulfilled successfully! Change amount: $${change.toFixed(2)}`);
                
                // Refresh the orders list to remove the fulfilled order
                fetchOrders();
            } catch (err) {
                console.error("Error fulfilling order:", err);
                if (err.response?.status === 401) {
                    setError('Authentication error: You need to be logged in as staff to fulfill orders');
                } else if (err.response?.status === 400) {
                    setError('Unable to fulfill order: The order may already be completed or not found');
                } else {
                    setError('Failed to fulfill order. Please try again later.');
                }
            } finally {
                setLoading(false);
            }
        }
    };

    // Format currency value
    const formatCurrency = (value) => {
        if (value === null || value === undefined) return '$0.00';
        // Convert from cents to dollars if needed
        const dollars = value > 100 ? value / 100 : value;
        return `$${dollars.toFixed(2)}`;
    };

    return (
        <div className="container mt-4">
            <h2 className="text-center mb-4">Pending Orders</h2>
            
            {error && (
                <div className="alert alert-danger" role="alert">
                    {error}
                </div>
            )}
            
            {successMessage && (
                <div className="alert alert-success" role="alert">
                    {successMessage}
                </div>
            )}

            <div className="mb-3">
                <button 
                    className="btn btn-primary" 
                    onClick={fetchOrders} 
                    disabled={loading}
                >
                    {loading ? 'Loading...' : 'Refresh Orders'}
                </button>
            </div>

            {orders.length === 0 ? (
                <div className="alert alert-info">
                    No pending orders available
                </div>
            ) : (
                <div className="table-responsive">
                    <table className="table table-striped table-bordered">
                        <thead className="table-dark">
                            <tr>
                                <th>Order ID</th>
                                <th>Items</th>
                                <th>Recipes</th>
                                <th>Payment</th>
                                <th>Tip</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            {orders.map(order => (
                                <tr key={order.id}>
                                    <td>{order.id}</td>
                                    <td>
                                        {order.items && Object.keys(order.items).length > 0 ? (
                                            <ul className="list-unstyled mb-0">
                                                {Object.entries(order.items).map(([name, qty]) => (
                                                    <li key={`item-${name}`}>{name} (×{qty})</li>
                                                ))}
                                            </ul>
                                        ) : (
                                            <span className="text-muted">No items</span>
                                        )}
                                    </td>
                                    <td>
                                        {order.recipes && Object.keys(order.recipes).length > 0 ? (
                                            <ul className="list-unstyled mb-0">
                                                {Object.entries(order.recipes).map(([name, qty]) => (
                                                    <li key={`recipe-${name}`}>{name} (×{qty})</li>
                                                ))}
                                            </ul>
                                        ) : (
                                            <span className="text-muted">No recipes</span>
                                        )}
                                    </td>
                                    <td>{formatCurrency(order.payment)}</td>
                                    <td>
                                        {order.flatTip > 0 ? 
                                            formatCurrency(order.flatTip) : 
                                            (order.tipRate ? `${(order.tipRate * 100).toFixed(0)}%` : 'None')}
                                    </td>
                                    <td>
                                        <button
                                            className="btn btn-success"
                                            onClick={() => handleFulfill(order.id)}
                                            disabled={loading}
                                        >
                                            Fulfill Order
                                        </button>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            )}
        </div>
    );
};

export default StaffOrderFulfillment;

