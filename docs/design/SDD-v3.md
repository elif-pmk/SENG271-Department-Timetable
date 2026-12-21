# Software Design Document (SDD) – Version 3.0 (Final Release)

## Document Control

| Field | Value |
| :--- | :--- |
| **Project** | Department Course Timetable Management System |
| **Document** | Software Design Document (SDD) |
| **Version** | v3.0 (Final Release – Synchronized with `code-v6`) |
| **Related SRS Version** | `docs/requirements/SRS-v2.pdf` + `docs/requirements/SRS-Final-Delta.md` |
| **Date** | 21.12.2026 |
| **Team Number** | Team 04 (SENG 271) |
| **Member 1** | Elif Şavlı (`@elif-pmk`) |
| **Member 2** | Zeynep Beyza Koca (`@zeynepbeyza-hub`) |
| **Repository** | https://github.com/elif-pmk/SENG271-Department-Timetable |

## Revision History

| Version | Date | Author(s) | Summary of Changes |
| :--- | :--- | :--- | :--- |
| v1.0 | 04.11.2026 | Elif Şavlı, Zeynep Beyza Koca | Initial system decomposition, 7-class domain skeleton, preliminary UML class diagram, and scheduling flowchart. |
| v2.0 | 25.11.2026 | Elif Şavlı, Zeynep Beyza Koca | Synchronized 10-class architecture with `code-v4` (`DataLoader`, `Session`, `ConstraintRule`), two-stage greedy scheduling, and Screens 1–5 console views. |
| **v3.0 (Final)** | **21.12.2026** | **Elif Şavlı, Zeynep Beyza Koca** | Synchronized with final Java codebase (`code-v5`/`code-v6`): added Option 6 manual move/remove with `HC-01..HC-09` re-validation, automatic rollback, and valid alternative search; Option 7 formal classroom request email draft & export (`output/classroom_request_<SessionCode>.txt`); Option 8 full report export; `SC-03` (>2h gap) bug fix and `SC-04` (>4h consecutive teaching) check; reconciled SRS v2 FR-01..FR-14 traceability; embedded final UML class diagram and flowchart. |

---

## 1. System Overview & Architecture

The application is a standalone **Java SE** console system (zero external dependencies) organized into five cohesive subsystems implemented across **10 encapsulated classes** in `src/`:

| Subsystem | Classes | Responsibility |
| :--- | :--- | :--- |
| **User Interface (CLI)** | `Main` | Interactive menu loop (Options 0–8), workflow guards, Screen 6 manual move/remove prompts, Screen 7 email preview/save confirmation, and Option 8 export trigger. |
| **Input Ingestion & Validation** | `DataLoader` | Parses CSV (`courses.csv`, `rooms.csv`) and pipe-delimited TXT (`instructors.txt`, `constraints.txt`) files with line-level validation, duplicate/range checks, and non-fatal warning logs. |
| **Domain Model** | `Course`, `Room`, `TimeSlot`, `Instructor`, `Session`, `ConstraintRule` | Encapsulates curriculum offerings, rooms, Mon–Fri `09:00–17:00` intervals, instructor availability/preferences, indivisible `-T`/`-L` session blocks, and `MANDATORY`/`PREFERRED` rules. |
| **Scheduling & Validation Engine** | `Scheduler` | Executes two-stage automatic scheduling (`generateTimetable`), centralized `HC-01..HC-09` validation (`validateHardConstraints`, `validateMandatoryRules`, `isHardValid`), `SC-01..SC-04` evaluation (`isSoftValid`, `evaluateSoftConstraints`, `recomputeSoftWarnings`), Option 6 manual move/rollback/alternatives, and Option 7 suggested slot & email draft generation/saving. |
| **Schedule Repository & Reporting** | `Timetable` | Holds all `Session` objects and active soft warnings; performs overlap/gap/consecutive-hour queries (`HC-01..03`, `SC-03`, `SC-04`); formats and prints Screens 4 & 5; exports all weekly grids, scheduled list, unscheduled report, and warnings log to `output/`. |

---

## 2. UML Class Diagram (Derived Strictly from Final Java Code)

```mermaid
classDiagram
    class Main {
        -DATA_DIR: String$
        -OUTPUT_DIR: String$
        +main(args: String[]): void$
        -readLine(scanner: Scanner): String$
        -handleManualModification(scanner: Scanner, dataLoader: DataLoader, timetable: Timetable, scheduler: Scheduler): void$
        -handleManualMove(scanner: Scanner, dataLoader: DataLoader, timetable: Timetable, scheduler: Scheduler): void$
        -handleManualRemove(scanner: Scanner, dataLoader: DataLoader, timetable: Timetable, scheduler: Scheduler): void$
        -handleClassroomRequest(scanner: Scanner, dataLoader: DataLoader, timetable: Timetable, scheduler: Scheduler): void$
        -handleExportReports(dataLoader: DataLoader, timetable: Timetable): void$
    }

    class DataLoader {
        -instructors: List~Instructor~
        -rooms: List~Room~
        -courses: List~Course~
        -constraints: List~ConstraintRule~
        -warnings: List~String~
        +loadAll(dataDir: String): void
        +hasLoadedData(): boolean
        +findInstructorById(id: String): Instructor
        +findCourseByCode(code: String): Course
        +findRoomById(id: String): Room
        +formatLoadSummary(): String
        +printLoadSummary(): void
        +getInstructors(): List~Instructor~
        +getRooms(): List~Room~
        +getCourses(): List~Course~
        +getConstraints(): List~ConstraintRule~
        +getWarnings(): List~String~
    }

    class Scheduler {
        -DAYS: String[]$
        +generateTimetable(data: DataLoader, timetable: Timetable): void
        +isHardValid(session: Session, slot: TimeSlot, room: Room, data: DataLoader, timetable: Timetable): boolean
        +validateHardConstraints(session: Session, slot: TimeSlot, room: Room, data: DataLoader, timetable: Timetable): String
        +validateMandatoryRules(session: Session, slot: TimeSlot, room: Room, data: DataLoader): String
        +tryManualMove(session: Session, targetSlot: TimeSlot, targetRoom: Room, data: DataLoader, timetable: Timetable): String
        +removeSessionAssignment(session: Session, data: DataLoader, timetable: Timetable): void
        +findValidAlternatives(session: Session, data: DataLoader, timetable: Timetable, maxResults: int): List~String~
        +findSuggestedFreeSlotForRoomRequest(session: Session, data: DataLoader, timetable: Timetable): TimeSlot
        +buildClassroomRequestEmail(session: Session, suggestedSlot: TimeSlot, data: DataLoader): String
        +saveClassroomRequestEmail(session: Session, emailContent: String, outputDir: String): String
        +isSoftValid(session: Session, slot: TimeSlot, data: DataLoader, timetable: Timetable): boolean
        +evaluateSoftConstraints(session: Session, slot: TimeSlot, data: DataLoader, timetable: Timetable): List~String~
        +recomputeSoftWarnings(data: DataLoader, timetable: Timetable): void
    }

    class Timetable {
        -allSessions: List~Session~
        -softWarnings: List~String~
        -DAYS: String[]$
        +clear(): void
        +clearSoftWarnings(): void
        +addSession(session: Session): void
        +addSoftWarning(warning: String): void
        +getAllSessions(): List~Session~
        +getScheduledSessions(): List~Session~
        +getUnscheduledSessions(): List~Session~
        +getNoRoomSessions(): List~Session~
        +getSoftWarnings(): List~String~
        +findSessionByCode(sessionCode: String): Session
        +hasInstructorConflict(instructorId: String, candidate: TimeSlot): boolean
        +findInstructorConflict(instructorId: String, candidate: TimeSlot, excluded: Session): Session
        +hasRoomConflict(roomId: String, candidate: TimeSlot): boolean
        +findRoomConflict(roomId: String, candidate: TimeSlot, excluded: Session): Session
        +hasYearGroupConflict(yearGroup: int, candidate: TimeSlot): boolean
        +findYearGroupConflict(yearGroup: int, candidate: TimeSlot, excluded: Session): Session
        +getScheduledTheorySession(courseCode: String): Session
        +getScheduledLabSession(courseCode: String): Session
        +hasGapForYearOnDay(yearGroup: int, candidate: TimeSlot, excluded: Session): boolean
        +getMaxIdleGapForYearOnDay(yearGroup: int, candidate: TimeSlot, excluded: Session): int
        +getMaxConsecutiveTeachingHours(instructorId: String, candidate: TimeSlot, excluded: Session): int
        +formatYearTimetable(year: int): String
        +printYearTimetable(year: int): void
        +formatAllScheduledSessions(): String
        +printAllScheduledSessions(): void
        +formatConflictReport(): String
        +printConflictReport(): void
        +formatWarningsLog(inputWarnings: List~String~): String
        +exportAllReports(outputDir: String, data: DataLoader): List~String~
    }

    class Course {
        -courseCode: String
        -courseTitle: String
        -yearGroup: int
        -instructorId: String
        -theoryHours: int
        -labHours: int
        -studentCount: int
        -roomType: String
        +getCourseCode(): String
        +getCourseTitle(): String
        +getYearGroup(): int
        +getInstructorId(): String
        +getTheoryHours(): int
        +getLabHours(): int
        +getStudentCount(): int
        +getRoomType(): String
    }

    class Room {
        -roomId: String
        -roomType: String
        -capacity: int
        -unavailableSlots: List~TimeSlot~
        +addUnavailableSlot(slot: TimeSlot): void
        +isAvailable(slot: TimeSlot): boolean
        +hasEnoughCapacity(studentCount: int): boolean
        +hasCorrectType(requiredType: String): boolean
        +getRoomId(): String
        +getRoomType(): String
        +getCapacity(): int
        +getUnavailableSlots(): List~TimeSlot~
    }

    class Instructor {
        -instructorId: String
        -instructorName: String
        -unavailableSlots: List~TimeSlot~
        -preferredSlots: List~TimeSlot~
        +addUnavailableSlot(slot: TimeSlot): void
        +addPreferredSlot(slot: TimeSlot): void
        +isAvailable(slot: TimeSlot): boolean
        +hasPreferences(): boolean
        +isPreferred(slot: TimeSlot): boolean
        +getInstructorId(): String
        +getInstructorName(): String
        +getUnavailableSlots(): List~TimeSlot~
        +getPreferredSlots(): List~TimeSlot~
    }

    class TimeSlot {
        -day: String
        -startHour: int
        -endHour: int
        +isValid(): boolean
        +getDuration(): int
        +overlapsWith(other: TimeSlot): boolean
        +matches(other: TimeSlot): boolean
        +parse(text: String): TimeSlot$
        +normalizeDay(rawDay: String): String$
        +parseHourToken(token: String): int$
        +getDay(): String
        +getStartHour(): int
        +getEndHour(): int
        +toString(): String
    }

    class Session {
        -course: Course
        -sessionType: String
        -durationHours: int
        -requiredRoomType: String
        -assignedSlot: TimeSlot
        -assignedRoom: Room
        -failureCategory: String
        -failureReason: String
        +getSessionCode(): String
        +isScheduled(): boolean
        +assign(slot: TimeSlot, room: Room): void
        +clearAssignment(): void
        +markFailed(category: String, reason: String): void
        +getCourse(): Course
        +getSessionType(): String
        +getDurationHours(): int
        +getRequiredRoomType(): String
        +getAssignedSlot(): TimeSlot
        +getAssignedRoom(): Room
        +getFailureCategory(): String
        +getFailureReason(): String
    }

    class ConstraintRule {
        -priority: String
        -courseCode: String
        -sessionType: String
        -ruleType: String
        -value: String
        +isMandatory(): boolean
        +getPriority(): String
        +getCourseCode(): String
        +getSessionType(): String
        +getRuleType(): String
        +getValue(): String
    }

    Main --> DataLoader : coordinates
    Main --> Scheduler : invokes
    Main --> Timetable : displays / exports
    DataLoader "1" --> "*" Course : loads
    DataLoader "1" --> "*" Room : loads
    DataLoader "1" --> "*" Instructor : loads
    DataLoader "1" --> "*" ConstraintRule : loads
    Scheduler ..> DataLoader : reads
    Scheduler ..> Timetable : populates & validates
    Timetable "1" --> "*" Session : stores
    Session "*" --> "1" Course : belongs to
    Session "*" --> "0..1" TimeSlot : assignedSlot
    Session "*" --> "0..1" Room : assignedRoom
    Instructor "1" --> "*" TimeSlot : unavailable / preferred
    Room "1" --> "*" TimeSlot : unavailable
```

---

## 3. Scheduling, Manual Move & Email Request Flowchart

```mermaid
flowchart TD
    Start(["Start Application (Main)"]) --> Load["Option 1: DataLoader.loadAll('data')<br/>Parse CSV/TXT, skip invalid lines with warnings"]
    Load --> Expand["Option 2: Expand Courses into Indivisible -T & -L Sessions<br/>Sort Theory (-T) before Lab (-L)"]
    Expand --> Stage1{"Stage 1 (HC-08):<br/>Session has MANDATORY FIXED_TIME?"}

    Stage1 -- Yes --> CheckFixed["Validate duration + FIXED_ROOM + isHardValid()<br/>(HC-01..HC-09)"]
    CheckFixed -- Valid --> AssignFixed["session.assign(fixedSlot, room)"]
    CheckFixed -- Invalid --> FailFixed["session.markFailed(NO ROOM or CONSTRAINT)"]
    Stage1 -- No --> Stage2Room

    AssignFixed --> Stage2Room
    FailFixed --> Stage2Room

    Stage2Room{"Stage 2: Capable Room Exists<br/>(HC-05 capacity & HC-06 type in candidateRooms)?"}
    Stage2Room -- No --> FailNoRoom["session.markFailed('NO ROOM', reason)"]
    Stage2Room -- Yes --> Pass1["Pass 1 (Strict): Scan Mon-Fri 09:00..17:00 & candidateRooms<br/>Require isHardValid() AND isSoftValid(SC-01..SC-04)"]

    Pass1 -- Slot Found --> AssignAuto["session.assign(slot, room)"]
    Pass1 -- None Found --> Pass2["Pass 2 (Fallback): Scan Mon-Fri 09:00..17:00 & candidateRooms<br/>Require isHardValid() only"]
    Pass2 -- Slot Found --> AssignAuto
    Pass2 -- None Found --> FailConst["session.markFailed('CONSTRAINT', reason)"]

    AssignAuto --> Recompute["recomputeSoftWarnings(data, timetable)<br/>Log active SC-01..SC-04 warnings"]
    FailNoRoom --> Recompute
    FailConst --> Recompute

    Recompute --> Menu{"Coordinator Action"}
    Menu -- "Options 3, 4, 5" --> Views["Display Year 1-4 Grid, All Scheduled List,<br/>or Categorized Conflict Report"]
    Menu -- "Option 6: Move" --> ManualCheck["tryManualMove(): Check duration, HC-08,<br/>and validateHardConstraints(HC-01..HC-09)"]
    ManualCheck -- Valid --> ManualCommit["Commit move, recomputeSoftWarnings(),<br/>show soft warnings & updated Year Grid"]
    ManualCheck -- Invalid --> Rollback["Print exact [X] HC-0X violation(s)<br/>Automatic Rollback to original slot/room"]
    Rollback --> Alts["findValidAlternatives() (soft-valid first)<br/>Prompt user to select alternative or keep original"]
    Alts -- Alternative Chosen --> ManualCommit
    Menu -- "Option 6: Remove" --> ManualRemove["Mark session [MANUAL], recomputeSoftWarnings(),<br/>display updated Year Grid"]
    Menu -- "Option 7: Email" --> EmailFlow["List NO ROOM sessions -> findSuggestedFreeSlotForRoomRequest()<br/>Preview email -> Save to output/classroom_request_SessionCode.txt"]
    Menu -- "Option 8: Export" --> ExportFlow["exportAllReports('output')<br/>Save timetable_year_1..4, all_scheduled, unscheduled, warnings_log"]
```

---

## 4. Algorithm & Limitations

### 4.1 Fixed Times & Fixed Rooms (`HC-08`, Stage 1)
- All courses are expanded into indivisible `-T` (Theory, requiring `Classroom`) and `-L` (Laboratory, requiring `Laboratory`) `Session` blocks and sorted with `-T` ahead of `-L`.
- **Stage 1** runs before general placement and inspects every `MANDATORY` `FIXED_TIME` rule from `constraints.txt`.
- The engine verifies duration equality (`fixedSlot.getDuration() == session.getDurationHours()`), restricts rooms to `FIXED_ROOM` if present, and checks all remaining hard constraints via `Scheduler.isHardValid()`.
- Mandatory fixed slots are **never silently shifted**: if a fixed slot conflicts with instructor unavailability (e.g., `SENG305-T` on `Fri 09:00-12:00` while Dr. Sahin is unavailable Fridays) or any other hard rule, the session is marked `CONSTRAINT` (or `NO ROOM` if no capable room exists).
- During **Option 6 manual edits**, `Scheduler.validateMandatoryRules()` enforces `HC-08` so mandatory fixed-time and fixed-room rules cannot be violated interactively either.

### 4.2 Hard Constraints (`HC-01` through `HC-09`)
Every automatic placement and every Option 6 manual move goes through `Scheduler.validateHardConstraints()` (and `validateMandatoryRules()` for `HC-08`), guaranteeing zero hard-constraint violations:

| ID | Rule | Enforced In |
| :--- | :--- | :--- |
| `HC-01` | Instructor conflict (no overlapping sessions for same instructor) | `Timetable.findInstructorConflict` → `Scheduler.validateHardConstraints` |
| `HC-02` | Room conflict (no double-booked room/lab) | `Timetable.findRoomConflict` → `Scheduler.validateHardConstraints` |
| `HC-03` | Year-group conflict (no overlapping mandatory courses in same cohort 1–4) | `Timetable.findYearGroupConflict` → `Scheduler.validateHardConstraints` |
| `HC-04` | Working hours (`Mon–Fri`, `09:00–17:00`, `start < end`) | `TimeSlot.isValid` → `Scheduler.validateHardConstraints` |
| `HC-05` | Room seating capacity (`room.capacity >= course.studentCount`) | `Room.hasEnoughCapacity` → `Scheduler.validateHardConstraints` |
| `HC-06` | Room type match (`Classroom` for `-T`, `Laboratory` for `-L`) | `Room.hasCorrectType` → `Scheduler.validateHardConstraints` |
| `HC-07` | Instructor availability (respects `instructors.txt` unavailable intervals) | `Instructor.isAvailable` → `Scheduler.validateHardConstraints` |
| `HC-08` | Mandatory fixed-time / fixed-room rules (`constraints.txt`) | `Scheduler.generateTimetable` (Stage 1) & `Scheduler.validateMandatoryRules` |
| `HC-09` | Room blackout availability (`rooms.csv` unavailable intervals) | `Room.isAvailable` → `Scheduler.validateHardConstraints` |

### 4.3 Soft Constraints / Preferences (`SC-01` through `SC-04`)
In Stage 2, `tryPlaceSession()` executes a **two-pass search**:
1. **Pass 1 (`strictSoft = true`)**: Accepts only `(TimeSlot, Room)` tuples that pass both `isHardValid()` and `isSoftValid()`:
   - `SC-01`: Lab (`-L`) placed after Theory (`-T`) in the week unless `ALLOW_LAB_BEFORE_THEORY | true` exists.
   - `SC-02`: Slot lies inside the instructor's preferred hours (when preferences are defined).
   - `SC-03`: Avoids creating daily idle gaps for the course's year group.
   - `SC-04`: Keeps an instructor's continuous daily teaching run ≤ 4 consecutive hours.
2. **Pass 2 (`strictSoft = false`)**: If Pass 1 finds no slot, soft rules are relaxed and the first hard-valid `(slot, room)` is selected.
3. After generation—and after every Option 6 move or removal—`Scheduler.recomputeSoftWarnings()` clears stale warnings and logs active violations (`SC-01`, `SC-02`, `SC-03` when an idle gap exceeds 2 hours, and `SC-04` when consecutive teaching exceeds 4 hours).

### 4.4 Conflict Fallback & Alternative Room/Slot Search
- **Automatic generation**: For each candidate chronological slot (`Mon`→`Fri`, `09:00`→`17 - duration`), `tryPlaceSession()` scans all candidate rooms before advancing to the next hour/day; if Pass 1 fails completely, it retries in Pass 2 without soft restrictions.
- **Manual move (Option 6)**: `tryManualMove()` snapshots the session's previous state (`prevSlot`, `prevRoom`, `prevCategory`, `prevReason`). If any `HC-01..HC-09` or duration rule fails, it **automatically rolls back** to the snapshot, prints every violated rule (`[X] HC-0X ...`), and invokes `findValidAlternatives()` to display up to 8 conflict-free `(TimeSlot, Room)` options ranked with soft-valid (`Recommended`) options ahead of `Soft Warning` options.

### 4.5 Exact Conditions When a Session Is Left Unscheduled
A session remains unscheduled under three explicit, mutually exclusive categories:
1. **`NO ROOM`**: No room in the candidate set (all rooms, or the mandatory `FIXED_ROOM`) satisfies both required room type (`HC-06`) and seating capacity (`HC-05`), e.g., `SENG101-L` (70 students) and `SENG201-L` (55 students) when the largest laboratory `B202` holds 50. These sessions appear in Option 7 for external classroom request emails.
2. **`CONSTRAINT`**: At least one capable room exists, **but** either (a) a mandatory `FIXED_TIME` rule (`HC-08`) fails hard constraints or duration matching (e.g., `SENG305-T` fixed to `Fri 09:00-12:00` while Dr. Sahin is unavailable Fridays), or (b) every `(day, hour, room)` combination across `Mon–Fri 09:00–17:00` fails at least one hard constraint (`HC-01..HC-03`, `HC-07`, `HC-09`).
3. **`MANUAL`**: A previously scheduled session was explicitly removed by the coordinator via Option 6 → Action 2 (Remove).

### 4.6 Known Algorithmic & Scope Limitations
1. **Deterministic Greedy Search (No Backtracking/ILP)**: Stage 2 commits the first valid slot in chronological order without backtracking earlier assignments. Under dense datasets with scarce rooms or shared instructors, an earlier placement can block a later session even when a global permutation exists.
2. **Whole-Hour Boundaries & Indivisible Blocks**: Only whole-hour intervals (`:00`, `09:00–17:00`) are supported, and multi-hour theory/lab blocks cannot be split across days (e.g., a 3-hour theory course cannot be split into 2h + 1h).
3. **Cohort-Level Mandatory Assumption**: All courses sharing a `yearGroup` (1–4) are treated as mutually exclusive mandatory courses (`HC-03`); individual student elective conflicts are out of scope.
4. **Static Room Inventory**: The system drafts external classroom request emails (`output/classroom_request_<SessionCode>.txt`) for `NO ROOM` sessions rather than splitting a course into multiple sections or sending live SMTP emails.

---

## 5. Reconciled Requirements Traceability Matrix (Canonical SRS v2 IDs)

> **Note:** SDD v2 / CP2 Report previously used an alternate FR numbering. SDD v3 reconciles all traceability directly to the canonical `FR-01`..`FR-14` IDs in `docs/requirements/SRS-v2.pdf` (see `docs/requirements/SRS-Final-Delta.md` for the full cross-reference).

| Req ID (SRS v2) | Summary | Implemented In (`Class.method`) | Verified By | Status |
| :--- | :--- | :--- | :--- | :--- |
| `FR-01` | Read CSV & TXT input files | `DataLoader.loadAll` (`loadInstructors`, `loadRooms`, `loadCourses`, `loadConstraints`) | `TC-01` | Done |
| `FR-02` | Skip invalid lines with file/line warnings without crashing | `DataLoader.load*` defensive `try-catch` & range/reference checks | `TC-02`, `TC-03` | Done |
| `FR-03` | Store & manage loaded courses (`-T`/`-L`), rooms, instructors, constraints | `DataLoader`, `Course`, `Room`, `Instructor`, `ConstraintRule`, `Session` | `TC-01` | Done |
| `FR-04` | Process mandatory fixed-time rules (`HC-08`) before general scheduling | `Scheduler.generateTimetable` (Stage 1) | `TC-05`, `TC-09` | Done |
| `FR-05` | Test alternative valid slots/rooms before leaving session unscheduled | `Scheduler.tryPlaceSession` (2-pass room/slot scan) | `TC-06`, `TC-07` | Done |
| `FR-06` | Display weekly grid (`Mon–Fri 09:00–17:00`) per Year 1–4 + unscheduled | `Timetable.formatYearTimetable` / `printYearTimetable` (Option 3) | `TC-11` | Done |
| `FR-07` | Generate formal classroom request email draft with suggested free slot | `Scheduler.findSuggestedFreeSlotForRoomRequest`, `buildClassroomRequestEmail` (Option 7) | `TC-19`, `TC-20` | Done |
| `FR-08` | Export complete weekly timetable & unscheduled/warnings reports to `output/` | `Timetable.exportAllReports` (Option 8) | `TC-21` | Done |
| `FR-09` | Automatically assign remaining `-T`/`-L` blocks satisfying `HC-01..HC-09` | `Scheduler.generateTimetable` (Stage 2) & `isHardValid` | `TC-06`..`TC-10` | Done |
| `FR-10` | Categorize unscheduled sessions (`NO ROOM` vs `CONSTRAINT` / `MANUAL`) | `Timetable.formatConflictReport` / `printConflictReport` (Option 5) | `TC-08`, `TC-09`, `TC-12` | Done |
| `FR-11` | Retain soft-constraint-violating assignments and emit `SC-01..SC-04` warnings | `Scheduler.evaluateSoftConstraints`, `recomputeSoftWarnings` | `TC-10`, `TC-17` | Done |
| `FR-12` | Display complete list of all scheduled sessions (with title, slot, room) | `Timetable.formatAllScheduledSessions` / `printAllScheduledSessions` (Option 4) | `TC-11` | Done |
| `FR-13` | Manually move or remove sessions enforcing `HC-01..HC-09` + rollback + alternatives | `Scheduler.tryManualMove`, `removeSessionAssignment`, `findValidAlternatives`, `Main.handleManualModification` (Option 6) | `TC-13`..`TC-18` | Done |
| `FR-14` | Save confirmed classroom request email to `output/classroom_request_<SessionCode>.txt` | `Scheduler.saveClassroomRequestEmail`, `Main.handleClassroomRequest` (Option 7) | `TC-19`, `TC-20` | Done |

---

## 6. Output File Naming Standard (Refinement from SRS v2)

Option 7 and Option 8 write UTF-8 text files cleanly under `output/` (auto-creating `output/` via `Files.createDirectories`):
- `output/timetable_year_1.txt` .. `output/timetable_year_4.txt` — Weekly grids + per-year unscheduled list
- `output/all_scheduled_sessions.txt` — Full tabular scheduled session list
- `output/unscheduled_report.txt` — Categorized `NO ROOM`, `CONSTRAINT`/`MANUAL`, and soft warnings report
- `output/warnings_log.txt` — Combined input-loading warnings and soft-constraint warnings
- `output/classroom_request_<SessionCode>.txt` (e.g., `output/classroom_request_SENG101-L.txt`) — Refined from SRS v2's `<CourseCode>` to `<SessionCode>` (`-T`/`-L`) so theory and lab room requests for the same course never overwrite each other.

---

## AI-Use Declaration

| Tool | Used For | How We Checked the Result |
| :--- | :--- | :--- |
| Antigravity (Gemini) | Structuring SDD v3 sections, generating Mermaid UML class diagram and flowchart from final Java sources, reconciling SRS v2 FR traceability, and formatting documentation. | Every class name, private field, public method signature, constraint rule (`HC-01..HC-09`, `SC-01..SC-04`), and file path was cross-checked directly against `src/*.java` and compiled/executed terminal outputs. |
