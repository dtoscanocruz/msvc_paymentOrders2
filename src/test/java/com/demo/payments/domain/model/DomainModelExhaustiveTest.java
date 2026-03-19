package com.demo.payments.domain.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.*;

class DomainModelExhaustiveTest {

    // helper subclass to exercise canEqual branch
    static class PaymentOrderSub extends PaymentOrder {
        @Override
        protected boolean canEqual(Object other) {
            return false; // force the canEqual negative branch
        }
    }

    static class AuditLogSub extends AuditLog {
        @Override
        protected boolean canEqual(Object other) {
            return false;
        }
    }

    @Test
    void paymentOrder_setters_getters_and_builder_methods() {
        LocalDate date = LocalDate.of(2026, 5, 1);
        OffsetDateTime odt = OffsetDateTime.now();

        // no-args + setters
        PaymentOrder p = new PaymentOrder();
        p.setId("A");
        p.setExternalId("E");
        p.setDebtorIban("D");
        p.setCreditorIban("C");
        p.setAmount(123.45);
        p.setCurrency("USD");
        p.setRemittanceInfo("rem");
        p.setRequestedExecutionDate(date);
        p.setStatus("OK");
        p.setLastUpdate(odt);

        assertEquals("A", p.getId());
        assertEquals("E", p.getExternalId());
        assertEquals("D", p.getDebtorIban());
        assertEquals("C", p.getCreditorIban());
        assertEquals(123.45, p.getAmount());
        assertEquals("USD", p.getCurrency());
        assertEquals("rem", p.getRemittanceInfo());
        assertEquals(date, p.getRequestedExecutionDate());
        assertEquals("OK", p.getStatus());
        assertEquals(odt, p.getLastUpdate());
        assertTrue(p.toString().contains("A"));

        // builder chaining covering builder methods
        PaymentOrder b = PaymentOrder.builder()
                .id("B").externalId("EB").debtorIban("DB").creditorIban("CB")
                .amount(1.0).currency("EUR").remittanceInfo("r").requestedExecutionDate(date)
                .status("NEW").lastUpdate(odt).build();

        assertEquals("B", b.getId());
        assertEquals("NEW", b.getStatus());
    }

    @Test
    void paymentOrder_equals_hashcode_and_canEqualBranches() {
        LocalDate date = LocalDate.of(2026, 5, 2);
        OffsetDateTime odt = OffsetDateTime.now();

        PaymentOrder p1 = new PaymentOrder();
        PaymentOrder p2 = new PaymentOrder();
        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());

        PaymentOrder pA = PaymentOrder.builder().id("id1").externalId(null).build();
        PaymentOrder pB = PaymentOrder.builder().id("id1").externalId("x").build();
        assertNotEquals(pA, pB);

        PaymentOrder pC = new PaymentOrder("idX","extX","d","c",2.0,"EUR","",date,"S",odt);
        PaymentOrderSub sub = new PaymentOrderSub();
        sub.setId("idX");
        // because PaymentOrderSub.canEqual returns false, equals should be false
        assertNotEquals(pC, sub);
    }

    @Test
    void auditLog_setters_getters_builder_and_toString() {
        LocalDateTime s = LocalDateTime.now();
        LocalDateTime e = s.plusSeconds(2);

        AuditLog a = new AuditLog();
        a.setId(99L);
        a.setRequestId("rq");
        a.setPath("/x");
        a.setMethod("POST");
        a.setUsername("u");
        a.setStatus(201);
        a.setErrorMessage("err");
        a.setPayload("p");
        a.setStartedAt(s);
        a.setEndedAt(e);
        a.setElapsedMs(200L);
        a.setTraceId("t");
        a.setCreatedAt(s);

        assertEquals(99L, a.getId());
        assertEquals("rq", a.getRequestId());
        assertEquals("/x", a.getPath());
        assertEquals("POST", a.getMethod());
        assertEquals("u", a.getUsername());
        assertEquals(201, a.getStatus());
        assertEquals("err", a.getErrorMessage());
        assertEquals("p", a.getPayload());
        assertEquals(s, a.getStartedAt());
        assertEquals(e, a.getEndedAt());
        assertEquals(200L, a.getElapsedMs());
        assertEquals("t", a.getTraceId());
        assertEquals(s, a.getCreatedAt());
        assertTrue(a.toString().contains("rq"));

        AuditLog b = AuditLog.builder().id(100L).requestId("rq2").build();
        assertEquals(100L, b.getId());
        assertEquals("rq2", b.getRequestId());
    }

    @Test
    void auditLog_equals_hashcode_and_canEqualBranch() {
        AuditLog x = new AuditLog();
        AuditLog y = new AuditLog();
        assertEquals(x, y);
        assertEquals(x.hashCode(), y.hashCode());

        AuditLog a1 = AuditLog.builder().id(1L).requestId(null).build();
        AuditLog a2 = AuditLog.builder().id(1L).requestId("z").build();
        assertNotEquals(a1, a2);

        AuditLog aFull = new AuditLog(2L, "r", "/", "GET", "u", 200, null, "", LocalDateTime.now(), LocalDateTime.now(), 1L, "t", LocalDateTime.now());
        AuditLogSub sub = new AuditLogSub();
        sub.setId(2L);
        assertNotEquals(aFull, sub);
    }

    @Test
    void serviceStatus_enum_basic() {
        assertEquals(ServiceStatus.UP, ServiceStatus.valueOf("UP"));
        assertEquals(ServiceStatus.DOWN, ServiceStatus.valueOf("DOWN"));
        assertTrue(ServiceStatus.values().length >= 2);
    }
}
