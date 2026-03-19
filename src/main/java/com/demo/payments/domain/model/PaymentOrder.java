package com.demo.payments.domain.model;

import java.time.OffsetDateTime;
import java.time.LocalDate;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentOrder {
    private String id;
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