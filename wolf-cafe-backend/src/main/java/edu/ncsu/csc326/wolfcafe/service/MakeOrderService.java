package edu.ncsu.csc326.wolfcafe.service;

import java.util.List;

import edu.ncsu.csc326.wolfcafe.dto.InventoryDto;
import edu.ncsu.csc326.wolfcafe.dto.OrderDto;

/**
 * Interface defining the make order behaviors.
 */
public interface MakeOrderService {

    /**
     * Removes the ingredients used to make the specified order. Assumes that
     * the user has checked that there are enough ingredients to make
     *
     * @param inventoryDto
     *            current inventory
     * @param orderDto
     *            order to make
     * @return updated inventory
     */
    double fulfillOrder ( InventoryDto inventoryDto, OrderDto orderDto );

    /**
     * Customer can pick up their order.
     *
     * @param orderId
     *            id of order
     * @return the order to pickup
     * @throws IllegalArgumentException
     *             if order with id does not exist
     */
    OrderDto pickupOrder ( Long orderId );

	/**
	 * Returns a list of all the orders
	 *
	 * @return all the orders
	 */
	List<OrderDto> getAllOrders();

}
