package com.demo.payments.infrastructure.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import com.demo.payments.infrastructure.persistence.AuditLogEntity;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public interface SpringDataAuditRepository extends ReactiveCrudRepository<AuditLogEntity, Long> {
    Mono<AuditLogEntity> findByRequestId(String requestId);
}
