package edu.ncsu.csc326.wolfcafe.dto;

/**
 * Used to transfer Tax data between the client and server. This class will
 * serve as the response in the REST API.
 */
public class TaxDto {
    /** Id of Dto */
    private Long   id;

    /** The tax rate of the system */
    private double rate;

    /**
     * Empty constructor for Hibernate
     */
    public TaxDto () {

    }

    /**
     * Constructs a TaxDto with the specified rate.
     *
     * @param rate
     *            the tax rate
     */
    public TaxDto ( final Long id, final double rate ) {
        setId( id );
        setRate( rate );
    }

    /**
     * Gets the TaxDto id.
     *
     * @return the id
     */
    public Long getId () {
        return id;
    }

    /**
     * TaxDto id to set.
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
