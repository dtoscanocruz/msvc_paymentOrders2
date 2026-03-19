package com.demo.payments.application.service;

import com.demo.payments.application.port.in.PaymentOrderUseCase;
import com.demo.payments.application.port.out.PaymentOrderRepositoryPort;
import com.demo.payments.domain.model.PaymentOrder;
import com.demo.payments.application.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentOrderService implements PaymentOrderUseCase {

    private final PaymentOrderRepositoryPort repository;

    @Override
    public Mono<PaymentOrder> submitPaymentOrder(PaymentOrder paymentOrder) {
        // Set initial status and lastUpdate
        paymentOrder.setStatus("PENDING");
        paymentOrder.setLastUpdate(java.time.OffsetDateTime.now());
        return repository.save(paymentOrder);
    }

    @Override
    public Mono<PaymentOrder> getPaymentOrderStatus(String paymentOrderId) {
        return repository.findById(paymentOrderId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("PaymentOrder not found: " + paymentOrderId)));
    }
}