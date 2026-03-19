package com.demo.payments.application.port.out;

import com.demo.payments.domain.model.AuditLog;
import reactor.core.publisher.Mono;

public interface AuditLogPort {
    Mono<AuditLog> save(AuditLog audit);
}
