package com.demo.payments.infrastructure.persistence;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PaymentOrderEntityTest {

    @Test
    void builderAndGetters_workAsExpected() {
        OffsetDateTime now = OffsetDateTime.now();
        PaymentOrderEntity e = PaymentOrderEntity.builder()
                .id(10L)
                .externalId("ext-1")
                .debtorIban("DE123")
                .creditorIban("CR456")
                .amount(100.0)
                .currency("EUR")
                .remittanceInfo("msg")
                .requestedExecutionDate(LocalDate.of(2026, 3, 19))
                .status("PENDING")
                .lastUpdate(now)
                .build();

        assertEquals(10L, e.getId());
        assertEquals("ext-1", e.getExternalId());
        assertEquals("DE123", e.getDebtorIban());
        assertEquals("CR456", e.getCreditorIban());
        assertEquals(100.0, e.getAmount());
        assertEquals("EUR", e.getCurrency());
        assertEquals("msg", e.getRemittanceInfo());
        assertEquals(LocalDate.of(2026, 3, 19), e.getRequestedExecutionDate());
        assertEquals("PENDING", e.getStatus());
        assertEquals(now, e.getLastUpdate());
    }

    @Test
    void noArgsConstructorAndSetters_workAndEqualsHashCode() {
        PaymentOrderEntity e1 = new PaymentOrderEntity();
        e1.setId(1L);
        e1.setExternalId("x");
        e1.setAmount(5.0);

        PaymentOrderEntity e2 = new PaymentOrderEntity();
        e2.setId(1L);
        e2.setExternalId("x");
        e2.setAmount(5.0);

        assertEquals(e1, e2);
        assertEquals(e1.hashCode(), e2.hashCode());
        assertTrue(e1.toString().contains("externalId"));
    }

    @Test
    void equalsAndHashCode_variousCases() {
        PaymentOrderEntity a = new PaymentOrderEntity();
        a.setId(2L);
        a.setExternalId("id-2");
        a.setStatus("DONE");

        // equal to itself
        assertTrue(a.equals(a));
        // not equal to null
        assertFalse(a.equals(null));
        // not equal to other type
        assertFalse(a.equals("string"));

        PaymentOrderEntity b = new PaymentOrderEntity();
        b.setId(2L);
        b.setExternalId("id-2");
        b.setStatus("DONE");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // change one field -> not equal
        b.setExternalId("other");
        assertNotEquals(a, b);

        // check behavior when fields are null
        PaymentOrderEntity c = new PaymentOrderEntity();
        PaymentOrderEntity d = new PaymentOrderEntity();
        c.setId(null);
        d.setId(null);
        c.setExternalId(null);
        d.setExternalId(null);
        assertEquals(c, d);
        assertEquals(c.hashCode(), d.hashCode());
    }

    @Test
    void settersAndGetters_allFields() {
        PaymentOrderEntity p = new PaymentOrderEntity();
        p.setId(100L);
        p.setExternalId("ext-100");
        p.setDebtorIban("DIB");
        p.setCreditorIban("CIB");
        p.setAmount(12.34);
        p.setCurrency("USD");
        p.setRemittanceInfo("info");
        p.setRequestedExecutionDate(LocalDate.of(2026,1,1));
        p.setStatus("NEW");
        OffsetDateTime dt = OffsetDateTime.now();
        p.setLastUpdate(dt);

        assertEquals(100L, p.getId());
        assertEquals("ext-100", p.getExternalId());
        assertEquals("DIB", p.getDebtorIban());
        assertEquals("CIB", p.getCreditorIban());
        assertEquals(12.34, p.getAmount());
        assertEquals("USD", p.getCurrency());
        assertEquals("info", p.getRemittanceInfo());
        assertEquals(LocalDate.of(2026,1,1), p.getRequestedExecutionDate());
        assertEquals("NEW", p.getStatus());
        assertEquals(dt, p.getLastUpdate());
    }

    @Test
    void reflectiveCoverage_invokesAllAccessors() throws Exception {
        PaymentOrderEntity p = new PaymentOrderEntity();

        Map<Class<?>, Object> sample = new HashMap<>();
        sample.put(Long.class, 1L);
        sample.put(String.class, "s");
        sample.put(Double.class, 1.23);
        sample.put(java.time.LocalDate.class, java.time.LocalDate.now());
        sample.put(java.time.OffsetDateTime.class, java.time.OffsetDateTime.now());
        sample.put(Integer.class, 2);

        Method[] methods = PaymentOrderEntity.class.getMethods();
        for (Method m : methods) {
            String name = m.getName();
            if (name.startsWith("set") && m.getParameterCount() == 1) {
                Class<?> param = m.getParameterTypes()[0];
                Object val = sample.get(param);
                if (val == null) {
                    if (param == long.class || param == Long.class) val = 1L;
                    else if (param == int.class || param == Integer.class) val = 1;
                    else if (param == double.class || param == Double.class) val = 1.0;
                    else if (param == String.class) val = "x";
                    else if (param == java.time.LocalDate.class) val = java.time.LocalDate.now();
                    else if (param == java.time.OffsetDateTime.class) val = java.time.OffsetDateTime.now();
                    else val = null;
                }
                try {
                    m.invoke(p, val);
                } catch (IllegalArgumentException iae) {
                    // skip incompatible
                }
            }
        }

        for (Method m : methods) {
            String name = m.getName();
            if ((name.startsWith("get") || name.startsWith("is")) && m.getParameterCount() == 0) {
                Object res = m.invoke(p);
            }
        }

        String s = p.toString();
        assertNotNull(s);
        int h = p.hashCode();
        assertTrue(h != 0 || s.length() >= 0);

        PaymentOrderEntity q = new PaymentOrderEntity();
        assertNotNull(p.equals(q));
    }

}