package edu.ncsu.csc326.wolfcafe.mapper;

import edu.ncsu.csc326.wolfcafe.dto.OrderDto;
import edu.ncsu.csc326.wolfcafe.entity.Order;

/**
 * Converts between OrderDto and Order entity
 */
public class OrderMapper {

    /**
     * Converts a Order entity to OrderDto
     *
     * @param Order
     *            Order to convert
     * @return OrderDto object
     */
    public static OrderDto mapToOrderDto ( final Order order ) {
        final OrderDto r = new OrderDto( order.getId(), order.getItems(), order.getRecipes(), order.getPayment() );

        return r;
    }

    /**
     * Converts a OrderDto object to a Order entity.
     *
     * @param OrderDto
     *            OrderDto to convert
     * @return Order entity
     */
    public static Order mapToOrder ( final OrderDto orderDto ) {
        final Order r = new Order( orderDto.getId(), orderDto.getItems(), orderDto.getRecipes(),
                orderDto.getPayment() );

        return r;
    }

}
