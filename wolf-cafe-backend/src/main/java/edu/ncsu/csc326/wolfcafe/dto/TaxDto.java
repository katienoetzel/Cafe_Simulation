package edu.ncsu.csc326.wolfcafe.dto;

/**
 * Used to transfer Tax data between the client and server. This class will
 * serve as the response in the REST API.
 */
public class TaxDto {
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
    public TaxDto ( final double rate ) {
        this.rate = rate;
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
