# ASMJ Tutor Workspace — Phase 2.2

## Fixes from production error reports

### 1. Tuition billing role mismatch
- Replaced the customer-only controller account resolver with a resolver that accepts enabled `ROLE_TEACHER`, `ROLE_PARENT`, and legacy `ROLE_CUSTOMER` accounts.
- Legacy `ROLE_CUSTOMER` remains supported for existing parent/guardian accounts.
- `TutorBillingService` ownership checks remain authoritative: a teacher can act only on bills where their user ID is the assigned tutor; a parent can act only on bills where their user ID is the parent.
- Student and unrelated roles are denied. Disabled accounts are denied.
- Parent-only confirmation/online-payment and teacher-only receipt/commission operations remain protected by service-level ownership checks.

### 2. Teacher application template
- Reworked the reported line-22 heading markup into separate elements and updated its wording to ASMJ Tutor Workspace.
- The supplied Phase 2.1 archive's `apply.html` did not reproduce a duplicate `class` attribute under an HTML parser. The production stack trace may therefore refer to a slightly different deployed build or a transformed copy. The page markup has nevertheless been normalized; redeploy this archive and retest `/tutor-connect/apply`.

### 3. Branding
- Updated the billing page's eyebrow and introductory text to ASMJ Tutor Workspace.

## Validation
- Source-level checks and archive integrity performed.
- Full Java 17 Maven compilation and application integration tests must be run in the user's build/deployment environment before production release.
- No production database or user records were modified.
