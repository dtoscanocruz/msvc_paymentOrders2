package com.demo.payments.infrastructure.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDateTime;

@Table("audit_log")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLogEntity {
    @Id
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