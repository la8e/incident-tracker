# Roadmap

## Phases
- [x] Requirements and design
- [ ] Setup (M1)
- [ ] Build (M2-M6)
- [ ] Test (throughout)
- [ ] Deploy (M7)
- [ ] Maintain

## Milestones
- [x] M1: project skeleton. app boots, connect to db, health endpoint, ci runs. `v0.1.0`
- [ ] M2: incident basics. Flyway + Testcontainers, error handling, create/view/edit incidents (US: 01, 16), audit recording starts. `v0.2.0`
- [ ] M3: users & auth. Login, JWT, roles, access control, user management (US: 13, 09, 08, 02). `v0.3.0`
- [ ] M4: incident lifecycle. Transitions, assignment, status history, severity (US: 03, 07, 11, 12, 15). `v0.4.0`
- [ ] M5: comments (US: 06, 14, 04). `v0.5.0` 
- [ ] M6: list, filter, pagination, and audit-log view (US: 05, 10). `v0.6.0`
- [ ] M7: ship. Dockerfile, Compose, deployment, docs. `v1.0.0`

## Notes
- M2 needs a `users` table (incidents reference `reporter_id`). before auth: seed test users and stub the current user until M3.
- Story-to-Milestone is a draft; refined at each milestone.
