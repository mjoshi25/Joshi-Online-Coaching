# Joshi Online Coaching Classes

An independent institute-managed coaching platform created from a separate clone of the Your-Shoppe repository. The source repository is not modified.

## Retained coaching functionality
- Parent/family account registration, secure sign-in and admin bootstrap
- Teacher onboarding, teacher profiles and institute administration
- Learner profiles with guardian consent
- Coaching enquiries, messages and tuition agreements
- Jitsi classroom scheduling and meeting access
- Attendance, assignments, submissions and grading
- AI Study Help with saved learning conversations
- Whiteboard and saved lessons
- Tuition billing, payment declarations and parent confirmation
- Coaching safety reports and notifications

## Removed marketplace functionality
Product catalogues, carts, checkout, orders, seller/vendor management, rentals, vehicle/driver operations, marketplace advertising, shop advertising, marketplace commissions and rewards, jobs, resume builder, community/classified listings, emergency service marketplace, service-provider marketplace, marketplace approvals, product chat, coupons, shopping engagement, Google Maps delivery pricing and marketplace mobile catalog/cart/checkout APIs have been removed.

## Technology
- Java 17 / Spring Boot / Maven
- Thymeleaf responsive web interface
- MongoDB Atlas
- Spring Security session authentication
- Cloudinary for coaching documents and learning resources
- Gemini AI configuration for Study Help
- Coaching-only Android authentication and Tutor Connect REST API using JWT
- Jitsi for online classrooms

## Local run
Set `MONGODB_URI`, `APP_ADMIN_EMAIL`, `APP_ADMIN_PASSWORD`, Cloudinary credentials and optional Gemini credentials. Use a dedicated Joshi Online Coaching database. Then run:

```bash
mvn clean test
mvn spring-boot:run
```

## Validation status
The cleanup was checked for stale Java imports, marketplace package references and archive integrity. A Maven build and live end-to-end tests were not run in this environment; run `mvn clean test` before pushing or deploying.
