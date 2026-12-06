package com.mycompany.projectfinal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class FineCalculatorTest {

    static Stream<Arguments> overdueCases() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -5);
        Date due = cal.getTime();
        return Stream.of(
            Arguments.of(due, new Date(), 2.50),  
            Arguments.of(new Date(), new Date(), 0.0) 
        );
    }

    @ParameterizedTest
    @MethodSource("overdueCases")
    void fineForOverdueBorrowing(Date dueDate, Date asOf, double expected) {
        Borrowing b = new Borrowing("B1","978","M1", new Date(), dueDate);
        FineCalculator calc = new FineCalculator();
        assertEquals(expected, calc.calculateFine(b, asOf), 0.001);
    }
}