package com.cuervo.application.service.client;

import com.cuervo.domain.enums.ClientStatus;
import com.cuervo.domain.enums.IdentificationType;
import com.cuervo.domain.exception.EntityNotFoundException;
import com.cuervo.domain.exception.InvalidClientException;
import com.cuervo.domain.model.Client;
import com.cuervo.domain.port.out.ClientRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RestoreClientServiceTest {

    private ClientRepositoryPort clientRepositoryPort;
    private RestoreClientService restoreClientService;

    @BeforeEach
    void setUp() {
        clientRepositoryPort = mock(ClientRepositoryPort.class);
        restoreClientService = new RestoreClientService(clientRepositoryPort);

        when(clientRepositoryPort.save(any(Client.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private Client client() {
        return new Client(
                IdentificationType.CC,
                "1075234567",
                "Sergio",
                "Cuervo",
                "sergio@test.com",
                LocalDate.of(1995, 5, 10)
        );
    }

    @Test
    void shouldRestoreDeletedClient() {

        Client client = client();
        client.delete();

        when(clientRepositoryPort
                .findByIdentificationTypeAndIdentificationNumber(
                        IdentificationType.CC, "1075234567"))
                .thenReturn(Optional.of(client));

        Client result = restoreClientService.restore(
                IdentificationType.CC,
                "1075234567"
        );

        assertEquals(ClientStatus.ACTIVE, result.getStatus());
        verify(clientRepositoryPort).save(client);
    }

    @Test
    void shouldRejectRestoreOfActiveClient() {

        when(clientRepositoryPort
                .findByIdentificationTypeAndIdentificationNumber(
                        IdentificationType.CC, "1075234567"))
                .thenReturn(Optional.of(client()));

        assertThrows(
                InvalidClientException.class,
                () -> restoreClientService.restore(
                        IdentificationType.CC,
                        "1075234567"
                )
        );

        verify(clientRepositoryPort, never()).save(any(Client.class));
    }

    @Test
    void shouldThrowExceptionWhenClientDoesNotExist() {

        when(clientRepositoryPort
                .findByIdentificationTypeAndIdentificationNumber(
                        IdentificationType.CC, "9999999999"))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> restoreClientService.restore(
                        IdentificationType.CC,
                        "9999999999"
                )
        );
    }
}
