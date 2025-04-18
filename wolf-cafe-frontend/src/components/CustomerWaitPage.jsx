import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { pickupOrder } from '../services/MakeOrderService';

const CustomerWaitingPage = () => {
    const { id } = useParams();
    const navigate = useNavigate();
    const [status, setStatus] = useState({
        state: 'loading', // 'loading' | 'ready' | 'not-ready' | 'invalid'
        message: 'Checking order status...',
        change: null
    });
    const [time, setTime] = useState(0);
	const [buttonMessage, setButtonMessage] =  useState("Return Home");

    useEffect(() => {
        if (!id) {
            setStatus({
                state: 'invalid',
                message: 'No order number provided',
                change: null
            });
            return;
        }

        let interval;
        const checkStatus = async () => {
            try {
                const response = await pickupOrder(id);
                
                // Order is ready
				console.log("Response dat:", response);
				console.log(response.status);
                if (response >= 0) {
					console.log("valid");
                    setStatus({
                        state: 'ready',
                        message: 'Your order is ready!',
						change: response
                    });
					setButtonMessage("Pickup Order")
                    clearInterval(interval);
                }
            } catch (err) {
                // Order exists but isn't ready yet
                if (err.response?.status === 400) {
                    setStatus({
                        state: 'not-ready',
                        message: 'Your order is still being prepared...',
                        change: null
                    });
                } 
                // Order doesn't exist
                else if (err.response?.status === 404) {
                    setStatus({
                        state: 'invalid',
                        message: 'Order not found - please check your order number',
                        change: null
                    });
                    clearInterval(interval);
                }
				else if (err.response?.status === 402) {
				                    setStatus({
				                        state: 'ready',
				                        message: 'Order could not be completed, please try again. ',
				                        change: err.response.data
				                    });
				                    clearInterval(interval);
				                }
                // Other errors
                else {
                    setStatus({
                        state: 'invalid',
                        message: 'Error checking order status',
                        change: null
                    });
                    console.error('Order check failed:', err);
                }
            }
        };

        interval = setInterval(() => {
            checkStatus();
            setTime(t => t + 5);
        }, 5000);

        checkStatus(); // Initial check

        return () => clearInterval(interval);
    }, [id]);

    // Format time display
    const formatTime = () => {
        const mins = Math.floor(time / 60);
        const secs = time % 60;
        return `${mins}m ${secs}s`;
    };

    // Render based on status state
    return (
        <div>
            <h2>Order #{id || 'N/A'}</h2>
            
            {status.state === 'ready' && (
                <>
                    <p>{status.message}</p>
                    {status.change !== null && (
                        <p>Your change: ${(status.change).toFixed(2)}</p>
                    )}
                </>
            )}

            {status.state === 'not-ready' && (
                <>
                    <p>{status.message}</p>
                    <p>Time waiting: {formatTime()}</p>
                    <p>Checking every 5 seconds...</p>
                </>
            )}

            {status.state === 'invalid' && (
                <p style={{ color: 'red' }}>{status.message}</p>
            )}

            <button onClick={() => navigate('/makeOrder')}>
                {buttonMessage}
            </button>
        </div>
    );
};

export default CustomerWaitingPage;