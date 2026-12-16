# Tutor Connect Phase 2.7 — Fees & Payments Workspace

## Scope
- Promotes the existing tuition billing page as a dedicated **Fees & Payments** workspace.
- Renames the authenticated customer navigation item from Tuition billing to Fees & Payments.
- Adds payment-tracker summary counts for parent bills, tutor bills, parent actions awaiting confirmation, and tutor declarations awaiting parent confirmation.
- Clarifies the separate parent/guardian and tutor/teacher payment tracker sections.
- Adds quick navigation back to Classroom and Bookings & Agreements.
- Adds an Admin-only, read-only tuition payment tracker showing the latest 500 monthly bills, received amounts, payment statuses, references/notes, disputes and commission status.
- Separates the Admin tuition payment tracker from the existing commission verification queue.

## Existing workflows preserved
- Parent issues monthly bills from active agreements.
- Tutor declares direct tuition receipts with UTR/bank reference or cash/bank-transfer note.
- Parent confirms or disputes the tutor's declaration.
- Tutor commission becomes payable from confirmed receipts.
- Tutor declares commission payment and Admin verifies it.
- Existing mobile billing API endpoints and MongoDB bill model are unchanged.

## Payment integration status
Online checkout is not implemented by this phase. The existing service intentionally blocks online payment initiation until a payment partner is configured. No payment is collected by this change.

## Validation
- Source ZIP structure and targeted static checks: performed.
- Maven compilation and application startup: not run in this environment.
- Render deployment and role-based browser testing: pending.
