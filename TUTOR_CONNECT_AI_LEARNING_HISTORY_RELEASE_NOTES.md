# ASMJ Shoppe Tutor Connect – AI Learning History Enhancement

## Implemented
- Added MongoDB-backed parent-owned learning conversations.
- Saved learner, subject, question, AI answer, title and timestamps.
- Added searchable learning history on the AI Study Help page.
- Added conversation transcript reopening and contextual follow-up questions.
- Follow-up requests include recent saved conversation context (up to the latest eight turns).
- Added parent-owned conversation deletion.
- Enforced guardian ownership and current learner consent before AI requests.
- Uploaded image bytes are not persisted; image question text and answer are saved.

## Preserved
- Existing Gemini integration and AI safety prompt.
- Existing learner profile and guardian consent checks.
- Existing camera capture and image upload.
- Existing Tutor Connect routes outside the Study Help page.

## Files added
- `TutorAiLearningConversation.java`
- `TutorAiLearningConversationRepository.java`
- `TutorAiLearningHistoryService.java`

## Files updated
- `TutorStudyHelpService.java`
- `TutorConnectPortalController.java`
- `templates/tutor/study-help.html`

## Validation status
- ZIP integrity and source-level structural checks only.
- Maven compilation/tests not run.
- MongoDB, Gemini, browser, Android and Render tests remain pending.
