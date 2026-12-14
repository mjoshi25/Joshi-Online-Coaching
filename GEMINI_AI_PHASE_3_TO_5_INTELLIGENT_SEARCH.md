# ASMJ Shoppe Gemini AI – Phases 3–5

## Included
- Expanded Gemini structured intent extraction for PRODUCT vs RENTAL, keywords, INR budget, vehicle seating capacity, category, ISO pickup/return dates and explicitly mentioned city.
- Deterministic local fallback for common phrases and ISO dates when Gemini is disabled or unavailable.
- Product results remain restricted to ACTIVE ASMJ Shoppe products.
- Rental results remain restricted to APPROVED vehicles that pass the existing licence/insurance eligibility check.
- Rental search can filter by minimum seating capacity and base-fare budget.
- When pickup/return dates are supplied, vehicles with overlapping CONFIRMED or IN_PROGRESS bookings are excluded. Booking confirmation still revalidates availability in the existing booking workflow.
- Search results include concise follow-up prompts and clear location limitations.
- AI assistant page shows location/follow-up guidance and an improved example prompt.

## Important data limitation
The current RentalVehicle model does not contain a verified vehicle base-city/location field. Pickup and drop locations exist on RentalBooking, not on the vehicle listing. Therefore this release does not pretend to filter vehicles by city. If a city is present in a request, the assistant explains that pickup location must be confirmed with the owner. Add a verified base-city field and vendor listing UI in a separately planned data migration before enabling city-based vehicle filtering.

## Budget meaning
Rental budget filtering currently compares the requested maximum against the listing's base fare only. The final rental estimate still depends on route distance and owner confirmation. The AI assistant labels this as indicative and does not claim a final quote.

## Deployment configuration
Existing Gemini settings are unchanged:
- GEMINI_AI_ENABLED
- GEMINI_API_KEY
- GEMINI_MODEL
- GEMINI_BASE_URL

## Validation
ZIP integrity and source-level consistency checks were performed. Maven compilation and automated tests were not run in this environment because Maven is unavailable. Run `mvn clean test` before deploying.
