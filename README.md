# Department Course Timetable Management System

**Course:** SENG 271 – Object-Oriented Software Engineering (Team 04)  
**Academic Year:** 2026–2027  

## Team Members

| Role | Full Name | Student ID | GitHub Username |
| :--- | :--- | :--- | :--- |
| Member A | Elif Şavlı | 202428046 | `@elif-pmk` |
| Member B | Zeynep Beyza Koca | 202428030 | `@zeynepbeyza-hub` |

---

## Project Overview

A standalone **Java SE** console application (zero external dependencies) built for the Department Course Timetable Coordinator to:
- Load and validate multi-format departmental datasets (`CSV` and pipe-delimited `TXT`) while safely skipping malformed records with line-level diagnostics (`FR-01`–`FR-03`).
- Automatically generate conflict-free weekly timetables (`Mon–Fri`, `09:00–17:00`) for Years 1–4 using a two-stage algorithm enforcing hard constraints `HC-01`–`HC-09` and soft preferences `SC-01`–`SC-04` (`FR-04`, `FR-05`, `FR-09`, `FR-11`).
- Render Year 1–4 weekly ASCII grids, full scheduled session tables, and categorized conflict reports (`NO ROOM` vs. `CONSTRAINT` / `MANUAL`) (`FR-06`, `FR-10`, `FR-12`).
- Manually move or remove sessions with full hard-constraint re-validation, **automatic rollback** on conflict, and ranked valid alternatives (`FR-13`).
- Generate and save formal classroom/laboratory request email drafts for room-shortage (`NO ROOM`) sessions and export complete timetable reports to `output/` (`FR-07`, `FR-08`, `FR-14`).

---

## Requirements & How to Compile and Run

- **Prerequisites:** Java Development Kit (JDK) 17 or higher (verified on OpenJDK 25.0.5 LTS). No Maven, Gradle, or external libraries required.

### macOS / Linux
```bash
mkdir -p out && javac -Xlint:all -d out src/*.java && java -cp out Main
```

### Windows (PowerShell / Command Prompt)
```powershell
mkdir out -Force; javac -Xlint:all -d out src\*.java; java -cp out Main
```

### Interactive Console Menu (Options 0–8)
1. **Load Data Files (`data/`)** — Parses all 4 input files and prints summary + line-level warnings.
2. **Generate Automatic Timetable** — Runs Stage 1 (mandatory `HC-08`) and Stage 2 (two-pass greedy `HC-01..09`, `SC-01..04`).
3. **View Weekly Timetable by Year Group (1–4)** — Prints `Mon–Fri 09:00–17:00` grid + unscheduled sessions for that year.
4. **View All Scheduled Sessions** — Tabular list of scheduled sessions with course titles, instructors, slots, and rooms.
5. **View Unscheduled Sessions & Conflict Report** — Categorizes `NO ROOM` vs. `CONSTRAINT` / `MANUAL` failures and lists active `SC-01..SC-04` warnings.
6. **Manual Move / Remove Session** — Moves or removes a session with `HC-01..HC-09` checks, automatic rollback on conflict, valid alternative suggestions, and updated Year grid display.
7. **Generate Classroom Request Email Draft** — Drafts a formal email to the Student Affairs Office with a conflict-free suggested time slot and saves to `output/classroom_request_<SessionCode>.txt`.
8. **Export Timetable & Conflict Reports to File** — Writes Year 1–4 grids, scheduled session list, unscheduled/conflict report, and warnings log into `output/`.
0. **Exit** — Closes the application cleanly.

---

## Input File Format Guide (`data/`)

| File | Delimiter | Schema / Columns | Notes |
| :--- | :--- | :--- | :--- |
| `data/courses.csv` | Comma (`,`) | `courseCode,title,year,instructorId,theoryHours,labHours,students` | `year` in `1..4`; `theoryHours`/`labHours` ≥ 0 (sum > 0); `instructorId` must exist in `instructors.txt`. |
| `data/rooms.csv` | Comma (`,`) | `roomId,type,capacity,unavailable` | `type` is `Classroom` or `Laboratory`; `capacity > 0`; `unavailable` is `NONE` or `;`-separated slots (`Mon 09:00-12:00`). |
| `data/instructors.txt` | Pipe (`\|`) | `instructorId \| name \| unavailable \| preferred` | Comments start with `#`; `unavailable`/`preferred` are `NONE` or `,`-separated `Day HH:00-HH:00` slots (`Mon–Fri 09:00–17:00`). |
| `data/constraints.txt` | Pipe (`\|`) | `priority \| courseCode \| sessionType \| ruleType \| value` | `priority`: `MANDATORY` or `PREFERRED`; `sessionType`: `T` or `L`; `ruleType`: `FIXED_TIME`, `FIXED_ROOM`, or `ALLOW_LAB_BEFORE_THEORY`. |

---

## Generated Output Files (`output/`)

Running Option 7 and Option 8 writes clean UTF-8 text files into `output/`:
- `output/timetable_year_1.txt` .. `output/timetable_year_4.txt` — Weekly timetables and per-year unscheduled notes.
- `output/all_scheduled_sessions.txt` — Complete list of scheduled sessions.
- `output/unscheduled_report.txt` — Categorized `NO ROOM`, `CONSTRAINT`/`MANUAL`, and `SC-01..SC-04` warnings report.
- `output/warnings_log.txt` — Input parsing warnings and soft-constraint warnings.
- `output/classroom_request_<SessionCode>.txt` — Formal room request email draft (e.g., `output/classroom_request_SENG101-L.txt`, `output/classroom_request_SENG201-L.txt`). *(Refined from SRS v2's `<CourseCode>` to `<SessionCode>` so `-T` and `-L` sessions of the same course never overwrite each other.)*

---

## Repository & Deliverable Folder Map

```text
SENG271-Department-Timetable/
├── src/                                  # 10 Java SE source files (Course, Room, TimeSlot, Instructor,
│                                         # Session, ConstraintRule, DataLoader, Timetable, Scheduler, Main)
├── data/                                 # Departmental CSV & TXT sample datasets (with validation edge cases)
├── output/                               # Real exported timetables, conflict reports, and room request emails
│   ├── timetable_year_1.txt .. 4.txt
│   ├── all_scheduled_sessions.txt
│   ├── unscheduled_report.txt
│   ├── warnings_log.txt
│   ├── classroom_request_SENG101-L.txt
│   └── classroom_request_SENG201-L.txt
├── docs/
│   ├── requirements/
│   │   ├── SRS-v1.pdf
│   │   ├── SRS-v2.pdf
│   │   ├── SRS-Final-Delta.md            # SRS v2 -> Final alignment & FR-ID reconciliation
│   │   └── SRS-Final-Delta.pdf           # PDF export of SRS Final Delta
│   ├── design/
│   │   ├── SDD-v1.pdf
│   │   ├── SDD-v2.pdf
│   │   ├── SDD-v3.md                     # Final SDD with Mermaid UML Class Diagram & Flowchart
│   │   └── SDD-v3.pdf                    # PDF export with vector UML Class Diagram & Flowchart
│   ├── testing/
│   │   ├── Checkpoint-2-Test-Results.md  # CP2 verification (TC-01..TC-12)
│   │   └── Checkpoint-3-Test-Results.md  # Final verification (TC-01..TC-24 + unresolved issues)
│   ├── checkpoints/
│   │   ├── Checkpoint-1-Report.pdf
│   │   ├── Checkpoint-2-Report.pdf
│   │   ├── Checkpoint-3-Report.md        # Week 13 / Final Project Report source
│   │   └── Checkpoint-3-Report.pdf       # Week 13 / Final Project Report PDF
│   ├── Code-Version-Notes.md             # Evolution from code-v1 through code-v6
│   └── team-agreement.md
└── README.md
```

---

## Demo Video

- **Video Link:** [Watch Demo Video on YouTube (04:13)](https://youtu.be/YDLlQV993fo) (`https://youtu.be/YDLlQV993fo`) — direct playable link, no access request required
- **Duration:** `04:13` (strictly under the 5-minute limit; the on-screen completion banner displays `04:09` before the final 4-second hold frame)
- **Format:** Silent live terminal walkthrough (1920×1080 H.264 MP4) with on-screen English step banners — 100% real compilation and program output from `src/*.java` (zero mocked outputs)
- **Team:** Elif Şavlı (`@elif-pmk`) & Zeynep Beyza Koca (`@zeynepbeyza-hub`)
- **Verified Build & Run Commands:** `mkdir -p out && javac -Xlint:all -d out src/*.java && java -cp out Main`

### Video Chapters & Verified Requirements

| Timestamp | Menu / Action | Verified Scope & Requirements |
| :--- | :--- | :--- |
| **00:00–00:18** | Build & Launch | Live compilation of all 10 Java SE classes (`0` errors, `0` warnings) and launch of the CLI menu (`NFR-04`). |
| **00:18–00:38** | Option `1` – Load Data Files | Parses CSV (`courses.csv`, `rooms.csv`) and pipe-delimited TXT (`instructors.txt`, `constraints.txt`), logging line-level warnings for `SENG402` (`"three"`) and unknown `SENG499` (`FR-01`, `FR-02`, `FR-03`). |
| **00:38–01:40** | Options `2`, `3`, `4` – Auto Schedule & Hard Constraints | Two-stage automatic generation (7/10 scheduled, 3 unscheduled, 0 soft warnings), Year 2 weekly grid, full scheduled session list, and on-screen `HC-01`–`HC-09` verification (`FR-04`, `FR-05`, `FR-06`, `FR-09`, `FR-11`, `FR-12`). |
| **01:40–02:40** | Option `6` – Conflict Rejection, Rollback & Alternative | Attempts moving `SENG201-T` to booked `Mon 09:00` in `A101` → displays `[X] HC-02 Room conflict` rejection → automatic rollback → applies Alternative `#1` (`Tue 12:00-15:00 \| A101`) → displays updated Year 2 grid (`FR-13`). |
| **02:40–03:38** | Options `5` & `7` – Room Shortage & Email Draft | Inspects categorized `NO ROOM` (`SENG101-L`, `SENG201-L`) vs. `CONSTRAINT` (`SENG305-T`) report, computes conflict-free suggested slot `Tue 13:00-15:00`, previews and saves `output/classroom_request_SENG101-L.txt` (`FR-07`, `FR-10`, `FR-14`). |
| **03:38–04:13** | Options `8` & `0` – Export & Disk Verification | Exports all **7 report files** (`timetable_year_1..4.txt`, `all_scheduled_sessions.txt`, `unscheduled_report.txt`, `warnings_log.txt` — **9 canonical `.txt` files** total in `output/` alongside the 2 saved classroom request emails), exits cleanly, and displays saved files directly from disk (`FR-08`). |

> **Live Demo Note:** `Option 6 -> 2. Remove a Scheduled Session` is intentionally omitted from the 5-minute video to keep pacing readable and will be demonstrated live on **Thursday, December 24, 2026**.
