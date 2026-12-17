# Tutor Connect Study Help – Direct Answer Behaviour

Built from the latest user-provided Request Intent Fix source ZIP.

## User requirement clarified
The desired default is a direct, natural answer to the learner's question. The user does not want routine answers wrapped in labels such as "Step 1", "Step 2", "What we need to find", "Final Answer", or "Try it", nor raw Markdown/LaTeX symbols.

## Changes
- Replaced the forced lesson template with a direct-answer-first Gemini prompt.
- Default response: one or two short, natural paragraphs in age-appropriate language.
- No unsolicited step labels, headings, quizzes, practice questions or worksheet structure.
- Use steps only when explicitly requested or genuinely needed for a multi-stage solution.
- Stories and other writing tasks are answered in the requested form.
- Tables/lists are used when requested.
- Frontend renderer strips common Markdown heading/bold/code markers and unwanted "Step N"/section labels from existing stored responses before display.
- Markdown tables remain supported.
- Existing chat history, conversation persistence, same-chat follow-up, consent checks, and image upload/camera controls are retained.

## Validation
- ZIP integrity checked.
- Both inline JavaScript blocks pass `node --check`.
- Renderer smoke test confirms heading/bold/Step/Final Answer markers are removed and the answer is displayed as natural text.
- Full Maven/Spring compilation, live Gemini test, MongoDB integration, browser test and Render deployment have not been performed.

## Deployment
Use as a complete replacement for the previous Request Intent Fix ZIP. Test a simple factual question, a simple arithmetic question, a story request, and a question that explicitly asks for steps.
