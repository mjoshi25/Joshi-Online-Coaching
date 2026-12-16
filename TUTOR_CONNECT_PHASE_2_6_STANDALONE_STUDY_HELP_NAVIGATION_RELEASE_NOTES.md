# Tutor Connect Phase 2.6 – Standalone AI Study Help Navigation

## Purpose
AI Study Help is an independent Tutor Connect learning facility. It must not require a student to enter or join a classroom.

## Changes
- Kept AI Study Help as its own top-level navigation destination, separate from Classroom & Learning.
- Added AI Study Help to the Tutor Connect section of the Learning navigation dropdown.
- Added the admin-allowlist visibility condition to the homepage Study Help quick link. Non-allowlisted customers no longer see a link that would lead to an access-denied/closed screen.
- Preserved the registered customer/parent email allowlist, admin enable switch, learner ownership checks, consent checks, Gemini integration, image upload and live-camera capture implementation from Phase 2.5.
- Did not change classroom routes, classroom workflows, or tutor/student booking rules.

## Access behaviour
- An authorised, signed-in Customer/Parent sees AI Study Help in the Tutor Connect navigation and homepage quick links.
- A customer not included in the admin email allowlist does not see those links and remains blocked by the server-side access checks.
- AI Study Help remains usable independently of active tuition agreements or classroom membership, subject to existing learner-profile and consent requirements.

## Validation
- Template source changes inspected and targeted text checks passed.
- POM XML structure retained unchanged.
- Maven compilation and browser/device testing were not run in this environment.
