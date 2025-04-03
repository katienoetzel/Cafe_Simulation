package edu.ncsu.csc326.wolfcafe.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import edu.ncsu.csc326.wolfcafe.entity.Order;

/**
 * RecipeRepository for working with the DB through the JpaRepository.
 */
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Finds a Recipe object with the provided name. Spring will generate code
     * to make this happen. Optional let's us call .orElseThrow() when a client
     * works with the method and the value isn't found in the database.
     *
     * @param name
     *            Name of the recipe
     * @return Found recipe, null if none.
     */
    @Override
    Optional<Order> findById ( Long id );

}
