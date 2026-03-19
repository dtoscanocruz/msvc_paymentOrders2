package com.demo.payments.infrastructure.web.handler;

import com.demo.payments.infrastructure.rest.adapter.dto.ErrorResponse;
import com.demo.payments.application.exception.ResourceNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebInputException;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    @ResponseBody
    public ResponseEntity<ErrorResponse> handleException(Exception ex) {
        ErrorResponse e = new ErrorResponse();
        e.setCode("INTERNAL_ERROR");
        e.setMessage(ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseBody
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        ErrorResponse e = new ErrorResponse();
        e.setCode("NOT_FOUND");
        e.setMessage(ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e);
    }

    @ExceptionHandler({WebExchangeBindException.class, ServerWebInputException.class, IllegalArgumentException.class})
    @ResponseBody
    public ResponseEntity<ErrorResponse> handleBadRequest(Exception ex) {
        ErrorResponse e = new ErrorResponse();
        e.setCode("BAD_REQUEST");
        String msg = ex.getMessage();
        // For bind exceptions, provide a concise message
        if (ex instanceof WebExchangeBindException) {
            WebExchangeBindException webEx = (WebExchangeBindException) ex;
            msg = webEx.getFieldErrors().stream()
                    .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                    .reduce((a, b) -> a + "; " + b).orElse(webEx.getMessage());
        }
        e.setMessage(msg);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e);
    }
}