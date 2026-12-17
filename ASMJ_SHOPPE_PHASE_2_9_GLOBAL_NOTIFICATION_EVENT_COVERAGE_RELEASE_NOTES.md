# ASMJ Shoppe – Phase 2.9 Global Notification Event Coverage

## Base
Built on Phase 2.8 Global Notification Reliability. Preserves the existing MongoDB notification collection, web notification list, bell polling, and Android notification APIs.

## Event integrations added
### Tutor Connect
- New parent enquiry -> tutor
- Enquiry messages -> other participant
- Demo request -> tutor
- Demo accept/decline -> parent
- Tuition booking request -> tutor
- Booking accept/decline -> parent
- Tutor proposal -> parent
- Parent acceptance -> tutor
- Tutor application submission -> admins
- Tutor application decision -> tutor
- Tutor registration fee verification -> tutor
- Tuition bill issued -> tutor
- Tutor direct-payment declaration -> parent
- Parent confirmation/dispute -> tutor; dispute also alerts admins
- Tutor commission payment declaration -> admins
- Commission verification outcome -> tutor
- New class session -> parent
- New assignment/test/material -> parent
- Learner submission -> tutor
- Grading result -> parent

### Product chat
- New buyer product enquiry -> vendor
- New chat message -> other participant
- Existing conversation access checks remain in place; notification open routes to the secured conversation page.

### Services marketplace
- Service provider application -> admins
- New service booking -> provider
- Provider accept/reject -> customer
- Service started -> customer
- Completion awaiting customer confirmation -> customer
- Customer confirms completion -> provider
- Customer cancellation -> provider
- Customer payment submission -> provider
- Provider payment verification -> customer
- Service complaint -> admins
- Complaint resolution -> customer
- Provider/listing moderation outcome -> provider

## Notification navigation
- Added category filters for the new event families.
- Added safe notification-open destinations for product chat, service bookings, service-provider moderation, Tutor Connect enquiries, tuition bills, and classroom updates.
- Admin Tutor Connect bill notifications open the admin tuition billing tracker.
- The secured destination controllers continue to enforce ownership/role checks.

## Platform coverage carried forward
Existing integrations retained for marketplace orders, order complaints, approval centre, vendor application chat, rental bookings/vehicles/drivers, emergency requests, advertising campaigns, and shop advertisements.

## Known remaining coverage gaps
This phase does not claim that every possible event in every controller now emits a notification. The following areas still need a dedicated event-by-event audit and role-based staging tests before declaring 100% coverage: product review moderation, coupon lifecycle, inventory/stock alerts, wishlist/price alerts, some vendor account/profile status changes, refunds/returns, course/event booking flows, service review/commission changes, and any new events added later.

## Validation status
- Source archive extracted and repackaged.
- ZIP integrity check passed.
- Maven POM XML parsed successfully.
- Edited Java files have balanced braces and targeted source checks.
- Maven compile/tests not run because Maven is unavailable in this environment.
- Browser, MongoDB integration, Android app integration, and Render smoke tests remain pending.
