package edu.ncsu.csc326.wolfcafe.service.impl;

import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import edu.ncsu.csc326.wolfcafe.dto.InventoryDto;
import edu.ncsu.csc326.wolfcafe.dto.OrderDto;
import edu.ncsu.csc326.wolfcafe.entity.Inventory;
import edu.ncsu.csc326.wolfcafe.entity.Item;
import edu.ncsu.csc326.wolfcafe.entity.Order;
import edu.ncsu.csc326.wolfcafe.entity.Recipe;
import edu.ncsu.csc326.wolfcafe.mapper.InventoryMapper;
import edu.ncsu.csc326.wolfcafe.mapper.OrderMapper;
import edu.ncsu.csc326.wolfcafe.repository.InventoryRepository;
import edu.ncsu.csc326.wolfcafe.repository.ItemRepository;
import edu.ncsu.csc326.wolfcafe.repository.OrderRepository;
import edu.ncsu.csc326.wolfcafe.repository.RecipeRepository;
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
     */
    @Override
    public int fulfillOrder ( final InventoryDto inventoryDto, final OrderDto orderDto ) {

        final Inventory inventory = InventoryMapper.mapToInventory( inventoryDto );
        final Order order = OrderMapper.mapToOrder( orderDto );
        int amtPaid = order.getPayment();

        // check through recipes
        final Map<String, Integer> recipes = order.getRecipes();
        for ( final Map.Entry<String, Integer> entry : recipes.entrySet() ) {
            final Optional<Recipe> r = recipeRepository.findByName( entry.getKey() );
            if ( !r.isPresent() ) {
                return -1;
            }
            final Recipe recipe = r.get();
            if ( !enoughIngredients( inventory, recipe, entry.getValue() ) ) {
                return -1;
            }
            // decrement ingredient values
            for ( final Map.Entry<String, Integer> e : recipe.getIngredients().entrySet() ) {
                final int currentAmount = inventory.getAmount( e.getKey() );
                final int needed = e.getValue() * entry.getValue();
                inventory.setAmount( e.getKey(), currentAmount - needed );
            }
            amtPaid -= recipe.getPrice();
        }

        // check through items
        final Map<String, Integer> items = order.getItems();

        for ( final Map.Entry<String, Integer> entry : items.entrySet() ) {
            final Optional<Item> i = itemRepository.findByName( entry.getKey() );
            if ( !i.isPresent() ) {
                return -1;
            }
            final Item item = i.get();

            if ( !enoughIngredients( inventory, item, entry.getValue() ) ) {
                return -1;
            }
            amtPaid -= item.getPrice() * entry.getValue();
            inventory.setAmount( entry.getKey(), inventory.getAmount( entry.getKey() ) - entry.getValue() );
        }
        if ( amtPaid >= 0 ) {
            inventoryRepository.save( inventory );
            return amtPaid;
        }

        return -1;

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

}
