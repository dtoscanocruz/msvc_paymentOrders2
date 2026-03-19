package com.demo.payments.infrastructure.adapter;

import com.demo.payments.application.port.out.AuditLogPort;
import com.demo.payments.domain.model.AuditLog;
import com.demo.payments.infrastructure.persistence.AuditLogEntity;
import com.demo.payments.infrastructure.repository.SpringDataAuditRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AuditPersistenceAdapter implements AuditLogPort {

    private final SpringDataAuditRepository repository;

    @Override
    public Mono<AuditLog> save(AuditLog audit) {
        AuditLogEntity e = AuditLogEntity.builder()
                .id(audit.getId())
                .requestId(audit.getRequestId())
                .path(audit.getPath())
                .method(audit.getMethod())
                .username(audit.getUsername())
                .status(audit.getStatus())
                .errorMessage(audit.getErrorMessage())
                .payload(audit.getPayload())
                .startedAt(audit.getStartedAt())
                .endedAt(audit.getEndedAt())
                .elapsedMs(audit.getElapsedMs())
                .traceId(audit.getTraceId())
                .createdAt(audit.getCreatedAt())
                .build();
        return repository.save(e)
                .map(saved -> AuditLog.builder()
                        .id(saved.getId())
                        .requestId(saved.getRequestId())
                        .path(saved.getPath())
                        .method(saved.getMethod())
                        .username(saved.getUsername())
                        .status(saved.getStatus())
                        .errorMessage(saved.getErrorMessage())
                        .payload(saved.getPayload())
                        .startedAt(saved.getStartedAt())
                        .endedAt(saved.getEndedAt())
                        .elapsedMs(saved.getElapsedMs())
                        .traceId(saved.getTraceId())
                        .createdAt(saved.getCreatedAt())
                        .build());
    }
}