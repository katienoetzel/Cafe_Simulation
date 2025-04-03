package edu.ncsu.csc326.wolfcafe.service;

import edu.ncsu.csc326.wolfcafe.dto.TaxDto;

/**
 * Interface defining the tax rate behaviors.
 */
public interface TaxService {
	
	/**
	 * Creates the tax rate.
	 * @param taxDto tax rate to create
	 * @return updated tax rate after creation
	 */
	TaxDto createTax(TaxDto taxDto);
	
	/**
	 * Returns the current tax rate.
	 * @return the current tax rate
	 */
	TaxDto getTax();
	
	/**
	 * Updates the current tax rate.
	 * @param taxDto updated tax rate
	 * @return updated tax rate
	 */
	TaxDto updateTax(TaxDto taxDto);

}