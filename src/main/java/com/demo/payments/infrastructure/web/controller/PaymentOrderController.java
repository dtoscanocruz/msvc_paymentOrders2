package com.demo.payments.infrastructure.web.controller;

import com.demo.payments.infrastructure.rest.adapter.api.PaymentOrderApi;
import com.demo.payments.infrastructure.rest.adapter.dto.SubmitPaymentOrderRequest;
import com.demo.payments.infrastructure.rest.adapter.dto.SubmitPaymentOrderResponse;
import com.demo.payments.infrastructure.rest.adapter.dto.GetPaymentOrderStatusResponse;
import com.demo.payments.infrastructure.mapper.PaymentOrderMapper;
import com.demo.payments.application.port.in.PaymentOrderUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class PaymentOrderController implements PaymentOrderApi {

    private final PaymentOrderUseCase useCase;
    private final PaymentOrderMapper mapper;

    @Override
    public Mono<ResponseEntity<GetPaymentOrderStatusResponse>> getPaymentOrderStatus(String paymentOrderId, ServerWebExchange exchange) throws Exception {
        return useCase.getPaymentOrderStatus(paymentOrderId)
                .map(mapper::toStatusResponse)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<SubmitPaymentOrderResponse>> submitPaymentOrder(Mono<SubmitPaymentOrderRequest> submitPaymentOrderRequest, ServerWebExchange exchange) throws Exception {
        return submitPaymentOrderRequest
                .map(mapper::toDomain)
                .flatMap(useCase::submitPaymentOrder)
                .map(mapper::toSubmitResponse)
                .map(r -> ResponseEntity.status(201).body(r));
    }

    @Override
    public Mono<ResponseEntity<SubmitPaymentOrderResponse>> getPaymentOrder(String paymentOrderId, ServerWebExchange exchange) throws Exception {
        return useCase.getPaymentOrderStatus(paymentOrderId)
                .map(mapper::toSubmitResponse)
                .map(ResponseEntity::ok);
    }
}