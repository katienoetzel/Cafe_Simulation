package edu.ncsu.csc326.wolfcafe.service;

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
    boolean makeOrder ( InventoryDto inventoryDto, OrderDto orderDto );

}
