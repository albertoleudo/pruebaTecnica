package com.ceiba.pruebaTecnica.domain.model;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@AllArgsConstructor
@NoArgsConstructor

@Document(collection = "transactions")
public class TransactionRecord {

    @Id
    private String id;
    private String accountId;
    private String fundId;
    private String type;
    private long amount;
    private String timestamp;
    private String notificationMethod;
}
