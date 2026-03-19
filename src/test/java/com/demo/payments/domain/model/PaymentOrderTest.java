package com.demo.payments.domain.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import static org.junit.jupiter.api.Assertions.*;

class PaymentOrderTest {

    @Test
    void builderAndGetters_shouldSetAndReturnValues() {
        String id = "id-1";
        String externalId = "ext-1";
        String debtor = "ES123";
        String creditor = "DE456";
        Double amount = 100.5;
        String currency = "EUR";
        String remittance = "invoice 1";
        LocalDate requested = LocalDate.of(2026, 3, 31);
        String status = "PENDING";
        OffsetDateTime lastUpdate = OffsetDateTime.now();

        PaymentOrder po = PaymentOrder.builder()
                .id(id)
                .externalId(externalId)
                .debtorIban(debtor)
                .creditorIban(creditor)
                .amount(amount)
                .currency(currency)
                .remittanceInfo(remittance)
                .requestedExecutionDate(requested)
                .status(status)
                .lastUpdate(lastUpdate)
                .build();

        assertEquals(id, po.getId());
        assertEquals(externalId, po.getExternalId());
        assertEquals(debtor, po.getDebtorIban());
        assertEquals(creditor, po.getCreditorIban());
        assertEquals(amount, po.getAmount());
        assertEquals(currency, po.getCurrency());
        assertEquals(remittance, po.getRemittanceInfo());
        assertEquals(requested, po.getRequestedExecutionDate());
        assertEquals(status, po.getStatus());
        assertEquals(lastUpdate, po.getLastUpdate());
    }

    @Test
    void equalsAndHashCode_shouldBeConsistent() {
        PaymentOrder a = PaymentOrder.builder().id("1").externalId("e1").build();
        PaymentOrder b = PaymentOrder.builder().id("1").externalId("e1").build();
        PaymentOrder c = PaymentOrder.builder().id("2").externalId("e2").build();

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
    }
}
