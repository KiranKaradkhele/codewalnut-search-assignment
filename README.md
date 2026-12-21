# CodeWalnut Catalog Search

A small Spring Boot + MongoDB search API and React + Bootstrap search page, scoped to the search requirements only. Authentication, admin visibility updates, deployment, and the supplied starter repository are intentionally excluded per the assignment email.

## Stack
- Java 17, Spring Boot 3.4.2, Spring Data MongoDB
- MongoDB
- React 18, Vite, Bootstrap 5

## Run locally

### 1. Start MongoDB
Run a local MongoDB instance on `localhost:27017`. The app uses database `codewalnut_catalog` by default.

### 2. Start the API
```bash
cd backend
mvn spring-boot:run
```
API: `http://localhost:8080/api/products/search`

Example:
```bash
curl "http://localhost:8080/api/products/search?q=alpha&category=TOOLS&page=0&size=2"
```

### 3. Start the UI
In another terminal:
```bash
cd frontend
npm install
npm run dev
```
Open the Vite URL shown in the terminal (normally `http://localhost:5173`). Vite proxies `/api` to the backend.

## Data
The API expects the `products` collection with fields `_id`, `name`, `nameKey`, `category`, `priceCents`, and `active`, following the supplied specification. `nameKey` must be pre-normalized to lowercase. The fixture generator/seed dataset is not included in this time-boxed implementation; insert the provided fixtures or import the full generated dataset before exercising search.

## Search behavior
- Only `active=true` products are returned.
- `q` is trimmed, lowercased with `Locale.ROOT`, and treated as a literal prefix.
- Category is an exact enum filter: `TOOLS`, `OFFICE`, `ELECTRONICS`.
- Defaults: page 0, size 20. Page range 0–1000; size range 1–100.
- MongoDB performs filtering, deterministic sorting (`nameKey`, `_id`), pagination, and exact count.
- Response contains only public product fields and pagination metadata.

## Indexes and query choice
Two compound indexes are declared for broad and category-filtered search:
- `{ active: 1, nameKey: 1, _id: 1 }`
- `{ active: 1, category: 1, nameKey: 1, _id: 1 }`

A lexicographic range (`nameKey >= prefix` and `nameKey < prefix + U+FFFF`) implements literal prefix matching without constructing a regular expression from user input. Verify index selection with `explain("executionStats")` against the full 50,007-row fixture set; index effectiveness and p95 depend on the local MongoDB version and hardware.

## Tests
Backend unit tests:
```bash
cd backend && mvn test
```
Frontend test:
```bash
cd frontend && npm install && npm test
```
The tests cover query normalization, validation, pagination metadata, invalid category, empty results, and input debounce. Full Mongo integration tests and Playwright journeys against the complete seed data remain follow-up work and should be added before claiming full acceptance coverage.

## AI assistance and verification
AI assistance was used to draft the initial project structure, implementation, and tests. Review the code, run the test commands, verify the endpoint with the sample request, and inspect MongoDB `explain("executionStats")` before submission. Do not report tests or performance measurements as passing unless you run them locally.
