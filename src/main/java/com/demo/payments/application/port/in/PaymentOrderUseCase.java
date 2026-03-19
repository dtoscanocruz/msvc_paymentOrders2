package com.demo.payments.application.port.in;

import com.demo.payments.domain.model.PaymentOrder;
import reactor.core.publisher.Mono;

public interface PaymentOrderUseCase {
    Mono<PaymentOrder> submitPaymentOrder(PaymentOrder paymentOrder);
    Mono<PaymentOrder> getPaymentOrderStatus(String paymentOrderId);
}
