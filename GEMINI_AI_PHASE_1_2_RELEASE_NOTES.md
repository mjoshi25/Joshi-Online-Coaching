# ASMJ Shoppe Gemini AI – Phases 1–2 (Website foundation + customer product search)

## Scope implemented
- Added a server-side Gemini configuration under `app.ai.gemini`.
- Added `GEMINI_AI_ENABLED`, `GEMINI_API_KEY`, `GEMINI_MODEL`, `GEMINI_BASE_URL`, `GEMINI_AI_MAX_RESULTS`, and `GEMINI_AI_MAX_PROMPT_CHARS` environment settings.
- Added a customer-facing AI Shopping Assistant page at `/ai/shop-assistant` and linked it from the homepage discovery shortcuts.
- Added `POST /api/ai/shop-search`.
- Gemini is used only to interpret a natural-language request into search terms and optional price/category filters.
- The backend performs the actual search against the existing MongoDB `products` collection through `ProductRepository`.
- Only `ProductStatus.ACTIVE` listings are eligible. Pending, rejected, and archived listings are never returned.
- Product result details and links are built from actual ASMJ Shoppe `Product` records; the assistant does not create product records or fabricate catalog results.
- If Gemini is disabled, unconfigured, or unavailable, a local query parser is used and the marketplace database search still works.
- The API key is used only by the backend and is not sent to browser code.
- The browser request sends the normal Spring Security CSRF token; existing browser CSRF protection remains enabled.

## Render configuration
Set these environment variables in the website Render service:
- `GEMINI_AI_ENABLED=true`
- `GEMINI_API_KEY=<server-side Gemini API key>`
- `GEMINI_MODEL=gemini-2.5-flash` (changeable without a code edit)

Optional:
- `GEMINI_BASE_URL=https://generativelanguage.googleapis.com/v1beta`
- `GEMINI_AI_MAX_RESULTS=12`
- `GEMINI_AI_MAX_PROMPT_CHARS=1200`

Keep `GEMINI_API_KEY` secret. Do not add it to source control, browser JavaScript, Android resources, or public configuration.

## Important scope boundary
This release implements customer product discovery only. Rental, service, Tutor Connect, vendor, admin, conversation history, and Android AI flows are not yet included. They should be added in their respective phases using their existing marketplace discovery services and eligibility rules. The AI does not search Google, external stores, or public shopping websites.

## Validation status
The source archive was inspected and the implementation was added. Automated Maven compilation/tests could not be run in this environment because Maven is not installed and the repository does not include `mvnw`. Run `mvn test` locally or in the Render build pipeline before production deployment.
