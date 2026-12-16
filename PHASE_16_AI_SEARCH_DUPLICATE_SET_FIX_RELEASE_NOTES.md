# ASMJ Shoppe – Phase 16: AI Vehicle Search Runtime Exception Fix

## Root cause
- `MarketplaceShopSearchService.matchesVehicle()` constructed a `Set.of(...)` stop-word set containing the string `transport` twice.
- Java immutable `Set.of` throws `IllegalArgumentException: duplicate element` when any value is repeated, which caused `/api/ai/shop-search` to fail for vehicle searches.

## Fix
- Removed the duplicate `transport` entry while retaining the original generic transport stop-word.
- Preserved travel-intent stop words (`travel`, `travelling`, `traveling`, `trip`, `journey`, `going`, `get`, `take`) introduced in Phase 15.
- Preserved vehicle matching behavior: generic vehicle requests can return all eligible approved vehicles; specific vehicle terms and existing seat, budget, category and booking-overlap checks remain active.

## Validation
- Checked all `Set.of(...)` literal groups in `MarketplaceShopSearchService` for duplicate string entries; none remain.
- Confirmed the travel-intent terms and generic-vehicle fallback remain present.
- POM XML parsed and ZIP integrity verified.
- Maven compilation, live Gemini requests and MongoDB integration tests were not run. Run `mvn clean test` before deployment and retest `/api/ai/shop-search` with "need a vehicle to travel".
