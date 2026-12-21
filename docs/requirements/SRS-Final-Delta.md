# SRS Alignment & Final Release Delta (`SRS v2` → Final Release)

**Project:** Department Course Timetable Management System (SENG 271 – Team 04)  
**Baseline Specification:** `docs/requirements/SRS-v2.pdf` (25.11.2026)  
**Target Codebase:** Final Release (`code-v6` on `final-checkpoint3`)  
**Date:** 21.12.2026  

---

## 1. Summary of Changes from SRS v2 to Final Release

| Section / ID | Change Type | Description & Rationale |
| :--- | :--- | :--- |
| **§3 Functional Requirements (`FR-01`–`FR-14`)** | Reconciled | Adopted `SRS-v2.pdf` §3 as the **single canonical FR numbering** across SDD v3, Checkpoint 3 Test Results, and README. Resolved the earlier Checkpoint 2 numbering mismatch between `SRS-v2.pdf` and `SDD-v2.pdf` (mapping table below). |
| **`FR-14` & §6 Output Requirements** | Refined | Refined classroom request filename from `output/classroom_request_<CourseCode>.txt` to **`output/classroom_request_<SessionCode>.txt`** (e.g., `output/classroom_request_SENG101-L.txt`, `output/classroom_request_SENG201-L.txt`) so a course's theory (`-T`) and laboratory (`-L`) blocks never overwrite each other. |
| **`FR-12` (Option 4 Output)** | Aligned | Added `courseTitle` to `Timetable.formatAllScheduledSessions()` so Option 4 and `output/all_scheduled_sessions.txt` include all six required fields (course code, title, block type, instructor, day/time, room). |
| **`FR-13` (Option 6 Manual Move/Remove)** | Implemented | Implemented interactive move/remove with full `HC-01`..`HC-09` enforcement, automatic rollback on violation, valid alternative suggestion/selection, `SC-01`..`SC-04` warning reporting, and updated weekly grid display. |
| **`SC-03` & `SC-04` (§4.2)** | Implemented & Fixed | Fixed `Timetable.hasGapForYearOnDay()` double-counting bug and aligned `SC-03` warning threshold to gaps **exceeding 2 hours** (while Pass 1 prefers 0-hour gaps). Added `Timetable.getMaxConsecutiveTeachingHours()` and `SC-04` warning when an instructor exceeds **4 consecutive teaching hours** on a single day. |
| **§5.1 Input Validation** | Strengthened | Added range and integrity checks in `DataLoader` (`year` 1–4, `students > 0`, `capacity > 0`, valid room types, duplicate IDs, whole-hour `:00` validation in `TimeSlot.parse()`) matching SRS v2 §5.1 without altering valid dataset behavior. |
| **Assignment Spec §8.3 Verification** | **[PENDING MANUAL CHECK]** | The original assignment specification text for **Section 8.3** was not present in the repository at the time of finalization. Verify all Section 8.3 checklist items manually once the specification text is reviewed before the Dec 24 live demo. |

---

## 2. FR-ID Reconciliation Table (`SRS-v2.pdf` vs. `SDD-v2.pdf` / CP2)

| Canonical ID (`SRS-v2.pdf` & `SDD-v3`) | Requirement Summary | Legacy ID in `SDD-v2.pdf` / CP2 | Implemented Feature |
| :--- | :--- | :--- | :--- |
| `FR-01` | Read CSV & TXT input files | `FR-01`..`FR-04` | Option 1 (`DataLoader.loadAll`) |
| `FR-02` | Skip invalid lines with file/line warnings | `FR-05` | Option 1 (`DataLoader`) |
| `FR-03` | Store & manage courses, rooms, instructors, constraints | `FR-01`..`FR-04` | Domain models + `DataLoader` |
| `FR-04` | Process mandatory fixed-time requests first (`HC-08`) | `FR-06` | Option 2 Stage 1 (`Scheduler`) |
| `FR-05` | Test alternative valid slots/rooms on conflict | `FR-08` | Option 2 (`tryPlaceSession`) & Option 6 (`findValidAlternatives`) |
| `FR-06` | Display weekly timetable grid per Year 1–4 | `FR-09` | Option 3 (`Timetable.printYearTimetable`) |
| `FR-07` | Generate formal classroom request email draft with suggested slot | `FR-13` | Option 7 (`Scheduler.buildClassroomRequestEmail`) |
| `FR-08` | Export complete timetable & unscheduled reports to `output/` | `FR-14` | Option 8 (`Timetable.exportAllReports`) |
| `FR-09` | Automatically schedule remaining `-T`/`-L` blocks (`HC-01..09`) | `FR-07` | Option 2 Stage 2 (`Scheduler`) |
| `FR-10` | List unscheduled sessions categorized (`NO ROOM` vs `CONSTRAINT`) | `FR-11` | Option 5 (`Timetable.printConflictReport`) |
| `FR-11` | Retain soft-constraint violations with warnings (`SC-01..04`) | `FR-11` | `Scheduler.evaluateSoftConstraints` / `recomputeSoftWarnings` |
| `FR-12` | Display complete list of all scheduled sessions | `FR-10` | Option 4 (`Timetable.printAllScheduledSessions`) |
| `FR-13` | Manually move or remove sessions with `HC-01..09` validation | `FR-12` | Option 6 (`Scheduler.tryManualMove`, `removeSessionAssignment`) |
| `FR-14` | Save classroom request email to `output/classroom_request_<SessionCode>.txt` | `FR-13` | Option 7 (`Scheduler.saveClassroomRequestEmail`) |

---

## 3. Constraint Compliance Status

- **Hard Constraints (`HC-01`..`HC-09`)**: All 9 rules implemented in `Scheduler.validateHardConstraints()` and `validateMandatoryRules()` and enforced in both Option 2 (automatic) and Option 6 (manual).
- **Soft Constraints (`SC-01`..`SC-04`)**: All 4 rules implemented in `Scheduler.isSoftValid()` and `evaluateSoftConstraints()` and recomputed cleanly after every schedule generation or manual edit.
- **Non-Functional Requirements (`NFR-01`..`NFR-04`)**: Defensive input/EOF handling (`NFR-01`, `NFR-02`), sub-second execution on `data/` (`NFR-03`), pure Java SE with private encapsulation and zero `-Xlint:all` warnings (`NFR-04`).

---

## AI-Use Declaration

| Tool | Used For | How We Checked the Result |
| :--- | :--- | :--- |
| Antigravity (Gemini) | Comparing `SRS-v2.pdf`, `SDD-v2.pdf`, and final Java code to build the FR reconciliation table and document final deltas. | Cross-verified every FR ID, constraint code, and output path directly against `docs/requirements/SRS-v2.pdf` and `src/*.java`. |
