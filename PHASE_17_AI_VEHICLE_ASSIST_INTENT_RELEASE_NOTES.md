# ASMJ Shoppe – Phase 17: AI Vehicle Search Conversational Intent Fix

## Issue observed
The customer searched "assist me on vehicle", but the AI returned no matching rental vehicles. The phrase contains conversational words that are not vehicle types and should not be treated as listing keywords.

## Changes
- Added vehicle-search term normalization to ignore conversational filler such as assist, assistance, help, support, guide, on, about and regarding.
- Kept meaningful vehicle type words such as sedan, SUV, car, bike, van and bus as matching constraints.
- Applied the normalization after Gemini interpretation as well as when the local fallback parser is used.
- Expanded local fallback keyword cleanup to remove common assistance phrases and prepositions.
- Added JUnit tests for "assist me on vehicle", "help me find a vehicle to travel", "need a vehicle for a trip", and retention of sedan/SUV keywords.
- Existing approved/eligible vehicle checks, seating, price, category and booking-overlap filters remain unchanged.

## Validation
- Static checks confirm the normalizer is used and test cases are present.
- No duplicate string literals remain in Set.of groups in the touched service.
- POM XML parsed and ZIP integrity verified.
- Maven tests were not executed in this environment. Run `mvn clean test` before deployment.
