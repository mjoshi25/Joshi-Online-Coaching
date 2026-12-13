# ASMJ Tutor Workspace — Phase 2.3

## Scope

This release addresses source-confirmed role/navigation and legacy-page presentation defects found during staging review.

### Teacher learner navigation
- Parent-managed learner profiles remain under `/tutor-connect/students` and remain restricted to `ROLE_CUSTOMER` (legacy parent) and `ROLE_PARENT`.
- Teachers now receive a separate `/tutor-connect/teacher/students` page.
- The teacher roster is derived only from engagements belonging to the authenticated teacher where both parent and tutor acceptance timestamps exist.
- The shared navigation sends teachers to the teacher roster and parents to the parent-managed learner-profile page.

### Safety page presentation
- Replaced Bootstrap-only class assumptions with the ASMJ Tutor Workspace layout and responsive portal styles.
- Preserved CSRF protection and existing safety submission endpoint.
- Added clear empty state for reports.

## Known outstanding diagnostic
The `/tutor-connect/tutors` page returned HTTP 500 in the user's screenshot, but no matching Render stack trace was supplied. The current source route calls `TutorConnectSettingsService.get()`, `TutorDiscoveryService.search()` and renders `tutor/directory.html`. Do not infer a root cause from the screenshot alone. Capture the Render exception for a GET request to `/tutor-connect/tutors` (including its first `Caused by`) before making a targeted change.

## Verification limitation
Static source checks and archive integrity are performed for this package. A Java 17 Maven build and live MongoDB/Render integration test remain required before deployment.
