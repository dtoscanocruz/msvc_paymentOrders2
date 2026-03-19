package com.demo.payments.domain.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class AuditLogTest {

    @Test
    void builderAndGetters_shouldSetAndReturnValues() {
        AuditLog a = AuditLog.builder()
                .id(10L)
                .requestId("req-1")
                .path("/test")
                .method("GET")
                .username("user")
                .status(200)
                .errorMessage(null)
                .payload("q=1")
                .startedAt(LocalDateTime.now())
                .endedAt(LocalDateTime.now())
                .elapsedMs(123L)
                .traceId("trace-1")
                .build();

        assertEquals(10L, a.getId());
        assertEquals("req-1", a.getRequestId());
        assertEquals("/test", a.getPath());
        assertEquals("GET", a.getMethod());
        assertEquals("user", a.getUsername());
        assertEquals(200, a.getStatus());
        assertNull(a.getErrorMessage());
        assertEquals("q=1", a.getPayload());
        assertNotNull(a.getStartedAt());
        assertNotNull(a.getEndedAt());
        assertEquals(123L, a.getElapsedMs());
        assertEquals("trace-1", a.getTraceId());
    }
}
