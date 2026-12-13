# ASMJ Tutor Workspace — Phase 2.1 Classroom role correction

## Reported defect
A user with `ROLE_TEACHER` received HTTP 500 at `/tutor-connect/classroom`.
`TutorClassroomController.account()` only accepted `ROLE_CUSTOMER` and threw
`IllegalStateException` for teachers.

## Change
- Classroom account resolution now accepts enabled `ROLE_TEACHER`, `ROLE_PARENT`,
  and legacy `ROLE_CUSTOMER` accounts.
- Invalid, missing, disabled, or unsupported accounts now raise Spring Security
  `AccessDeniedException` (403) rather than an application `IllegalStateException` (500).
- Added role-policy unit tests for teacher, parent, legacy customer and denied roles.
- Existing service ownership checks remain in place: agreements and sessions are
  still restricted to the matching `parentUserId` or `tutorUserId`.

## Student access boundary
`TutorStudentProfile` currently stores `guardianUserId` but has no authenticated
student-user linkage. Therefore `ROLE_STUDENT` is not granted classroom access by
this patch. Enabling it without a verified profile-to-user binding would risk
cross-student data exposure. Implement that linkage and ownership checks as a
separate security change before enabling student classroom login.

## Validation
Static source checks and ZIP integrity can be performed in this environment.
Run `mvn clean test` with Java 17 in the deployment build environment. This
package has not been deployed and no production database was changed.
