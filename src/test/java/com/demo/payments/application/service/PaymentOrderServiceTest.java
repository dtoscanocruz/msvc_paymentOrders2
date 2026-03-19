package com.demo.payments.application.service;

import com.demo.payments.application.exception.ResourceNotFoundException;
import com.demo.payments.application.port.out.PaymentOrderRepositoryPort;
import com.demo.payments.domain.model.PaymentOrder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentCaptor;

class PaymentOrderServiceTest {

    PaymentOrderRepositoryPort repository;
    PaymentOrderService service;

    @BeforeEach
    void setup() {
        repository = mock(PaymentOrderRepositoryPort.class);
        service = new PaymentOrderService(repository);
    }

    @Test
    void submitPaymentOrder_setsStatusAndCallsSave() {
        PaymentOrder p = PaymentOrder.builder()
                .id(null)
                .externalId("ext-1")
                .amount(10.0)
                .currency("EUR")
                .requestedExecutionDate(LocalDate.now())
                .build();

        when(repository.save(any())).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        PaymentOrder res = service.submitPaymentOrder(p).block();
        assertNotNull(res);
        assertEquals("PENDING", res.getStatus());
        assertNotNull(res.getLastUpdate());
        verify(repository).save(any());
    }

    @Test
    void getPaymentOrderStatus_returnsWhenFound() {
        String id = "ext-1";
        PaymentOrder p = PaymentOrder.builder().id("1").externalId(id).build();
        when(repository.findById(id)).thenReturn(Mono.just(p));

        PaymentOrder res = service.getPaymentOrderStatus(id).block();
        assertNotNull(res);
        assertEquals(id, res.getExternalId());
    }

    @Test
    void getPaymentOrderStatus_throwsWhenNotFound() {
        String id = "missing";
        when(repository.findById(id)).thenReturn(Mono.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.getPaymentOrderStatus(id).block());
        assertTrue(ex.getCause() instanceof ResourceNotFoundException || ex instanceof ResourceNotFoundException);
    }

    @Test
    void submitPaymentOrder_returnsRepositoryResultWhenDifferent() {
        PaymentOrder p = PaymentOrder.builder()
                .externalId("ext-2")
                .build();

        PaymentOrder saved = PaymentOrder.builder()
                .id("100")
                .externalId("ext-2")
                .status("SAVED")
                .lastUpdate(OffsetDateTime.now())
                .build();

        when(repository.save(any())).thenReturn(Mono.just(saved));

        OffsetDateTime before = OffsetDateTime.now().minusSeconds(2);
        PaymentOrder res = service.submitPaymentOrder(p).block();

        assertNotNull(res);
        assertEquals("100", res.getId());
        // verify that the object passed to repository had status set to PENDING and a lastUpdate
        ArgumentCaptor<PaymentOrder> captor = ArgumentCaptor.forClass(PaymentOrder.class);
        verify(repository).save(captor.capture());
        PaymentOrder passed = captor.getValue();
        assertEquals("PENDING", passed.getStatus());
        assertNotNull(passed.getLastUpdate());
        assertTrue(passed.getLastUpdate().isAfter(before));
    }

    @Test
    void submitPaymentOrder_propagatesRepositoryError() {
        PaymentOrder p = PaymentOrder.builder().externalId("ext-3").build();
        when(repository.save(any())).thenReturn(Mono.error(new RuntimeException("db failure")));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.submitPaymentOrder(p).block());
        String msg = ex.getMessage();
        boolean contains = msg != null && msg.contains("db failure");
        boolean causeContains = ex.getCause() != null && ex.getCause().getMessage().contains("db failure");
        assertTrue(contains || causeContains);
    }

    @Test
    void getPaymentOrderStatus_throwsResourceNotFoundWithCorrectMessage() {
        String id = "not-here";
        when(repository.findById(id)).thenReturn(Mono.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.getPaymentOrderStatus(id).block());
        Throwable root = ex.getCause() != null ? ex.getCause() : ex;
        assertTrue(root instanceof ResourceNotFoundException);
        assertEquals("PaymentOrder not found: " + id, root.getMessage());
    }

    // Additional tests to increase coverage

    @Test
    void submitPaymentOrder_overwritesExistingLastUpdate() {
        PaymentOrder p = PaymentOrder.builder()
                .externalId("ext-4")
                .lastUpdate(OffsetDateTime.MIN)
                .build();

        when(repository.save(any())).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        PaymentOrder res = service.submitPaymentOrder(p).block();
        assertNotNull(res);
        assertEquals("PENDING", res.getStatus());
        assertNotNull(res.getLastUpdate());
        assertNotEquals(OffsetDateTime.MIN, res.getLastUpdate());
    }

    @Test
    void getPaymentOrderStatus_propagatesRepositoryError() {
        String id = "err";
        when(repository.findById(id)).thenReturn(Mono.error(new RuntimeException("repo fail")));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.getPaymentOrderStatus(id).block());
        String msg = ex.getMessage();
        boolean contains = msg != null && msg.contains("repo fail");
        boolean causeContains = ex.getCause() != null && ex.getCause().getMessage().contains("repo fail");
        assertTrue(contains || causeContains);
    }

    @Test
    void submitPaymentOrder_nullPayment_throwsNpe() {
        // calling with null should throw NPE when trying to setStatus
        assertThrows(NullPointerException.class, () -> service.submitPaymentOrder(null).block());
    }
}