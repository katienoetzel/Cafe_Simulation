package edu.ncsu.csc326.wolfcafe.entity;

import java.util.HashMap;
import java.util.Map;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Used to transfer order data between the client and server. This class will
 * serve as the response in the REST API.
 */
@Entity
public class Order {

    /** order Id */
    @Id
    @GeneratedValue ( strategy = GenerationType.IDENTITY )
    private Long                       id;

    private boolean                    completed = false;

    /** Order payment */
    private Integer                    payment;

    private Integer                    change;

    private final Map<String, Integer> recipes;
    /** order items */
    private final Map<String, Integer> items;

    /**
     * Default constructor for order.
     */
    public Order () {
        recipes = new HashMap<String, Integer>();
        this.items = new HashMap<String, Integer>();

    }

    /**
     * Creates order from field values.
     *
     * @param id
     *            order's id
     * @param name
     *            order's name
     * @param price
     *            order's price
     * @param items
     *            order's items
     */
    public Order ( final Long id, final Integer payment, final Map<String, Integer> items,
            final Map<String, Integer> recipes ) {
        super();
        this.id = id;
        this.payment = payment;
        this.items = items;
        this.recipes = recipes;
    }

    /**
     * Gets the order id.
     *
     * @return the id
     */
    public Long getId () {
        return id;
    }

    /**
     * order id to set.
     *
     * @param id
     *            the id to set
     */
    public void setId ( final Long id ) {
        this.id = id;
    }

    /**
     * Gets the order's price
     *
     * @return the price
     */
    public Integer getPayment () {
        return payment;
    }

    /**
     * Prices value to set.
     *
     * @param price
     *            the price to set
     */
    public void setPayment ( final Integer payment ) {
        this.payment = payment;
    }

    public Integer getChange () {
        return change;
    }

    public void setChange ( final Integer change ) {
        this.change = change;
    }

    public boolean getCompleted () {
        return completed;
    }

    public void setCompleted ( final boolean complete ) {
        this.completed = complete;
    }

    public Map<String, Integer> getRecipes () {
        return recipes;
    }

    /**
     * Gets list of order items
     *
     * @return Returns list of items
     *
     */
    public Map<String, Integer> getItems () {
        return items;
    }

}
