package org.jcwang.fabrictradebe.servier;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class FabricNumberServiceTest {
    @Test
    void formatsNumbersWithAtLeastFourDigits() {
        assertEquals("TWCS0001", FabricNumberService.format("TWCS", 1));
        assertEquals("TWRS202611300001", FabricNumberService.format("TWRS20261130", 1));
        assertEquals("YH10000", FabricNumberService.format("YH", 10000));
    }
}
