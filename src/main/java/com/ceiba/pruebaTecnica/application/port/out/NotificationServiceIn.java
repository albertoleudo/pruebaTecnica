package com.ceiba.pruebaTecnica.application.port.out;


import com.ceiba.pruebaTecnica.domain.model.Account;
import com.ceiba.pruebaTecnica.domain.model.Fund;
import com.ceiba.pruebaTecnica.domain.model.TransactionRecord;

public interface NotificationServiceIn {

    void sendNotification (Account account, Fund fund, TransactionRecord tx);
}
