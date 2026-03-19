package com.demo.payments.domain.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class DomainModelMoreTest {

    @Test
    void paymentOrder_allArgsConstructor_andEqualsHashCode() {
        LocalDate date = LocalDate.of(2026, 4, 2);
        OffsetDateTime odt = OffsetDateTime.now();
        PaymentOrder p1 = new PaymentOrder("id1","ext1","ES1","DE1",10.0,"EUR","r",date,"CREATED",odt);
        PaymentOrder p2 = PaymentOrder.builder()
                .id("id1").externalId("ext1").debtorIban("ES1").creditorIban("DE1")
                .amount(10.0).currency("EUR").remittanceInfo("r").requestedExecutionDate(date)
                .status("CREATED").lastUpdate(odt).build();

        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());
        assertTrue(p1.toString().contains("id1"));

        // change one field and verify inequality
        PaymentOrder p3 = PaymentOrder.builder().id("id2").externalId("ext1").build();
        assertNotEquals(p1, p3);
    }

    @Test
    void auditLog_allArgsConstructor_andToStringAndNulls() {
        LocalDateTime started = LocalDateTime.now();
        LocalDateTime ended = started.plusSeconds(1);
        AuditLog a1 = new AuditLog(5L, "req5", "/ok", "GET", "user5", 201, null, "", started, ended, 100L, "trace5", started);
        AuditLog a2 = AuditLog.builder()
                .id(5L).requestId("req5").path("/ok").method("GET").username("user5")
                .status(201).payload("").startedAt(started).endedAt(ended).elapsedMs(100L).traceId("trace5").build();

        assertEquals(a1.getId(), a2.getId());
        assertTrue(a1.toString().contains("req5"));
        assertNotEquals(a1, null);
        assertNotEquals(a1, "x");
    }
}
