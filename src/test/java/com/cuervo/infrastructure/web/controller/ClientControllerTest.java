package com.cuervo.infrastructure.web.controller;

import com.cuervo.application.port.in.client.*;
import com.cuervo.domain.enums.IdentificationType;
import com.cuervo.domain.exception.EntityNotFoundException;
import com.cuervo.domain.exception.InvalidClientException;
import com.cuervo.domain.model.Client;
import com.cuervo.infrastructure.persistence.mapper.ClientMapper;
import com.cuervo.infrastructure.web.dtoclient.ClientResponse;
import com.cuervo.infrastructure.web.dtoclient.ClientSummaryResponse;
import com.cuervo.infrastructure.web.dtoclient.CreateClientRequest;
import com.cuervo.infrastructure.web.dtoclient.UpdateClientRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class ClientControllerTest {

    @Test
    void shouldCreateClientSuccessfully() {

        CreateClientUseCase createClientUseCase =
                mock(CreateClientUseCase.class);

        GetClientUseCase getClientUseCase =
                mock(GetClientUseCase.class);

        UpdateClientUseCase updateClientUseCase =
                mock(UpdateClientUseCase.class);

        DeleteClientUseCase deleteClientUseCase =
                mock(DeleteClientUseCase.class);

        RestoreClientUseCase restoreClientUseCase =
                mock(RestoreClientUseCase.class);

        GetClientSummaryUseCase getClientSummaryUseCase =
                mock(GetClientSummaryUseCase.class);

        ClientMapper clientMapper =
                mock(ClientMapper.class);

        ClientController controller =
                new ClientController(
                        createClientUseCase,
                        getClientUseCase,
                        updateClientUseCase,
                        deleteClientUseCase,
                        restoreClientUseCase,
                        getClientSummaryUseCase,
                        clientMapper
                );

        CreateClientRequest request =
                mock(CreateClientRequest.class);

        Client client =
                mock(Client.class);

        Client createdClient =
                mock(Client.class);

        ClientResponse response =
                mock(ClientResponse.class);

        when(clientMapper.toDomain(request))
                .thenReturn(client);

        when(createClientUseCase.execute(client))
                .thenReturn(createdClient);

        when(clientMapper.toResponse(createdClient))
                .thenReturn(response);

        ResponseEntity<ClientResponse> result =
                controller.createClient(request);

        assertEquals(
                201,
                result.getStatusCode().value()
        );

        assertEquals(
                response,
                result.getBody()
        );

        verify(clientMapper)
                .toDomain(request);

        verify(createClientUseCase)
                .execute(client);

        verify(clientMapper)
                .toResponse(createdClient);
    }

    @Test
    void shouldGetClientSuccessfully() {

        CreateClientUseCase createClientUseCase =
                mock(CreateClientUseCase.class);

        GetClientUseCase getClientUseCase =
                mock(GetClientUseCase.class);

        UpdateClientUseCase updateClientUseCase =
                mock(UpdateClientUseCase.class);

        DeleteClientUseCase deleteClientUseCase =
                mock(DeleteClientUseCase.class);

        RestoreClientUseCase restoreClientUseCase =
                mock(RestoreClientUseCase.class);

        GetClientSummaryUseCase getClientSummaryUseCase =
                mock(GetClientSummaryUseCase.class);

        ClientMapper clientMapper =
                mock(ClientMapper.class);

        ClientController controller =
                new ClientController(
                        createClientUseCase,
                        getClientUseCase,
                        updateClientUseCase,
                        deleteClientUseCase,
                        restoreClientUseCase,
                        getClientSummaryUseCase,
                        clientMapper
                );

        Client client =
                mock(Client.class);

        ClientResponse response =
                mock(ClientResponse.class);

        IdentificationType identificationType =
                IdentificationType.CC;

        String identificationNumber =
                "1075000000";

        when(
                getClientUseCase.execute(
                        identificationType,
                        identificationNumber
                )
        ).thenReturn(
                Optional.of(client)
        );

        when(clientMapper.toResponse(client))
                .thenReturn(response);

        ResponseEntity<ClientResponse> result =
                controller.getClient(
                        identificationType,
                        identificationNumber
                );

        assertEquals(
                200,
                result.getStatusCode().value()
        );

        assertEquals(
                response,
                result.getBody()
        );

        verify(getClientUseCase)
                .execute(
                        identificationType,
                        identificationNumber
                );

        verify(clientMapper)
                .toResponse(client);
    }

    @Test
    void shouldRestoreClientSuccessfully() {

        CreateClientUseCase createClientUseCase =
                mock(CreateClientUseCase.class);

        GetClientUseCase getClientUseCase =
                mock(GetClientUseCase.class);

        UpdateClientUseCase updateClientUseCase =
                mock(UpdateClientUseCase.class);

        DeleteClientUseCase deleteClientUseCase =
                mock(DeleteClientUseCase.class);

        RestoreClientUseCase restoreClientUseCase =
                mock(RestoreClientUseCase.class);

        GetClientSummaryUseCase getClientSummaryUseCase =
                mock(GetClientSummaryUseCase.class);

        ClientMapper clientMapper =
                mock(ClientMapper.class);

        ClientController controller =
                new ClientController(
                        createClientUseCase,
                        getClientUseCase,
                        updateClientUseCase,
                        deleteClientUseCase,
                        restoreClientUseCase,
                        getClientSummaryUseCase,
                        clientMapper
                );

        IdentificationType identificationType =
                IdentificationType.CC;

        String identificationNumber =
                "1075000000";

        Client restoredClient =
                mock(Client.class);

        ClientResponse response =
                mock(ClientResponse.class);

        when(
                restoreClientUseCase.restore(
                        identificationType,
                        identificationNumber
                )
        ).thenReturn(restoredClient);

        when(
                clientMapper.toResponse(restoredClient)
        ).thenReturn(response);

        ResponseEntity<ClientResponse> result =
                controller.restoreClient(
                        identificationType,
                        identificationNumber
                );

        assertEquals(
                200,
                result.getStatusCode().value()
        );

        assertEquals(
                response,
                result.getBody()
        );

        verify(restoreClientUseCase)
                .restore(
                        identificationType,
                        identificationNumber
                );

        verify(clientMapper)
                .toResponse(restoredClient);
    }

    private final CreateClientUseCase createUseCase = mock(CreateClientUseCase.class);
    private final GetClientUseCase getUseCase = mock(GetClientUseCase.class);
    private final UpdateClientUseCase updateUseCase = mock(UpdateClientUseCase.class);
    private final DeleteClientUseCase deleteUseCase = mock(DeleteClientUseCase.class);
    private final RestoreClientUseCase restoreUseCase = mock(RestoreClientUseCase.class);
    private final GetClientSummaryUseCase summaryUseCase = mock(GetClientSummaryUseCase.class);
    private final ClientMapper mapper = mock(ClientMapper.class);

    private ClientController controller() {
        return new ClientController(
                createUseCase,
                getUseCase,
                updateUseCase,
                deleteUseCase,
                restoreUseCase,
                summaryUseCase,
                mapper
        );
    }

    @Test
    void shouldUpdateClientSuccessfully() {

        UpdateClientRequest request =
                new UpdateClientRequest("Andres", "Gomez", "andres@test.com");

        Client client = mock(Client.class);
        Client updatedClient = mock(Client.class);
        ClientResponse response = mock(ClientResponse.class);

        when(mapper.toDomain(request)).thenReturn(client);
        when(updateUseCase.execute(IdentificationType.CC, "1075234567", client))
                .thenReturn(updatedClient);
        when(mapper.toResponse(updatedClient)).thenReturn(response);

        ResponseEntity<ClientResponse> result =
                controller().updateClient(
                        IdentificationType.CC,
                        "1075234567",
                        request
                );

        assertEquals(200, result.getStatusCode().value());
        assertEquals(response, result.getBody());
        verify(updateUseCase).execute(IdentificationType.CC, "1075234567", client);
    }

    @Test
    void shouldDeleteClientSuccessfully() {

        ResponseEntity<Void> result =
                controller().deleteClient(IdentificationType.CC, "1075234567");

        assertEquals(204, result.getStatusCode().value());
        verify(deleteUseCase).execute(IdentificationType.CC, "1075234567");
    }

    @Test
    void shouldPropagateErrorWhenDeletingClientWithAccounts() {

        doThrow(new InvalidClientException("Client has accounts"))
                .when(deleteUseCase)
                .execute(IdentificationType.CC, "1075234567");

        assertThrows(
                InvalidClientException.class,
                () -> controller().deleteClient(IdentificationType.CC, "1075234567")
        );
    }

    @Test
    void shouldThrowNotFoundWhenClientDoesNotExist() {

        when(getUseCase.execute(IdentificationType.CC, "9999999999"))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> controller().getClient(IdentificationType.CC, "9999999999")
        );

        verify(mapper, never()).toResponse(any());
    }

    @Test
    void shouldGetSummarySuccessfully() {

        ClientSummaryResponse summary =
                new ClientSummaryResponse(0, 0, List.of());

        when(summaryUseCase.execute()).thenReturn(summary);

        ResponseEntity<ClientSummaryResponse> result =
                controller().getSummary();

        assertEquals(200, result.getStatusCode().value());
        assertEquals(summary, result.getBody());
    }
}