# Gemini AI marketplace search – rental coverage and layout fix

## What changed
- Added rental-vehicle intent routing to the AI marketplace search endpoint.
- Vehicle requests search the existing `rental_vehicles` collection through `RentalVehicleRepository`.
- Results are restricted to `APPROVED` vehicles that pass the existing `RentalVehicle.isEligible()` validation (including valid driver licence and insurance dates).
- Vehicle results link to the existing `/rentals/{id}/book` route; product searches continue to use the existing active-product repository query.
- Search response now identifies `PRODUCT` or `RENTAL` results and keeps both result collections explicit.
- Reworked the AI assistant page into a centered, responsive layout with separate product and rental browsing links, result cards, and mobile-friendly actions.
- Added public security matchers for the AI page and its search endpoint.
- Gemini API credentials remain server-side in environment variables.

## Configuration
- `GEMINI_AI_ENABLED=false` by default
- `GEMINI_API_KEY` (server-side Render environment variable)
- `GEMINI_MODEL=gemini-2.5-flash` by default

## Validation notes
- Source was integrated against the latest uploaded `Your-Shoppe-main (2)(4).zip` repository.
- Repository/API wiring and route names were checked against that source.
- Maven is not installed in this execution environment, so `mvn test` and a full compile could not be run here. Run `mvn test` before deploying.
- Test on a staging deployment with at least one approved rental vehicle whose driver licence and insurance validity dates are current. A listing marked APPROVED but failing `isEligible()` is intentionally excluded from customer search and booking.


## AI search entry-point restoration
- Restored a persistent “✨ AI Search” link in the shared marketplace navigation.
- Restored an “AI marketplace search” tile in the homepage quick links.
- Both links navigate to the existing `/ai/shop-assistant` route; no AI search backend behavior or permissions were changed.
