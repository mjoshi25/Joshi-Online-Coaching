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


## Phase 3 — Batch, enrolment and timetable management

Implemented:
- Admin batch workspace at `/admin/batches`, linked from the Admin dashboard and navigation.
- Batch creation linked to an existing academic year, active class, matching active subject and Admin-approved tutor.
- Teaching mode (online, offline or hybrid), venue and configurable batch capacity.
- Learner enrolment using parent-created student profiles with recorded guardian consent.
- Duplicate enrolment prevention and capacity enforcement.
- Batch lifecycle status: Active, Paused and Completed.
- Recurring weekly timetable creation with multiple weekdays, start/end time and effective date range.
- Online meeting URL or physical room/venue fields depending on delivery mode.
- Conflict checks for teacher schedules and learners shared across batches. Conflicts include overlapping weekdays, date ranges and time windows.
- Audit events for batch creation, enrolment, timetable creation and status changes.

New MongoDB collections:
- `coaching_batches`
- `coaching_batch_enrollments`
- `coaching_batch_timetables`

Operational notes:
- Teachers must have an application status of `APPROVED` before assignment.
- Learners must have guardian consent recorded before enrolment.
- This phase provides admin batch and timetable management. Teacher/parent self-service timetable views, attendance automation and notifications are planned for later phases.
- No existing marketplace repository or marketplace module is modified; this remains the standalone Joshi Online Coaching project.


## Phase 3.1 — Startup repository query correction

Corrected two invalid Spring Data derived-query declarations found during Render startup:
- Removed `findByBatchId` from `CoachingBatchRepository`; a batch document is identified by its own `id` and does not contain a `batchId` property. `findByBatchId` remains on the enrollment and timetable repositories, where the property exists.
- Changed the enrollment sort method from `findAllByOrderByCreatedAtDesc` to `findAllByOrderByEnrolledAtDesc`, matching the `enrolledAt` field on `BatchEnrollment`.

This is a Phase 3 startup fix; no MongoDB records are deleted or migrated.


## Phase 4 — Attendance and class operations

Implemented:
- Admin attendance workspace at `/admin/attendance`.
- Generate dated class sessions from active batch timetables for a selected range (maximum 90 days).
- Duplicate session prevention by batch timetable and class date.
- Attendance records created for enrolled learners; late enrolments are also added to future generated sessions.
- Attendance statuses: Present, Absent, Late and Excused.
- Teacher self-attendance for assigned sessions (Present or Late).
- Teacher attendance marking for enrolled learners, with ownership checks.
- Admin attendance review and override.
- Daily attendance view and monthly status totals.
- Parent notifications when a session is generated, when a learner is marked absent, and a morning-of-class reminder at 07:00 Asia/Kolkata.
- Teacher class notifications and daily reminders.
- Administrative audit entries for attendance changes.
- Parent learning page shows class sessions and attendance history.

## Phase 5 — Assignments, practice, projects and tests

Implemented:
- Teacher workspace at `/tutor-connect/teaching`.
- Teacher can publish Homework, Practice, Project and Test activities for batches they teach.
- Activity title, instructions, due date, maximum marks and optional HTTPS/HTTP resource link.
- Parent/student workspace at `/tutor-connect/learning`.
- Parents can submit work only for their own guardian-consented learner profiles that are actively enrolled in the relevant batch.
- Submission updates are allowed until the due date; submissions are rejected after the deadline.
- Teacher can grade only submissions belonging to their assigned batches.
- Marks are validated against the configured maximum; teacher feedback is stored with grading history.
- Parent and teacher notifications for new activities, submissions and grading.
- Ownership checks protect batch, learner, assignment and submission records.

New MongoDB collections:
- `coaching_batch_sessions`
- `coaching_batch_attendance`
- `coaching_batch_assignments`
- `coaching_batch_assignment_submissions`

Operational notes:
- Session generation is an Admin action; recurring timetable entries do not create sessions until the Admin generates them.
- Morning class reminders run at 07:00 Asia/Kolkata through Spring scheduling. The session reminder marker prevents repeat notifications for the same generated session.
- Assignments support text-based submissions in this phase. File attachment submissions, online auto-graded quiz engine, exam timetables and report cards are future extensions.
- The original ASMJ Shoppe / Your-Shoppe repository remains untouched.

## Phases 6–8: examinations, progress analytics and institute fee administration

- Phase 6 adds an institute question bank, batch exam scheduling/publication, guardian/student exam access for enrolled learners, automatic MCQ scoring, and manual descriptive evaluation with result notifications.
- Phase 7 adds student-level performance summaries based on recorded attendance, exam attempts and graded assignments at `/admin/performance`.
- Phase 8 adds per-student and batch-wide monthly fee invoice generation, duplicate invoice protection, parent payment declarations (UPI/bank transfer/cash), institute verification/rejection, and notifications. Fee amounts are stored in paise.
- Parent routes: `/tutor-connect/exams` and `/tutor-connect/fees`. Admin routes: `/admin/question-bank`, `/admin/exams`, `/admin/performance`, and `/admin/fees`.
- Payment declaration is a reconciliation workflow only. This release does not initiate UPI/card/bank payments or claim to collect money; the institute verifies the supplied reference/cash declaration.
- Batch fee generation is an admin-triggered monthly operation; it is not a scheduled recurring job. The unique student/month index and service-level duplicate check prevent duplicate monthly invoices.

## Phases 9–11
- Phase 9 adds administrator announcements to all active customer accounts, parents only, or teacher-enabled accounts. Delivery uses the existing in-app notification centre and is audit logged.
- Phase 10 adds a signed-in study-material library view for resources uploaded through Academic Management.
- Phase 11 adds administrator-created customer/teacher-enabled accounts, hashed temporary passwords, account enable/disable, and separately grantable/revocable teacher rights. Teacher workspace routes enforce the teacher-access flag; existing parent learning routes remain available to customer accounts. Mobile auth responses expose the teacher-access flag.
- New accounts are customer accounts; teacher rights are an additional capability rather than a separate login identity. Existing accounts default to no teacher rights unless explicitly granted by an administrator.

## Teaching whiteboard improvements

The classroom whiteboard now includes a highlighter, text placement, selection and movement
for text and geometric objects, delete-selected, a temporary laser pointer, configurable
plain/grid/ruled/dotted backgrounds, multiple saved pages, text sizing, and quick mathematical
symbol insertion. Existing pen, eraser, shapes, graph plotting, worksheet PDF sharing,
teacher-controlled learner drawing permission, save/export and classroom integration are retained.

The board continues to use the existing authenticated classroom API and MongoDB state document.
Drawing changes are synchronized through the existing polling mechanism and optimistic version check.

## Shared website UI refresh

The shared site chrome now provides grouped role-aware navigation, responsive mobile menu behaviour,
consistent header and footer fragments, improved focus and skip-navigation support, and dropdown
menus for learner, teacher and administration destinations. Existing route targets and role checks
are retained. Main standalone admin and tutor pages now reuse the shared header and footer.
