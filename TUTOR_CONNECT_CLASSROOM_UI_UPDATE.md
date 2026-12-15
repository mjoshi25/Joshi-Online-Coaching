# Tutor Connect classroom UI update

## Changes
- Redesigned the classroom overview and agreement classroom detail pages with responsive cards, clearer hierarchy and mobile-friendly actions.
- Scheduled sessions now show an explicit formatted weekday, date and 12-hour start time (for example: Saturday, 19 Dec 2026 · 05:00 PM).
- The overview provides a visible Join online class action for online sessions with a meeting URL.
- The agreement detail retains scheduling, attendance, whiteboard, learning work and submission workflows.
- Join action continues through the authenticated ASMJ Shoppe join endpoint; it does not expose the raw Jitsi URL in page markup.
- No changes to Jitsi recording policy or booking/agreement business rules.

## Verification
- Source ZIP structure retained.
- Maven compilation was not run because Maven is unavailable in the build environment.
- Deploy to a test environment and verify using both the assigned tutor and parent/student accounts.
