# Tutor Connect Study Help – Request Intent and Creative Writing Fix

Based on the latest source package `ASMJ_Shoppe_Tutor_Connect_Study_Help_Answer_Presentation_Fix.zip`.

## Issue identified
The previous Gemini system prompt contained a blanket instruction: "Never write a story, speech, essay or single long paragraph." It also required a fixed step-by-step lesson structure for every request. This directly caused the refusal and irrelevant vocabulary exercise shown in the user's screenshot.

## Correction
The Study Help prompt now classifies the learner's request and chooses a suitable response style:
- Stories, poems, letters, essays, dialogues and other safe writing tasks are completed directly in the requested format.
- A story request receives an actual age-appropriate story with a beginning, middle and ending, not a refusal or a substitute vocabulary exercise.
- Factual explanations use clear headings and short sections.
- Maths uses separate calculations and brief explanations.
- Explicit table requests produce Markdown tables.
- Short-answer requests remain short.
- No unsolicited quiz or practice question is appended to creative-writing responses.
- Child-safety protections remain in place without rejecting harmless schoolwork.

## Validation
- ZIP integrity checked.
- Source inspection confirms the blanket story/essay prohibition has been removed and the creative-writing routing instructions are present.
- Full Maven/Spring compilation, Gemini API test, browser test and Render deployment have not been run in this environment.

## Deployment
Use this as a full replacement for the previous Answer Presentation Fix package. After deployment, test a story request ("Please write a story on a cow"), a factual question, a maths question and an explicit table request.
