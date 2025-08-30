package com.ceiba.pruebaTecnica.adapter.in.rest.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionResponse {
    private String id;
    private String accountId;
    private String fundId;
    private String type;
    private long amount;
    private String timestamp;
    private String notificationMethod;
}
