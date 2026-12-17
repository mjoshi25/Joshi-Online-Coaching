# Tutor Connect AI Study Help – Consolidated Layout and Teaching Fix

Based on the uploaded `ASMJ_Shoppe_Tutor_Connect_Approved_Chat_Design(1).zip`.

## Root causes addressed

1. The chat was still constrained by Bootstrap's `.container` max-width. The Study Help page now overrides that width responsively, up to 1280px on desktop.
2. The previous Markdown renderer was double-escaped: its regular expressions were matching literal backslashes rather than Markdown markers, and its newline splitting was incorrect. The renderer has been corrected and exercised against a sample answer containing headings, bold text, lists, and inline dollar-delimited math.
3. Gemini's prior prompt allowed broad conversational/story-style answers and did not require a predictable teaching structure. It now requests concise, age-appropriate explanations with a short objective, numbered steps, a standalone final answer, and a short practice question (except simple factual follow-ups).
4. Gemini math output is normalized to plain school notation. Inline/display dollar delimiters and common TeX wrappers/commands are removed or converted to readable arithmetic symbols.

## Preserved

- Existing Study Help route and form POST flow.
- Saved conversation IDs and same-chat follow-ups.
- Guardian/learner ownership and consent checks.
- Image upload and camera capture fields/controls.
- Existing learning history persistence and context retrieval.
- Existing site header/navigation and shared layout.

## Validation performed

- ZIP integrity check passed.
- All three inline JavaScript blocks passed `node --check`.
- Markdown renderer smoke test passed for heading, bold, list, and `$15$` normalization.
- Extracted Java math-normalization method compiled with `javac` and passed inline-dollar and TeX-array smoke tests.

## Not performed

- Full Maven/Spring Boot compilation (Maven and Maven wrapper are not available in this environment).
- Live Gemini API test.
- Browser visual test against Render, mobile device test, MongoDB test, or production deployment.

Deploy to a staging/Render preview first and test the same existing conversation with a new arithmetic question and a follow-up.
