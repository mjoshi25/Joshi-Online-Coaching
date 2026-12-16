# ASMJ Shoppe – Tutor Connect Phase 1: Study Help Navigation Foundation

## Scope completed
- Removed the general marketplace "AI Search" entry from the shared desktop navigation.
- Replaced it with a customer-only "Study Help" entry pointing to `/tutor-connect/study-help`.
- Replaced the homepage AI marketplace search shortcut with a customer-only Study Help shortcut. Anonymous visitors see a "Find a tutor" shortcut instead.
- Added an AI Study Help entry inside the existing Tutor Connect navigation and Explore All menu.
- Added the protected Tutor Connect Study Help landing page with a responsive introduction to planned study support: questions, explanations, practice/revision and image-based homework.
- Connected the page to existing Tutor Connect destinations: classroom, learner profiles and tutor directory.
- Study Help route requires `ROLE_CUSTOMER` and uses the existing Tutor Connect enabled/disabled setting.
- The page clearly states that AI question-answering is not enabled yet; no fake AI response or nonfunctional chat box is shown.

## Marketplace AI retirement
- The old `/ai/shop-assistant` browser page now redirects to `/products`, so general shoppers are returned to normal catalogue search.
- The existing `/api/ai/shop-search` endpoint and response contract are retained for compatibility; no mobile/API contract was removed.
- No marketplace search database, rental logic, Tutor Connect API or Android implementation was changed.

## Next Tutor Connect phases
1. AI question-answering with class/subject-aware explanations.
2. Image capture and homework upload.
3. Persistent conversations and learning history.
4. Practice quizzes and progress.
5. Parent/teacher review and classroom integration.
6. Android Study Help experience.
7. Safety, consent, usage limits and release testing.

## Validation
- Static checks confirm removal of the marketplace AI navigation links, Study Help route exposure, customer-role protection, and legacy API preservation.
- POM XML parsed successfully; ZIP integrity verified.
- Maven compilation, browser testing and live deployment tests were not run. Run `mvn clean test` and verify customer, vendor and anonymous navigation after deployment.
