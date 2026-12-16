# ASMJ Shoppe — Phase 2 Unified Dashboard Foundation

## Scope
Website-only dashboard foundation. Android source and mobile APIs are unchanged.

## Changes
- Added a shared role-aware workspace command bar to the existing dashboard template.
- Added notification and account-settings shortcuts using existing `/notifications` and `/settings` routes.
- Added role-specific quick navigation for customer, approved vendor, and admin workspaces.
- Added dashboard role/subtitle model attributes to the existing dashboard controller handlers.
- Added responsive dashboard foundation styling, including compact mobile navigation, cards, hover states, and reduced-motion handling.
- Preserved existing role redirects, vendor approval checks, dashboard metrics, module links, forms, and business workflows.

## Database/API impact
- No MongoDB schema or collection changes.
- No new API endpoints.
- No Android changes.

## Verification performed
- Confirmed the source archive is readable and the referenced notification/settings routes exist in the source.
- Confirmed the dashboard template contains all three role-specific quick-navigation branches.
- Confirmed the Maven project descriptor remains present.

## Not verified
- Maven compilation and automated tests were not run because Maven and a Maven wrapper are not available in this environment.
- Live browser rendering, role-by-role login, and Render deployment have not been performed.

## Suggested local validation (Windows)
From the `Your-Shoppe` project directory:

```powershell
mvn clean test
mvn spring-boot:run
```

Then sign in separately as customer, approved vendor, and admin. Confirm the correct role chip and quick links appear, notifications and settings open, and all existing dashboard actions still work.
