package com.demo.payments.infrastructure.persistence;

import java.time.LocalDate;
import java.time.OffsetDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Table("payment_orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentOrderEntity {
    @Id
    private Long id;
    @Column("external_id")
    private String externalId;
    private String debtorIban;
    private String creditorIban;
    private Double amount;
    private String currency;
    private String remittanceInfo;
    private LocalDate requestedExecutionDate;
    private String status;
    private OffsetDateTime lastUpdate;
}