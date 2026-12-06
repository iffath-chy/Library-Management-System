package com.mycompany.projectfinal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static com.mycompany.projectfinal.TestData.daysFromNow;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("FineCalculator - fineBetween / currentFine")
class FineCalculatorExtraTest {

    private final FineCalculator calc = new FineCalculator();

    @Test
    @DisplayName("fineBetween charges 0.50 per full day and nothing for on-time or null dates")
    void fineBetween() {
        assertEquals(1.5, calc.fineBetween(daysFromNow(-3), new Date()), 0.0001);
        assertEquals(0.0, calc.fineBetween(daysFromNow(3), new Date()), 0.0001);
        assertEquals(0.0, calc.fineBetween(null, new Date()), 0.0001);
        assertEquals(0.0, calc.fineBetween(new Date(), null), 0.0001);
    }

    @Test
    @DisplayName("currentFine uses the stored fine for returned loans and the running fine otherwise")
    void currentFine() {
        Borrowing open = new Borrowing("B1", "i", "m", daysFromNow(-10), daysFromNow(-4));
        assertEquals(2.0, calc.currentFine(open, new Date()), 0.0001);

        Borrowing returned = new Borrowing("B2", "i", "m", daysFromNow(-10), daysFromNow(-4));
        returned.returnBook();
        returned.setFineAmount(1.5);
        assertEquals(1.5, calc.currentFine(returned, new Date()), 0.0001);
    }

    @Test
    @DisplayName("the daily rate is exposed")
    void rate() {
        assertEquals(0.5, FineCalculator.getRatePerDay(), 0.0001);
    }
}

