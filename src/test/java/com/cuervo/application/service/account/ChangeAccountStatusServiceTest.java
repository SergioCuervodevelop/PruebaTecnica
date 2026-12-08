package com.cuervo.application.service.account;

import com.cuervo.domain.enums.AccountStatus;
import com.cuervo.domain.enums.AccountType;
import com.cuervo.domain.exception.EntityNotFoundException;
import com.cuervo.domain.exception.InvalidAccountStateException;
import com.cuervo.domain.model.Account;
import com.cuervo.domain.port.out.AccountRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ChangeAccountStatusServiceTest {

    private AccountRepositoryPort accountRepositoryPort;
    private ChangeAccountStatusService changeAccountStatusService;

    @BeforeEach
    void setUp() {
        accountRepositoryPort = mock(AccountRepositoryPort.class);
        changeAccountStatusService =
                new ChangeAccountStatusService(accountRepositoryPort);

        when(accountRepositoryPort.save(any(Account.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private Account account() {
        Account account = new Account(AccountType.SAVINGS, "5312345678", 1L);
        when(accountRepositoryPort.findByAccountNumber("5312345678"))
                .thenReturn(Optional.of(account));
        return account;
    }

    @Test
    void shouldDeactivateActiveAccount() {

        account();

        Account result = changeAccountStatusService.change(
                "5312345678",
                AccountStatus.INACTIVE
        );

        assertEquals(AccountStatus.INACTIVE, result.getStatus());
    }

    @Test
    void shouldActivateInactiveAccount() {

        Account account = account();
        account.deactivate();

        Account result = changeAccountStatusService.change(
                "5312345678",
                AccountStatus.ACTIVE
        );

        assertEquals(AccountStatus.ACTIVE, result.getStatus());
    }

    @Test
    void shouldRejectCancellingThroughStatusChange() {

        account();

        assertThrows(
                InvalidAccountStateException.class,
                () -> changeAccountStatusService.change(
                        "5312345678",
                        AccountStatus.CANCELLED
                )
        );

        verify(accountRepositoryPort, never()).save(any(Account.class));
    }

    @Test
    void shouldRejectActivatingCancelledAccount() {

        Account account = account();
        account.cancel();

        assertThrows(
                InvalidAccountStateException.class,
                () -> changeAccountStatusService.change(
                        "5312345678",
                        AccountStatus.ACTIVE
                )
        );
    }

    @Test
    void shouldThrowExceptionWhenAccountDoesNotExist() {

        when(accountRepositoryPort.findByAccountNumber("5300000000"))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> changeAccountStatusService.change(
                        "5300000000",
                        AccountStatus.INACTIVE
                )
        );
    }
}
