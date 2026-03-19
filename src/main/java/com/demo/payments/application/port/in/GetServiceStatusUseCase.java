package com.demo.payments.application.port.in;

import com.demo.payments.domain.model.ServiceStatus;

public interface GetServiceStatusUseCase {
    ServiceStatus getStatus();
}
