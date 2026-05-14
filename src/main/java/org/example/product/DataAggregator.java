package org.example.product;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;

public class DataAggregator {
    
    private Double fetchPrice(String productName) {
        simulateNetworkDelay();
        if (shouldFail()) {
            throw new RuntimeException("Failed to fetch price");
        }
        return 500 + ThreadLocalRandom.current().nextDouble() * 1000;
    }
    
    private String fetchDescription(String productName) {
        simulateNetworkDelay();
        if (shouldFail()) {
            throw new RuntimeException("Failed to fetch description");
        }
        return "Описание товара " + productName + " - высококачественный продукт с отличными характеристиками.";
    }
    
    private Double fetchRating(String productName) {
        simulateNetworkDelay();
        if (shouldFail()) {
            throw new RuntimeException("Failed to fetch rating");
        }
        return 3.0 + ThreadLocalRandom.current().nextDouble() * 2.0;
    }
    
    private void simulateNetworkDelay() {
        try {
            Thread.sleep(1000 + (long) (Math.random() * 2000));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    private boolean shouldFail() {
        return Math.random() < 0.2;
    }
    
    public ProductInfo aggregateProductInfo(String productName) {
        CompletableFuture<Double> priceFuture = CompletableFuture
            .supplyAsync(() -> fetchPrice(productName))
            .exceptionally(ex -> {
                System.out.println("Price service failed: " + ex.getMessage());
                return 0.0; // fallback value
            });
        
        CompletableFuture<String> descriptionFuture = CompletableFuture
            .supplyAsync(() -> fetchDescription(productName))
            .exceptionally(ex -> {
                System.out.println("Description service failed: " + ex.getMessage());
                return "Нет данных"; // fallback value
            });
        
        CompletableFuture<Double> ratingFuture = CompletableFuture
            .supplyAsync(() -> fetchRating(productName))
            .exceptionally(ex -> {
                System.out.println("Rating service failed: " + ex.getMessage());
                return 0.0; // fallback value
            });

        return CompletableFuture
            .allOf(priceFuture, descriptionFuture, ratingFuture)
            .thenApply(voidVar -> new ProductInfo(
                productName,
                priceFuture.join(),
                descriptionFuture.join(),
                ratingFuture.join()
            ))
            .join();
    }

    public static void main(String[] args) {
        DataAggregator aggregator = new DataAggregator();
        
        System.out.println("Starting to aggregate product info for 'Ноутбук'...");
        ProductInfo productInfo = aggregator.aggregateProductInfo("Ноутбук");
        
        System.out.println("\nResult:");
        System.out.println(productInfo);
    }
}