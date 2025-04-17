package edu.ncsu.csc326.wolfcafe.entity;

import java.util.HashMap;
import java.util.Map;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.Table;

/**
 * Used to transfer order data between the client and server. This class will
 * serve as the response in the REST API.
 */
@Entity
@Table ( name = "orders" )
public class Order {

    /** order Id */
    @Id
    @GeneratedValue ( strategy = GenerationType.IDENTITY )
    private Long                       id;

    private boolean                    completed      = false;

    /** Order payment */
    private Double                     payment =0.0;

    /** Order change */
    private Double                     returnedChange = null;
    /** Tip rate */
    private Double                     tipRate = 0.0;

    private Double                     flatTip = 0.0;
    @ElementCollection
    @CollectionTable ( name = "order_recipes", joinColumns = @JoinColumn ( name = "order_id" ) )
    @MapKeyColumn ( name = "recipe_name" ) // Key column for the map
    @Column ( name = "quantity" ) // Value column for the map
    private final Map<String, Integer> recipes;
    /** order items */
    @ElementCollection
    @CollectionTable ( name = "order_items", joinColumns = @JoinColumn ( name = "order_id" ) )
    @MapKeyColumn ( name = "item_name" )
    @Column ( name = "quantity" )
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
    public Order ( final Long id, final Map<String, Integer> items, final Map<String, Integer> recipes,
            final double payment, final double tipRate, final double flatTip ) {
        super();
        this.id = id;
        this.payment = payment;
        this.items = items;
        this.recipes = recipes;
        this.tipRate = tipRate;
        this.flatTip = flatTip;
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
    public Double getPayment () {
        return payment;
    }

    /**
     * Prices value to set.
     *
     * @param price
     *            the price to set
     */
    public void setPayment ( final Double payment ) {
        this.payment = payment;
    }

    public Double getChange () {
        return returnedChange;
    }

    public void setChange ( final Double change ) {
        this.returnedChange = change;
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

    public Double getTipRate () {
        return tipRate;
    }

    public void setTipRate ( final Double tipRate ) {
        this.tipRate = tipRate;
    }

    public Double getFlatTip () {
        return flatTip;
    }

    public void setFlatTip ( final Double flatTip ) {
        this.flatTip = flatTip;
    }

}
