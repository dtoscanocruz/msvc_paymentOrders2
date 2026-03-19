package com.demo.payments.infrastructure.adapter;

import com.demo.payments.domain.model.AuditLog;
import com.demo.payments.infrastructure.persistence.AuditLogEntity;
import com.demo.payments.infrastructure.repository.SpringDataAuditRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuditPersistenceAdapterTest {

    SpringDataAuditRepository repository;
    AuditPersistenceAdapter adapter;

    @BeforeEach
    void setup() {
        repository = mock(SpringDataAuditRepository.class);
        adapter = new AuditPersistenceAdapter(repository);
    }

    @Test
    void save_mapsAndReturnsAuditLog() {
        AuditLog audit = AuditLog.builder()
                .id(1L)
                .requestId("r1")
                .path("/x")
                .method("POST")
                .username("u")
                .status(200)
                .errorMessage(null)
                .payload("p")
                .startedAt(LocalDateTime.now())
                .endedAt(LocalDateTime.now())
                .elapsedMs(10L)
                .traceId("t1")
                .createdAt(LocalDateTime.now())
                .build();

        AuditLogEntity entity = AuditLogEntity.builder()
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

        when(repository.save(any(AuditLogEntity.class))).thenReturn(Mono.just(entity));

        AuditLog saved = adapter.save(audit).block();
        assertNotNull(saved);
        assertEquals(audit.getRequestId(), saved.getRequestId());
        verify(repository).save(any(AuditLogEntity.class));
    }
}
