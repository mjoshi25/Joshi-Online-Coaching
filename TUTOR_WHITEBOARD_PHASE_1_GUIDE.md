# ASMJ Tutor Connect Whiteboard – Phase 1

## Current integration
- Existing Jitsi meeting creation and join flow is preserved.
- Each scheduled online class now has an authenticated whiteboard page.
- Whiteboard state is stored in MongoDB collection `tutor_whiteboard_states`.
- The assigned tutor can draw, erase, undo, clear, and enable/disable student drawing.
- Parent/student account can view the board and draw only when the assigned tutor enables permission.
- Access is checked against the existing TutorClassSession participant IDs on every page/API request.
- Jitsi remains in its existing meeting URL and opens separately from the whiteboard page.

## Teacher quick guide
1. Sign in with the assigned tutor account.
2. Open Tutor Connect → Classroom → the active agreement.
3. Find the scheduled online class and select **Open whiteboard**.
4. Open **Join online class** in another tab for Jitsi video/audio.
5. Use Pen, Colour and Width to write. Use Eraser, Undo or Clear board as needed.
6. Enable **Allow student to write and draw** when learners should annotate.
7. Select Save now; strokes also save after each completed drawing stroke.

## Student quick guide
1. Sign in with the linked parent/student account.
2. Open the same classroom agreement and select Open whiteboard.
3. The board updates automatically while the page is open.
4. Drawing is read-only until the teacher enables student drawing.

## Current limitations / next work
- This is a first web whiteboard foundation, not a full collaborative whiteboard suite.
- Synchronisation currently polls the backend (about every 1.2 seconds); it is not a WebSocket stream.
- Concurrent drawing by multiple people can overwrite a recent snapshot; use teacher-led drawing for this phase.
- No PDF/image/worksheet import, mathematical symbols, text boxes, shape tools, multi-page boards, or PDF export yet.
- Android native whiteboard integration is not included in this website patch. Android repository review found no existing Jitsi SDK integration; mobile integration should be implemented as a separate Android phase after deciding whether to open the secured web board in a WebView or add a native canvas.
- Recording remains unchanged and disabled as previously specified.
