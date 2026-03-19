package com.demo.payments.infrastructure.web.controller;

import com.demo.payments.application.port.in.PaymentOrderUseCase;
import com.demo.payments.domain.model.PaymentOrder;
import com.demo.payments.infrastructure.mapper.PaymentOrderMapper;
import com.demo.payments.infrastructure.rest.adapter.dto.GetPaymentOrderStatusResponse;
import com.demo.payments.infrastructure.rest.adapter.dto.SubmitPaymentOrderRequest;
import com.demo.payments.infrastructure.rest.adapter.dto.SubmitPaymentOrderResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class PaymentOrderControllerTest {

    private PaymentOrderUseCase useCase;
    private PaymentOrderMapper mapper;
    private PaymentOrderController controller;

    @BeforeEach
    void setUp() {
        useCase = mock(PaymentOrderUseCase.class);
        mapper = mock(PaymentOrderMapper.class);
        controller = new PaymentOrderController(useCase, mapper);
    }

    @Test
    void getPaymentOrderStatus_returnsOkWhenFound() throws Exception {
        String id = "123";
        PaymentOrder domain = PaymentOrder.builder().id("1").externalId("ext-123").status("CREATED").build();
        GetPaymentOrderStatusResponse dto = new GetPaymentOrderStatusResponse();
        dto.setPaymentOrderId(domain.getExternalId());
        dto.setStatus(domain.getStatus());

        when(useCase.getPaymentOrderStatus(id)).thenReturn(Mono.just(domain));
        when(mapper.toStatusResponse(domain)).thenReturn(dto);

        Mono<ResponseEntity<GetPaymentOrderStatusResponse>> result = controller.getPaymentOrderStatus(id, mock(ServerWebExchange.class));

        StepVerifier.create(result)
                .expectNextMatches(resp -> resp.getStatusCode().is2xxSuccessful() && resp.getBody().getPaymentOrderId().equals("ext-123"))
                .verifyComplete();
    }

    @Test
    void submitPaymentOrder_returnsCreated() throws Exception {
        SubmitPaymentOrderRequest request = new SubmitPaymentOrderRequest();
        request.setDebtorIban("DE89");
        PaymentOrder domain = PaymentOrder.builder().externalId("ext-456").amount(100.0).status("CREATED").build();
        SubmitPaymentOrderResponse responseDto = new SubmitPaymentOrderResponse();
        responseDto.setPaymentOrderId(domain.getExternalId());

        when(mapper.toDomain(ArgumentMatchers.any(SubmitPaymentOrderRequest.class))).thenReturn(domain);
        when(useCase.submitPaymentOrder(domain)).thenReturn(Mono.just(domain));
        when(mapper.toSubmitResponse(domain)).thenReturn(responseDto);

        Mono<ResponseEntity<SubmitPaymentOrderResponse>> result = controller.submitPaymentOrder(Mono.just(request), mock(ServerWebExchange.class));

        StepVerifier.create(result)
                .expectNextMatches(resp -> resp.getStatusCode().value() == 201 && resp.getBody().getPaymentOrderId().equals("ext-456"))
                .verifyComplete();
    }

    @Test
    void getPaymentOrder_returnsEmptyWhenNotFound() throws Exception {
        String id = "not-exist";
        when(useCase.getPaymentOrderStatus(id)).thenReturn(Mono.empty());

        Mono<ResponseEntity<SubmitPaymentOrderResponse>> result = controller.getPaymentOrder(id, mock(ServerWebExchange.class));

        StepVerifier.create(result)
                .verifyComplete();
    }

}