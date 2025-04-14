package edu.ncsu.csc326.wolfcafe.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import edu.ncsu.csc326.wolfcafe.dto.InventoryDto;
import edu.ncsu.csc326.wolfcafe.dto.OrderDto;
import edu.ncsu.csc326.wolfcafe.dto.RecipeDto;
import edu.ncsu.csc326.wolfcafe.entity.Inventory;
import edu.ncsu.csc326.wolfcafe.entity.Item;
import edu.ncsu.csc326.wolfcafe.entity.Order;
import edu.ncsu.csc326.wolfcafe.entity.Recipe;
import edu.ncsu.csc326.wolfcafe.entity.Tax;
import edu.ncsu.csc326.wolfcafe.exception.ResourceNotFoundException;
import edu.ncsu.csc326.wolfcafe.mapper.InventoryMapper;
import edu.ncsu.csc326.wolfcafe.mapper.OrderMapper;
import edu.ncsu.csc326.wolfcafe.mapper.RecipeMapper;
import edu.ncsu.csc326.wolfcafe.repository.InventoryRepository;
import edu.ncsu.csc326.wolfcafe.repository.ItemRepository;
import edu.ncsu.csc326.wolfcafe.repository.OrderRepository;
import edu.ncsu.csc326.wolfcafe.repository.RecipeRepository;
import edu.ncsu.csc326.wolfcafe.repository.TaxRepository;
import edu.ncsu.csc326.wolfcafe.service.MakeOrderService;

/**
 * Implementation of the MakeRecipeService interface.
 */
@Service
public class MakeOrderServiceImpl implements MakeOrderService {

    /** Connection to the repository to work with the DAO + database */
    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private RecipeRepository    recipeRepository;

    @Autowired
    private ItemRepository      itemRepository;

    @Autowired
    private OrderRepository     orderRepository;

    @Autowired
    private TaxRepository       taxRepository;

    /**
     * Customer can pick up their order.
     *
     * @param orderId
     *            id of order
     * @return the order to pickup
     * @throws IllegalArgumentException
     *             if order with id does not exist
     */
    @Override
    public OrderDto pickupOrder ( final Long orderId ) {
        final Optional<Order> o = orderRepository.findById( orderId );
        if ( !o.isPresent() ) {
            throw new IllegalArgumentException( "The order with the id does not exist." );

        }
        return OrderMapper.mapToOrderDto( o.get() );
    }

    /**
     * Removes the ingredients used to make the specified recipe. Assumes that
     * the user has checked that there are enough ingredients to make
     *
     * @param inventoryDto
     *            current inventory
     * @param recipeDto
     *            recipe to make
     * @return updated inventory
     * @throws IllegalArgumentException
     *             if payment is insufficient, order is invalid, or inventory
     *             insufficient.
     */
    @Override
    public double fulfillOrder ( final InventoryDto inventoryDto, final OrderDto orderDto ) {
        final List<Tax> tax = taxRepository.findAll();
        if ( tax.size() == 0 ) {
            throw new ResourceNotFoundException( "The tax rate has not yet been set." );
        }
        final double taxRate = tax.get( 0 ).getRate() / 100 + 1.0;
        System.out.printf( "The tax rate is %f\n", taxRate );

        final Inventory realInventory = InventoryMapper.mapToInventory( inventoryDto );
        final Inventory tempInventory = new Inventory( realInventory.getId(),
                new HashMap<>( realInventory.getIngredients() ) );

        final Order order = OrderMapper.mapToOrder( orderDto );
        double orderCost = 0;
        final double tipRate = order.getTipRate();
        final double flatTip = order.getFlatTip();

        // check through recipes
        final Map<String, Integer> recipes = order.getRecipes();
        for ( final Map.Entry<String, Integer> entry : recipes.entrySet() ) {
            final Optional<Recipe> r = recipeRepository.findByName( entry.getKey() );
            if ( !r.isPresent() ) {
                throw new IllegalArgumentException( "Order has recipe (" + entry.getKey() + ") that cannot be found." );
            }
            final Recipe recipe = r.get();
            if ( !enoughIngredients( tempInventory, recipe, entry.getValue() ) ) {
                throw new IllegalArgumentException( "Insufficient inventory." );
            }
            // decrement ingredient values
            for ( final Map.Entry<String, Integer> e : recipe.getIngredients().entrySet() ) {
                final int currentAmount = tempInventory.getAmount( e.getKey() );
                final int needed = e.getValue() * entry.getValue();
                tempInventory.setAmount( e.getKey(), currentAmount - needed );
            }
            orderCost += recipe.getPrice() * entry.getValue();
        }

        // check through items
        final Map<String, Integer> items = order.getItems();

        for ( final Map.Entry<String, Integer> entry : items.entrySet() ) {
            final Optional<Item> i = itemRepository.findByName( entry.getKey() );
            if ( !i.isPresent() ) {
                throw new IllegalArgumentException( "Order has item (" + entry.getKey() + ") that cannot be found." );
            }
            final Item item = i.get();

            if ( !enoughIngredients( tempInventory, item, entry.getValue() ) ) {
                throw new IllegalArgumentException( "Insufficient inventory." );
            }
            orderCost += item.getPrice() * entry.getValue();
            tempInventory.setAmount( entry.getKey(), tempInventory.getAmount( entry.getKey() ) - entry.getValue() );
        }

        // add tax
        orderCost *= taxRate;
        // add tip
        orderCost += orderCost * tipRate / 100 + flatTip;

        if ( order.getPayment() < orderCost ) {
            throw new IllegalArgumentException( "Insufficient payment." );
        }

        inventoryRepository.save( tempInventory );
        return order.getPayment() - orderCost; // return change

    }

    /**
     * Returns true if there are enough ingredients to make the beverage.
     *
     * @param inventory
     *            coffee maker inventory
     * @param recipe
     *            recipe to check if there are enough ingredients
     * @return true if enough ingredients to make the beverage
     */
    private boolean enoughIngredients ( final Inventory inventory, final Item item, final int amount ) {
        final boolean isEnough = true;
        if ( inventory.getAmount( item.getName() ) < amount ) {
            return false;
        }
        return isEnough;
    }

    /**
     * Returns true if there are enough ingredients to make the beverage.
     *
     * @param inventory
     *            coffee maker inventory
     * @param recipe
     *            recipe to check if there are enough ingredients
     * @return true if enough ingredients to make the beverage
     */
    private boolean enoughIngredients ( final Inventory inventory, final Recipe recipe, final Integer amount ) {
        final boolean isEnough = true;
        for ( final Map.Entry<String, Integer> entry : recipe.getIngredients().entrySet() ) {
            // ingredient
            // amounts

            if ( inventory.getAmount( entry.getKey() ) < recipe.getAmount( entry.getKey() ) * amount ) {
                return false;
            }
        }
        return isEnough;
    }
    
    /**
     * Returns a list of all the recipes
     *
     * @return all the orders
     */
    @Override
    public List<OrderDto> getAllOrders () {
        final List<Order> orders = orderRepository.findAll();
        return orders.stream().map( ( order ) -> OrderMapper.mapToOrderDto( order) )
                .collect( Collectors.toList() );
    }

}
