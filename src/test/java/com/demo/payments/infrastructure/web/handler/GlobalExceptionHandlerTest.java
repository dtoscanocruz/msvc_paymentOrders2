package com.demo.payments.infrastructure.web.handler;

import com.demo.payments.application.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleException_returnsInternalError() throws Exception {
        Exception ex = new Exception("boom");
        ResponseEntity<?> resp = handler.handleException(ex);
        assertEquals(500, resp.getStatusCode().value());
        Object body = resp.getBody();
        assertNotNull(body);
        Method getCode = body.getClass().getMethod("getCode");
        Method getMessage = body.getClass().getMethod("getMessage");
        assertEquals("INTERNAL_ERROR", getCode.invoke(body));
        assertEquals("boom", getMessage.invoke(body));
    }

    @Test
    void handleNotFound_returnsNotFound() throws Exception {
        ResourceNotFoundException ex = new ResourceNotFoundException("not here");
        ResponseEntity<?> resp = handler.handleNotFound(ex);
        assertEquals(404, resp.getStatusCode().value());
        Object body = resp.getBody();
        assertNotNull(body);
        Method getCode = body.getClass().getMethod("getCode");
        Method getMessage = body.getClass().getMethod("getMessage");
        assertEquals("NOT_FOUND", getCode.invoke(body));
        assertEquals("not here", getMessage.invoke(body));
    }

    @Test
    void handleBadRequest_withIllegalArgument_returnsBadRequest() throws Exception {
        IllegalArgumentException ex = new IllegalArgumentException("bad arg");
        ResponseEntity<?> resp = handler.handleBadRequest(ex);
        assertEquals(400, resp.getStatusCode().value());
        Object body = resp.getBody();
        assertNotNull(body);
        Method getCode = body.getClass().getMethod("getCode");
        Method getMessage = body.getClass().getMethod("getMessage");
        assertEquals("BAD_REQUEST", getCode.invoke(body));
        assertEquals("bad arg", getMessage.invoke(body));
    }
}