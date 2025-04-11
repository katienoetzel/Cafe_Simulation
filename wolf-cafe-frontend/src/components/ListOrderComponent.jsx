import React from 'react';

const ListOrderComponent = () => {
  const orders = [
    { id: 101, items: ['1x Espresso', '1x Almond Croissant'] },
    { id: 102, items: ['2x Cappuccino', '1x Banana Bread'] },
    { id: 103, items: ['1x Iced Latte', '1x Chocolate Chip Cookie'] },
  ];

  const handleFulfill = (orderId) => {
    console.log(`Fulfilled order: ${orderId}`);
  };

  return (
    <div style={{ textAlign: 'center' }}>
      <h1>Fulfill Order</h1>
      <table style={{ 
        borderCollapse: 'collapse',
        margin: '0 auto',
        border: '1px solid black'
      }}>
        <thead>
          <tr style={{ borderBottom: '1px solid black' }}>
            <th style={{ padding: '8px', borderRight: '1px solid black' }}>Order ID</th>
            <th style={{ padding: '8px', borderRight: '1px solid black' }}>Items</th>
            <th style={{ padding: '8px' }}>Actions</th>
          </tr>
        </thead>
        <tbody>
          {orders.map((order) => (
            <tr key={order.id} style={{ borderBottom: '1px solid black' }}>
              <td style={{ padding: '8px', borderRight: '1px solid black' }}>{order.id}</td>
              <td style={{ padding: '8px', borderRight: '1px solid black' }}>
                <div style={{ padding: '0', margin: '0' }}>
                  {order.items.map((item, index) => (
                    <div key={index}>{item}</div>
                  ))}
                </div>
              </td>
              <td style={{ padding: '8px' }}>
                <button onClick={() => handleFulfill(order.id)}>
                  Fulfill
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
};

export default ListOrderComponent;