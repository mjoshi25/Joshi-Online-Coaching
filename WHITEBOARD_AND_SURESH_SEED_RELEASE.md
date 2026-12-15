# ASMJ Shoppe – Whiteboard Toolbar & Suresh Demo Stores

## Whiteboard toolbar
The classroom whiteboard template now includes:
- Freehand pen and eraser
- Line, arrow, rectangle, ellipse/circle and triangle tools
- Optional grid overlay
- Function graph presets: y=x, y=x², y=2x+1, sin(x), cos(x), √x
- Equation text annotation
- Undo, clear, manual save, current-page image/PDF print

New content is serialized into the existing `boardJson` as `shapes`, `graph`, and `grid`, while retaining `strokes` and `annotations` for backward compatibility. Existing GET/PUT whiteboard APIs remain in use.

## Demo store seeding (opt-in)
The new `SureshMarketplaceSeeder` is disabled by default. Configure Render environment variables:
- `APP_SEED_SURESH_STORES_CREATE=true`
- `APP_SEED_SURESH_STORES_PASSWORD=12345678`

The password is encoded using the application's configured `PasswordEncoder`. The seeder creates these accounts if absent:
- `suresh.clothes@asmj.co.in`
- `suresh.vegetables@asmj.co.in`
- `suresh.allinone@asmj.co.in`

It creates vendor profiles and sample products idempotently using a stable seed key. Existing accounts are not overwritten or have their password/approval status changed. New vendor accounts are created as `PENDING`; new products are `PENDING` to respect the existing admin approval workflow. Admin approval is required before they become public/available for orders.

Products use existing marketplace category master data. The seeder adds the required demo subcategories to the matching active master categories only when missing. If a required active parent category is absent, products in that category are skipped and logged.

The seed password is intentionally not stored in source control. Disable seeding after the initial run by setting `APP_SEED_SURESH_STORES_CREATE=false` or removing the environment variables. Do not leave the shared demo password on public production accounts; change it before exposing the accounts to real users.

## Validation
- ZIP archive integrity checked.
- Source/template changes inspected.
- Maven build and browser/device tests were not run in this environment.
- Test on staging: tutor draws each shape, plots each graph preset, saves, refreshes, and confirms student view; test Clear Board with graph and shapes.
- Approve vendor accounts and products through existing admin workflows before expecting them to appear publicly.
