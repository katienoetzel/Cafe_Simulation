/**
 *
 */
package edu.ncsu.csc326.wolfcafe.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import edu.ncsu.csc326.wolfcafe.dto.TaxDto;
import edu.ncsu.csc326.wolfcafe.entity.Tax;
import edu.ncsu.csc326.wolfcafe.exception.ResourceNotFoundException;
import edu.ncsu.csc326.wolfcafe.mapper.TaxMapper;
import edu.ncsu.csc326.wolfcafe.repository.TaxRepository;
import edu.ncsu.csc326.wolfcafe.service.TaxService;

/**
 * Implementation of the TaxRateService interface.
 */
@Service
public class TaxServiceImpl implements TaxService {

    /** Connection to the repository to work with the DAO + database */
    @Autowired
    private TaxRepository taxRepository;

    @Override
    public TaxDto createTax ( final TaxDto taxDto ) {
        final Tax taxRate = TaxMapper.mapToTax( taxDto );
        final Tax savedTaxRate = taxRepository.save( taxRate );
        return TaxMapper.mapToTaxDto( savedTaxRate );
    }

    @Override
    public TaxDto getTax () {
        final List<Tax> tax = taxRepository.findAll();
        if ( tax.size() == 0 ) {
            final TaxDto newTaxRateDto = new TaxDto();

            final TaxDto savedTaxRateDto = createTax( newTaxRateDto );
            return savedTaxRateDto;
        }
        return TaxMapper.mapToTaxDto( tax.get( 0 ) );
    }

    @Override
    public TaxDto updateTax ( final TaxDto taxDto ) {
        final List<Tax> taxList = taxRepository.findAll();

        if ( taxList.size() == 0 ) {
            throw new ResourceNotFoundException( "Tax rate does not exist" );
        }

        final Tax taxRate = taxList.get( 0 );

        if ( taxDto.getRate() < 0 ) {
            return TaxMapper.mapToTaxDto( taxRate );
        }
        taxRate.setRate( taxDto.getRate() );

        final Tax savedTaxRate = taxRepository.save( taxRate );

        return TaxMapper.mapToTaxDto( savedTaxRate );
    }

}
