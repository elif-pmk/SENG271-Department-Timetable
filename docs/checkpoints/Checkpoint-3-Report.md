# Checkpoint 3 – Final Project Report (`code-v6`)

## Document Control

| Field | Value |
| :--- | :--- |
| **Project** | Department Course Timetable Management System |
| **Document** | Checkpoint 3 / Week 13 Final Project Report |
| **Team Number** | Team 04 (SENG 271 – Object-Oriented Software Engineering) |
| **Member 1** | Elif Şavlı (`@elif-pmk`, Student ID: 202428046) |
| **Member 2** | Zeynep Beyza Koca (`@zeynepbeyza-hub`, Student ID: 202428030) |
| **Repository** | https://github.com/elif-pmk/SENG271-Department-Timetable |
| **Target Release Tag** | `code-v6` (Final Release, merged from `final-checkpoint3` → `main`) |
| **Related Documents** | `SRS-v2.pdf`, `SRS-Final-Delta.pdf`, `SDD-v3.pdf`, `Checkpoint-3-Test-Results.md`, `Code-Version-Notes.md` |
| **Date** | 21.12.2026 |

---

## 1. Final Release Submission Checklist

- [x] **Final Java SE Codebase (`src/*.java`):** All 10 encapsulated classes compile cleanly with `javac -Xlint:all -d out src/*.java` (**0 errors, 0 warnings**, zero external dependencies) and implement full Options `0–8`.
- [x] **Updated SRS & Delta:** `docs/requirements/SRS-v2.pdf` aligned via `docs/requirements/SRS-Final-Delta.md` / `.pdf` (reconciled canonical `FR-01`–`FR-14`, `<CourseCode>` → `<SessionCode>` filename refinement, `SC-03`/`SC-04` compliance).
- [x] **Updated SDD & Diagrams:** `docs/design/SDD-v3.md` / `.pdf` synchronized 100% with `code-v6`, including UML Class Diagram and Scheduling/Manual-Move Flowchart derived strictly from final Java code.
- [x] **Real Sample Outputs (`output/`):** 9 canonical `.txt` artifacts generated directly by running Options 7 & 8 (`timetable_year_1..4.txt`, `all_scheduled_sessions.txt`, `unscheduled_report.txt`, `warnings_log.txt`, `classroom_request_SENG101-L.txt`, `classroom_request_SENG201-L.txt`).
- [x] **Testing & Results:** `docs/testing/Checkpoint-3-Test-Results.md` documenting 21 executed `PASS` scenarios (`TC-01`–`TC-21`), real captured outputs, candid unresolved issues, and 3 honest `[PENDING MANUAL CHECK]` items (`TC-22`–`TC-24`).
- [x] **Demo Video (≤ 5 min):** Recorded authentic 1920×1080 terminal walkthrough (`04:13`, under 5-minute limit), published at [https://youtu.be/YDLlQV993fo](https://youtu.be/YDLlQV993fo) and linked in `README.md`.
- [ ] **Assignment Spec Section 8.3 & Dec 24 Live Demo Dataset:** `[PENDING MANUAL CHECK]` — confirm against original assignment spec §8.3 and instructor dataset during Thursday, Dec 24 live demo.

---

## 2. Requirements & Final System Design Summary

The final application preserves a clean 5-subsystem, **10-class** object-oriented architecture in `src/` with strict `private` field encapsulation:

| Class | File | Final Role & Key Checkpoint 3 Additions (`code-v5` / `code-v6`) |
| :--- | :--- | :--- |
| `Course` | `src/Course.java` | Encapsulates course code, title, year group (1–4), instructor ID, theory/lab hours, and student count. |
| `Room` | `src/Room.java` | Encapsulates room ID, type (`Classroom`/`Laboratory`), capacity, and blackout slots (`HC-05`, `HC-06`, `HC-09`). |
| `TimeSlot` | `src/TimeSlot.java` | Models Mon–Fri `09:00–17:00` intervals (`HC-04`); added `normalizeDay()`, whole-hour `parseHourToken()`, and `matches()`. |
| `Instructor` | `src/Instructor.java` | Tracks instructor unavailability (`HC-07`) and preferred hours (`SC-02`). |
| `Session` | `src/Session.java` | Represents indivisible `-T` or `-L` blocks, assigned `(TimeSlot, Room)`, and failure category (`NO ROOM` / `CONSTRAINT` / `MANUAL`). |
| `ConstraintRule` | `src/ConstraintRule.java` | Models `MANDATORY` (`FIXED_TIME`, `FIXED_ROOM`) and `PREFERRED` (`ALLOW_LAB_BEFORE_THEORY`) rules. |
| `DataLoader` | `src/DataLoader.java` | Parses CSV & pipe-delimited TXT files with line-level warning logs (`FR-01`, `FR-02`), cross-platform `File` paths, duplicate/range checks, and `hasLoadedData()`. |
| `Timetable` | `src/Timetable.java` | Stores sessions & soft warnings; provides `excludedSession`-aware conflict finders (`HC-01..03`), fixed `SC-03` idle-gap calculation, `SC-04` consecutive teaching hours, Screen 4/5 formatting, and Option 8 `exportAllReports()` (`FR-08`). |
| `Scheduler` | `src/Scheduler.java` | Runs Stage 1/Stage 2 scheduling (`FR-04`, `FR-05`, `FR-09`), centralized `validateHardConstraints()` / `validateMandatoryRules()` / `isHardValid()`, Option 6 `tryManualMove()` (with automatic rollback), `removeSessionAssignment()`, `findValidAlternatives()`, `recomputeSoftWarnings()`, and Option 7 suggested slot & email draft saving (`FR-07`, `FR-13`, `FR-14`). |
| `Main` | `src/Main.java` | Interactive CLI menu (`Options 0–8`) with workflow guards, EOF-safe `readLine()`, and full handlers for Screen 6 (Move/Remove), Screen 7 (Room Request Email), and Option 8 (Export). |

For the complete UML Class Diagram, Scheduling & Manual-Move Flowchart, and canonical `FR-01`–`FR-14` traceability matrix, see `docs/design/SDD-v3.pdf` and `docs/requirements/SRS-Final-Delta.pdf`.

---

## 3. Algorithm, Constraint Handling & Limitations

### 3.1 Fixed Times (`HC-08`), Hard Constraints (`HC-01`–`HC-09`) & Preferences (`SC-01`–`SC-04`)
1. **Session Expansion & Ordering:** Each course produces indivisible `-T` and `-L` blocks sorted Theory-before-Lab.
2. **Stage 1 (`HC-08` Mandatory Fixed Rules):** Processes `MANDATORY` `FIXED_TIME` (and `FIXED_ROOM`) rules first. Mandatory slots are never silently shifted; if duration or any hard constraint fails (e.g., `SENG305-T` on `Fri 09:00-12:00` while `I04` Dr. Sahin is unavailable Fridays), the session is recorded as `CONSTRAINT`.
3. **Stage 2 (Two-Pass Greedy Search):**
   - **Room Pre-Check:** Restricts candidates to `FIXED_ROOM` (if any) or all rooms; if no candidate meets type (`HC-06`) and capacity (`HC-05`), marks `NO ROOM` immediately.
   - **Pass 1 (Hard + Soft):** Scans `Mon–Fri`, `09:00..(17 - duration)` and candidate rooms requiring both `isHardValid()` (`HC-01..09`) and `isSoftValid()` (`SC-01` lab after theory unless exempted, `SC-02` instructor preferred hours, `SC-03` no year-group daily gap, `SC-04` ≤ 4 consecutive teaching hours).
   - **Pass 2 (Hard-Only Fallback):** If Pass 1 finds no slot, relaxes soft rules, assigns the first hard-valid `(TimeSlot, Room)`, and logs active warnings (`SC-01`, `SC-02`, `SC-03` gap > 2h, `SC-04` consecutive > 4h) via `recomputeSoftWarnings()`.
4. **Conflict Handling & Manual Move Rollback (Option 6):** `tryManualMove()` snapshots the session's previous state before checking duration, `HC-08`, and `validateHardConstraints()`. On any violation, it prints exact `[X] HC-0X` messages, **automatically rolls back**, and runs `findValidAlternatives()` to present up to 8 valid `(slot, room)` options ranked `Recommended` before `Soft Warning`.

### 3.2 When a Session Is Left Unscheduled
- **`NO ROOM`:** No room in the candidate set satisfies both room type and capacity (e.g., `SENG101-L` with 70 students and `SENG201-L` with 55 students vs. largest lab `B202` with capacity 50). Eligible for Option 7 formal classroom request email drafting.
- **`CONSTRAINT`:** A capable room exists, but either a mandatory `HC-08` slot conflicts with hard constraints (`SENG305-T`), or every `Mon–Fri 09:00–17:00` slot violates `HC-01..03`, `HC-07`, or `HC-09`.
- **`MANUAL`:** Explicitly removed by the coordinator via Option 6 → Action `2` (Remove).

### 3.3 Known Limitations
- **Greedy Without Backtracking:** Earlier Stage 2 placements are not automatically backtracked if a later session becomes blocked (coordinators can adjust interactively via Option 6).
- **Indivisible Whole-Hour Blocks:** Only `:00` whole-hour slots within `09:00–17:00` are supported; multi-hour sessions cannot be split across days.
- **Cohort Mandatory Assumption:** All courses in the same year group (1–4) are treated as mutually exclusive mandatory courses (`HC-03`); elective overlap modeling is out of scope.
- **Static Room Inventory:** Room shortages produce formal email drafts (`output/classroom_request_<SessionCode>.txt`) rather than automatic section splitting or live SMTP transmission.

---

## 4. Testing Summary, Sample Outputs & Unresolved Issues

All **21 executable scenarios (`TC-01`–`TC-21`) PASSED** on macOS OpenJDK Temurin 25.0.5 LTS (`javac -Xlint:all -d out src/*.java` with 0 warnings). Full expected/actual records reside in `docs/testing/Checkpoint-3-Test-Results.md`.

| Category | Test IDs | Key Verified Outcomes | Status |
| :--- | :--- | :--- | :--- |
| Data Loading & Validation | `TC-01`–`TC-04` | Loaded 5 instructors, 4 rooms, 6 courses, 4 rules; skipped `SENG402` (`"three"`) & `SENG499` with line warnings; menu/EOF guards verified. | **PASS (4/4)** |
| Auto Scheduling & Views | `TC-05`–`TC-12` | 7/10 scheduled, 2 `NO ROOM` (`SENG101-L`, `SENG201-L`), 1 `CONSTRAINT` (`SENG305-T`), 0 soft warnings; Year grids & conflict report verified. | **PASS (8/8)** |
| Manual Move, Rollback & Remove (Option 6) | `TC-13`–`TC-18` | Verified `HC-01`–`HC-08` rejections + automatic rollback, valid alternative `#1` (`SENG201-T` → `Tue 12:00-15:00 A101`), `SC-01`–`SC-04` warnings + stale warning cleanup, and session removal (`SENG401-L`). | **PASS (6/6)** |
| Classroom Email & Export (Options 7 & 8) | `TC-19`–`TC-21` | Verified preview/cancel, saved `classroom_request_SENG101-L.txt` (`Tue 13:00-15:00`) & `SENG201-L.txt` (`Tue 12:00-14:00`), and exported all 7 report files to `output/`. | **PASS (3/3)** |
| Pending Manual Checks | `TC-22`–`TC-24` | `HC-09` custom blackout room test, Assignment Spec §8.3 & Dec 24 instructor dataset, and native Windows 11 CLI run. | **`[PENDING MANUAL CHECK]` (3)** |

### Sample Verified Output (Option 6 Conflict Rejection & Rollback – `TC-13`)
```text
[!] Move REJECTED due to hard constraint violation(s):
[X] HC-02 Room conflict: A101 is already used by SENG101-T on Mon 09:00-12:00.
[Rollback] Original assignment preserved: SENG201-T -> Mon 12:00-15:00 in A101.

[Suggested Valid Alternatives for SENG201-T]
 1. Tue 12:00-15:00 | A101 | Recommended
 2. Wed 09:00-12:00 | A101 | Recommended
...
Select an alternative number to apply (or 0 to keep original): 1
[OK] Applied alternative: SENG201-T -> Tue 12:00-15:00 in A101.
```

### Candid Unresolved Issues
1. **Assignment Spec §8.3 Verification (`TC-23`):** Original assignment specification PDF containing Section 8.3 was not in the repository and must be cross-checked before the Dec 24 live demo.
2. **`HC-09` Room Blackout Sample Coverage (`TC-22`):** Implemented in `Room.isAvailable()` and `Scheduler.validateHardConstraints()`, but default `data/rooms.csv` uses `NONE` for all rooms.
3. **Windows 11 Terminal Verification (`TC-24`):** Cross-platform `java.nio.file.Paths` / `File` APIs are used throughout; native Windows run awaits check by Zeynep.
4. **Fixed `data/` Directory Path:** Option 1 loads from relative `data/`; instructor-supplied demo files should replace files inside `data/` (after backing up the defaults).

---

## 5. Team Contributions & Collaboration

| Member | Primary Contributions Across Checkpoints 1–3 |
| :--- | :--- |
| **Elif Şavlı (`@elif-pmk`)** | Domain models (`TimeSlot`, `Instructor`, `Session`, `ConstraintRule`), two-stage `Scheduler` (`HC-01..09`, `SC-01..04`), Option 6 manual move/rollback/alternatives, `SDD-v2`/`SDD-v3` design & UML/flowchart alignment, Checkpoint 2 & 3 test verification, and demo walkthrough. |
| **Zeynep Beyza Koca (`@zeynepbeyza-hub`)** | Sample datasets (`courses.csv`, `rooms.csv`), `Course`/`Room` models, `DataLoader` multi-format parsing & validation, `Timetable` overlap/gap/grid/report formatting, Option 7 classroom request email & Option 8 report export architecture, `SRS-v2`, `Code-Version-Notes.md`, and release tagging. |

---

## AI-Use Declaration

| Tool | Used For | How We Checked the Result |
| :--- | :--- | :--- |
| Antigravity (Gemini) | Assisting with Checkpoint 3 implementation (`Options 6–8`, `SC-03`/`SC-04` fixes), generating SDD v3 Mermaid/SVG diagrams, compiling PDF reports, and verifying end-to-end CLI test scenarios. | Every Java source file was compiled with `javac -Xlint:all` (0 errors/warnings), all `PASS` test cases (`TC-01`–`TC-21`) and all 9 `output/*.txt` files were generated from live executions, and unverified items (`TC-22`–`TC-24`) are transparently labeled `[PENDING MANUAL CHECK]`. |
