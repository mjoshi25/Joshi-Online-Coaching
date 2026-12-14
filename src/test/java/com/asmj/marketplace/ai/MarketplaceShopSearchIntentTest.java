package com.asmj.marketplace.ai;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MarketplaceShopSearchIntentTest {
    @Test void routesShortRentRequestsToRentalSearch() {
        assertTrue(MarketplaceShopSearchService.isVehicleRequest("for rent", ""));
        assertTrue(MarketplaceShopSearchService.isVehicleRequest("rent", ""));
        assertTrue(MarketplaceShopSearchService.isVehicleRequest("I need a vehicle for rent", ""));
        assertTrue(MarketplaceShopSearchService.isVehicleRequest("Find an SUV", ""));
        assertTrue(MarketplaceShopSearchService.isVehicleRequest("bike hire", ""));
        assertTrue(MarketplaceShopSearchService.isVehicleRequest("vehicle for rent in Bhubaneswar", ""));
    }

    @Test void keepsOrdinaryShoppingRequestsOnProductSearch() {
        assertFalse(MarketplaceShopSearchService.isVehicleRequest("red shirt under 800", "red shirt"));
        assertFalse(MarketplaceShopSearchService.isVehicleRequest("mobile phone", "mobile phone"));
    }
}
