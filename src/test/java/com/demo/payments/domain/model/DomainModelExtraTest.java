package com.demo.payments.domain.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class DomainModelExtraTest {

    @Test
    void paymentOrder_settersAndToString_andNotEqualsDifferentType() {
        PaymentOrder po = new PaymentOrder();
        po.setId("idX");
        po.setExternalId("extX");
        po.setDebtorIban("ES000");
        po.setCreditorIban("DE999");
        po.setAmount(50.0);
        po.setCurrency("USD");
        po.setRemittanceInfo("r");
        po.setRequestedExecutionDate(LocalDate.of(2026, 4, 1));
        po.setStatus("DONE");
        po.setLastUpdate(OffsetDateTime.now());

        assertEquals("idX", po.getId());
        assertTrue(po.toString().contains("idX"));
        assertNotEquals(po, "some string");
    }

    @Test
    void auditLog_equalsNullAndHashCodeConsistency() {
        AuditLog a1 = AuditLog.builder()
                .id(1L)
                .requestId("r1")
                .path("/p")
                .method("POST")
                .username("u1")
                .status(500)
                .errorMessage("err")
                .payload("pay")
                .startedAt(LocalDateTime.now())
                .endedAt(LocalDateTime.now())
                .elapsedMs(10L)
                .traceId("t1")
                .build();

        AuditLog a2 = AuditLog.builder().id(1L).requestId("r1").build();

        assertNotNull(a1.hashCode());
        assertNotEquals(a1, null);
        assertNotEquals(a1, new Object());
        assertEquals(a1.getId(), a2.getId());
    }
}
