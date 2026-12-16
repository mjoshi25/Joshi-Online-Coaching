# ASMJ Shoppe – Phase 2.8 Global Notification Reliability

## Scope
This phase builds on Phase 2.7 and improves the shared notification experience across the application, rather than only Tutor Connect.

## Changes
- Added an authenticated web unread-count endpoint: `GET /notifications/unread-count`.
- Updated the shared header bell to always show a count (including zero) and refresh it every 30 seconds while the page is visible.
- Added visibility-change refresh and safe handling of transient network failures.
- Added authenticated Android notification endpoints:
  - `GET /api/mobile/notifications`
  - `GET /api/mobile/notifications/unread-count`
  - `POST /api/mobile/notifications/{id}/read`
  - `POST /api/mobile/notifications/read-all`
- Mobile endpoints return only notifications belonging to the authenticated account.
- Existing notification storage, records, and existing notification-producing call sites are preserved.

## Important scope boundary
This phase improves notification count refresh and mobile access to notifications. It does not magically create notifications for every business event. Each module's business actions still need explicit event-to-notification integration and role/recipient verification. The existing code contains notification call sites for orders, approvals, complaints, vendor application chat, rental actions, emergency requests, and advertising; other workflows require a separate event coverage audit and integration.

## Validation
- Source ZIP structure checked.
- POM XML checked.
- Java source syntax was not compiled in this environment.
- Maven tests, authenticated API tests, browser polling tests, Android integration tests, and Render deployment tests remain pending.
