package com.cuervo.application.service.client;

import com.cuervo.domain.enums.IdentificationType;
import com.cuervo.domain.exception.EntityNotFoundException;
import com.cuervo.domain.exception.InvalidClientException;
import com.cuervo.domain.model.Client;
import com.cuervo.domain.port.out.ClientRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UpdateClientServiceTest {

    private ClientRepositoryPort clientRepositoryPort;
    private UpdateClientService updateClientService;

    @BeforeEach
    void setUp() {
        clientRepositoryPort = mock(ClientRepositoryPort.class);
        updateClientService = new UpdateClientService(clientRepositoryPort);

        when(clientRepositoryPort.save(any(Client.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private Client existingClient() {
        Client client = new Client(
                IdentificationType.CC,
                "1075234567",
                "Sergio",
                "Cuervo",
                "sergio@test.com",
                LocalDate.of(1995, 5, 10)
        );
        client.setId(1L);
        client.setUpdatedAt(LocalDateTime.of(2024, 1, 1, 0, 0));
        return client;
    }

    @Test
    void shouldUpdateClientAndRecalculateModificationDate() {

        Client client = existingClient();
        LocalDateTime previousUpdatedAt = client.getUpdatedAt();
        LocalDateTime createdAt = client.getCreatedAt();

        when(clientRepositoryPort
                .findByIdentificationTypeAndIdentificationNumber(
                        IdentificationType.CC, "1075234567"))
                .thenReturn(Optional.of(client));

        Client result = updateClientService.execute(
                IdentificationType.CC,
                "1075234567",
                Client.forUpdate("Andres", "Gomez", "andres@test.com")
        );

        assertEquals("Andres", result.getFirstName());
        assertEquals("Gomez", result.getLastName());
        assertEquals("andres@test.com", result.getEmail());
        assertTrue(result.getUpdatedAt().isAfter(previousUpdatedAt));
        assertEquals(createdAt, result.getCreatedAt());

        verify(clientRepositoryPort).save(client);
    }

    @Test
    void shouldRejectUpdateOfDeletedClient() {

        Client client = existingClient();
        client.delete();

        when(clientRepositoryPort
                .findByIdentificationTypeAndIdentificationNumber(
                        IdentificationType.CC, "1075234567"))
                .thenReturn(Optional.of(client));

        assertThrows(
                InvalidClientException.class,
                () -> updateClientService.execute(
                        IdentificationType.CC,
                        "1075234567",
                        Client.forUpdate("Andres", "Gomez", "andres@test.com")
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
                () -> updateClientService.execute(
                        IdentificationType.CC,
                        "9999999999",
                        Client.forUpdate("Andres", "Gomez", "andres@test.com")
                )
        );

        verify(clientRepositoryPort, never()).save(any(Client.class));
    }
}
