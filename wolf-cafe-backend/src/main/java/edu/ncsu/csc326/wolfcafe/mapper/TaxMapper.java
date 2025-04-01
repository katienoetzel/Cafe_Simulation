package edu.ncsu.csc326.wolfcafe.mapper;

import edu.ncsu.csc326.wolfcafe.dto.TaxDto;
import edu.ncsu.csc326.wolfcafe.entity.Tax;

/**
 * Converts between TaxDto and Tax entity.
 */
public class TaxMapper {

    /**
     * Converts an Tax entity to TaxDto
     *
     * @param tax
     *            Tax to convert
     * @return TaxDto object
     */
    public static TaxDto mapToTaxDto ( final Tax tax ) {
        return new TaxDto( tax.getId(), tax.getRate() );

    }

    /**
     * Converts an TaxDto to an Tax entity
     *
     * @param taxDto
     *            TaxDto to convert
     * @return Tax entity
     */
    public static Tax mapToTax ( final TaxDto taxDto ) {
        return new Tax( taxDto.getId(), taxDto.getRate() );

    }
}
