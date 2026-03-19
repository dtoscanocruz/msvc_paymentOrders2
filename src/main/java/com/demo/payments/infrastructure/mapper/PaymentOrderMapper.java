package com.demo.payments.infrastructure.mapper;

import com.demo.payments.domain.model.PaymentOrder;
import com.demo.payments.infrastructure.persistence.PaymentOrderEntity;
import com.demo.payments.infrastructure.rest.adapter.dto.SubmitPaymentOrderRequest;
import com.demo.payments.infrastructure.rest.adapter.dto.SubmitPaymentOrderResponse;
import com.demo.payments.infrastructure.rest.adapter.dto.GetPaymentOrderStatusResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface PaymentOrderMapper {

    @Mapping(target = "id", source = "id", qualifiedByName = "stringToLong")
    PaymentOrderEntity toEntity(PaymentOrder domain);

    @Mapping(target = "id", source = "id", qualifiedByName = "longToString")
    PaymentOrder toDomain(PaymentOrderEntity entity);

    // DTO -> domain
    PaymentOrder toDomain(SubmitPaymentOrderRequest request);

    // domain -> DTOs (domain.id is String, DTOs expect String)
    @Mapping(target = "paymentOrderId", source = "externalId")
    SubmitPaymentOrderResponse toSubmitResponse(PaymentOrder domain);

    @Mapping(target = "paymentOrderId", source = "externalId")
    GetPaymentOrderStatusResponse toStatusResponse(PaymentOrder domain);

    @Named("stringToLong")
    static Long stringToLong(String id) {
        if (id == null) return null;
        try {
            return Long.valueOf(id);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    @Named("longToString")
    static String longToString(Long id) {
        return id != null ? String.valueOf(id) : null;
    }
}