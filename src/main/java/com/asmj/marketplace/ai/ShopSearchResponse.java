package com.asmj.marketplace.ai;

import java.math.BigDecimal;
import java.util.List;

public record ShopSearchResponse(String message, String interpretedQuery, List<ProductResult> products, List<VehicleResult> vehicles, String resultType, boolean aiAssisted, String followUpQuestion, String locationNote) {
    public record ProductResult(String id, String name, String description, String category, BigDecimal price, String imageUrl, String vendorName, String url) {}
    public record VehicleResult(String id, String name, String category, String description, Integer seatingCapacity, BigDecimal baseFare, BigDecimal perKmRate, String imageUrl, String ownerName, String url) {}
}
