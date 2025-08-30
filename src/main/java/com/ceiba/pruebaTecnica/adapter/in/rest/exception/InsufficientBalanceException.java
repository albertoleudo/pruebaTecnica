package com.ceiba.pruebaTecnica.adapter.in.rest.exception;

public class InsufficientBalanceException extends RuntimeException{
    public InsufficientBalanceException(String message) {
        super(message);
    }
}
