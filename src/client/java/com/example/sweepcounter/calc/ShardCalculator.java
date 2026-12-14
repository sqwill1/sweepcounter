package com.example.sweepcounter.calc;

import com.example.sweepcounter.model.ShardQuote;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

public final class ShardCalculator {
    public enum PriceMode { INSTANT_BUY, BUY_ORDER }

    public record Result(List<ShardQuote> selected, double total, int requested, int available) {}

    private ShardCalculator() {}

    public static Result cheapest(List<ShardQuote> all, Set<String> alreadyUnlocked,
                                  int needed, PriceMode mode) {
        if (needed < 0) throw new IllegalArgumentException("needed must be >= 0");

        Comparator<ShardQuote> comparator = Comparator
                .comparingDouble((ShardQuote q) -> price(q, mode))
                .thenComparing(ShardQuote::productId);

        List<ShardQuote> candidates = all.stream()
                .filter(q -> !alreadyUnlocked.contains(q.productId()))
                .filter(q -> price(q, mode) > 0)
                .sorted(comparator)
                .toList();

        List<ShardQuote> selected = candidates.stream().limit(needed).toList();
        double total = selected.stream().mapToDouble(q -> price(q, mode)).sum();
        return new Result(selected, total, needed, candidates.size());
    }

    public static double price(ShardQuote quote, PriceMode mode) {
        return mode == PriceMode.INSTANT_BUY ? quote.instantBuyPrice() : quote.buyOrderPrice();
    }
}
