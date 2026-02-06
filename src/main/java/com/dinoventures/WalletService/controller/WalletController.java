package com.dinoventures.WalletService.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;

import com.dinoventures.WalletService.dto.SpendRequest;
import com.dinoventures.WalletService.dto.BonusRequest;
import com.dinoventures.WalletService.dto.TopupRequest;
import com.dinoventures.WalletService.dto.BalanceResponse;
import com.dinoventures.WalletService.service.WalletService;

import lombok.RequiredArgsConstructor;



@RestController
@RequestMapping("/wallets")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping("/ping")
    public String ping() {
        return "OK";
    }

    @PostMapping("/spend")
    public ResponseEntity<String> spend(@Valid @RequestBody SpendRequest request) {
        walletService.spend(request);
        return ResponseEntity.ok("Spend successful");
    }

    @PostMapping("/bonus")
    public ResponseEntity<String> bonus(@Valid @RequestBody BonusRequest request) {
        walletService.bonus(request);
        return ResponseEntity.ok("Bonus credited");
    }

    @PostMapping("/topup")
    public ResponseEntity<String> topup(@Valid @RequestBody TopupRequest request) {
        walletService.topup(request);
        return ResponseEntity.ok("Topup successful");
    }
    @GetMapping("/balance")
    public ResponseEntity<BalanceResponse> getBalance(
            @RequestParam Long userId,
            @RequestParam String asset
    ) {
        return ResponseEntity.ok(walletService.getBalance(userId, asset));
    }


}
