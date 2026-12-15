# ASMJ Tutor Connect Whiteboard — Phases 3 & 4

## Phase 3 — live shared board
- Existing authenticated classroom page and participant check remain in place.
- Board state is polled every 800 ms while the classroom is open, so tutor/parent windows receive remote updates without requiring a separate WebSocket service.
- Saves include the last observed board timestamp. The server rejects stale writes with HTTP 409 instead of silently overwriting another participant's newer board.
- Tutor-only permission control for student drawing remains enforced server-side.
- Jitsi remains a separate video meeting; recording remains disabled.

## Phase 4 — lesson materials and equation support
- Assigned tutor can upload a PDF worksheet (maximum 8 MB) through the authenticated session endpoint.
- PDF is stored through the existing Cloudinary document upload service; the shared worksheet URL/name are stored in the session's whiteboard state and shown to the class participants.
- Added equation/text annotation tool for expressions such as `2x + 5 = 15`.
- Added board export using browser print dialog; choose “Save as PDF”. This exports the visible canvas as a PDF page.
- Existing pen, eraser, colour, width, undo, clear, save, and student drawing permission are retained.

## Endpoints
- GET `/api/tutor-connect/classroom/sessions/{id}/whiteboard`
- PUT `/api/tutor-connect/classroom/sessions/{id}/whiteboard` (includes `expectedUpdatedAt`)
- POST `/api/tutor-connect/classroom/sessions/{id}/whiteboard/permissions`
- POST `/api/tutor-connect/classroom/sessions/{id}/whiteboard/worksheet` (multipart `file`, tutor only)

## Deployment requirements
- Existing MongoDB and Cloudinary configuration must be available in Render.
- No new Maven dependency or new environment variable is introduced.
- The Android source is included unchanged. The shared REST endpoints can be used by a later native Android whiteboard client; this release does not claim native Android canvas implementation.

## Verification status
- Source-level edits and ZIP packaging only. Maven build and live Render testing were not available in this environment; run `mvn -B -DskipTests package` before deployment and verify upload, two-window synchronization, stale-save conflict, and PDF export in a test classroom.
