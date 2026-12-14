package com.example.sweepcounter.api;

import com.example.sweepcounter.model.ShardQuote;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public final class BazaarClient {
    private static final URI ENDPOINT = URI.create("https://api.hypixel.net/v2/skyblock/bazaar");
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private BazaarClient() {}

    public static CompletableFuture<List<ShardQuote>> fetchAttributeShards() {
        HttpRequest request = HttpRequest.newBuilder(ENDPOINT)
                .timeout(Duration.ofSeconds(20))
                .header("Accept", "application/json")
                .GET()
                .build();

        return HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() != 200) {
                        throw new IllegalStateException("Hypixel Bazaar returned HTTP " + response.statusCode());
                    }
                    JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();
                    if (!root.has("success") || !root.get("success").getAsBoolean()) {
                        throw new IllegalStateException("Hypixel Bazaar response was not successful");
                    }

                    JsonObject products = root.getAsJsonObject("products");
                    List<ShardQuote> result = new ArrayList<>();

                    for (var entry : products.entrySet()) {
                        String id = entry.getKey();
                        JsonObject product = entry.getValue().getAsJsonObject();

                        // Bazaar IDs are the authoritative item IDs. This intentionally does not
                        // treat every item with the word "attribute" in its display name as a shard.
                        if (!id.startsWith("ATTRIBUTE_SHARD_")) continue;

                        JsonArray buyOrders = product.has("buy_summary")
                                ? product.getAsJsonArray("buy_summary") : new JsonArray();
                        JsonArray sellOrders = product.has("sell_summary")
                                ? product.getAsJsonArray("sell_summary") : new JsonArray();

                        // To INSTANT-BUY, a player consumes sell orders (sell_summary).
                        // To place a BUY ORDER, use the best existing buy order (buy_summary).
                        double instantBuy = bestAsk(sellOrders);
                        double buyOrder = bestBid(buyOrders);

                        if (instantBuy <= 0 && buyOrder <= 0) continue;

                        String name = humanize(id);
                        String normalized = id.toUpperCase(Locale.ROOT);
                        boolean sweep = normalized.contains("SWEEP");
                        result.add(new ShardQuote(id, name, instantBuy, buyOrder, sweep));
                    }
                    return List.copyOf(result);
                });
    }

    private static double bestAsk(JsonArray orders) {
        return bestPrice(orders);
    }

    private static double bestBid(JsonArray orders) {
        return bestPrice(orders);
    }

    private static double bestPrice(JsonArray orders) {
        if (orders == null || orders.isEmpty()) return 0;
        JsonObject first = orders.get(0).getAsJsonObject();
        double amount = number(first, "amount");
        double price = number(first, "pricePerUnit");
        double orderCount = number(first, "orders");
        return amount > 0 && price > 0 && orderCount > 0 ? price : 0;
    }

    private static double number(JsonObject object, String key) {
        JsonElement element = object.get(key);
        return element == null || element.isJsonNull() ? 0 : element.getAsDouble();
    }

    private static String humanize(String id) {
        String value = id.replace("ATTRIBUTE_SHARD_", "").replace('_', ' ').toLowerCase(Locale.ROOT);
        String[] words = value.split(" ");
        StringBuilder out = new StringBuilder();
        for (String word : words) {
            if (word.isBlank()) continue;
            if (!out.isEmpty()) out.append(' ');
            out.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return out + " Attribute Shard";
    }
}
