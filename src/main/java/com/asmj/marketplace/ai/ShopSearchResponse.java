package com.asmj.marketplace.ai;

import java.math.BigDecimal;
import java.util.List;

public record ShopSearchResponse(String message, String interpretedQuery, List<ProductResult> products, boolean aiAssisted) {
    public record ProductResult(String id, String name, String description, String category, BigDecimal price, String imageUrl, String vendorName, String url) {}
}
