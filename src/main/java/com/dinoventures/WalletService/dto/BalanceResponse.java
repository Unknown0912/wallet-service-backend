package com.dinoventures.WalletService.dto;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BalanceResponse {

    private Long userId;
    private String asset;
    private long balance;
}
