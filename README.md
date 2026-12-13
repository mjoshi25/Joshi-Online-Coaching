# ASMJ Shoppe

Spring Boot 3.5 / Java 17 / Thymeleaf / MongoDB Atlas marketplace application. The project includes shopping, vehicle rentals and other marketplace services, with web and Android clients sharing backend APIs.

## Development setup

- Java: 17
- Maven: 3.9.x recommended
- Database: MongoDB Atlas (or a compatible MongoDB instance)
- Build: `mvn clean package`
- Run locally: `mvn spring-boot:run`

Configure secrets and environment-specific values outside source control. Review `.env.example` and `src/main/resources/application.properties` before running. Never commit production credentials, JWT secrets, payment credentials or private document URLs.

## Deployment safety

- The supplied source is a development copy of the latest repository archive provided for this work.
- Do not deploy directly to the production Render service until local build, regression tests and explicit release approval are complete.
- Preserve the existing database and collection data. New collections should be additive.
- Keep browser CSRF protection enabled. Mobile bearer-token endpoints use their existing dedicated security configuration.

## Existing platform principles

- Keep one Spring Boot backend and one MongoDB database for ASMJ Shoppe web and Android clients.
- Reuse existing authentication and account infrastructure; do not create a second identity system.
- Keep role permissions enforced on the server, not only hidden in the UI.
- Preserve existing shopping, vendor, rental, driver, admin, advertising, commission and complaint workflows when extending the platform.
- Store money as integer minor units (paise for INR) and record currency, transaction references, timestamps and audit history.
- Never mark a payment successful based only on a client-side callback. Verify payment-partner webhooks server-side.

## ASMJ Tutor Connect – approved business requirements

Tutor Connect is a new teaching marketplace module within ASMJ Shoppe, available through both the website and Android application using the shared backend.

### Business model

1. Teachers pay an Admin-configurable registration fee. Registration validity is configurable.
2. ASMJ charges an Admin-configurable percentage commission on eligible monthly tuition fees.
3. Parents can pay monthly tuition either:
   - Online through an appropriately authorised payment partner and its supported marketplace settlement arrangement; or
   - Directly to the teacher by UPI, cash or bank transfer.
4. For direct payments, the teacher declares the amount received, the parent can confirm or dispute it, and ASMJ records a separate commission receivable from the teacher. A declaration or screenshot alone must not be treated as conclusive proof.
5. For online payments, payment success must be verified from the payment partner's server-side notification/API. The partner must support the required marketplace collection and settlement arrangement.
6. Registration fees and tuition commissions are separate financial obligations. Paying the registration fee does not settle future monthly commission.
7. No paid lead-unlocking or compulsory coin system is part of the approved model.
8. Teaching modes include home tutoring and online tutoring.

### Financial controls

- Registration fee, validity, default monthly commission, due day, grace period and supported payment methods are configurable by Admin.
- Commission rates must be snapshotted on accepted tutor-student agreements/billing periods. Changing a default must not rewrite historical invoices or settled transactions.
- Support partial payments, refunds, reversals, disputed declarations, commission adjustments and reconciliation.
- Maintain separate ledgers/records for registration fees, tuition invoices, tuition payments, commission receivables, commission payments, partner fees, refunds and settlements.
- Do not implement an independent escrow or payment aggregation service. Use a suitable authorised payment partner and obtain legal/compliance review for the actual funds flow.
- A disputed commission must be reviewable and must not automatically be treated as deliberate non-payment.

### Safety and compliance design

- Require Admin tutor approval before public discoverability by default.
- Track identity verification separately from qualification verification; do not show a verified badge until the relevant checks are completed.
- Design parent/guardian accounts and consent controls for underage learners.
- Minimise student data, restrict tutor access to assigned students, protect teaching documents, log access and support applicable retention/deletion requests.
- Provide reporting, grievance, cancellation, refund and dispute processes.
- Obtain Indian legal and CA review for applicable DPDP requirements, consumer/e-commerce obligations, RBI payment-partner/funds-flow requirements, GST, invoicing and tutor contractual arrangements before launch. Technical implementation does not itself certify legal compliance.

## Tutor Connect implementation status

### Foundation checkpoint included in this source

- Additive MongoDB settings document: `tutor_connect_settings`.
- Admin settings page: `/admin/tutor-connect/settings`.
- Admin-only access is inherited from the existing `/admin/**` security rule.
- Configurable registration fee (stored in paise), registration validity, default monthly commission, due day, grace period, online/direct payment toggles, tutor approval requirement, qualification verification requirement and policy version.
- Validation prevents negative registration fees, invalid percentage/dates, and disabling both payment methods.
- Settings default to disabled so the module is not publicly activated by this foundation checkpoint.

### Not yet implemented

Tutor onboarding, registration-fee payment integration, student/parent profiles and consent capture, tutor discovery, enquiries, tutor-student agreements, monthly invoices, online payment-partner integration, direct-payment declaration/parent confirmation, commission invoicing and collection, online classroom, attendance, assignments, reviews, complaints, Android screens and full Admin operations remain future implementation phases. Do not describe these as available until built and tested.

## Tutor Connect planned phases

1. Foundation, roles/permissions, master data and financial configuration.
2. Tutor onboarding, registration fee workflow, identity and qualification verification.
3. Student/parent onboarding and guardian consent.
4. Tutor profiles, discovery, filters and matching.
5. Enquiries, proposals, chat and demo bookings.
6. Tutor-student agreements, schedules, fees and terms acceptance.
7. Monthly billing and both tuition payment routes.
8. Commission statements, direct commission collection, partner reconciliation and settlements.
9. Online classroom, video integration, whiteboard and file sharing.
10. Attendance, assignments, tests and progress reports.
11. Admin operations, safety, complaints, refunds, audit and compliance reporting.
12. Android integration, cross-platform testing and production launch readiness.

## Release checklist

- Run `mvn clean package` with Java 17.
- Test existing customer, vendor, admin and driver workflows.
- Test homepage, product catalogue, cart, checkout and rental flows.
- Test mobile API login and protected API behavior.
- Test new Tutor Connect Admin settings, validation, CSRF and persistence against a non-production database.
- Confirm no secrets or production data are included in the archive.
- Complete legal, tax and payment-partner review before enabling Tutor Connect or collecting payments.
- Obtain explicit approval before deploying to production.

## Tutor Connect — Phase 2: Tutor onboarding and verification

Implemented in this milestone:
- Tutor application profiles are stored separately from `users`; applying as a tutor does not change an existing customer's marketplace login role.
- Authenticated users can create a tutor profile with personal details, subjects, grades, home/online teaching modes, languages and location.
- Identity and qualification documents can be uploaded to the configured Cloudinary document folder. Upload is not treated as verification.
- Registration fee is captured as a paise amount on initial profile creation. A tutor can declare UPI, bank-transfer or cash payment; a declaration or screenshot is not proof of receipt.
- Admin can inspect applications, independently verify the fee, verify/reject identity and qualification documents, and approve, reject or request changes.
- Tutor approval is blocked until the applicable fee is verified and identity/required qualification documents are verified.
- Registration validity is set on approval using the configured validity period.
- The application remains unavailable while Tutor Connect is disabled. Admin review routes are protected by the existing `/admin/**` security rule; applicant routes require authentication.

Important boundaries:
- This milestone does not integrate a payment gateway for the registration fee. The current fee declaration is a manual reconciliation workflow; Admin must verify receipt against actual bank/UPI/cash records before marking paid.
- No public tutor discovery, parent/student profiles, booking, monthly tuition collection, commission ledger, mobile API or Android screens are included yet.
- The uploaded document links are private application data by workflow, but the current Cloudinary upload helper returns a secure URL. Before production, confirm Cloudinary access controls / signed delivery and retention policies for identity documents. Do not treat this milestone as a legal or regulatory compliance certification.
- A new tutor profile is linked to the existing account ID and email; it does not introduce a separate `ROLE_TUTOR` or disrupt existing customer/vendor roles.

Testing status for this ZIP: archive integrity and source-level inspection only. Maven compilation, unit/integration tests, MongoDB persistence, Cloudinary upload, browser rendering and end-to-end workflows have not been run in this environment. Run `mvn clean test` and manually test with a non-production account before deployment.


## UI reference merge – 9 December 2026

The homepage and shared stylesheet are taken from the uploaded Remaining UI Redesign reference. The Phase 2 Tutor Connect backend, templates, admin settings and application-review workflows are retained from the Tutor Connect Phase 2 source. Tutor Connect is linked from Learning and Explore all, and from the homepage Learning card. Its application route is `/tutor-connect/apply`; the module remains subject to the existing Admin enablement setting. This merge does not implement Tutor Connect Phases 3–12.

### Tutor Connect settings UI
The Tutor Connect financial/compliance settings page uses the shared ASMJ Shoppe header and navigation and the marketplace admin panel/form styling. The settings fields, CSRF protection, paise conversion and module-disabled default are retained.


## Tutor Connect — Phases 3 and 4 implementation

### Phase 3: Parent/student profiles and guardian consent

- Added `tutor_student_profiles`, separate from marketplace user accounts and tutor profiles.
- Parent/guardian ownership is enforced using the authenticated customer account ID; student records cannot be read, edited or deleted by another account.
- Parent-managed learner profile fields are minimised: display name, age band, grade, subjects, learning mode, city and PIN code. No student phone number, email or exact date of birth is collected.
- A guardian relationship and affirmative consent checkbox are required before saving. The consent version and acceptance timestamp are recorded.
- Parent can add, edit and delete their learner profiles.
- Student management routes require `ROLE_CUSTOMER`.

### Phase 4: Tutor discovery and matching filters

- Added `/tutor-connect/tutors` with filters for subject, grade, home/online mode, city and PIN code.
- Directory results are restricted to Admin-approved tutors with a current registration validity date and verified identity. Qualification verification is also required when the Admin setting requires it.
- Public tutor cards do not expose tutor email, mobile number, street address or document URLs.
- The directory is read-only and available only while Tutor Connect is enabled.
- Added navigation entries for Find a tutor and Parent/student profiles under Learning and Explore all.

### Phase 3–4 boundaries and outstanding items

- The current consent record is a technical consent capture, not a substitute for a reviewed privacy notice, child-safety policy, guardian-verification process or legal review.
- Guardian identity/authority is self-declared in this milestone; stronger verification and operational safeguards remain necessary before production.
- Tutor search uses exact subject/grade/mode matching and city/PIN filters; it does not yet implement geospatial radius, ranking, availability calendars, recommendations or enquiry/contact workflows.
- No student/tutor chat, booking, demo, contract, billing or payment workflow is included in Phases 3–4.
- Phases 5–12 remain unimplemented in this package.

### Testing status for Phases 3–4

- Source-level checks and ZIP integrity only. Maven compilation, MongoDB integration, authorization tests, consent workflow browser tests and end-to-end tutor discovery tests have not been run in this environment. Run `mvn clean test` with Java 17 and test using separate parent accounts in a non-production environment.


## Tutor Connect — Phases 5–6 (implemented source scope)

This milestone adds parent-to-tutor enquiries, participant-only conversation threads, parent-requested demo scheduling, tutor tuition proposals, and parent acceptance of a tuition agreement. Engagement records are stored in MongoDB in `tutor_engagements`; messages are embedded in the engagement record. Parent and tutor access is checked against the authenticated account ID. Enquiries require a learner profile owned by the parent with the current guardian-consent version.

The agreement records monthly tuition in paise, start date, schedule, terms, and the monthly commission rate/amount snapshot at the point the parent accepts the tutor proposal. The snapshot is not recalculated if the Admin setting changes later. This milestone does not collect tuition payments, create commission invoices/ledger entries, verify demo attendance, send external notifications, or integrate video meetings; those belong to later milestones.

### New routes
- `GET /tutor-connect/enquiries` — participant's enquiry list.
- `POST /tutor-connect/enquiries` — parent creates an enquiry from the tutor directory.
- `GET /tutor-connect/enquiries/{id}` — participant-only conversation and agreement view.
- `POST /tutor-connect/enquiries/{id}/messages` — participant-only message.
- `POST /tutor-connect/enquiries/{id}/demo` — parent requests a demo time.
- `POST /tutor-connect/enquiries/{id}/agreement` — tutor proposes monthly tuition terms.
- `POST /tutor-connect/enquiries/{id}/accept` — parent accepts the proposal.

Both parent and tutor accounts currently use the existing customer account role; tutor identity is resolved through the approved Tutor Connect profile. All actions are protected by authenticated routes, participant ownership checks, and CSRF tokens in the forms. Keep Tutor Connect disabled until the full workflow, authorization and persistence tests are completed.

## Tutor Connect — Phases 7–8: monthly billing and commission workflow

### Implemented source scope

- Added `tutor_monthly_bills` records keyed by active agreement and billing month, with a unique compound index to prevent duplicate monthly invoices for the same agreement/period.
- A parent can issue a monthly bill from the active agreement. The invoice snapshots the agreement's monthly tuition amount and commission rate/amount; it does not use later Admin rate changes.
- Tutor can declare the amount actually received by direct UPI, bank transfer or cash and provide a UTR/reference or cash declaration note. A declaration is explicitly pending and is not treated as proof of receipt.
- Parent must confirm or dispute each declaration. Confirmed partial payments accumulate against the monthly bill; commission obligation is recalculated on cumulative confirmed receipts using the original agreement commission snapshot. Disputes do not create a commission obligation for the disputed amount.
- Tutor can submit a commission payment reference. The commission remains `AWAITING_ADMIN_VERIFICATION` until Admin checks the actual ASMJ receipt and verifies it. A rejected declaration returns to payable status.
- All amounts are stored in integer paise. Percentage calculation uses decimal arithmetic and HALF_UP rounding.
- Parent/tutor access is checked against the bill's participant account IDs. Admin commission review is protected by the existing `/admin/**` security rule.

### Routes

- `GET /tutor-connect/billing` — parent and tutor billing workspace.
- `POST /tutor-connect/agreements/{id}/issue-bill` — issue an idempotent monthly bill from an active agreement.
- `POST /tutor-connect/billing/{id}/declare-receipt` — tutor declares direct tuition receipt.
- `POST /tutor-connect/billing/{id}/confirm` — parent confirms or disputes the declaration.
- `POST /tutor-connect/billing/{id}/commission-paid` — tutor declares commission remittance.
- `GET /admin/tutor-connect/commissions` — Admin review of commission remittance declarations.
- `POST /admin/tutor-connect/commissions/{id}/verify` — Admin verifies or rejects actual receipt.

### Explicit limitations — do not treat these as complete payment integrations

- Online tuition checkout is NOT integrated. The online action is deliberately blocked with an explanatory message until an approved marketplace payment partner is selected, configured and integrated. No fake payment success, payment capture, split settlement or escrow is implemented.
- Direct-payment declarations and parent confirmation are an auditable workflow, not independent bank verification. Operational dispute handling and evidence review are still needed.
- Commission is tracked as a bill-level cumulative obligation. A full immutable transaction-level ledger, refund/reversal entries, chargebacks, settlement reconciliation files, tax invoices/GST treatment, reminders and aging/overdue enforcement remain pending.
- Partial receipts are accumulated in the bill, but the current milestone stores only the latest declaration fields rather than a separate immutable installment history. Add a dedicated payment-event ledger before production.
- Billing period issuance is initiated by the parent from an active agreement; scheduled automatic invoice generation is not included.
- Payment-partner webhook signature verification, idempotency, partner settlement reconciliation and provider-specific sandbox/live testing are not included.

### Testing status

Source-level inspection and archive integrity only. Maven compilation, MongoDB unique-index behavior, controller security tests, Thymeleaf rendering, payment partner callbacks and end-to-end parent/tutor/admin workflows have not been run in this environment. Run `mvn clean test` with Java 17 and verify using separate non-production parent, tutor and admin accounts. Do not enable production payments or deploy until the payment partner and legal/tax review are complete.

## Tutor Connect — Phases 9–10: classroom and learning management

### Phase 9 source scope
- Added agreement-scoped class session scheduling for active tutor-parent agreements.
- Sessions capture title, description, start time, duration, mode and (for online classes) a validated HTTPS meeting-provider URL.
- Parent and assigned tutor can view their sessions; only the assigned tutor can schedule sessions or mark attendance.
- Online meeting links open the external provider in a new tab. Native video conferencing, recording, whiteboard, screen sharing and provider webhooks are not included; they require a selected provider and credentials.

### Phase 10 source scope
- Added tutor-published assignments, tests/assessments and learning-material entries.
- Parents can submit text responses for assignments/tests; only the assigned tutor can grade and provide feedback.
- Attendance states: PRESENT, ABSENT, LATE and EXCUSED.
- Maximum marks and awarded marks are validated; submissions are linked to the active agreement and learner profile.
- Learning resource links are HTTPS-only. File uploads, automatic quiz engine, report-card exports, notifications and analytics dashboards remain future work.

### Access and safety boundaries
- Classroom endpoints require an authenticated customer account; service-layer checks require the account to be the parent or tutor on the active agreement.
- Only the assigned tutor can schedule sessions, mark attendance, publish work and grade submissions.
- Only the linked parent account can submit learner work.
- Student contact details are not added to classroom records.

### Validation notes
- ZIP archive integrity is checked when packaging. Maven compilation, MongoDB integration, browser rendering, real meeting-provider sessions and end-to-end role testing must be completed in the user's Java 17 test environment before deployment.


## Tutor Connect Phases 11–12 status

Phase 11 adds confidential agreement-participant safety report submission and an Admin review/status workflow. Admin routes are protected by the existing `/admin/**` ADMIN rule; customer portal safety routes are protected by CUSTOMER authorization. Reports are linked to accepted agreements and visible to the reporter and Admin. This is an initial case-intake workflow, not a complete safeguarding or emergency-response programme.

Phase 12 readiness notes: the existing web application and shared backend remain the integration baseline. Android UI/API integration, device testing, payment partner onboarding, live classroom provider, independent security testing, and legal/CA review remain required before production. No production deployment is performed by this package.


## Tutor Connect onboarding UI and document review patch (2026-12-09)

- Tutor application and Admin tutor application pages now use the shared ASMJ Shoppe header and responsive marketplace styling.
- Tutor document cards display the stored filename, upload status, and a link to open an uploaded identity/qualification file; missing files are explicitly shown.
- Admin review shows the document filename, open link, or a missing-document warning. Document verification controls are hidden when the corresponding URL is absent.
- Server-side verification now rejects attempts to verify a missing document, and tutor approval requires the identity URL plus its VERIFIED status and, when configured, the qualification URL plus its VERIFIED status.
- Existing Cloudinary upload endpoints and stored TutorProfile URL/name fields are retained.
- Build note: Maven was not installed in the editing environment, so no Maven compilation or application integration test was run. Deploy only to a staging environment first and test both uploads, open links, verification, and approval.
- Privacy note: this patch retains the existing Cloudinary `uploadDocument` behavior and does not convert identity/qualification files to authenticated/private delivery. Before accepting real identity documents in production, configure a private authenticated delivery approach with access-controlled, short-lived viewing links and review retention/deletion controls.


## Tutor Connect booking actions (website + mobile API)

The tutor directory now provides separate parent actions to send an enquiry, request a demo class, or submit a tuition booking request. Demo and booking requests create a private parent-tutor engagement and redirect to its detail page. The engagement page shows demo status, booking schedule/status, tutor proposal and parent acceptance. The mobile REST facade exposes the corresponding booking-request endpoint; this repository archive does not contain the Android application source, so Android UI changes are not included here.

Booking requests are requests only: no payment is collected at request time. The tutor must submit the monthly fee and agreement proposal, and the parent must accept it before the engagement becomes active. The current weekly schedule conflict check is an application-level check, not an atomic reservation lock; concurrent requests should be protected with a transactional/unique-slot strategy before high-volume production use.

## Tutor Connect online classroom update
- Tutor-confirmed online demo requests receive a unique Jitsi room URL. Parent and tutor can join from the protected enquiry page after signing in.
- Online class sessions scheduled by the assigned tutor receive a unique Jitsi room URL automatically. Parent and tutor join through participant-checked application routes.
- Jitsi recording is not enabled or implemented.
- Jitsi public-domain rooms are random, unguessable room names; the application checks participant access before redirecting, but the public Jitsi room itself is not authenticated with Jitsi JWT. Treat the room URL as a bearer secret and do not share it outside the booked participants. Production should use a secured Jitsi deployment/JWT authentication before sensitive sessions.
- No live Jitsi, MongoDB, browser, Maven or Android device test was performed in this source package.


## Tutor Connect booking, agreement and billing UI update (10 Dec 2026)

- Redesigned the Tutor Connect enquiry detail page with responsive sections for enquiry overview, demo requests, tuition booking requests, private messages and agreement terms.
- Added tutor-only accept/decline actions for a pending tuition booking request. Acceptance checks for a conflicting active class slot; it does not activate tuition or collect payment. The tutor must still send a tuition agreement proposal and the parent/guardian must accept it.
- Displays a pending tuition agreement proposal to both tutor and parent/guardian, with the accept action shown only to the parent/guardian. Active agreement details are visible to both parties.
- Redesigned the monthly tuition and commission page with clearer parent/tutor sections, payment states, empty states and responsive tables.
- Online payment collection remains unavailable until an approved marketplace payment partner is configured. Public meet.jit.si remains the current demo/classroom provider; self-hosted Jitsi is not included in this update.

Verification: source-level review and ZIP integrity check only. Maven compilation, automated tests, browser testing, MongoDB integration, and live Render verification were not run in this environment. Deploy to staging and test with one parent account and one approved tutor account before production.
