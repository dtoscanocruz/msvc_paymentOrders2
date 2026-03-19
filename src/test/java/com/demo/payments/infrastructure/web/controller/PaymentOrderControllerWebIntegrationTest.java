package com.demo.payments.infrastructure.web.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.demo.payments.application.port.in.GetServiceStatusUseCase;
import com.demo.payments.application.port.in.PaymentOrderUseCase;
import com.demo.payments.domain.model.PaymentOrder;
import com.demo.payments.domain.model.ServiceStatus;
import com.demo.payments.infrastructure.mapper.PaymentOrderMapper;
import com.demo.payments.infrastructure.rest.adapter.dto.GetPaymentOrderStatusResponse;
import com.demo.payments.infrastructure.rest.adapter.dto.SubmitPaymentOrderRequest;
import com.demo.payments.infrastructure.rest.adapter.dto.SubmitPaymentOrderResponse;

import reactor.core.publisher.Mono;

public class PaymentOrderControllerWebIntegrationTest {

    WebTestClient webTestClient;
    PaymentOrderUseCase useCase;
    PaymentOrderMapper mapper;
    GetServiceStatusUseCase statusUseCase;

    @BeforeEach
    void setup() {
        // Create Mockito mocks for dependencies
        useCase = mock(PaymentOrderUseCase.class);
        mapper = mock(PaymentOrderMapper.class);
        statusUseCase = mock(GetServiceStatusUseCase.class);

        // Instantiate controllers with mocked dependencies
        PaymentOrderController paymentController = new PaymentOrderController(useCase, mapper);
        StatusController statusController = new StatusController(statusUseCase);

        // Bind both controllers to a standalone WebTestClient
        webTestClient = WebTestClient.bindToController(paymentController, statusController)
                .configureClient()
                .baseUrl("")
                .build();
    }

    @Test
    void getStatus_endpoint_returnsUP() {
        when(statusUseCase.getStatus()).thenReturn(ServiceStatus.UP);

        webTestClient.get().uri("/status")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class).isEqualTo("UP");
    }

    @Test
    void getPaymentOrderStatus_endpoint_returnsDto() {
        String id = "int-1";
        PaymentOrder domain = PaymentOrder.builder().externalId(id).build();
        GetPaymentOrderStatusResponse dto = new GetPaymentOrderStatusResponse();
        dto.setPaymentOrderId(id);

        when(useCase.getPaymentOrderStatus(id)).thenReturn(Mono.just(domain));
        when(mapper.toStatusResponse(domain)).thenReturn(dto);

        webTestClient.get().uri("/payment-orders/{id}/status", id)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.paymentOrderId").isEqualTo(id);
    }

    @Test
    void getPaymentOrderStatus_endpoint_propagatesUseCaseError() {
        String id = "err-1";
        when(useCase.getPaymentOrderStatus(id)).thenReturn(Mono.error(new RuntimeException("usecase fail")));

        webTestClient.get().uri("/payment-orders/{id}/status", id)
                .exchange()
                .expectStatus().is5xxServerError();
    }

    @Test
    void submitPaymentOrder_endpoint_returnsCreated() {
        SubmitPaymentOrderResponse resDto = new SubmitPaymentOrderResponse();
        resDto.setPaymentOrderId("ext-2");
        PaymentOrder domain = PaymentOrder.builder().externalId("ext-2").build();

        when(mapper.toDomain(any(SubmitPaymentOrderRequest.class))).thenReturn(domain);
        when(useCase.submitPaymentOrder(domain)).thenReturn(Mono.just(domain));
        when(mapper.toSubmitResponse(domain)).thenReturn(resDto);

        webTestClient.post().uri("/payment-orders")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"remittanceInfo\":\"x\"}")
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.paymentOrderId").isEqualTo("ext-2");
    }

    @Test
    void submitPaymentOrder_endpoint_mapperThrows_returns5xx() {
        when(mapper.toDomain(any(SubmitPaymentOrderRequest.class))).thenThrow(new RuntimeException("map fail"));

        webTestClient.post().uri("/payment-orders")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"remittanceInfo\":\"x\"}")
                .exchange()
                .expectStatus().is5xxServerError();
    }

    @Test
    void submitPaymentOrder_endpoint_useCaseEmpty_resultsInEmptyBody() {
        PaymentOrder domain = PaymentOrder.builder().externalId("ext-empty").build();
        when(mapper.toDomain(any(SubmitPaymentOrderRequest.class))).thenReturn(domain);
        when(useCase.submitPaymentOrder(domain)).thenReturn(Mono.empty());

        webTestClient.post().uri("/payment-orders")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"remittanceInfo\":\"x\"}")
                .exchange()
                .expectStatus().isOk()
                .expectBody().isEmpty();
    }

    @Test
    void getPaymentOrder_endpoint_mapperThrows_returns5xx() {
        String id = "err-2";
        PaymentOrder domain = PaymentOrder.builder().externalId(id).build();
        when(useCase.getPaymentOrderStatus(id)).thenReturn(Mono.just(domain));
        when(mapper.toSubmitResponse(domain)).thenThrow(new RuntimeException("map2 fail"));

        webTestClient.get().uri("/payment-orders/{id}", id)
                .exchange()
                .expectStatus().is5xxServerError();
    }
}