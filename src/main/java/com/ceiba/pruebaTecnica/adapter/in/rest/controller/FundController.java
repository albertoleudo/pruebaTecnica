package com.ceiba.pruebaTecnica.adapter.in.rest.controller;

import com.ceiba.pruebaTecnica.adapter.in.rest.dto.FundResponse;
import com.ceiba.pruebaTecnica.adapter.in.rest.dto.TransactionRequest;
import com.ceiba.pruebaTecnica.adapter.in.rest.dto.TransactionResponse;
import com.ceiba.pruebaTecnica.application.port.in.FundServiceIn;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class FundController {

    private final FundServiceIn fundService;

    public FundController(FundServiceIn fundService) {
        this.fundService = fundService;
    }

    @PostMapping("/subscribe")
    public ResponseEntity<TransactionResponse> subscribe(@RequestParam TransactionRequest req) {
        return ResponseEntity.ok(fundService.subscribe(req));
    }

    @PostMapping("/unsubscribe")
    public ResponseEntity<TransactionResponse> unsubscribe(@RequestParam TransactionRequest req) {
        return ResponseEntity.ok(fundService.unsubscribe(req));
    }

    @GetMapping("/history")
    public ResponseEntity<List<TransactionResponse>> history(@RequestParam String accountId) {
        return ResponseEntity.ok(fundService.history(accountId));
    }

    @GetMapping("/funds")
    public ResponseEntity<List<FundResponse>> listFunds() {
        return ResponseEntity.ok(fundService.listFunds());
    }
}
