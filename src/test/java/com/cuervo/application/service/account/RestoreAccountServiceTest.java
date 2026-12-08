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

class RestoreAccountServiceTest {

    private AccountRepositoryPort accountRepositoryPort;
    private RestoreAccountService restoreAccountService;

    @BeforeEach
    void setUp() {
        accountRepositoryPort = mock(AccountRepositoryPort.class);
        restoreAccountService = new RestoreAccountService(accountRepositoryPort);

        when(accountRepositoryPort.save(any(Account.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void shouldRestoreCancelledAccount() {

        Account account = new Account(AccountType.SAVINGS, "5312345678", 1L);
        account.cancel();

        when(accountRepositoryPort.findByAccountNumber("5312345678"))
                .thenReturn(Optional.of(account));

        Account result = restoreAccountService.restore("5312345678");

        assertEquals(AccountStatus.ACTIVE, result.getStatus());
        verify(accountRepositoryPort).save(account);
    }

    @Test
    void shouldRejectRestoreOfAccountThatIsNotCancelled() {

        Account account = new Account(AccountType.SAVINGS, "5312345678", 1L);

        when(accountRepositoryPort.findByAccountNumber("5312345678"))
                .thenReturn(Optional.of(account));

        assertThrows(
                InvalidAccountStateException.class,
                () -> restoreAccountService.restore("5312345678")
        );

        verify(accountRepositoryPort, never()).save(any(Account.class));
    }

    @Test
    void shouldThrowExceptionWhenAccountDoesNotExist() {

        when(accountRepositoryPort.findByAccountNumber("5300000000"))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> restoreAccountService.restore("5300000000")
        );
    }
}
