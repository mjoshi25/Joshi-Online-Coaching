# ASMJ Shoppe Resume Builder — Phases 1–3

Base: latest supplied `Your-Shoppe-main (3)(1).zip` repository.

## Phase 1 — Resume foundation
- Added MongoDB `career_resumes` collection via `ResumeProfile` and `ResumeProfileRepository`.
- Added authenticated resume list, create, edit and delete routes under `/careers/resumes`.
- Every read, update and delete is scoped to the authenticated principal email; the owner is assigned server-side on create.
- Added Careers menu links. Anonymous users are sent through the protected create route so Spring Security can retain the requested destination.

## Phase 2 — Guided profile and templates
- Added Classic, Modern, Creative and Fresher template choices.
- Added personal, education, experience, skills, projects, certifications, achievements and languages fields.
- Added optional JPG/PNG/WEBP photograph upload (5 MB limit inherited from the existing Cloudinary image service), stored in the `asmj-marketplace/resumes` folder.
- Freshers can leave experience blank and use education/projects first.

## Phase 3 — Gemini writing assistance
- Added `ResumeAiService` using the existing Gemini configuration (`GEMINI_AI_ENABLED`, `GEMINI_API_KEY`, `GEMINI_MODEL`).
- Supports improvement of headline, summary, experience, skills and projects after the resume has been saved once.
- Prompt explicitly prohibits invented employers, dates, qualifications, metrics, achievements, certifications or skills.
- Original user content is preserved if Gemini is unavailable; user must review the generated suggestion.

## Routes
- `GET /careers/resumes`
- `GET /careers/resumes/new`
- `POST /careers/resumes`
- `GET /careers/resumes/{id}/edit`
- `POST /careers/resumes/{id}`
- `POST /careers/resumes/{id}/ai-improve`
- `POST /careers/resumes/{id}/delete`

## Configuration
No new environment variable is required. Gemini must already be configured in Render. Photograph upload requires the existing Cloudinary environment variables.

## Scope boundary
PDF/DOCX export, live rendered resume preview, job-description tailoring, resume versioning and Android integration are not part of Phases 1–3; they can be delivered in later phases.

## Validation
ZIP integrity and source-level checks were performed. Maven compilation/tests were not run in the build environment because Maven is unavailable; run `mvn clean test` before deploying.
