# Code Version Notes – Team 04

## code-v1 (Checkpoint 1 – Initial Skeleton)
- **Tag:** `code-v1` (commit `2075287`)
- Created core domain classes (`Course`, `Room`, `Instructor`, `TimeSlot`, `Timetable`, `Scheduler`, `Main`) with private attributes, constructors, getters, and basic validation methods (`TimeSlot.isValid`, `Room.hasEnoughCapacity`, `Instructor.isAvailable`).
- Implemented console main menu loop (Options 0–8) with input validation.

## code-v2 (External Data Loading & Validation)
- Added `DataLoader.java` to parse two distinct file formats: CSV (`courses.csv`, `rooms.csv`) and pipe-delimited TXT (`instructors.txt`, `constraints.txt`).
- Added `ConstraintRule.java` and `Session.java` to represent mandatory/preferred scheduling rules and indivisible `-T` (Theory) and `-L` (Lab) blocks.
- Extended `TimeSlot` with `parse()` and `overlapsWith()`, `Course` with `instructorId`, `Room` with `unavailableSlots`, and `Instructor` with `preferredSlots`.
- Implemented defensive error handling to skip malformed rows, non-numeric values, and undefined instructor/course/room references with line-level console warnings (Screen 2).

## code-v3 (Two-Stage Automatic Scheduling Engine)
- Implemented two-stage scheduling in `Scheduler.java`:
  - **Stage 1:** Processes `MANDATORY` `FIXED_TIME` and `FIXED_ROOM` rules (`HC-08`).
  - **Stage 2:** Schedules remaining theory and lab blocks across `Mon–Fri 09:00–17:00` while enforcing hard constraints (`HC-01` through `HC-09`).
- Added soft-constraint evaluation (`SC-01` lab after theory, `SC-02` instructor preferred slots, `SC-03` idle gap avoidance) with Pass 2 fallback logging.

## code-v4 (Checkpoint 2 Complete – Console Views & Conflict Reporting)
- **Date:** 2026-11-25 | **Tag:** `code-v4` (commit `f0d2fb7`) | **Authors:** Zeynep Beyza Koca, Elif Şavlı
- Implemented `Timetable.printYearTimetable(year)` for weekly grid display and per-year unscheduled summary (Screen 4 – Option 3).
- Implemented `Timetable.printAllScheduledSessions()` for full schedule listing (Option 4).
- Implemented `Timetable.printConflictReport()` separating unscheduled sessions into `NO ROOM` and `CONSTRAINT` categories alongside soft-constraint warnings (Screen 5 – Option 5).
- Verified Commands: `mkdir -p out && javac -d out src/*.java && java -cp out Main`.

## code-v5 (Checkpoint 3 – Manual Move / Remove & Constraint Fixes)
- **Date:** 2026-12-21 | **Branch:** `final-checkpoint3`
- Implemented **Option 6 (`FR-13` / Screen 6)**: interactive manual session move and removal in `Main`, `Scheduler`, and `Timetable`.
  - Centralized `Scheduler.validateHardConstraints()` (`HC-01..HC-07`, `HC-09`), `validateMandatoryRules()` (`HC-08`), and public `isHardValid()` for reuse across automatic and manual scheduling.
  - Added `Scheduler.tryManualMove()` with **automatic rollback** on any hard-constraint or duration violation, detailed `[X] HC-0X` rejection messages, and `Scheduler.findValidAlternatives()` ranking soft-valid (`Recommended`) alternatives first.
  - Added `Scheduler.removeSessionAssignment()` and `recomputeSoftWarnings()` so stale soft warnings are automatically cleared after edits.
- Fixed `Timetable.hasGapForYearOnDay()` double-counting bug and aligned `SC-03` warning threshold (> 2h idle gap).
- Implemented `SC-04` consecutive instructor teaching hours (> 4h/day) check in `Timetable.getMaxConsecutiveTeachingHours()` and `Scheduler`.
- Fixed Stage 2 `FIXED_ROOM` `NO ROOM` classification and strengthened `DataLoader` / `TimeSlot.parse()` input validation (`:00` hour checks, range/duplicate checks, EOF guard).

## code-v6 (Checkpoint 3 / Final Release – Email Draft, File Export & Final Docs)
- **Date:** 2026-12-21 | **Branch:** `final-checkpoint3`
- Implemented **Option 7 (`FR-07`, `FR-14` / Screen 7)**: lists `NO ROOM` sessions, computes a conflict-free suggested time slot (`Scheduler.findSuggestedFreeSlotForRoomRequest()`), previews a formal email draft to the Student Affairs Office, and saves on confirmation to `output/classroom_request_<SessionCode>.txt`.
- Implemented **Option 8 (`FR-08`)**: exports Years 1–4 weekly timetables (`output/timetable_year_<Y>.txt`), all scheduled sessions (`output/all_scheduled_sessions.txt`, now including course titles per `FR-12`), categorized conflict report (`output/unscheduled_report.txt`), and warnings log (`output/warnings_log.txt`).
- Generated real sample artifacts in `output/` and finalized `docs/design/SDD-v3.md`, `docs/requirements/SRS-Final-Delta.md`, `docs/testing/Checkpoint-3-Test-Results.md`, and `README.md`.
- Verified Commands: `mkdir -p out && javac -Xlint:all -d out src/*.java && java -cp out Main` (0 errors, 0 warnings).
