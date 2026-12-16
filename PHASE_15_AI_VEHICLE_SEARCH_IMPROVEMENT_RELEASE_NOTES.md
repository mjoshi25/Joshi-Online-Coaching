# ASMJ Shoppe – Phase 15: AI Vehicle Search Intent and Empty-State Improvement

## AI search matching
- Expanded generic travel/request wording ignored by vehicle listing text matching: "travel", "travelling/traveling", "trip", "journey", "going", "take", and similar conversational terms no longer become mandatory words in a vehicle listing description.
- This allows a request such as "need a vehicle to travel" to behave like a broad vehicle request, returning all eligible approved vehicles unless the customer specifies a real constraint such as car/SUV/bike, seating, budget, category or dates.
- Existing approval, eligibility, confirmed/in-progress booking overlap, seat, fare and category filters remain in place.

## Search result experience
- Fixed the contradictory empty-result screen shown in the supplied screenshot.
- When no matching listings are returned, the page now shows a clear empty state and a relevant Browse rental vehicles / Browse products link.
- Follow-up prompts (such as asking for pickup/return dates) are now displayed only when there are actual matching listings to continue with.
- Location caveat remains visible when the customer supplies a city because current vehicle listings do not expose a verified base-city field.

## Preserved
- Existing `/api/ai/shop-search` endpoint, response contract, Gemini interpreter, listing URLs and Android APIs.
- No database schema or collection changes.

## Validation
- Static source checks and POM XML parsing passed; ZIP integrity verified.
- Maven compilation, Gemini API testing, MongoDB integration testing and browser tests were not run.
- Before deployment run `mvn clean test`; test "need a vehicle to travel", "need a car", "need a 7-seater SUV under ₹3000", and a request with no eligible listings.
