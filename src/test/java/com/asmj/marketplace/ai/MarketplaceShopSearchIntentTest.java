package com.asmj.marketplace.ai;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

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

    @Test void removesConversationalFillerFromVehicleRequests() {
        assertTrue(MarketplaceShopSearchService.vehicleSearchTerms("assist me on vehicle").isEmpty());
        assertTrue(MarketplaceShopSearchService.vehicleSearchTerms("help me find a vehicle to travel").isEmpty());
        assertTrue(MarketplaceShopSearchService.vehicleSearchTerms("need a vehicle for a trip").isEmpty());
    }

    @Test void retainsSpecificVehicleTypeKeywords() {
        assertEquals(java.util.Set.of("sedan"), MarketplaceShopSearchService.vehicleSearchTerms("assist me on sedan"));
        assertEquals(java.util.Set.of("suv"), MarketplaceShopSearchService.vehicleSearchTerms("help me find an SUV"));
    }

    @Test void removesDestinationCityFromVehicleMatchingKeywords() {
        assertEquals("help me find a vehicle", MarketplaceShopSearchService.removeVehicleLocation(
            "help me find a vehicle to bangalore", ""));
        assertEquals("help me find a vehicle", MarketplaceShopSearchService.removeVehicleLocation(
            "help me find a vehicle bangalore", "Bangalore"));
        assertTrue(MarketplaceShopSearchService.vehicleSearchTerms(
            MarketplaceShopSearchService.removeVehicleLocation("help me find a vehicle to bangalore", "")).isEmpty());
    }

    @Test void keepsOrdinaryShoppingRequestsOnProductSearch() {
        assertFalse(MarketplaceShopSearchService.isVehicleRequest("red shirt under 800", "red shirt"));
        assertFalse(MarketplaceShopSearchService.isVehicleRequest("mobile phone", "mobile phone"));
    }
}
