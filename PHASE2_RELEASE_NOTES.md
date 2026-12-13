# ASMJ Tutor Workspace — Phase 2 release notes

## Scope delivered in this package

This package applies the Phase 2 corrections requested from the User Management screenshots and strengthens the education authentication/role foundation.

### 1. Accessibility and shared header
- The shared Tutor Workspace header stylesheet is now explicitly loaded by pages using the shared header, including User Management and Create User.
- The "Skip to content" accessibility link remains available to keyboard users but is visually moved off-screen until keyboard focus reaches it.
- The main content landmark is given `id="main-content"` and `tabindex="-1"` so the skip link can move focus to it.
- Focus styling is visible and reduced-motion preferences are respected.

### 2. User Management corrections
- Role labels are human-readable (Teacher, Parent, Student) rather than raw enum values.
- Legacy `ROLE_CUSTOMER` accounts with one or more linked learner profiles are labelled `Parent (legacy account)` in the UI.
- Legacy `ROLE_CUSTOMER` accounts without linked learner profiles are labelled `Legacy customer — review role` and are not silently guessed to be parents or students.
- The stored role is not modified merely by viewing the list.
- The role-change dropdown begins with a disabled `Select new role` placeholder; it no longer defaults to Teacher.
- The selected role is required before the Save action can submit.
- Accounts managing learner profiles cannot be changed away from Parent.
- An administrator cannot change their own role or deactivate their own account through this screen.
- The table is responsive and becomes a labelled card-style layout on narrow screens.
- Filter options preserve the selected role.

### 3. Authentication compatibility
- Successful browser login now redirects to `/tutor-workspace/dashboard`.
- Legacy `ROLE_CUSTOMER` accounts retain `ROLE_CUSTOMER` authority and receive an additional `ROLE_PARENT` alias for education navigation/authorization compatibility.
- No account documents or MongoDB roles are automatically migrated by this change.
- Super Admin continues to receive the existing Admin authority alias.

### 4. Regression tests added
- Legacy customer with linked learner profiles is presented as a legacy Parent without mutating the stored role.
- Legacy customer without linked learner profiles is marked for role review.
- Legacy customer receives both customer and parent authorities.
- Administrator self-role-change is rejected.

## Important limitations / next Phase 2 work

This is not a claim that every Phase 2 identity feature is complete. The following remain separate implementation tasks before production sign-off:
- Explicit parent-to-student-login linking and guardian-controlled independent student access.
- First-login temporary-password change workflow and password recovery hardening.
- Full role/ownership authorization tests across every education controller and mobile endpoint.
- Browser and mobile end-to-end testing against the deployed staging environment.
- Full Java 17 Maven compilation and test execution.

## Safety and deployment

- No MongoDB collection deletion or bulk role migration is performed.
- Keep the existing ASMJ Shoppe production deployment unchanged.
- Deploy this package to a separate Tutor Workspace staging service only after `mvn clean test` succeeds on Java 17.


## Phase 2.1 classroom role correction
See `PHASE2_1_CLASSROOM_ROLE_FIX.md`.
