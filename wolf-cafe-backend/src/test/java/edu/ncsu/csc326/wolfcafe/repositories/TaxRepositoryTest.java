package edu.ncsu.csc326.wolfcafe.repositories;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import edu.ncsu.csc326.wolfcafe.entity.Tax;
import edu.ncsu.csc326.wolfcafe.repository.TaxRepository;
import jakarta.transaction.Transactional;

@DataJpaTest
@AutoConfigureTestDatabase ( replace = Replace.NONE )
class TaxRepositoryTest {

    @Autowired
    private TaxRepository taxRepository;

    private Long          tax1Id;
    private Long          tax2Id;

    @BeforeEach
    public void setUp () throws Exception {
        taxRepository.deleteAll();

        final Tax tax1 = new Tax(  );
        tax1.setRate(2.0);
        
        final Tax tax2 = new Tax(  );
        tax2.setRate(5.33);

        tax1Id = taxRepository.save( tax1 ).getId();
        tax2Id = taxRepository.save( tax2 ).getId();

        System.out.println( tax1Id + " " + tax2Id );
    }

    @Test
    @Transactional
    public void testAddTax () {
        final Tax i1 = taxRepository.findById( tax1Id ).get();
        assertAll( "Tax contents", () -> assertEquals( tax1Id, i1.getId() ), () -> assertEquals( 2.0, i1.getRate() ) );

        final Tax i2 = taxRepository.findById( tax2Id ).get();
        assertAll( "Tax contents", () -> assertEquals( tax2Id, i2.getId() ), () -> assertEquals( 5.33, i2.getRate() ) );
    }

}
