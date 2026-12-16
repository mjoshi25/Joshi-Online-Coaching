# ASMJ Shoppe – Phase 18: AI Vehicle Destination Search Fix

## Issue
A request such as "help me find a vehicle to travel to Bangalore" returned no results because the destination city could leak into Gemini's `keywords` and be treated as a required word in the vehicle listing description.

## Changes
- Vehicle search now removes the separately interpreted `location` from matching keywords before filtering listings.
- Added a defensive cleanup for trailing destination phrases such as "to Bangalore", "in Bhubaneswar" or "near Cuttack" if the city is accidentally included in Gemini's keywords.
- Extended the local fallback interpreter to recognize "to <city>" as a destination, while excluding common travel verbs such as "travel" and "going" from being mistaken for cities.
- Added JUnit cases for city names present in the location field and city names leaked into the keywords.
- The city is still not used as a vehicle base-city filter because the current rental vehicle listing model has no verified base-city field. The location remains a pickup/destination note for the user to confirm with the vehicle owner.
- Existing vehicle subtype, seats, price, approval, eligibility and booking-overlap filters are preserved.

## Validation
- Static assertions, duplicate Set.of checks and POM XML parsing passed.
- ZIP integrity verified.
- Maven/JUnit execution and live Gemini/Render testing were not run. Run `mvn clean test` and test "help me find a vehicle to travel to Bangalore", "need a vehicle to travel", and "need a sedan in Bhubaneswar".
