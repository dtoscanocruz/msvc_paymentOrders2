package com.demo.payments.infrastructure.web.controller;

import com.demo.payments.application.port.in.GetServiceStatusUseCase;
import com.demo.payments.domain.model.ServiceStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class StatusController {

    private final GetServiceStatusUseCase statusUseCase;

    @GetMapping("/status")
    public Mono<ResponseEntity<String>> status() {
        ServiceStatus s = statusUseCase.getStatus();
        return Mono.just(ResponseEntity.ok(s.name()));
    }
}