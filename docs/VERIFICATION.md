# Verification and acceptance notes
Verified on 20 December 2026 in a Linux development workspace with a temporary Java 21 JDK, Maven 3.9.11, Node.js 24 and embedded real PostgreSQL 14.19. The included Compose configuration targets PostgreSQL 16.

- Backend: Maven test and executable Spring Boot JAR packaging succeeded. 16 tests passed, 0 failures and 0 errors.
- Frontend: Vitest: 6 tests passed. Vite production build succeeded (non-blocking bundle-size warning; React Router future-flag warnings in tests).
- Database: schema and fictional data seed executed against a newly initialized PostgreSQL instance. Integration tests confirmed five farmers, eight plots, ownership scoping, create/edit/delete, validation, advisory/notification history and missing-input review.
- Provider tests: successful weather responses and structured Gemini responses tested using local HTTP fixtures; unsuccessful weather and missing AI credential tested. Actual external service calls with the user's real Gemini API key were not tested. Gemini model availability is configurable.
- Browser smoke test: started the packaged backend on fresh PostgreSQL, started Vite, opened the farmer dashboard in headless Chromium, created a simulated soil reading, submitted a plot-context question and observed its fallback, switched to FPO, filtered by onion, and tested viewport width 390px. No page errors or horizontal document overflow were observed. The final minor rule and CSS refinements were followed by successful automated tests and builds.
- All readings and seeded identities are fictional; no physical IoT or hardware. Role switching is demo identity selection, not authentication.

## Acceptance checklist
- [x] Required monorepo layout and source files
- [x] Java 21 Spring Boot and PostgreSQL schema with 14 tables
- [x] React functional components, Router, Recharts, Tailwind, Context API
- [x] Farm and plot CRUD, demo soil entry/generation and history
- [x] Weather refresh, persisted source-labelled model/cache/demo data
- [x] Explainable deterministic irrigation calculation and advisory history
- [x] Gemini backend provider, context assembly, output validation and fallback
- [x] Farmer/FPO dashboards, responsive layout, filters and forms
- [x] README, ER and architecture diagrams, Postman collection and CI
- [x] GitHub upload instructions and secret exclusion
- [ ] Live provider verification with an actual user's Gemini key and production network: requires credentials/network.
- [ ] Production deployment and authentication: deliberately outside the local software demonstration; complete before real-world use.
