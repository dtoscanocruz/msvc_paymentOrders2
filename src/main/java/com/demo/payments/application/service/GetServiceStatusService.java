package com.demo.payments.application.service;

import com.demo.payments.application.port.in.GetServiceStatusUseCase;
import com.demo.payments.domain.model.ServiceStatus;
import org.springframework.stereotype.Service;

@Service
public class GetServiceStatusService implements GetServiceStatusUseCase {

    @Override
    public ServiceStatus getStatus() {
        // Simple implementation - always UP for now
        return ServiceStatus.UP;
    }
}
