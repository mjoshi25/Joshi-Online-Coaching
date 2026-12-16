# Tutor Connect – Phase 2: AI Study Help

## Delivered
- Added a working Study Help question form to `/tutor-connect/study-help`.
- Parent/customer selects a learner profile and subject, then asks a question (3–1,200 characters).
- Added `TutorStudyHelpService`, which uses the existing server-side Gemini configuration and model settings.
- Prompt is tailored to the learner's recorded grade and age band, with child-friendly, step-by-step explanations and a check-for-understanding prompt.
- Added parent ownership and current guardian-consent validation before any learner context is sent to Gemini.
- Restricted both the Study Help page and all its sub-routes to `ROLE_CUSTOMER`.
- AI response is rendered as text (not HTML) and includes a reminder for parent/teacher review.
- Clear messages are shown when Gemini is disabled, unavailable, or returns no answer.

## Configuration
Set these Render environment variables (keep the API key server-side):
- `GEMINI_AI_ENABLED=true`
- `GEMINI_API_KEY=<your Gemini API key>`
- `GEMINI_MODEL=gemini-2.5-flash` (or another model enabled for your key)

The existing `GEMINI_BASE_URL` default is retained. Never put the key in HTML, JavaScript, browser storage, or Android configuration.

## Scope / limitations
- This phase answers one question per form submission; it does not save conversation history.
- Image upload/camera capture, quizzes, and persistent Learning History are not part of this phase.
- The existing marketplace AI search API and its contract are unchanged.
- A parent/guardian should supervise use and review important answers. AI output may be incorrect.

## Verification
- ZIP integrity, POM XML, source-level route/security checks and template checks were run when packaging.
- Maven compile/tests and live Gemini/Render tests were not run in this environment. Deploy to a staging service first and test with a customer/parent account that has a current-consent learner profile.
