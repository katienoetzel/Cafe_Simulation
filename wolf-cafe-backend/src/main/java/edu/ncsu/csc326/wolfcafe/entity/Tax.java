package edu.ncsu.csc326.wolfcafe.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Tax for the wolf cafe system. Tax is a Data Access Object (DAO) is tied to
 * the database using Hibernate libraries. TaxRepository provides the methods
 * for database CRUD operations.
 */
@Entity
public class Tax {
    /** id for tax entry */
    @Id
    @GeneratedValue ( strategy = GenerationType.IDENTITY )
    private Long   id;

    /** The tax rate of the system */
    private double rate;

    /**
     * Empty constructor for Hibernate
     */
    public Tax () {

    }

    /**
     * Constructs a Tax entity with the specified rate.
     *
     * @param rate
     *            the tax rate
     */
    public Tax ( final Long id, final double rate ) {
        setId( id );
        setRate( rate );
    }

    /**
     * Gets the Tax id.
     *
     * @return the id
     */
    public Long getId () {
        return id;
    }

    /**
     * Tax id to set.
     *
     * @param id
     *            the id to set
     */
    public void setId ( final Long id ) {
        this.id = id;
    }

    /**
     * Gets the tax rate
     *
     * @return the tax rate
     */
    public double getRate () {
        return rate;
    }

    /**
     * Sets the tax rate
     *
     * @param rate
     *            the rate to set
     */
    public void setRate ( final double rate ) {
        this.rate = rate;
    }
}
