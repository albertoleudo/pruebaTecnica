package com.ceiba.pruebaTecnica.application.port.in;

import com.ceiba.pruebaTecnica.adapter.in.rest.dto.FundResponse;
import com.ceiba.pruebaTecnica.adapter.in.rest.dto.TransactionRequest;
import com.ceiba.pruebaTecnica.adapter.in.rest.dto.TransactionResponse;

import java.util.List;

public interface FundServiceIn {

    TransactionResponse subscribe (TransactionRequest req);
    TransactionResponse unsubscribe (TransactionRequest req);
    List<TransactionResponse> history (String accountId);
    List<FundResponse> listFunds();
}