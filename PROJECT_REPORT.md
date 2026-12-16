# CampusResolve: Project synopsis

## Abstract
Campus maintenance and service complaints may be submitted through informal channels, making prioritization and resolution tracking difficult. CampusResolve proposes a Java-based web application that captures complaints in a structured form, uses an explainable severity-impact-aging score to prioritize active tickets, assigns fixed response targets, and maintains a history of status changes. A dashboard summarizes complaint counts and category distributions. A layered Java backend exposes HTTP endpoints, while a responsive browser interface supports submission, search, and resolution. A persistent local store enables demonstration of data continuity. The prototype is evaluated using automated functional and HTTP smoke tests; no real-world effectiveness claims are made without a campus pilot.

## Problem statement
Design a transparent, reproducible and persistent workflow for recording, prioritizing and resolving campus issues, instead of relying on unstructured messages or first-come-first-served queues alone.

## Objectives
- Capture structured complaints with category, severity and scope of impact.
- Rank active issues using a deterministic and explainable score.
- Identify overdue tickets based on fixed SLA targets.
- Enforce valid state transitions and maintain history.
- Provide dashboard statistics and search/filter functions.
- Preserve tickets across restarts and validate expected behavior with automated tests.

## Modules
1. Complaint submission and validation
2. Priority and SLA calculation
3. Resolution workflow and history
4. Persistent storage
5. Dashboard and search

## Methodology
Gather representative campus service scenarios, define requirements, model tickets and transitions, implement the backend service and storage, integrate the browser interface, then test boundary conditions, invalid transitions, HTTP responses and persistence. Stakeholder validation of weights is future work.

## System design
Presentation layer: HTML/CSS/JS. Controller layer: JDK HttpServer. Business layer: Ticket and TicketService. Persistence layer: TicketStore. Data model: ticket ID, student demo ID, category, title, description, severity, impact, status, creation/update times, latest note and history. Priority, score and deadline are derived fields.

## Evaluation
The Java tests validate scoring, classification, deadlines, aging, ordering, validation, state transitions, and persistence. The HTTP smoke tests exercise static assets, ticket submission, errors, resolution, dashboard statistics and restart recovery. Refer to actual output in the tests directory. Browser rendering and performance under real campus load have not been formally evaluated.

## Future enhancements
Authenticated student and administrator roles; PostgreSQL or MySQL; Spring Boot; email alerts; department assignment; attachment support; accessibility/usability testing; validated priority policies; anonymized trend analytics.

## Conclusion
CampusResolve demonstrates object-oriented Java, separation of concerns, HTTP APIs, deterministic algorithm design, input validation, persistent storage and a browser interface. It is a foundation for further campus-specific research and production engineering rather than a deployed institutional service.
