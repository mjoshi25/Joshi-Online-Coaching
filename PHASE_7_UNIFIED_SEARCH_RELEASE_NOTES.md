# ASMJ Shoppe – Phase 7 Unified Marketplace Search

## AI vehicle-search relevance fix
- Fixed generic vehicle requests such as "need a vehicle" so the word "vehicle" is treated as rental intent rather than a literal subtype that must appear in every listing.
- Generic vehicle requests now return all eligible, approved vehicle listings (subject to existing seating, base-fare, category, and booking-date filters).
- Added synonym groups for common vehicle wording:
  - Car / automobile / auto / sedan / SUV / hatchback
  - Bike / motorbike / motorcycle / scooter / two-wheeler
  - Taxi / cab, van / minivan, bus / coach
- Removed common conversational filler and rental-action words from vehicle text matching so phrases such as "I need a car", "hire a car", and "looking for a bike" do not become overly restrictive.
- Kept the existing approval and eligibility checks, confirmed/in-progress booking overlap exclusion, price/seating/category filters, result limits, result DTOs, and booking URLs unchanged.
- Updated the Gemini interpretation guidance to explicitly classify generic vehicle/transport requests as RENTAL.

## Existing search behavior preserved
- Existing `/api/ai/shop-search` endpoint and `/ai/shop-assistant` page are unchanged.
- Product search still uses ACTIVE products.
- Rental search still uses APPROVED vehicles that pass `RentalVehicle.isEligible()`.
- No database schema, collection, migration, API response shape, or Android UI changes.

## Validation
- Source archive integrity checked before extraction.
- Java source-level checks and POM XML parsing performed.
- Maven compilation and live Gemini/staging tests were not run in this environment. Run `mvn clean test` in the project before deployment and verify with real approved, eligible rental listings.
