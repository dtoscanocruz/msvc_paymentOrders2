package com.demo.payments.domain.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ServiceStatusTest {

    @Test
    void enumValues_shouldContainUpAndDown() {
        ServiceStatus[] values = ServiceStatus.values();
        assertTrue(values.length >= 2);
        assertEquals(ServiceStatus.UP, ServiceStatus.valueOf("UP"));
        assertEquals(ServiceStatus.DOWN, ServiceStatus.valueOf("DOWN"));
    }
}
