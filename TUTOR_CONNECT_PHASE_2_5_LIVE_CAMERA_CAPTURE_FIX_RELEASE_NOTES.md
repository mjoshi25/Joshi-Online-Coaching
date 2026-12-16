# Phase 2.5 – True live camera capture

- Replaced the file-input capture hint with browser getUserMedia live camera access.
- Open camera starts a live preview inside Study Help; Capture photo snapshots the video to JPEG and attaches it to the existing multipart cameraImage field.
- Gallery/file selection remains a separate control.
- Camera stream is stopped after capture, on close, and when navigating away.
- Shows actionable errors for unsupported browser, insecure context, denied permission and unavailable camera.
- Requires HTTPS and browser camera permission.
- Existing server-side upload, learner ownership and guardian consent checks remain in place.

Validation: POM XML parsing, targeted static checks and ZIP integrity checked. Maven compilation and real-device camera testing were not run.
