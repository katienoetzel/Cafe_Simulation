package edu.ncsu.csc326.wolfcafe.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.ncsu.csc326.wolfcafe.dto.InventoryDto;
import edu.ncsu.csc326.wolfcafe.dto.OrderDto;
import edu.ncsu.csc326.wolfcafe.entity.Order;
import edu.ncsu.csc326.wolfcafe.mapper.OrderMapper;
import edu.ncsu.csc326.wolfcafe.repository.OrderRepository;
import edu.ncsu.csc326.wolfcafe.service.InventoryService;
import edu.ncsu.csc326.wolfcafe.service.MakeOrderService;
import edu.ncsu.csc326.wolfcafe.service.RecipeService;

/**
 * MakeRecipeController provides the endpoint for making a recipe.
 */
@CrossOrigin ( "*" )
@RestController
@RequestMapping ( "/api/makeOrder" )
public class MakeOrderController {

    /** Connection to InventoryService */
    @Autowired
    private InventoryService inventoryService;

    /** Connection to RecipeService */
    @Autowired
    private RecipeService    recipeService;

    /** Connection to MakeOrderService */
    @Autowired
    private MakeOrderService makeOrderService;

    /** The order repoistory */
    @Autowired
    private OrderRepository  orderRepo;

    /**
     * REST API method to make coffee by completing a POST request with the ID
     * of the recipe as the path variable and the amount that has been paid as
     * the body of the response
     *
     * @param name
     *            recipe name
     * @param amtPaid
     *            amount paid
     * @return The change the customer is due if successful
     */
    @PreAuthorize ( "hasRole('STAFF')" )
    @PutMapping ( "{id}" )
    public ResponseEntity<Integer> fulfillOrder ( @PathVariable ( "id" ) final Long id ) {
        final Optional<Order> o = orderRepo.findById( id );
        if ( !o.isPresent() ) {
            return new ResponseEntity<>( HttpStatus.BAD_REQUEST );
        }
        final OrderDto order = OrderMapper.mapToOrderDto( o.get() );
        if ( order.getCompleted() ) { // order is already complete
            return new ResponseEntity<>( HttpStatus.BAD_REQUEST );
        }
        final int change = fulfillOrder( order );
        order.setCompleted( true );
        if ( change == order.getPayment() ) {
            /*
             * if ( amtPaid < orderPrice) { return new ResponseEntity<>(
             * amtPaid, HttpStatus.CONFLICT ); } else { return new
             * ResponseEntity<>( amtPaid, HttpStatus.BAD_REQUEST ); }
             */
            order.setChange( -1 ); // order failed
            return new ResponseEntity<>( order.getPayment(), HttpStatus.BAD_REQUEST );
        }

        order.setChange( change );
        orderRepo.save( OrderMapper.mapToOrder( order ) );
        return ResponseEntity.ok( change );
    }

    /**
     * Helper method to make coffee
     *
     * @param toPurchase
     *            recipe that we want to make
     * @param amtPaid
     *            money that the user has given the machine
     * @return change if there was enough money to make the coffee, throws
     *         exceptions if not
     */
    private int fulfillOrder ( final OrderDto order ) {

        final InventoryDto inventoryDto = inventoryService.getInventory();
        final int change = makeOrderService.fulfillOrder( inventoryDto, order );
        return change >= 0 ? change : order.getPayment();

    }

    @PreAuthorize ( "hasRole('CUSTOMER')" )
    @PostMapping ( "/" )
    public ResponseEntity<OrderDto> submitOrder ( @RequestBody final Order order ) {
        final Order savedOrder = orderRepo.save( order );
        return ResponseEntity.ok( OrderMapper.mapToOrderDto( savedOrder ) );
    }

    @PreAuthorize ( "hasRole('CUSTOMER')" )
    @GetMapping ( "/{id}" )
    public ResponseEntity<String> pickupOrder ( @PathVariable ( "id" ) final Long id ) {
        try {
            final OrderDto orderDto = makeOrderService.pickupOrder( id );
            if ( !orderDto.getCompleted() ) {
                return new ResponseEntity( "Your order has not yet been completed.", HttpStatus.BAD_REQUEST );
            }
            else if ( orderDto.getChange() < 0 ) {
                return new ResponseEntity(
                        "Your order was not successful because of insufficient payment or inventory.",
                        HttpStatus.BAD_REQUEST );
            }
            // TODO: remove the order from the OrderRepository?
            return ResponseEntity.ok( "Your order was completed! Your change: " + orderDto.getChange() );
        }
        catch ( final IllegalArgumentException e ) { // order with this id
                                                     // doesn't exist
            return new ResponseEntity<>( "The order with the request id does not exist.", HttpStatus.NOT_FOUND );
        }
    }

}
