# Joshi Online Coaching — Visual Design Update

This update refreshes the public learning marketplace experience while preserving the existing Spring Boot, Thymeleaf, controller routes, repositories, domain models and business workflows.

## Updated
- Public homepage redesigned around teacher discovery and class/subject search.
- Added grade category shortcuts and popular subject shortcuts that use the existing `/tutor-connect/classes` route.
- Added feature, learning journey, teaching mode and teacher onboarding sections.
- Added responsive marketplace styling in `static/css/joshi-enhancements.css`.
- Shared authenticated layouts and the tutor directory load the enhancement stylesheet.
- Existing role-based navigation and application routes are retained.

## Notes
- No database schema or business logic was changed.
- No sample teacher counts, ratings or testimonials were fabricated.
- Maven compilation was not run in this environment because Maven and a Maven wrapper are unavailable.
