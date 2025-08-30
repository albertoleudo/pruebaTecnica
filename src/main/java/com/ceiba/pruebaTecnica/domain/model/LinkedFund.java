package com.ceiba.pruebaTecnica.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LinkedFund {

    private String fundId;
    private long linkedAmount;
    private String subscribedAt;
}
