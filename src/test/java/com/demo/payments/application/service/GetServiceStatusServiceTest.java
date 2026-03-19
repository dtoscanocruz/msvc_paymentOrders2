package com.demo.payments.application.service;

import com.demo.payments.domain.model.ServiceStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GetServiceStatusServiceTest {

    @Test
    void getStatus_returnsUP() {
        GetServiceStatusService svc = new GetServiceStatusService();
        ServiceStatus status = svc.getStatus();
        assertEquals(ServiceStatus.UP, status);
    }
}
