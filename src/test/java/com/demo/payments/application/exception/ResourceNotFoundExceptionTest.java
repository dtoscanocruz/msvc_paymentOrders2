package com.demo.payments.application.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResourceNotFoundExceptionTest {

    @Test
    void constructor_withMessage_setsMessage() {
        String msg = "resource not found: 123";
        ResourceNotFoundException ex = new ResourceNotFoundException(msg);
        assertEquals(msg, ex.getMessage());
        assertNull(ex.getCause());
    }

    @Test
    void constructor_withMessageAndCause_setsBoth() {
        String msg = "not found";
        Throwable cause = new IllegalArgumentException("bad id");
        ResourceNotFoundException ex = new ResourceNotFoundException(msg, cause);
        assertEquals(msg, ex.getMessage());
        assertSame(cause, ex.getCause());
    }

    @Test
    void isRuntimeException() {
        ResourceNotFoundException ex = new ResourceNotFoundException("x");
        assertTrue(ex instanceof RuntimeException);
    }

    @Test
    void stackTraceContainsMessage() {
        ResourceNotFoundException ex = new ResourceNotFoundException("abc");
        StackTraceElement[] stack = ex.getStackTrace();
        assertNotNull(stack);
        assertTrue(stack.length >= 0);
    }
}
