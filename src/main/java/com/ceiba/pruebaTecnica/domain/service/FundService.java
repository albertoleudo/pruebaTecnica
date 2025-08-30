package com.ceiba.pruebaTecnica.domain.service;


import com.ceiba.pruebaTecnica.adapter.in.rest.dto.FundResponse;
import com.ceiba.pruebaTecnica.adapter.in.rest.dto.TransactionRequest;
import com.ceiba.pruebaTecnica.adapter.in.rest.dto.TransactionResponse;
import com.ceiba.pruebaTecnica.adapter.in.rest.exception.InsufficientBalanceException;
import com.ceiba.pruebaTecnica.application.port.in.FundServiceIn;
import com.ceiba.pruebaTecnica.application.port.in.MongoAccountRepository;
import com.ceiba.pruebaTecnica.application.port.in.MongoFundRepository;
import com.ceiba.pruebaTecnica.application.port.in.MongoTransactionRepository;
import com.ceiba.pruebaTecnica.application.port.out.NotificationServiceIn;
import com.ceiba.pruebaTecnica.domain.model.Account;
import com.ceiba.pruebaTecnica.domain.model.Fund;
import com.ceiba.pruebaTecnica.domain.model.LinkedFund;
import com.ceiba.pruebaTecnica.domain.model.TransactionRecord;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class FundService implements FundServiceIn {

    private final MongoAccountRepository accountRepo;
    private final MongoFundRepository fundRepo;
    private final MongoTransactionRepository transactionRepo;
    private final NotificationServiceIn notificationService;

    public FundService(MongoAccountRepository accountRepo, MongoFundRepository fundRepo, MongoTransactionRepository transactionRepo, NotificationServiceIn notificationService) {
        this.accountRepo = accountRepo;
        this.fundRepo = fundRepo;
        this.transactionRepo = transactionRepo;
        this.notificationService = notificationService;
    }


    @Override
    public TransactionResponse subscribe(TransactionRequest req) {
        Account account = accountRepo.findById(req.getAccountId()).orElseThrow();
        Fund fund = fundRepo.findById(req.getFundId()).orElseThrow();
        long amount = req.getAmount();
        String fundId = req.getFundId();

        if (amount < fund.getMinAmount()) {
            throw new InsufficientBalanceException("Monto menor al mínimo requerido para el fondo " + fund.getName());
        }
        if (account.getBalance() < amount) {
            throw new InsufficientBalanceException("No tiene saldo disponible para vincularse al fondo " + fund.getName());
        }

        account.setBalance(account.getBalance() - amount);
        LinkedFund lf = new LinkedFund();
        lf.setFundId(fundId);
        lf.setLinkedAmount(amount);
        lf.setSubscribedAt(Instant.now().toString());
        account.getLinkedFunds().add(lf);
        accountRepo.save(account);

        TransactionRecord transaction = new TransactionRecord();
        transaction.setId(UUID.randomUUID().toString());
        transaction.setAccountId(req.getAccountId());
        transaction.setFundId(fundId);
        transaction.setType("SUBSCRIBE");
        transaction.setAmount(amount);
        transaction.setTimestamp(Instant.now().toString());
        transaction.setNotificationMethod(req.getNotifyMethod());

        transactionRepo.save(transaction);
        notificationService.sendNotification(account, fund, transaction);
        return mapToResponse(transaction);
    }

    @Override
    public TransactionResponse unsubscribe(TransactionRequest req) {
        Account account = accountRepo.findById(req.getAccountId()).orElseThrow();
        Optional<LinkedFund> maybe = account.getLinkedFunds().stream().filter(l -> l.getFundId().equals(req.getFundId())).findFirst();
        if (maybe.isEmpty()) throw new IllegalStateException("No está vinculado a ese fondo");

        LinkedFund lf = maybe.get();
        account.setBalance(account.getBalance() + lf.getLinkedAmount());
        account.getLinkedFunds().remove(lf);
        accountRepo.save(account);

        TransactionRecord transaction = new TransactionRecord();
        transaction.setId(UUID.randomUUID().toString());
        transaction.setAccountId(req.getAccountId());
        transaction.setFundId(req.getFundId());
        transaction.setType("UNSUBSCRIBE");
        transaction.setAmount(lf.getLinkedAmount());
        transaction.setTimestamp(Instant.now().toString());
        transaction.setNotificationMethod(req.getNotifyMethod());
        transactionRepo.save(transaction);

        return mapToResponse(transaction);
    }

    @Override
    public List<TransactionResponse> history(String accountId) {
        List<TransactionRecord> response = transactionRepo.findByAccountId(accountId);
        return mapToListResponse(response);
    }


    @Override
    public List<FundResponse> listFunds() {
        List<Fund> response = fundRepo.findAll();
        return mapToFundResponseList(response) ;
    }

    public TransactionResponse mapToResponse(TransactionRecord transaction) {
        TransactionResponse response = new TransactionResponse();
        response.setId(transaction.getId());
        response.setAccountId(transaction.getAccountId());
        response.setFundId(transaction.getFundId());
        response.setType(transaction.getType());
        response.setAmount(transaction.getAmount());
        response.setTimestamp(transaction.getTimestamp());
        response.setNotificationMethod(transaction.getNotificationMethod());
        return response;
    }

    public List<TransactionResponse> mapToListResponse(List<TransactionRecord> records) {
        return records.stream()
                .map(this::mapToResponse)
                .toList();
    }

    private List<FundResponse> mapToFundResponseList(List<Fund> fundList) {
        return fundList.stream()
                .map(fund -> new FundResponse(
                        fund.getId(),
                        fund.getName(),
                        fund.getMinAmount(),
                        fund.getCategory()
                ))
                .toList();
    }
}
