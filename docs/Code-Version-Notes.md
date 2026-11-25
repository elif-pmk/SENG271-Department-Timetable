# Code Version Notes – Team 04

## code-v1 (Checkpoint 1 – Initial Skeleton)
- Created core domain classes (`Course`, `Room`, `Instructor`, `TimeSlot`, `Timetable`, `Scheduler`, `Main`) with private attributes, constructors, getters, and basic validation methods (`TimeSlot.isValid`, `Room.hasEnoughCapacity`, `Instructor.isAvailable`).
- Implemented console main menu loop (Options 0–8) with input validation.

## code-v2 (External Data Loading & Validation)
- Added `DataLoader.java` to parse two distinct file formats: CSV (`courses.csv`, `rooms.csv`) and pipe-delimited TXT (`instructors.txt`, `constraints.txt`).
- Added `ConstraintRule.java` and `Session.java` to represent mandatory/preferred scheduling rules and indivisible `-T` (Theory) and `-L` (Lab) blocks.
- Extended `TimeSlot` with `parse()` and `overlapsWith()`, `Course` with `instructorId`, `Room` with `unavailableSlots`, and `Instructor` with `preferredSlots`.
- Implemented error handling to skip malformed rows, non-numeric values, and undefined instructor/course/room references with console warnings (Screen 2).

## code-v3 (Two-Stage Automatic Scheduling Engine)
- Implemented two-stage scheduling in `Scheduler.java`:
  - **Stage 1:** Processes `MANDATORY` `FIXED_TIME` and `FIXED_ROOM` rules (`HC-08`).
  - **Stage 2:** Schedules remaining theory and lab blocks across `Mon–Fri 09:00–17:00` while enforcing all hard constraints (`HC-01` through `HC-09`).
- Added soft constraint evaluation (`SC-01` lab after theory, `SC-02` instructor preferred slots, `SC-03` idle gap avoidance, `SC-04` contiguous multi-hour blocks) with fallback warning logging.

## code-v4 (Checkpoint 2 Complete – Console Views & Conflict Reporting)
- Implemented `Timetable.printYearTimetable(year)` for weekly grid display and per-year unscheduled session summary (Screen 4 – Option 3).
- Implemented `Timetable.printAllScheduledSessions()` for full schedule listing (Option 4).
- Implemented `Timetable.printConflictReport()` separating unscheduled sessions into `NO ROOM` and `CONSTRAINT` categories alongside soft constraint warnings (Screen 5 – Option 5).
## Code v4 (Checkpoint 2 - Core Scheduling & Conflict Detection)
- **Date:** 2026-11-25
- **Authors:** Zeynep Beyza Koca, Elif Şavlı
- **Summary of Changes:**
  - Implemented `DataLoader.java` to parse `courses.csv`, `rooms.csv`, `instructors.txt`, and `constraints.txt` with line-level validation and warning logs (FR-01, FR-02).
  - Added `Session.java` and `ConstraintRule.java` to represent theory/lab blocks and special requests.
  - Implemented `Timetable.java` and `Scheduler.java` with two-phase automatic scheduling (fixed-time requests first, then remaining sessions) and hard/soft constraint checks (`HC-01`..`HC-09`, `SC-01`..`SC-04`).
  - Added console views for Year Group Weekly Timetable (Screen 4), All Scheduled Sessions, and Unscheduled/Conflict Report (Screen 5).
- **Verified Commands:** `javac -d out src/*.java` and `java -cp out Main`