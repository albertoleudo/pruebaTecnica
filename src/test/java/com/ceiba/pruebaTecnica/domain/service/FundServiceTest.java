package com.ceiba.pruebaTecnica.domain.service;


import com.ceiba.pruebaTecnica.adapter.in.rest.dto.FundResponse;
import com.ceiba.pruebaTecnica.adapter.in.rest.dto.TransactionRequest;
import com.ceiba.pruebaTecnica.adapter.in.rest.dto.TransactionResponse;
import com.ceiba.pruebaTecnica.adapter.in.rest.exception.InsufficientBalanceException;
import com.ceiba.pruebaTecnica.application.port.in.MongoAccountRepository;
import com.ceiba.pruebaTecnica.application.port.in.MongoFundRepository;
import com.ceiba.pruebaTecnica.application.port.in.MongoTransactionRepository;
import com.ceiba.pruebaTecnica.application.port.out.NotificationServiceIn;
import com.ceiba.pruebaTecnica.domain.model.Account;
import com.ceiba.pruebaTecnica.domain.model.Fund;
import com.ceiba.pruebaTecnica.domain.model.LinkedFund;
import com.ceiba.pruebaTecnica.domain.model.TransactionRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FundServiceTest {

    @Mock
    private MongoAccountRepository accountRepo;

    @Mock
    private MongoFundRepository fundRepo;

    @Mock
    private MongoTransactionRepository transactionRepo;

    @Mock
    private NotificationServiceIn notificationService;

    @InjectMocks
    private FundService fundService;

    private Account account;
    private Fund fund;

    @BeforeEach
    void setupData() {
        account = new Account();
        account.setId("acc1");
        account.setBalance(5000L);
        account.setLinkedFunds(new ArrayList<>());

        fund = new Fund();
        fund.setId("fund1");
        fund.setName("Fondo A");
        fund.setMinAmount(1000L);
        fund.setCategory("A");
    }

    @Test
    void testSubscribeSuccess() {
        // Arrange
        TransactionRequest request = new TransactionRequest("acc1", "fund1", 1000L, "email");

        when(accountRepo.findById("acc1")).thenReturn(Optional.of(account));
        when(fundRepo.findById("fund1")).thenReturn(Optional.of(fund));
        when(accountRepo.save(any())).thenReturn(account);

        // Act
        TransactionResponse response = fundService.subscribe(request);

        // Assert
        assertEquals("acc1", response.getAccountId());
        assertEquals("fund1", response.getFundId());
        assertEquals("SUBSCRIBE", response.getType());
        assertEquals(1000L, response.getAmount());
        verify(notificationService).sendNotification(eq(account), eq(fund), any());
        verify(transactionRepo).save(any());
    }

    @Test
    void testSubscribeFails_MinAmount() {
        // Arrange
        TransactionRequest request = new TransactionRequest("acc1", "fund1", 500L, "email");
        when(accountRepo.findById("acc1")).thenReturn(Optional.of(account));
        when(fundRepo.findById("fund1")).thenReturn(Optional.of(fund));

        // Act & Assert
        assertThrows(InsufficientBalanceException.class, () -> fundService.subscribe(request));
    }

    @Test
    void testSubscribeFails_InsufficientBalance() {
        // Arrange
        account.setBalance(900L);
        TransactionRequest request = new TransactionRequest("acc1", "fund1", 1000L, "email");
        when(accountRepo.findById("acc1")).thenReturn(Optional.of(account));
        when(fundRepo.findById("fund1")).thenReturn(Optional.of(fund));

        // Act & Assert
        assertThrows(InsufficientBalanceException.class, () -> fundService.subscribe(request));
    }

    @Test
    void testUnsubscribeSuccess() {
        // Arrange
        LinkedFund linkedFund = new LinkedFund("fund1", 2000L, "2025-08-30T17:00:00Z");
        account.getLinkedFunds().add(linkedFund);

        TransactionRequest request = new TransactionRequest("acc1", "fund1", 0, "sms");
        when(accountRepo.findById("acc1")).thenReturn(Optional.of(account));
        when(accountRepo.save(any())).thenReturn(account);

        // Act
        TransactionResponse response = fundService.unsubscribe(request);

        // Assert
        assertEquals("acc1", response.getAccountId());
        assertEquals("fund1", response.getFundId());
        assertEquals("UNSUBSCRIBE", response.getType());
        assertEquals(2000L, response.getAmount());
        verify(transactionRepo).save(any());
    }

    @Test
    void testUnsubscribeFails_NotLinked() {
        // Arrange
        TransactionRequest request = new TransactionRequest("acc1", "fund1", 0, "sms");
        when(accountRepo.findById("acc1")).thenReturn(Optional.of(account));

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> fundService.unsubscribe(request));
    }

    @Test
    void testHistory() {
        // Arrange
        TransactionRecord tx1 = new TransactionRecord("1", "acc1", "fund1", "SUBSCRIBE", 1000, "2025-08-30T17:00:00Z", "email");
        TransactionRecord tx2 = new TransactionRecord("2", "acc1", "fund1", "UNSUBSCRIBE", 500, "2025-08-30T18:00:00Z", "sms");
        when(transactionRepo.findByAccountId("acc1")).thenReturn(List.of(tx1, tx2));

        // Act
        List<TransactionResponse> history = fundService.history("acc1");

        // Assert
        assertEquals(2, history.size());
        assertEquals("1", history.get(0).getId());
        assertEquals("2", history.get(1).getId());
    }

    @Test
    void testListFunds() {
        // Arrange
        Fund fund2 = new Fund("fund2", "Fondo B", 2000L, "B");
        when(fundRepo.findAll()).thenReturn(List.of(fund, fund2));

        // Act
        List<FundResponse> funds = fundService.listFunds();

        // Assert
        assertEquals(2, funds.size());
        assertEquals("fund1", funds.get(0).getId());
        assertEquals("Fondo B", funds.get(1).getName());
    }

    @Test
    void testMapToResponse() {
        // Arrange
        TransactionRecord tx = new TransactionRecord("123", "accX", "fundX", "TYPE", 999, "timestamp", "push");

        // Act
        TransactionResponse response = fundService.mapToResponse(tx);

        // Assert
        assertEquals("123", response.getId());
        assertEquals("accX", response.getAccountId());
        assertEquals("fundX", response.getFundId());
        assertEquals("TYPE", response.getType());
    }

    @Test
    void testMapToListResponse() {
        // Arrange
        TransactionRecord tx = new TransactionRecord("123", "accX", "fundX", "TYPE", 999, "timestamp", "push");

        // Act
        List<TransactionResponse> responses = fundService.mapToListResponse(List.of(tx));

        // Assert
        assertEquals(1, responses.size());
        assertEquals("123", responses.getFirst().getId());
    }

}
