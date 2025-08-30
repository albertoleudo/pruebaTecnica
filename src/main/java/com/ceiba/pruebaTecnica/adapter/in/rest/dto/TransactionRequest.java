package com.ceiba.pruebaTecnica.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionRequest {
    @NotBlank(message = "accountId is obligatory")
    private String accountId;

    @NotBlank(message = "fundId is obligatory")
    private String fundId;

    @NotNull(message = "amount is obligatory")
    private long amount;

    @NotBlank(message = "notifyMethod is obligatory")
    private String notifyMethod;
}
