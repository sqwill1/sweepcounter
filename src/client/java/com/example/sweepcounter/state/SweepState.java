package com.example.sweepcounter.state;

import com.example.sweepcounter.api.BazaarClient;
import com.example.sweepcounter.calc.ShardCalculator;
import com.example.sweepcounter.model.ShardQuote;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

public final class SweepState {
    private static volatile List<ShardQuote> quotes = List.of();
    private static volatile String status = "Not loaded";
    private static volatile int needed = 150;
    private static volatile ShardCalculator.PriceMode mode = ShardCalculator.PriceMode.INSTANT_BUY;
    private static final Set<String> UNLOCKED = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private static final AtomicBoolean loading = new AtomicBoolean(false);

    private SweepState() {}

    public static void setNeeded(int value) { needed = value; }
    public static int needed() { return needed; }
    public static List<ShardQuote> quotes() { return quotes; }
    public static String status() { return status; }
    public static ShardCalculator.PriceMode mode() { return mode; }
    public static void toggleMode() {
        mode = mode == ShardCalculator.PriceMode.INSTANT_BUY
                ? ShardCalculator.PriceMode.BUY_ORDER : ShardCalculator.PriceMode.INSTANT_BUY;
    }

    public static void refresh() {
        if (!loading.compareAndSet(false, true)) return;
        status = "Fetching Bazaar...";
        CompletableFuture<List<ShardQuote>> future = BazaarClient.fetchAttributeShards();
        future.whenComplete((data, error) -> {
            loading.set(false);
            if (error != null) {
                status = "Fetch failed: " + rootMessage(error);
            } else {
                quotes = data;
                status = "Updated: " + data.size() + " shard products";
            }
        });
    }

    public static ShardCalculator.Result calculate() {
        return ShardCalculator.cheapest(quotes, UNLOCKED, needed, mode);
    }

    public static void markUnlocked(String productId, boolean value) {
        if (value) UNLOCKED.add(productId);
        else UNLOCKED.remove(productId);
    }

    private static String rootMessage(Throwable throwable) {
        Throwable t = throwable;
        while (t.getCause() != null) t = t.getCause();
        return t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage();
    }
}
