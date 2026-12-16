# ASMJ Shoppe – Phases 8 & 9: Analytics, Reporting, Security & Performance

## Phase 8 – Dashboard analytics and reporting
- Expanded the existing admin Marketplace Reports page with daily verified completed-sales trend, order-status breakdown, and payment-method breakdown.
- Preserved existing date filtering, sales, receipts/refunds, commission, vendor, product, and CSV export metrics.
- Sales trend is grouped by order creation date in Asia/Kolkata, and uses the same verified/completed sales inclusion rule as the existing completed sales metric.
- Added explicit explanatory copy so admins can distinguish order-date sales from vendor-recorded payment/refund transaction dates.
- Retained the existing admin-only report routes and existing CSV export formats.

## Phase 9 – Security, performance and usability
- Replaced report-wide order `findAll` + in-memory date filtering with a date-bounded Mongo repository query.
- Replaced report-wide commission ledger loading with a bounded week-start date query.
- Standardized report date boundaries to Asia/Kolkata to avoid server timezone drift.
- Limited report and CSV export windows to 366 days; invalid/reversed/oversized export requests return HTTP 400.
- Retained role protection for `/admin/**` (ADMIN only), CSRF for browser forms, and existing security headers.
- Retained CSV formula-injection mitigation and CSV quoting/UTF-8 BOM.
- No database schema, collection, API response, mobile API, or Android UI changes.

## Validation and deployment notes
- Source-level assertions, repository/controller wiring checks, POM XML parse, and ZIP integrity check performed.
- Maven compilation, MongoDB integration tests, browser accessibility checks, and live deployment tests were not run in this environment.
- Before deployment run `mvn clean test`, then verify `/admin/reports` as ADMIN and confirm non-admin accounts receive access denied. Test both CSV exports with short and oversized date ranges.
