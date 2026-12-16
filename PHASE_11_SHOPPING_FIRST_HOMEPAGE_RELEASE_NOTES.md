# ASMJ Shoppe – Phase 11 Shopping-First Homepage

## Implemented
- Reworked the homepage discovery flow to put product shopping and category discovery ahead of the broader super-app directory.
- Added a visual "Shop by interest" navigation row for daily essentials, electronics, fashion, home/kitchen, stationery, local services, vehicle rentals and Tutor Connect.
- Added a real-data "Products under ₹499" shelf. The section only appears when active products priced at or below ₹499 exist; it does not invent discounts or crossed-out MRP.
- Added a "Recently added products" shelf using active product listings.
- Product cards link to the existing product detail route and show the real listing image, category, seller and price.
- Added bounded pageable product retrieval for the homepage (12 latest active listings; up to 40 latest active listings scanned for the under-₹499 shelf).
- Preserved existing global navigation/search, AI marketplace search, advertising slots, local promotion PIN filter, super-app discovery, services categories, contact form and seller CTA.
- Added responsive horizontal product rails and category tiles for desktop, tablet and mobile.
- Removed duplicate winter stylesheet inclusion and bumped homepage CSS cache version.

## Guardrails
- No fabricated ratings, discount percentages, stock promises, delivery estimates or bestseller claims.
- Only ACTIVE products are shown.
- Existing product detail and catalogue routes are reused.
- No database schema or Android API changes.

## Validation
- Static source checks and POM XML parsing passed.
- ZIP integrity verified after packaging.
- Maven compilation, browser testing, image loading, mobile device testing and live database checks were not run in this environment. Run `mvn clean test` and test homepage rendering with active products and with an empty catalogue before deployment.
