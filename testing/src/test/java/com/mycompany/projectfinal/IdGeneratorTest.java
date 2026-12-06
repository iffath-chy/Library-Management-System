package com.mycompany.projectfinal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class IdGeneratorTest {

    static Stream<org.junit.jupiter.params.provider.Arguments>
    idTestCases() {

        return Stream.of(
                org.junit.jupiter.params.provider.Arguments.of(
                        "BOR",
                        Arrays.asList("BOR1001", "BOR1002"),
                        1001,
                        "BOR1003"
                ),

                org.junit.jupiter.params.provider.Arguments.of(
                        "MEM",
                        Arrays.asList("MEM1001", "MEM1005"),
                        1001,
                        "MEM1006"
                ),

                org.junit.jupiter.params.provider.Arguments.of(
                        "BOR",
                        Collections.emptyList(),
                        1001,
                        "BOR1001"
                ),

                org.junit.jupiter.params.provider.Arguments.of(
                        "BOOK",
                        Arrays.asList("BOR1001", "MEM1002"),
                        1001,
                        "BOOK1001"
                )
        );
    }

    @ParameterizedTest
    @MethodSource("idTestCases")
    void testGenerateNextId(
            String prefix,
            Collection<String> existingIds,
            int firstNumber,
            String expected) {

        assertEquals(
                expected,
                IdGenerator.next(
                        prefix,
                        existingIds,
                        firstNumber
                )
        );
    }

    @Test
    void testNullExistingIds() {

        String result =
                IdGenerator.next("BOR", null, 1001);

        assertEquals("BOR1001", result);
    }

    @Test
    void testDeletedIdDoesNotCreateDuplicate() {

        List<String> ids = Arrays.asList(
                "BOR1001",
                "BOR1003"
        );

        String result =
                IdGenerator.next("BOR", ids, 1001);

        assertEquals("BOR1004", result);
    }

    @Test
    void testIgnoreMalformedIds() {

        List<String> ids = Arrays.asList(
                "BOR1001",
                "BORABC",
                "BOR1002"
        );

        String result =
                IdGenerator.next("BOR", ids, 1001);

        assertEquals("BOR1003", result);
    }

    @Test
    void testIgnoreNullIdsInsideCollection() {

        List<String> ids = Arrays.asList(
                "BOR1001",
                null,
                "BOR1002"
        );

        assertEquals(
                "BOR1003",
                IdGenerator.next("BOR", ids, 1001)
        );
    }

    @Test
    void testDifferentPrefixes() {

        List<String> ids = Arrays.asList(
                "BOR1005",
                "MEM1003"
        );

        assertEquals(
                "MEM1004",
                IdGenerator.next("MEM", ids, 1001)
        );
    }
}
