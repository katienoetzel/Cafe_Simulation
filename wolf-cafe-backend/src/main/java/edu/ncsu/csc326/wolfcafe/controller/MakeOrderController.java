package edu.ncsu.csc326.wolfcafe.controller;

import java.util.List;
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
    // @PreAuthorize ( "hasRole('STAFF')" )
    @PutMapping ( "{id}" )
    public ResponseEntity<Double> fulfillOrder ( @PathVariable ( "id" ) final Long id ) {
        final Optional<Order> o = orderRepo.findById( id );
        if ( !o.isPresent() ) {
            System.out.println( "No order exists with id: " + id );
            return new ResponseEntity<>( HttpStatus.BAD_REQUEST );
        }
        final OrderDto order = OrderMapper.mapToOrderDto( o.get() );
        System.out.println( "The order payment: " + order.getPayment() );
        if ( order.getCompleted() ) { // order is already complete
            System.out.println( "The requested order is already complete." );

            return new ResponseEntity<>( HttpStatus.BAD_REQUEST );
        }

        double change;
        try {
            change = fulfillOrder( order );
        }
        catch ( final IllegalArgumentException e ) {
            order.setChange( order.getPayment() );
            order.setCompleted( true );
            System.out.println( e.getMessage() );
            orderRepo.save( OrderMapper.mapToOrder( order ) );
            return new ResponseEntity<>( order.getPayment(), HttpStatus.BAD_REQUEST );
        }
        order.setCompleted( true );
        order.setChange( change );
        orderRepo.save( OrderMapper.mapToOrder( order ) );
        System.out.println( "The order was successful change: " + order.getChange() );

        System.out.println( "The order was successful payment: " + order.getPayment() );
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
    private double fulfillOrder ( final OrderDto order ) {

        final InventoryDto inventoryDto = inventoryService.getInventory();
        final double change = makeOrderService.fulfillOrder( inventoryDto, order );
        return change;

    }

    /**
     * REST API method to provide GET access to all recipes in the system
     *
     * @return JSON representation of all recipes
     */
    // @PreAuthorize ( "hasRole('STAFF')" )
    @GetMapping
    public List<OrderDto> getOrders () {
        return makeOrderService.getAllOrders();
    }

    /**
     * Submits an order, adds it to the order repository so a staff member can
     * retrieve it.
     *
     * @param order
     *            order to be submitted
     * @return the order that was created and submitted.
     */
    @PreAuthorize ( "hasRole('CUSTOMER')" )
    @PostMapping
    public ResponseEntity<OrderDto> submitOrder ( @RequestBody final Order order ) {
        System.out.println( "Saving order" );
        final Order savedOrder = orderRepo.save( order );
        return ResponseEntity.ok( OrderMapper.mapToOrderDto( savedOrder ) );
    }

    /**
     * Pickup an order
     *
     * @param id
     *            order to pickup
     * @return Message of the order's change, or error message if order not
     *         complete/doesn't exist.
     */
    @PreAuthorize ( "hasRole('CUSTOMER')" )
    @GetMapping ( "{id}" )
    public ResponseEntity<Double> pickupOrder ( @PathVariable ( "id" ) final Long id ) {
        final OrderDto orderDto;
        try {
            orderDto = makeOrderService.pickupOrder( id );

        }
        catch ( final IllegalArgumentException e ) { // order with this id
                                                     // doesn't exist
            return new ResponseEntity<>( -1.0, HttpStatus.NOT_FOUND );
        }
        if ( !orderDto.getCompleted() ) {
            return new ResponseEntity<>( -1.0, HttpStatus.BAD_REQUEST );
        }
        else if ( orderDto.getChange().equals( orderDto.getPayment() ) ) {
            // orderRepo.deleteById( id );
            return new ResponseEntity<>( orderDto.getChange(), HttpStatus.PAYMENT_REQUIRED );
        }
        //
        // orderRepo.deleteById( id );
        return ResponseEntity.ok( orderDto.getChange() );
    }

}
