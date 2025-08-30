package com.ceiba.pruebaTecnica.adapter.in.rest.controller;


import com.ceiba.pruebaTecnica.adapter.in.rest.dto.FundResponse;
import com.ceiba.pruebaTecnica.adapter.in.rest.dto.TransactionRequest;
import com.ceiba.pruebaTecnica.adapter.in.rest.dto.TransactionResponse;
import com.ceiba.pruebaTecnica.application.port.in.FundServiceIn;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FundControllerTest {

    @Mock
    private FundServiceIn fundService;

    @InjectMocks
    private FundController controller;

    @Test
    void testSubscribe() {
        // Arrange
        TransactionRequest request = new TransactionRequest();
        TransactionResponse expectedResponse = new TransactionResponse("1", "acc1", "fund1", "subscribe", 1000, "2025-08-30T17:00:00Z", "email");
        when(fundService.subscribe(request)).thenReturn(expectedResponse);

        // Act
        ResponseEntity<TransactionResponse> response = controller.subscribe(request);

        // Assert
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(expectedResponse, response.getBody());
        verify(fundService).subscribe(request);
    }

    @Test
    void testUnsubscribe() {
        // Arrange
        TransactionRequest request = new TransactionRequest();
        TransactionResponse expectedResponse = new TransactionResponse("2", "acc1", "fund1", "unsubscribe", 500, "2025-08-30T17:01:00Z", "sms");
        when(fundService.unsubscribe(request)).thenReturn(expectedResponse);

        // Act
        ResponseEntity<TransactionResponse> response = controller.unsubscribe(request);

        // Assert
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(expectedResponse, response.getBody());
        verify(fundService).unsubscribe(request);
    }

    @Test
    void testHistory() {
        // Arrange
        String accountId = "acc1";
        List<TransactionResponse> expected = Arrays.asList(
                new TransactionResponse("1", "acc1", "fund1", "subscribe", 1000, "2025-08-30T17:00:00Z", "email"),
                new TransactionResponse("2", "acc1", "fund1", "unsubscribe", 500, "2025-08-30T17:01:00Z", "sms")
        );
        when(fundService.history(accountId)).thenReturn(expected);

        // Act
        ResponseEntity<List<TransactionResponse>> response = controller.history(accountId);

        // Assert
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(expected, response.getBody());
        verify(fundService).history(accountId);
    }

    @Test
    void testListFunds() {
        // Arrange
        List<FundResponse> expected = Arrays.asList(
                new FundResponse("fund1", "Fondo 1", 1000, "A"),
                new FundResponse("fund2", "Fondo 2", 2000, "B")
        );
        when(fundService.listFunds()).thenReturn(expected);

        // Act
        ResponseEntity<List<FundResponse>> response = controller.listFunds();

        // Assert
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(expected, response.getBody());
        verify(fundService).listFunds();
    }
}
