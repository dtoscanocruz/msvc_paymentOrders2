package com.demo.payments.infrastructure.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

import com.demo.payments.infrastructure.persistence.PaymentOrderEntity;

import reactor.core.publisher.Mono;

@Repository
public interface SpringDataPaymentRepository extends ReactiveCrudRepository<PaymentOrderEntity, Long> {
	
	/**
     * Busca una orden por su ID de negocio (externalId).
     * @param externalId El ID que viene del dominio.
     * @return Un Mono con la entidad encontrada o vacío.
     */
    Mono<PaymentOrderEntity> findByExternalId(String externalId);
}
