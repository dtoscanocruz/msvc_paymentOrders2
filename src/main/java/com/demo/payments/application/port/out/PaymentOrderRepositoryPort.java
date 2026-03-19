package com.demo.payments.application.port.out;

import com.demo.payments.domain.model.PaymentOrder;
import reactor.core.publisher.Mono;

public interface PaymentOrderRepositoryPort {
    Mono<PaymentOrder> save(PaymentOrder paymentOrder);
    Mono<PaymentOrder> findById(String id);
}
