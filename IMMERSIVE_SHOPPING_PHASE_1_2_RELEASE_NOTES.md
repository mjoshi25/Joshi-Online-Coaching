# ASMJ Shoppe — Immersive Shopping Experience
## Phases 1 & 2 release notes

Base: ASMJ Shoppe Phase 2.9 Global Notification Event Coverage source.

### Phase 1 — Shared visual foundation
- Added `static/css/immersive-experience.css` with reusable ASMJ Shoppe immersive design tokens for color, surfaces, borders, radii, shadows and typography hierarchy.
- Applied a consistent premium visual treatment to shared headers, search, navigation menus, form controls, panels, dashboards, cards and footers.
- Added touch-friendly interaction styling, visible keyboard focus, reduced-motion support and responsive overflow safeguards.
- Loaded the shared stylesheet from the common layout fragment so pages using the shared layout inherit the design system.

### Phase 2 — Store entrance and homepage navigation
- Refined the homepage hero into a branded storefront entrance with layered lighting, decorative architectural rings and a welcome/store-open identity strip.
- Improved the hero typography, CTA treatment and product showcase hover behavior.
- Refined primary department shortcuts into a floating department navigation surface.
- Added consistent category tile and product rail hover/scroll behavior.
- Preserved existing Thymeleaf routes, model attributes, product data, advertising slots, forms and security/CSRF behavior.
- Added the shared stylesheet explicitly to the homepage because it uses a standalone document rather than the shared layout head.

### Mobile and accessibility
- Added mobile-specific storefront spacing, compact welcome strip and touch-oriented layouts.
- Included `prefers-reduced-motion` handling and keyboard focus styling.
- Existing mobile navigation drawer and its JavaScript were not replaced.

### Not changed
- No controller, service, repository, database schema, API, authentication, authorization, payment, order, vendor commission, Tutor Connect, rental or deployment logic was intentionally changed.

### Validation
- ZIP integrity and POM XML validation performed after packaging.
- Template edits were checked for expected stylesheet and class references.
- Maven compile, browser testing, mobile device testing, MongoDB integration and Render deployment were not run in this environment. Please validate these before production deployment.
