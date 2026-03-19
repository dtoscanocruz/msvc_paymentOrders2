package com.demo.payments.infrastructure.logging;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MaskingUtilsTest {

    @Test
    void mask_null_returnsNull() {
        assertNull(MaskingUtils.mask(null));
    }

    @Test
    void mask_shortNumber_notMasked() {
        String input = "Order 12345";
        assertEquals("Order 12345", MaskingUtils.mask(input));
    }

    @Test
    void mask_16Digits_maskedMiddle() {
        String input = "Card: 4111222233334444";
        String out = MaskingUtils.mask(input);
        assertTrue(out.contains("4111"));
        assertTrue(out.contains("4444"));
        assertFalse(out.contains("3333")); // middle digits should not appear as-is
        assertEquals("Card: 4111****4444", out);
    }

    @Test
    void mask_12Digits_masked() {
        String input = "PAN=123456789012";
        String out = MaskingUtils.mask(input);
        // should preserve first 4 and last 4
        assertEquals("PAN=1234****9012", out);
    }

    @Test
    void mask_longNumber_20Digits_masked() {
        String input = "N: 12345678901234567890";
        String out = MaskingUtils.mask(input);
        assertEquals("N: 1234****7890", out);
    }

    @Test
    void mask_numberWithSpaces_notMasked_currentImplementation() {
        String input = "4111 2222 3333 4444";
        // current implementation only matches contiguous digit sequences, so spaced numbers remain
        assertEquals(input, MaskingUtils.mask(input));
    }

    @Test
    void mask_multipleOccurrences_maskAll() {
        // use numbers separated by spaces so the current regex (which requires word boundaries)
        // matches and both occurrences are masked
        String input = "4111222233334444 and 99999999999999 here";
        String out = MaskingUtils.mask(input);
        // originals should not appear
        assertFalse(out.contains("4111222233334444"));
        assertFalse(out.contains("99999999999999"));
        // check masked keeps edges and uses **** somewhere
        assertTrue(out.contains("4111") && out.contains("4444"));
        assertTrue(out.contains("****"));
    }
}