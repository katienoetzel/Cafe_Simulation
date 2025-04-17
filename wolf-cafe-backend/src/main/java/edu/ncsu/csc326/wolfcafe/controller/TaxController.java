package edu.ncsu.csc326.wolfcafe.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.ncsu.csc326.wolfcafe.dto.TaxDto;
import edu.ncsu.csc326.wolfcafe.service.TaxService;

/**
 * Controller for CoffeeMaker's tax. The tax is a singleton; there's only one
 * row in the database that contains the current tax for the system.
 */
@CrossOrigin ( "*" )
@RestController
@RequestMapping ( "/api/tax" )
public class TaxController {

    /**
     * Connection to tax service for manipulating the Tax model.
     */
    @Autowired
    private TaxService taxService;

    /**
     * REST API endpoint to provide GET access to the CoffeeMaker's singleton
     * Tax.
     *
     * @return response to the request
     */

    @GetMapping
    public ResponseEntity<TaxDto> getTax () {
        final TaxDto taxDto = taxService.getTax();
        return ResponseEntity.ok( taxDto );
    }

    /**
     * REST API endpoint to provide update access to the CoffeeMaker's singleton
     * Tax.
     *
     * @param tax
     *            amounts to add to tax
     * @return response to the request
     */
    @PreAuthorize ( "hasRole('ADMIN')" )
    @PutMapping
    public ResponseEntity<TaxDto> updateTax ( @RequestBody final TaxDto taxDto ) {
        final TaxDto savedTaxDto = taxService.updateTax( taxDto );
        return ResponseEntity.ok( savedTaxDto );
    }

}
