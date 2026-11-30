# Hostel Management System REST API (Spring Boot 3 / Java 17 / MySQL)

## Layered structure
| Layer | Package | Contents |
|---|---|---|
| 4 Database | `resources/schema.sql` | MySQL table `HostelStudents` |
| 3 Persistence | `entity`, `repository` | `HostelStudent`, `HostelRepository` (3 custom finders) |
| 2 Business | `service` | `HostelService` + `HostelServiceImpl` (validation, PendingFees = TotalFees - FeesPaid) |
| 1 Presentation | `controller`, `dto`, `exception` | REST endpoints, `HostelStudentDTO`, global error handler |

## Run
1. Install Java 17+, Maven 3.9+, MySQL 8.
2. Edit DB username/password in `src/main/resources/application.properties`.
3. `mvn spring-boot:run` (database `hostel_db` and the table are created automatically; `schema.sql` is provided for manual setup).

## Endpoints (base: `/api/v1/hostel-students`)
| Operation | Method | Path | Status |
|---|---|---|---|
| Add | POST | `/` | 201 |
| List | GET | `/` | 200 |
| Get by id | GET | `/{id}` | 200 |
| Update | PUT | `/{id}` | 200 |
| Delete | DELETE | `/{id}` | 204 |
| Pending fees report | GET | `/reports/pending-fees` | 200 |
| Room report | GET | `/reports/room?roomNo=A-101` | 200 |
| Admission date range | GET | `/reports/admissions?start=2025-01-01&end=2025-12-31` | 200 |

## Sample request
```bash
curl -X POST http://localhost:8080/api/v1/hostel-students \
  -H "Content-Type: application/json" \
  -d '{"studentName":"Asha Rao","roomNumber":"A-101","admissionDate":"2025-06-01","totalFees":50000,"feesPaid":20000}'
```
Response (201):
```json
{"studentId":1,"studentName":"Asha Rao","roomNumber":"A-101","admissionDate":"2025-06-01",
 "totalFees":50000.00,"feesPaid":20000.00,"pendingFees":30000.00}
```

## Rules
- Room number pattern: 1-2 letters, optional `-`, 1-3 digits (e.g. `A-101`, `B204`); stored upper-case.
- Fees must be non-negative; FeesPaid cannot exceed TotalFees.
- `pendingFees` is computed server-side; `totalFees` is an input field (not stored; it equals FeesPaid + PendingFees).
- Errors return JSON with 400 (validation), 404 (not found) or 500.

## Tests
`mvn test` (service-layer unit tests, no DB required).
