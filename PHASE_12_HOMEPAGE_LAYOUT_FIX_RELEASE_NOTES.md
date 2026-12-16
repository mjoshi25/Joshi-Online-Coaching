# ASMJ Shoppe – Phase 12 Homepage Layout and Duplication Fix

## Changes
- Simplified the primary quick-links bar to three distinct entry points: Shop products, Discover shops, and AI marketplace search.
- Restricted "Shop by interest" to shopping-oriented product categories; removed repeated links to Local services, Vehicle rentals and Tutor Connect. Those destinations remain available in the Explore ASMJ Shoppe section.
- Renamed the separate services panel to "Popular service categories" and clarified its purpose as category-level service shortcuts.
- Corrected desktop width behavior for the primary quick links and service-category section, using centered responsive widths and explicit box sizing.
- Changed category tile layout to auto-fit the available number of shopping categories.
- Added tablet/mobile layout rules for the quick links, shopping category strip and service tiles.
- Bumped homepage CSS cache version to v93 so browsers request the updated styles.

## Preserved
- Existing service category routes, rentals, Tutor Connect, AI search, product shelves, advertising placements, contact form, seller CTA and marketplace navigation.
- Existing controllers, repository queries, product data and APIs unchanged.

## Validation
- Static checks confirm no service/rental/tutor links remain duplicated in the quick-links and shopping-category sections.
- Responsive CSS and POM XML checks passed.
- Maven compilation and browser/device testing were not run. Deploy and hard-refresh the homepage (Ctrl+F5) to verify the CSS update.
