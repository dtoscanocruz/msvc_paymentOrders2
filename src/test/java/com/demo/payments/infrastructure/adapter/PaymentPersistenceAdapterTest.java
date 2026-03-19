package com.demo.payments.infrastructure.adapter;

import com.demo.payments.domain.model.PaymentOrder;
import com.demo.payments.infrastructure.persistence.PaymentOrderEntity;
import com.demo.payments.infrastructure.repository.SpringDataPaymentRepository;
import com.demo.payments.infrastructure.mapper.PaymentOrderMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PaymentPersistenceAdapterTest {

    SpringDataPaymentRepository repository;
    PaymentOrderMapper mapper;
    PaymentPersistenceAdapter adapter;

    @BeforeEach
    void setup() {
        repository = mock(SpringDataPaymentRepository.class);
        mapper = mock(PaymentOrderMapper.class);
        adapter = new PaymentPersistenceAdapter(repository, mapper);
    }

    @Test
    void save_mapsEntityAndReturnsDomain() {
        PaymentOrder domain = PaymentOrder.builder()
                .id("1")
                .externalId("ext-1")
                .debtorIban("DE111")
                .creditorIban("DE222")
                .amount(100.0)
                .currency("EUR")
                .requestedExecutionDate(LocalDate.now())
                .status("NEW")
                .lastUpdate(OffsetDateTime.now())
                .build();

        PaymentOrderEntity entity = PaymentOrderEntity.builder()
                .id(10L)
                .externalId("ext-1")
                .debtorIban(domain.getDebtorIban())
                .creditorIban(domain.getCreditorIban())
                .amount(domain.getAmount())
                .currency(domain.getCurrency())
                .requestedExecutionDate(domain.getRequestedExecutionDate())
                .status(domain.getStatus())
                .lastUpdate(domain.getLastUpdate())
                .build();

        when(mapper.toEntity(domain)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(Mono.just(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        PaymentOrder saved = adapter.save(domain).block();

        assertNotNull(saved);
        assertEquals(domain.getExternalId(), saved.getExternalId());
        verify(mapper).toEntity(domain);
        verify(repository).save(entity);
        verify(mapper).toDomain(entity);
    }

    @Test
    void findById_returnsDomainWhenPresent() {
        String externalId = "ext-2";
        PaymentOrderEntity entity = PaymentOrderEntity.builder()
                .id(20L)
                .externalId(externalId)
                .build();
        PaymentOrder domain = PaymentOrder.builder().id("20").externalId(externalId).build();

        when(repository.findByExternalId(externalId)).thenReturn(Mono.just(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        PaymentOrder found = adapter.findById(externalId).block();
        assertNotNull(found);
        assertEquals(externalId, found.getExternalId());
        verify(repository).findByExternalId(externalId);
        verify(mapper).toDomain(entity);
    }

    @Test
    void findById_returnsEmptyWhenNotFound() {
        String externalId = "missing";
        when(repository.findByExternalId(externalId)).thenReturn(Mono.empty());

        PaymentOrder found = adapter.findById(externalId).block();
        assertNull(found);
        verify(repository).findByExternalId(externalId);
        verifyNoInteractions(mapper);
    }
}
