package com.demo.payments.infrastructure.adapter;

import com.demo.payments.application.port.out.PaymentOrderRepositoryPort;
import com.demo.payments.domain.model.PaymentOrder;
import com.demo.payments.infrastructure.persistence.PaymentOrderEntity;
import com.demo.payments.infrastructure.repository.SpringDataPaymentRepository;
import com.demo.payments.infrastructure.mapper.PaymentOrderMapper;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import java.util.UUID;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class PaymentPersistenceAdapter implements PaymentOrderRepositoryPort {

    private final SpringDataPaymentRepository repository;
    private final PaymentOrderMapper mapper;

    @Override
    public Mono<PaymentOrder> save(PaymentOrder paymentOrder) {
        PaymentOrderEntity entity = mapper.toEntity(paymentOrder);
        return repository.save(entity).map(mapper::toDomain);
    }

    @Override
    public Mono<PaymentOrder> findById(String id) {
        return repository.findByExternalId(id).map(mapper::toDomain);
    }
}