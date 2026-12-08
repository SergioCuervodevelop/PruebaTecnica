package com.cuervo.application.service.account;

import com.cuervo.domain.enums.AccountStatus;
import com.cuervo.domain.enums.AccountType;
import com.cuervo.domain.exception.EntityNotFoundException;
import com.cuervo.domain.exception.InvalidAccountStateException;
import com.cuervo.domain.model.Account;
import com.cuervo.domain.port.out.AccountRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CancelAccountServiceTest {

    private AccountRepositoryPort accountRepositoryPort;
    private CancelAccountService cancelAccountService;

    @BeforeEach
    void setUp() {
        accountRepositoryPort = mock(AccountRepositoryPort.class);
        cancelAccountService = new CancelAccountService(accountRepositoryPort);

        when(accountRepositoryPort.save(any(Account.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void shouldCancelAccountWithZeroBalance() {

        Account account = new Account(AccountType.SAVINGS, "5312345678", 1L);

        when(accountRepositoryPort.findByAccountNumber("5312345678"))
                .thenReturn(Optional.of(account));

        Account result = cancelAccountService.cancel("5312345678");

        assertEquals(AccountStatus.CANCELLED, result.getStatus());
        verify(accountRepositoryPort).save(account);
    }

    @Test
    void shouldRejectCancellationWhenAccountHasBalance() {

        Account account = new Account(AccountType.SAVINGS, "5312345678", 1L);
        account.deposit(new BigDecimal("1000"));

        when(accountRepositoryPort.findByAccountNumber("5312345678"))
                .thenReturn(Optional.of(account));

        assertThrows(
                InvalidAccountStateException.class,
                () -> cancelAccountService.cancel("5312345678")
        );

        assertEquals(AccountStatus.ACTIVE, account.getStatus());
        verify(accountRepositoryPort, never()).save(any(Account.class));
    }

    @Test
    void shouldRejectCancellationOfAlreadyCancelledAccount() {

        Account account = new Account(AccountType.CHECKING, "3312345678", 1L);
        account.cancel();

        when(accountRepositoryPort.findByAccountNumber("3312345678"))
                .thenReturn(Optional.of(account));

        assertThrows(
                InvalidAccountStateException.class,
                () -> cancelAccountService.cancel("3312345678")
        );
    }

    @Test
    void shouldThrowExceptionWhenAccountDoesNotExist() {

        when(accountRepositoryPort.findByAccountNumber("5300000000"))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> cancelAccountService.cancel("5300000000")
        );
    }
}
