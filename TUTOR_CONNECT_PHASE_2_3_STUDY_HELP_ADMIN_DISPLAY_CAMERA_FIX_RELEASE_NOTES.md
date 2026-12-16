# Tutor Connect Phase 2.3 – Study Help display, admin toggle and camera policy

- AI explanation text normalizes common LaTeX math delimiters and operators to reduce visible dollar-sign markup.
- Camera capture permission is allowed for same-origin pages by the browser Permissions-Policy header.
- Separate camera-capture and gallery/file selection actions remain available; camera capture depends on device/browser support.
- Added persistent `aiStudyHelpEnabled` to Tutor Connect global settings, default OFF.
- Admin can enable/disable AI Study Help at `/admin/tutor-connect/settings`.
- Customer navigation links are displayed only when Tutor Connect and AI Study Help are enabled.
- Study Help GET and POST routes enforce the admin toggle as well as existing customer/parent, learner ownership and guardian-consent checks.
- Gemini model remains `gemini-3.5-flash-lite`.

Validation: POM XML parsing, targeted source assertions and ZIP integrity checked. Maven compilation and live device/browser/Gemini tests were not run.
