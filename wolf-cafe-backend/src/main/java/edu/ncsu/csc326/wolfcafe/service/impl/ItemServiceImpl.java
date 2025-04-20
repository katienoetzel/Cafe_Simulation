package edu.ncsu.csc326.wolfcafe.service.impl;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import edu.ncsu.csc326.wolfcafe.dto.ItemDto;
import edu.ncsu.csc326.wolfcafe.entity.Inventory;
import edu.ncsu.csc326.wolfcafe.entity.Item;
import edu.ncsu.csc326.wolfcafe.exception.ResourceNotFoundException;
import edu.ncsu.csc326.wolfcafe.mapper.InventoryMapper;
import edu.ncsu.csc326.wolfcafe.repository.InventoryRepository;
import edu.ncsu.csc326.wolfcafe.repository.ItemRepository;
import edu.ncsu.csc326.wolfcafe.service.InventoryService;
import edu.ncsu.csc326.wolfcafe.service.ItemService;
import lombok.AllArgsConstructor;

/**
 * Implemented item service
 */
@Service
@AllArgsConstructor
public class ItemServiceImpl implements ItemService {

    private final ItemRepository      itemRepository;

    private final ModelMapper         modelMapper;

    @Autowired
    private final InventoryRepository inventoryRepository;

    /**
     * Connection to inventory service for manipulating the Inventory model.
     */
    @Autowired
    private final InventoryService    inventoryService;

    /**
     * Adds given item
     *
     * @param itemDto
     *            item to add
     * @return added item
     */
    @Override
    public ItemDto addItem ( final ItemDto itemDto ) {
        final Item item = modelMapper.map( itemDto, Item.class );

        final Item savedItem = itemRepository.save( item );
        System.out.println( "Item amount: " + savedItem.getAmount() );
        final List<Inventory> inventory = inventoryRepository.findAll();
        if ( inventory.size() > 0 ) {
            final Inventory inventoryRetreived = inventory.get( 0 );
            inventoryRetreived.setAmount( item.getName(), item.getAmount() );
            inventoryService.updateInventory( InventoryMapper.mapToInventoryDto( inventoryRetreived ) );
        }
        return modelMapper.map( savedItem, ItemDto.class );
    }

    /**
     * Gets item by id
     *
     * @param id
     *            id of item to get
     * @return returned item
     */
    @Override
    public ItemDto getItem ( final Long id ) {
        final Item item = itemRepository.findById( id )
                .orElseThrow( () -> new ResourceNotFoundException( "Item not found with id " + id ) );
        return modelMapper.map( item, ItemDto.class );
    }

    /**
     * Returns all items
     *
     * @return all items
     */
    @Override
    public List<ItemDto> getAllItems () {
        final List<Item> items = itemRepository.findAll();
        return items.stream().map( ( item ) -> modelMapper.map( item, ItemDto.class ) ).collect( Collectors.toList() );
    }

    /**
     * Updates the item with the given id
     *
     * @param id
     *            id of item to update
     * @param itemDto
     *            information of item to update
     * @return updated item
     */
    @Override
    public ItemDto updateItem ( final Long id, final ItemDto itemDto ) {
        final Item item = itemRepository.findById( id )
                .orElseThrow( () -> new ResourceNotFoundException( "Item not found with id " + id ) );
        final String oldName = item.getName();
        item.setName( itemDto.getName() );
        item.setPrice( itemDto.getPrice() );
        if ( itemDto.getPrice() != null ) {
            item.setAmount( itemDto.getAmount() );
        }

        final Item updatedItem = itemRepository.save( ( item ) );

        final List<Inventory> inventory = inventoryRepository.findAll();
        if ( inventory.size() > 0 ) {
            final Inventory inventoryRetreived = inventory.get( 0 );
            inventoryRetreived.removeItem( oldName );
            final Map<String, Integer> items = inventoryRetreived.getIngredients();
            items.put( item.getName(), item.getAmount() );
            inventoryRetreived.setIngredients( items );
            inventoryService.updateInventory( InventoryMapper.mapToInventoryDto( inventoryRetreived ) );
        }
        return modelMapper.map( updatedItem, ItemDto.class );
    }

    /**
     * Deletes the item with the given id
     *
     * @param id
     *            id of item to delete
     */
    @Override
    public void deleteItem ( final Long id ) {
        final Item i = itemRepository.findById( id )
                .orElseThrow( () -> new ResourceNotFoundException( "Item not found with id " + id ) );

        final List<Inventory> inventory = inventoryRepository.findAll();
        if ( inventory.size() > 0 ) {
            final Inventory inventoryRetreived = inventory.get( 0 );
            inventoryRetreived.removeItem( i.getName() );
            inventoryService.updateInventory( InventoryMapper.mapToInventoryDto( inventoryRetreived ) );
        }

        itemRepository.deleteById( id );
    }
}
