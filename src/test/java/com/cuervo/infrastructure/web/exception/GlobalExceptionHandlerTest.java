package com.cuervo.infrastructure.web.exception;

import com.cuervo.domain.exception.*;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void shouldReturnNotFoundForMissingEntity() {

        ResponseEntity<String> response =
                handler.handleEntityNotFound(
                        new EntityNotFoundException("Account not found"));

        assertEquals(404, response.getStatusCode().value());
        assertEquals("Account not found", response.getBody());
    }

    @Test
    void shouldReturnBadRequestForInvalidClient() {

        ResponseEntity<String> response =
                handler.handleInvalidClient(
                        new InvalidClientException("Client must be at least 18 years old"));

        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    void shouldReturnBadRequestForInvalidAmount() {

        assertEquals(400,
                handler.handleInvalidAmount(
                        new InvalidAmountException("Invalid amount"))
                        .getStatusCode().value());
    }

    @Test
    void shouldReturnConflictForInvalidAccountState() {

        assertEquals(409,
                handler.handleInvalidAccountState(
                        new InvalidAccountStateException("Account has balance"))
                        .getStatusCode().value());
    }

    @Test
    void shouldReturnConflictForInsufficientBalance() {

        assertEquals(409,
                handler.handleInsufficientBalance(
                        new InsufficientBalanceException("Insufficient balance"))
                        .getStatusCode().value());
    }

    @Test
    void shouldReturnBadRequestForInvalidTransfer() {

        assertEquals(400,
                handler.handleInvalidTransfer(
                        new InvalidTransferException("Same account"))
                        .getStatusCode().value());
    }

    @Test
    void shouldReturnConflictForDatabaseIntegrityViolation() {

        assertEquals(409,
                handler.handleDataIntegrityViolation(
                        new DataIntegrityViolationException("duplicate"))
                        .getStatusCode().value());
    }
}
