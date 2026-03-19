package com.demo.payments.infrastructure.web.controller;

import com.demo.payments.application.port.in.GetServiceStatusUseCase;
import com.demo.payments.domain.model.ServiceStatus;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class StatusControllerTest {

    @Test
    void status_returnsOkWithStatusName() {
        GetServiceStatusUseCase useCase = Mockito.mock(GetServiceStatusUseCase.class);
        when(useCase.getStatus()).thenReturn(ServiceStatus.UP);

        StatusController controller = new StatusController(useCase);

        Mono<ResponseEntity<String>> resp = controller.status();

        StepVerifier.create(resp)
                .assertNext(r -> {
                    assertEquals(200, r.getStatusCode().value());
                    assertEquals("UP", r.getBody());
                })
                .verifyComplete();
    }
}
