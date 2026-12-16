# Phase 2.4 – Admin-managed AI Study Help email access

- Added a persistent email allowlist to global Tutor Connect settings.
- Admin can add registered Customer/Parent email IDs, separated by commas, semicolons or new lines.
- Emails are trimmed, lowercased, deduplicated and validated on save.
- Study Help menu is visible only to authenticated Customer accounts whose email is allowlisted, while Tutor Connect and AI Study Help master switches are enabled.
- Both Study Help page GET and question POST enforce the same allowlist; hiding the menu alone is not treated as security.
- Removing an email revokes access on the next request.
- Existing student ownership and guardian consent checks remain in place.

Validation: POM XML parsing, targeted static checks and ZIP integrity checked. Maven compilation and live role/login testing were not run.
