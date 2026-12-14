package com.example.sweepcounter.model;

public record ShardQuote(
        String productId,
        String displayName,
        double instantBuyPrice,
        double buyOrderPrice,
        boolean sweepBoosting
) {}
