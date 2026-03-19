package com.demo.payments.infrastructure.mapper;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PaymentOrderMapperTest {

    @Test
    void stringToLong_nullReturnsNull() {
        assertNull(PaymentOrderMapper.stringToLong(null));
    }

    @Test
    void stringToLong_nonNumericReturnsNull() {
        assertNull(PaymentOrderMapper.stringToLong("abc"));
    }

    @Test
    void stringToLong_numericReturnsLong() {
        assertEquals(123L, PaymentOrderMapper.stringToLong("123"));
    }

    @Test
    void longToString_nullReturnsNull() {
        assertNull(PaymentOrderMapper.longToString(null));
    }

    @Test
    void longToString_validReturnsString() {
        assertEquals("456", PaymentOrderMapper.longToString(456L));
    }
}
