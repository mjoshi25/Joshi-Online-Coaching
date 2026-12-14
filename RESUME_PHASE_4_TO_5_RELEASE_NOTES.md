# ASMJ Shoppe Resume Builder — Phases 4–5

Base: supplied ASMJ Shoppe Resume Builder Phases 1–3 package.

## Phase 4 — Live preview
- Added owner-protected preview route `/careers/resumes/{id}/preview`.
- Preview renders the saved resume using its selected template family and optional profile photograph.
- Added responsive preview actions and browser print support.

## Phase 5 — Export
- Added PDF download using OpenHTMLtoPDF.
- Added editable DOCX download using Apache POI.
- Exports are generated from the authenticated owner's saved resume only.
- PDF output uses a self-contained print template and does not fetch remote images; profile photograph appears in the browser preview but is omitted from generated PDF/DOCX in this release.

## New routes
- `GET /careers/resumes/{id}/preview`
- `GET /careers/resumes/{id}/download.pdf`
- `GET /careers/resumes/{id}/download.docx`

## Dependencies
- `com.openhtmltopdf:openhtmltopdf-pdfbox:1.0.10`
- `org.apache.poi:poi-ooxml:5.4.1`

## Security
All preview/export routes load the resume through `findByIdAndOwnerEmail`; a user cannot export another user's resume by changing the URL.

## Validation
ZIP integrity and source-level checks completed. Maven compilation/tests were not run in this environment. Run `mvn clean test` before deployment.
