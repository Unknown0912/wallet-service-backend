package com.dinoventures.WalletService.dto;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SpendRequest {

    @NotNull
    private Long userId;

    @NotBlank
    private String asset; // "Gold Coins", "Diamonds"

    @Min(1)
    private long amount;

    @NotBlank
    private String idempotencyKey;
}
