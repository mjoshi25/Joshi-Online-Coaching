# ASMJ Tutor Connect Whiteboard – Phase 2 guide

## Phase 1 build correction
Fixed the Java string literal in TutorWhiteboardState.java. The default JSON is now the valid Java literal `"{\\"strokes\\":[]}"`.

## Phase 2 tools added
- Pen, eraser, colour and line width.
- Text annotation (short text prompt).
- Rectangle, circle, line and arrow tools.
- Undo and clear current page.
- Multiple pages with previous/next/add page controls.
- Download current page as PNG.
- Manual save and automatic save after a completed drawing action.
- Existing teacher-controlled student drawing permission remains.

## Teacher use
1. Sign in with the assigned tutor account.
2. Open Tutor Connect → Classroom → the relevant agreement/session.
3. Choose Open whiteboard. Open Join online class separately for Jitsi audio/video.
4. Choose Pen, Text, Rectangle, Circle, Line or Arrow.
5. Set colour and width before drawing.
6. Use Add page to create a new board page.
7. Use Download PNG to save the currently visible page.
8. Enable student drawing only when ready for student participation.

## Student use
- Open the same class whiteboard from the linked parent/student account.
- View pages and follow teacher annotations.
- Drawing becomes available only when the teacher enables it.

## Important limitations
- Synchronisation still uses polling, not WebSockets; simultaneous drawing can overwrite another participant's latest snapshot.
- Worksheet/PDF upload, mathematical equation editor, image annotation, PDF export of all pages, and Android native integration are not included in this phase.
- The Android project is included unchanged. Its Jitsi/native whiteboard runtime integration remains future work.
- Class access is authenticated; each controller request checks membership using the existing TutorClassroomService.
- Recording remains disabled.
