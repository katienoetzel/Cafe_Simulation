
import React, { useEffect, useState } from 'react';
import { listOrders } from '../services/MakeOrderService';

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
			
			// Filter to only show complete orders
			const completeOrders = response.filter(order => order.completed);
			setOrders(completeOrders);
        } catch (err) {
            console.error("Error fetching orders:", err);
            if (err.response?.status === 401) {
                setError('Authentication error: You need to be logged in as staff to view order history');
            } else {
                setError('Failed to fetch orders. Please try again later.');
            }
        } finally {
            setLoading(false);
        }
    };

    // Format currency value
    const formatCurrency = (value) => {
        if (value === null || value === undefined) return '$0.00';
        // Convert from cents to dollars if needed
        //const dollars = value > 100 ? value /  : value;
        return `$${value.toFixed(2)}`;
    };
	
	const getProfit = (order) => {
		if (isNaN(order.returnedChange)) {
			return "Order Unsuccessful";
		}
		return formatCurrency(order.payment - order.returnedChange)
	};

    return (
        <div className="container mt-4">
            <h2 className="text-center mb-4">Order History</h2>
            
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
                    No order history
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
                                <th>Money Received</th>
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
                                            (order.tipRate ? `${(order.tipRate).toFixed(0)}%` : 'None')}
                                    </td>
									<td>
										{getProfit(order)}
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

