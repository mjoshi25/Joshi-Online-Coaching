# Joshi Online Coaching Classes

An independent institute-managed coaching platform created from a separate clone of the Your-Shoppe repository. The source repository is not modified.

## Retained coaching functionality
- Parent/family account registration, secure sign-in and admin bootstrap
- Teacher onboarding, teacher profiles and institute administration
- Learner profiles with guardian consent
- Coaching enquiries, messages and tuition agreements
- Jitsi classroom scheduling and meeting access
- Attendance, assignments, submissions and grading
- AI Study Help with saved learning conversations
- Whiteboard and saved lessons
- Tuition billing, payment declarations and parent confirmation
- Coaching safety reports and notifications

## Removed marketplace functionality
Product catalogues, carts, checkout, orders, seller/vendor management, rentals, vehicle/driver operations, marketplace advertising, shop advertising, marketplace commissions and rewards, jobs, resume builder, community/classified listings, emergency service marketplace, service-provider marketplace, marketplace approvals, product chat, coupons, shopping engagement, Google Maps delivery pricing and marketplace mobile catalog/cart/checkout APIs have been removed.

## Technology
- Java 17 / Spring Boot / Maven
- Thymeleaf responsive web interface
- MongoDB Atlas
- Spring Security session authentication
- Cloudinary for coaching documents and learning resources
- Gemini AI configuration for Study Help
- Coaching-only Android authentication and Tutor Connect REST API using JWT
- Jitsi for online classrooms

## Local run
Set `MONGODB_URI`, `APP_ADMIN_EMAIL`, `APP_ADMIN_PASSWORD`, Cloudinary credentials and optional Gemini credentials. Use a dedicated Joshi Online Coaching database. Then run:

```bash
mvn clean test
mvn spring-boot:run
```

## Validation status
The cleanup was checked for stale Java imports, marketplace package references and archive integrity. A Maven build and live end-to-end tests were not run in this environment; run `mvn clean test` before pushing or deploying.


## Phase 1 — Institute administration workspace

Implemented in this milestone:
- Live admin dashboard counts sourced from MongoDB records (accounts, learner profiles, teacher applications, outstanding tuition bills and open safety reports).
- Account search and filters by account type and enabled/disabled state.
- Parent-created learner admission list with admin-controlled `PENDING_REVIEW`, `ENROLLED`, `ON_HOLD` and `REJECTED` states.
- Teacher application and identity/qualification verification workflows retained.
- Persistent administrative audit events for account status changes, student admission decisions, teacher document/application decisions, coaching settings changes, safety report updates and commission verification.
- Admin activity history page.

Phase 1 does not yet create academic classes, batches, a new institute fee-plan engine, or new exam/attendance workflows. Those belong to later phases. The existing tutor billing records remain the source for the current parent/tutor payment workflow; the financial summary on the admin dashboard is an operational count, not an accounting ledger.


## Phase 2 — Academic management and safety workflow

Implemented in this milestone:
- Admin academic management page at `/admin/academics`.
- MongoDB-backed academic years, education boards/classes, subjects, chapters and study-material metadata.
- Admin forms to create academic years, classes, subjects and chapters.
- Activate/deactivate controls for classes, subjects and chapters.
- Study material uploads through the existing Cloudinary document upload service (PDF, TXT, DOC/DOCX, JPG, PNG and WEBP; 8 MB maximum).
- Administrative audit entries for academic catalogue changes and uploads.
- Safety report page rebuilt on the shared responsive coaching layout, with summary counts, status filters, report details, linked learner display where an agreement is available, investigation notes and status updates.
- Safety report updates remain recorded in the administrative audit history.

Operational notes:
- Study material uploads require valid Cloudinary environment variables.
- Academic catalogue records are new collections and do not rewrite existing parent-created learner profiles or tutor agreements.
- Existing safety reports remain in the `tutor_safety_reports` collection.
- This milestone does not yet assign learners to batches or generate timetables; those are Phase 3.
