package com.demo.payments.domain.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {
    private Long id;
    private String requestId;
    private String path;
    private String method;
    private String username;
    private Integer status;
    private String errorMessage;
    private String payload;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private Long elapsedMs;
    private String traceId;
    private LocalDateTime createdAt;
}