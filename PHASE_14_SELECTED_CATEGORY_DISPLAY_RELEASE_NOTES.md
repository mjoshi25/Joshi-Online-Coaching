# ASMJ Shoppe – Phase 14: Preserve Selected Category in Catalogue

## Fix
- The category dropdown now displays the selected homepage category (for example, Fashion) instead of continuing to display "All categories".
- The semantic category key is retained as a hidden query parameter when the customer submits a product search, so the selected category remains active after searching.
- If the customer manually changes the category dropdown to an admin-managed category, the homepage semantic category parameter is cleared to avoid unexpectedly combining two category filters.
- Existing category ID selection, subcategory loading and text search behavior are preserved.
- Added a server-side display label for the five homepage semantic category keys.
- Bumped catalogue CSS version to v94.

## Validation
- Static checks verify selected-category display, query preservation, and clearing semantic category on manual category change.
- POM XML parsed and ZIP integrity verified.
- Maven compilation and browser testing were not run. Verify the Fashion tile, type a search term, submit, and confirm the dropdown still shows Fashion and results remain filtered.
