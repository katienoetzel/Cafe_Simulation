package edu.ncsu.csc326.wolfcafe.dto;

import java.util.HashMap;
import java.util.Map;

/**
 * Used to transfer order data between the client and server. This class will
 * serve as the response in the REST API.
 */
public class OrderDto {

    /** order Id */
    private Long                       id;

    private boolean                    completed      = false;

    /** Order payment */
    private Double                     payment = 0.0;
    /** Order change */
    private Double                     returnedChange = null;

    /** Order tip rate */
    private Double                     tipRate = 0.0;

    private Double                     flatTip = 0.0;

    private final Map<String, Integer> recipes;
    /** order items */
    private final Map<String, Integer> items;

    /**
     * Default constructor for order.
     */
    public OrderDto () {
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
    public OrderDto ( final Long id, final Map<String, Integer> items, final Map<String, Integer> recipes,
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

    public Double getPayment () {
        return payment;
    }

    public void setPayment ( final Double payment ) {
        this.payment = payment;
    }

    public Double getChange () {
        return returnedChange;
    }

    public void setChange ( final Double change ) {
        this.returnedChange = change;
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
