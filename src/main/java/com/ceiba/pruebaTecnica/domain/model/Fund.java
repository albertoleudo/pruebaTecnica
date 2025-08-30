package com.ceiba.pruebaTecnica.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "funds")
public class Fund {

    @Id
    private String id;
    private String name;
    private long minAmount;
    private String category;
}
