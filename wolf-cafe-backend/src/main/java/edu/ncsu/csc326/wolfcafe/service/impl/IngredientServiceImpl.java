
package edu.ncsu.csc326.wolfcafe.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import edu.ncsu.csc326.wolfcafe.dto.IngredientDto;
import edu.ncsu.csc326.wolfcafe.entity.Ingredient;
import edu.ncsu.csc326.wolfcafe.entity.Inventory;
import edu.ncsu.csc326.wolfcafe.exception.ResourceNotFoundException;
import edu.ncsu.csc326.wolfcafe.mapper.IngredientMapper;
import edu.ncsu.csc326.wolfcafe.mapper.InventoryMapper;
import edu.ncsu.csc326.wolfcafe.repository.IngredientRepository;
import edu.ncsu.csc326.wolfcafe.repository.InventoryRepository;
import edu.ncsu.csc326.wolfcafe.service.IngredientService;
import edu.ncsu.csc326.wolfcafe.service.InventoryService;

/**
 * Implementation of the IngredientService interface.
 */
@Service
public class IngredientServiceImpl implements IngredientService {

    /**
     * ingredient repository
     */
    @Autowired
    private IngredientRepository ingredientRepository;

    @Autowired
    private InventoryRepository  inventoryRepository;

    /**
     * Connection to inventory service for manipulating the Inventory model.
     */
    @Autowired
    private InventoryService     inventoryService;

    @Override
    public IngredientDto createIngredient ( final IngredientDto ingredientDto ) {
        final Ingredient ingredient = IngredientMapper.mapToIngredient( ingredientDto );
        final Ingredient savedIngredient = ingredientRepository.save( ingredient );
        final List<Inventory> inventory = inventoryRepository.findAll();
        if ( inventory.size() > 0 ) {
            final Inventory inventoryRetreived = inventory.get( 0 );
            inventoryRetreived.setAmount( ingredientDto.getName(), ingredientDto.getAmount() );
            inventoryService.updateInventory( InventoryMapper.mapToInventoryDto( inventoryRetreived ) );
        }

        return IngredientMapper.mapToIngredientDto( savedIngredient );
    }

    @Override
    public IngredientDto getIngredientById ( final Long ingredientId ) {
        final Ingredient ingredient = ingredientRepository.findById( ingredientId ).orElseThrow(
                () -> new ResourceNotFoundException( "Ingredient does not exist with id " + ingredientId ) );
        return IngredientMapper.mapToIngredientDto( ingredient );
    }

    @Override
    public List<IngredientDto> getAllIngredients () {
        final List<Ingredient> ingredients = ingredientRepository.findAll();
        return ingredients.stream().map( ( ingredient ) -> IngredientMapper.mapToIngredientDto( ingredient ) )
                .collect( Collectors.toList() );
    }

    @Override
    public void deleteIngredient ( final Long ingredientId ) {
        final Ingredient ingredient = ingredientRepository.findById( ingredientId ).orElseThrow(
                () -> new ResourceNotFoundException( "Ingredient does not exist with id " + ingredientId ) );
        ingredientRepository.delete( ingredient );

    }

    @Override
    public void deleteAllIngredients () {
        ingredientRepository.deleteAll();

    }

    /**
     * Returns the ingredient with the given name
     *
     * @param ingredientName
     *            ingredient's name
     * @return the ingredient with the given name.
     * @throws ResourceNotFoundException
     *             if the ingredient doesn't exist
     */
    @Override
    public IngredientDto getIngredientByName ( final String ingredientName ) {
        final Ingredient ingredient = ingredientRepository.findByName( ingredientName ).orElseThrow(
                () -> new ResourceNotFoundException( "Ingredient does not exist with name " + ingredientName ) );
        return IngredientMapper.mapToIngredientDto( ingredient );
    }

    /**
     * Returns true if the recipe already exists in the database.
     *
     * @param ingredientName
     *            ingredient's name to check
     * @return true if already in the database
     */
    @Override
    public boolean isDuplicateName ( final String ingredientName ) {
        try {
            getIngredientByName( ingredientName );
            return true;
        }
        catch ( final ResourceNotFoundException e ) {
            return false;
        }
    }

}
