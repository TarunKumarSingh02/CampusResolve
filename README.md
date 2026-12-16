# CampusResolve
## Intelligent Campus Grievance and Resolution System

A final-year B.Tech Java project prototype for transparent campus complaint triage and service management.

### Run locally
- Install a JDK 17 or newer (`java -version`, `javac -version`). No Maven, external database, npm, or internet connection required.
- Extract the project. Windows: double-click `run.bat` or run it in Command Prompt. macOS/Linux: `sh run.sh` in the project directory.
- Keep the terminal open and visit http://localhost:8080 in a browser. Press Ctrl+C to stop.
- Optional alternate port: `run.bat 8081` or `sh run.sh 8081`.
- The `data/tickets.tsv` file is generated automatically. Back it up while the server is stopped. Use only sample data.

### Architecture
Browser (HTML/CSS/JS) -> HTTP API (Main) -> TicketService -> TicketStore -> versioned TSV file.
The Ticket record encapsulates scoring, fixed deadlines and state transitions. TicketStore synchronizes reads/writes, persists with temporary-file replacement, and rolls back in-memory changes on save errors. Json handles API response encoding. The browser renders data with textContent to prevent interpreting user input as HTML.

### Priority algorithm
Severity S and impact I each range from 1 to 5. Age D is whole days since creation, floored at zero.
`score = min(100, 12*S + 7*I + min(20, 2*D))`.

| Score | Priority | Initial SLA target |
|---|---|---|
| 75–100 | Critical | 12 hours |
| 55–74 | High | 24 hours |
| 35–54 | Medium | 72 hours |
| 0–34 | Low | 120 hours |

SLA (service-level agreement) targets are illustrative and fixed at creation using the initial score. Active tickets are sorted by current score descending, then creation time ascending. Resolved tickets are displayed last. Reopened tickets retain the original deadline. The status workflow is OPEN -> IN_PROGRESS -> RESOLVED -> REOPENED -> IN_PROGRESS. Resolution and reopening require explanatory notes.

### API
| Method | Path | Purpose |
|---|---|---|
| GET | /api/tickets | List tickets in priority order |
| POST | /api/tickets | Create (student, category, title, description, severity, impact) |
| GET | /api/tickets/{id} | Ticket details and audit history |
| POST | /api/tickets/{id} | Transition (status, note) |
| GET | /api/stats | Counts and category distribution |

POST requests use application/x-www-form-urlencoded; all API responses are JSON. Error statuses include 400, 404, 405 and 500.

### Test
From the project root:
```
mkdir out
javac --release 17 --add-modules jdk.httpserver -d out src/campus/*.java tests/TestSuite.java
java -cp out TestSuite
python tests/http_smoke.py
```
On Windows use `src\campus\*.java` in the compile command. Python is needed only for optional HTTP tests, not to run the app. Recorded test results are in `tests/`.

### Demo for review
1. Submit a minor individual complaint (severity 1, impact 1 -> score 19).
2. Submit a major network outage (severity 4, impact 5 -> score 83). Observe that it appears first and has a 12-hour target.
3. Search or filter tickets, start work on the outage, and resolve it with a note. Observe dashboard counts.
4. Reopen with an explanation and inspect audit history. Restart to demonstrate persistence.

### Scope and limitations
This is a functional local prototype, not a production campus system. It uses the JDK HTTP server, not Spring Boot. The student/admin actions share one interface with no authentication or authorization. The file store is intended for one running process and small data volumes; it is not a relational database. Priority rules are manually chosen and not trained AI/ML; real weights and SLA targets require stakeholder evaluation. Students self-report severity/impact; no moderation, real notification delivery, or attachment support is implemented. Audit entries record actions but not authenticated actor identities and are not tamper-proof. Do not expose the server externally or enter real personal information. For production, use Spring Boot, a relational database, authenticated role-based access, proper CSRF protection, TLS, backups and institutional privacy controls.
## Application Screenshots

### Complaint Management Dashboard

![Dashboard](screenshots/dashboard.png)

### Successful Complaint Resolution

![Resolved Tickets](screenshots/resolved-tickets.png)

