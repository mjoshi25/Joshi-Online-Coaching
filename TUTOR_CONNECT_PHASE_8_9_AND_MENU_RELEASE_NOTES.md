# Tutor Connect Phases 8–9 and direct menu navigation

## Included in this source update
- Added `tutor_saved_lessons` MongoDB document and repository.
- Added participant-authorized lesson snapshot save/read endpoints and a saved-lessons list page.
- Added a Save lesson / Saved lessons action area to the whiteboard page.
- Promoted Tutor Connect actions into a dedicated first-level website navigation menu: Find a tutor, Demo & tuition requests, My classes / Join classroom, My learners, Tuition payments, Become a tutor.
- Android customer menu now exposes Find a Tutor, Demo & Tuition Requests, and My Classes / Join Classroom as separate top-level menu items.

## Important limitations requiring verification
- The current whiteboard page must expose its current board JSON to the snapshot button. The helper checks `data-board-json` or `window.tutorWhiteboardGetState`; if neither exists it reports that it cannot snapshot. Wire the existing board state serializer to `window.tutorWhiteboardGetState` before relying on Save lesson.
- Snapshot read endpoint returns the board JSON; loading that snapshot back into the live board UI requires the whiteboard client to consume the returned JSON. The archive page intentionally does not silently overwrite the live board.
- Android whiteboard is not a native canvas implementation in this increment; Android menu shortcuts open the existing authenticated web workflows.
- Full PDF lesson export, native Android drawing, WebSocket synchronization and full equation/graph/geometry suite remain follow-up work.

## Security
- Lesson save/read endpoints call the existing classroom participant check and persist tutor/parent IDs.
- No public access is added. Existing Jitsi integration and recording-disabled policy are unchanged.
