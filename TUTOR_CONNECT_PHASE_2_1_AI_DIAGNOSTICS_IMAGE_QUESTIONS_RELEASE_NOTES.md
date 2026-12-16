# Tutor Connect Study Help – Phase 2.1

## Included
- Added diagnostic Gemini error handling for HTTP 400/401/403/404/429/5xx responses.
- Server logs now record the Gemini HTTP status and a bounded, sanitized response body; API keys are not logged.
- Parent-facing messages distinguish likely model/request configuration, authentication/access, quota/rate-limit and temporary provider failures.
- Added optional image upload to the existing Study Help question form.
- Supports JPG, PNG and WebP images up to 5 MB, with mobile camera capture hint and existing gallery/file selection.
- Gemini receives the image as inline image data together with the learner's question; image-only submissions are supported.
- Retains authenticated parent account, learner ownership and current guardian-consent checks.
- Does not persist the question, answer or uploaded image as Learning History in this phase.

## Render configuration
Existing application defaults supply the Gemini base URL. No `GEMINI_BASE_URL` variable is required unless the endpoint is intentionally overridden.

Expected environment variables:
- `GEMINI_AI_ENABLED=true`
- `GEMINI_API_KEY=<secret key>`
- `GEMINI_MODEL=gemini-2.5-flash` (or a model currently enabled for the API key)

## Testing
ZIP integrity and source/static checks performed. Maven compilation and live Gemini image/text requests were not run in this environment. After deployment, test a text-only question, a clear textbook image, an unsupported image type, an image over 5 MB, and inspect Render logs for any returned Gemini HTTP status.
\n\nPhase 2.2 correction: default Gemini model updated to gemini-3.5-flash-lite following the provider's HTTP 404 notice. Image UI now presents separate Take a photo (camera capture) and Choose an image (gallery/file picker) actions; backend accepts either upload field and sends image data to Gemini.\n