# SENG 271 – Checkpoint 3 & Final Release Test Results (`code-v6`)

**Project:** Department Course Timetable Management System  
**Team:** Team 04 (Elif Şavlı `@elif-pmk` & Zeynep Beyza Koca `@zeynepbeyza-hub`)  
**Branch / Code Version:** `final-checkpoint3` (`code-v6`)  
**Verified Environment:** macOS (OpenJDK Temurin 25.0.5 LTS), compiled with `javac -Xlint:all -d out src/*.java` (0 errors, 0 warnings)  
**Test Dataset:** `data/courses.csv`, `data/rooms.csv`, `data/instructors.txt`, `data/constraints.txt`  
**Date Executed:** 21.12.2026  

---

## 1. Regression Verification of Checkpoint 2 Baseline (`TC-01`–`TC-12`)

All 12 Checkpoint 2 scenarios were re-executed on the final `code-v6` build using canonical `SRS-v2` FR IDs:

| Test ID | Req / Constraint | Test Scenario & Input | Expected Result | Actual Result (Observed 21.12.2026) | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-01** | `FR-01`, `FR-03` | Option `1`: Load all 4 files in `data/`. | Load 5 instructors, 4 rooms, 6 valid courses, 4 valid rules. | Loaded 5 instructors, 4 rooms, 6 courses, 4 constraints with summary output. | **PASS** |
| **TC-02** | `FR-02`, `NFR-01` | Malformed numeric token in `courses.csv` line 8 (`SENG402` theory hours = `"three"`). | Skip row, log filename + line number warning, continue without crashing. | Logged `courses.csv line 8: Non-numeric value (For input string: "three"), skipped.` | **PASS** |
| **TC-03** | `FR-02` | Unknown course in `constraints.txt` line 5 (`SENG499`). | Ignore rule, log filename + line number warning, continue. | Logged `constraints.txt line 5: Unknown courseCode 'SENG499', rule ignored.` | **PASS** |
| **TC-04** | `NFR-01`, `NFR-02` | Guard checks: run Option `2`–`8` out of order, invalid menu/year text, or EOF on stdin. | Reject invalid selections gracefully without exception crash. | Guard prompts displayed and EOF exits cleanly (`Input stream closed.`). | **PASS** |
| **TC-05** | `FR-04`, `HC-08` | Mandatory rules: `SENG301-T` (`FIXED_TIME Wed 13:00-16:00`), `SENG401-L` (`FIXED_ROOM B202`). | Lock both sessions to their mandatory slot/room in Stage 1 / Stage 2. | `SENG301-T` placed `Wed 13:00-16:00 (A101)`; `SENG401-L` placed `Tue 09:00-11:00 (B202)`. | **PASS** |
| **TC-06** | `FR-05`, `FR-09`, `HC-01` | Instructor `I01` (Dr. Kaya) teaches both `SENG101-T` (3h) and `SENG203-T` (3h). | Prevent simultaneous booking; shift second session to non-overlapping slot. | `SENG101-T` placed `Mon 09:00-12:00`; `SENG203-T` placed `Tue 09:00-12:00`. | **PASS** |
| **TC-07** | `FR-09`, `HC-03` | Year 2 enrolled in `SENG201-T`, `SENG203-T`, `SENG203-L`. | Zero overlapping sessions for Year 2 within `Mon–Fri 09:00–17:00`. | Placed at `Mon 12:00-15:00`, `Tue 09:00-12:00`, `Mon 15:00-17:00` with zero overlap. | **PASS** |
| **TC-08** | `FR-10`, `HC-05`, `HC-06` | `SENG101-L` (70 students) and `SENG201-L` (55 students) require `Laboratory` (max `B202` = 50). | Classify both under `[1] NO ROOM` with capacity/type reason. | Both listed under `[1] NO ROOM` with `HC-05/HC-06: No Laboratory with capacity >= 70/55 exists.` | **PASS** |
| **TC-09** | `FR-04`, `HC-07`, `HC-08` | `SENG305-T` fixed to `Fri 09:00-12:00`; `I04` (Dr. Sahin) unavailable Fridays. | Reject conflicting mandatory assignment; report under `[2] CONSTRAINT CONFLICTS`. | Listed as `SENG305-T [CONSTRAINT]` with `HC-08: Cannot satisfy mandatory slot Fri 09:00-12:00...`. | **PASS** |
| **TC-10** | `FR-11`, `SC-01`..`SC-04` | `I05` prefers `09:00-12:00`; `SENG203-L` has `ALLOW_LAB_BEFORE_THEORY | true`. | Place `SENG401` in morning preferred slots, honor lab-before-theory waiver, 0 warnings. | `SENG401-T` (`Mon 09:00-11:00`) & `SENG401-L` (`Tue 09:00-11:00`) placed in preferred slots; `Soft Constraint Notes : 0`. | **PASS** |
| **TC-11** | `FR-06`, `FR-12` | Option `3` (Year `2`) and Option `4` (All Scheduled Sessions). | Render Year 2 ASCII grid and full 7-session list including course titles. | Year 2 grid rendered cleanly; Option 4 listed all 7 sessions with course titles, years, instructors, slots, rooms. | **PASS** |
| **TC-12** | `FR-10`, `FR-11` | Option `5` (Unscheduled Sessions & Conflict Report). | Separate `NO ROOM` (2) vs `CONSTRAINT` (1) and display Soft Warnings section. | Printed categorized report with 2 `NO ROOM`, 1 `CONSTRAINT`, and `None` under Soft Warnings. | **PASS** |

---

## 2. Checkpoint 3 New Feature & Edge-Case Verification (`TC-13`–`TC-24`)

| Test ID | Req / Constraint | Test Scenario & Exact Input | Expected Result | Actual Result (Observed 21.12.2026) | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-13** | `FR-13`, `HC-02` (Demo Flow) | Option `6` → `1` (Move) → `SENG201-T` → `Mon`, `9`, `A101` (already booked by `SENG101-T`) → select Alternative `1`. | Reject with `HC-02` room conflict, automatically roll back to `Mon 12:00-15:00 in A101`, list valid alternatives, apply Alternative `1`, display updated Year 2 grid. | Printed `[X] HC-02 Room conflict: A101 is already used by SENG101-T on Mon 09:00-12:00.`, `[Rollback] Original assignment preserved: SENG201-T -> Mon 12:00-15:00 in A101.`, applied `#1` (`Tue 12:00-15:00 \| A101`), and rendered updated Year 2 grid. | **PASS** |
| **TC-14** | `FR-13`, `HC-01`, `HC-02`, `HC-03` | Option `6` → `1` → (a) `SENG203-T` to `Mon 9 A101`; (b) `SENG203-T` to `Mon 12 A101` → press `0` to keep original. | Report every violated rule simultaneously (`HC-01`+`HC-02` in (a); `HC-02`+`HC-03` in (b)) and preserve `Tue 09:00-12:00 in A101`. | (a) Printed both `[X] HC-01 Instructor conflict` (Dr. Kaya / `SENG101-T`) and `[X] HC-02 Room conflict`; (b) printed both `[X] HC-02 Room conflict` and `[X] HC-03 Year-group conflict` (Year 2 / `SENG201-T`); rolled back cleanly both times. | **PASS** |
| **TC-15** | `FR-13`, `HC-04`, `HC-05`, `HC-06`, `HC-07` | Option `6` → `1` → (a) `SENG201-T` to `Fri 9 A101`; (b) `SENG201-T` to `Thu 9 B201`; (c) `SENG203-T` (3h) to `Mon 16 A101`. | Reject (a) `HC-07`, (b) `HC-05` + `HC-06`, (c) `HC-04` (`16:00-19:00` out of bounds); roll back each time. | (a) `[X] HC-07 Instructor unavailable: Dr. Demir (I02)...`; (b) `[X] HC-05 Room capacity` (`cap 30 < 55`) + `[X] HC-06 Room type mismatch`; (c) `[X] HC-04 Working hours: SENG203-T exceeds Mon-Fri 09:00-17:00 boundaries.`; all rolled back cleanly. | **PASS** |
| **TC-16** | `FR-13`, `HC-08` | Option `6` → `1` → `SENG301-T` (mandatory `Wed 13:00-16:00`) → `Thu 9 A101`. | Reject with `HC-08` fixed-time conflict and roll back to `Wed 13:00-16:00 in A101`. | Printed `[X] HC-08 Fixed-time conflict: SENG301-T has a mandatory fixed slot at Wed 13:00-16:00.`, rolled back, reported no valid alternatives. | **PASS** |
| **TC-17** | `FR-11`, `FR-13`, `SC-01`..`SC-04` | Option `6` → `1` valid moves triggering each soft rule: (a) `SENG401-T` → `Mon 14 A102`; (b) `SENG401-T` → `Wed 9 A102`; (c) `SENG203-L` → `Tue 15 B202`; (d) `SENG203-L` → `Tue 12 B202`. | Commit each move, emit exact `[WARN] SC-0X` warning, and clear stale warnings when a session moves again. | (a) `[WARN] SC-02` (outside Dr. Aksoy preferred hours); (b) `[WARN] SC-01` (`SENG401-L` before `SENG401-T`) & cleared old `SC-02`; (c) `[WARN] SC-03: Year 2 has a 3-hour idle gap on Tue.`; (d) `[WARN] SC-04: Dr. Kaya exceeds 4 consecutive teaching hours on Tue (5h).` | **PASS** |
| **TC-18** | `FR-13`, `FR-10` | Option `6` → `2` (Remove) → `SENG401-L` → confirm `y` → Option `5`. | Remove session from Year 4 grid, clear stale soft warnings, list under Option 5 `[2]` as `[MANUAL]`. | Year 4 grid updated (Tue 09:00–11:00 cleared), Option 5 showed `SENG401-L [MANUAL]: Manually removed by coordinator.`, soft warning cleared. | **PASS** |
| **TC-19** | `FR-07`, `FR-14` | Option `7` → select `1` (`SENG101-L`) → confirm `n` (cancel save). | Preview formal email with conflict-free suggested slot; do NOT write file when `n` entered. | Previewed email with `Suggested Time Slot : Tue 13:00-15:00`, printed `[Info] Draft was not saved.`, no file written. | **PASS** |
| **TC-20** | `FR-07`, `FR-14` | Option `7` → select `1` (`SENG101-L`), confirm `y`; Option `7` → select `2` (`SENG201-L`), confirm `y`. | Save two distinct formal emails to `output/classroom_request_SENG101-L.txt` and `output/classroom_request_SENG201-L.txt`. | Both files created cleanly (`1272 B` and `1255 B`) with suggested slots `Tue 13:00-15:00` and `Tue 12:00-14:00` and complete session details. | **PASS** |
| **TC-21** | `FR-08` | Option `8` (Export Timetable & Conflict Reports) after fresh generation (`1` → `2` → `8`). | Create `output/` if needed and write `timetable_year_1..4.txt`, `all_scheduled_sessions.txt`, `unscheduled_report.txt`, and `warnings_log.txt`. | Exported all 7 UTF-8 files cleanly; verified contents match console Screens 2, 4, and 5. | **PASS** |
| **TC-22** | `HC-09` | Room blackout unavailability (`rooms.csv` column 4 non-`NONE`, e.g., `A101,Classroom,80,Mon 09:00-12:00`). | Reject blackout slot in automatic scheduling & Option 6 with `[X] HC-09 Room unavailable`. | Implemented in `Room.isAvailable()` and `Scheduler.validateHardConstraints()`, but **not triggered** by default `data/rooms.csv` (all rooms set to `NONE`). | **[PENDING MANUAL CHECK]** |
| **TC-23** | Spec §8.3 & Demo Dataset | Run against instructor-provided live demo dataset (Dec 24) and verify every requirement in original Assignment Spec Section 8.3. | All Section 8.3 and instructor dataset requirements satisfied. | Assignment Spec Section 8.3 text and instructor's Dec 24 dataset were not yet available during this test run. | **[PENDING MANUAL CHECK]** |
| **TC-24** | `NFR-03`, Platform | Compile and run full workflow on Windows 11 terminal (second team member's machine). | Clean compilation, UTF-8 text rendering, and `output\` file exports on Windows. | Verified on macOS OpenJDK 25.0.5 LTS (`java.nio.file.Paths` used for cross-platform safety); Windows execution awaits manual check by Zeynep. | **[PENDING MANUAL CHECK]** |

---

## 3. Real Sample Outputs Captured

### 3.1 Option 6 Conflict Rejection, Automatic Rollback & Valid Alternative Selection (`TC-13`)

```text
[!] Move REJECTED due to hard constraint violation(s):
[X] HC-02 Room conflict: A101 is already used by SENG101-T on Mon 09:00-12:00.
[Rollback] Original assignment preserved: SENG201-T -> Mon 12:00-15:00 in A101.

[Suggested Valid Alternatives for SENG201-T]
 1. Tue 12:00-15:00 | A101 | Recommended
 2. Wed 09:00-12:00 | A101 | Recommended
 3. Wed 10:00-13:00 | A101 | Recommended
 4. Thu 09:00-12:00 | A101 | Recommended
 5. Thu 10:00-13:00 | A101 | Recommended
 6. Thu 11:00-14:00 | A101 | Recommended
 7. Thu 12:00-15:00 | A101 | Recommended
 8. Thu 13:00-16:00 | A101 | Recommended
Select an alternative number to apply (or 0 to keep original): 1

[OK] Applied alternative: SENG201-T -> Tue 12:00-15:00 in A101.
```

### 3.2 Real Generated Artifacts Committed in `output/` (`TC-20`, `TC-21`)
- `output/timetable_year_1.txt` .. `output/timetable_year_4.txt`
- `output/all_scheduled_sessions.txt`
- `output/unscheduled_report.txt`
- `output/warnings_log.txt`
- `output/classroom_request_SENG101-L.txt`
- `output/classroom_request_SENG201-L.txt`

---

## 4. Unresolved Issues & Known Limitations (Candid Assessment)

1. **Assignment Spec Section 8.3 Not Yet Cross-Checked (`[PENDING MANUAL CHECK]`)**: The original assignment PDF/text containing Section 8.3 is missing from the repository; team members must review it before the Dec 24 live demo to confirm no extra feature or report format item was omitted.
2. **Room Blackout (`HC-09`) Not Exercised in Default `data/rooms.csv`**: All four sample rooms have `NONE` in column 4. While `DataLoader`, `Room.isAvailable()`, and `Scheduler.validateHardConstraints()` implement `HC-09`, an explicit blackout test case with custom input data should be run manually (`TC-22`).
3. **Greedy Search Without Backtracking**: Under tightly packed datasets, earlier Stage 2 assignments are not backtracked if a later session becomes blocked; the coordinator can resolve such edge cases manually using Option 6.
4. **No Interactive Override for `HC-08` Mandatory Constraints**: Option 6 strictly enforces `HC-08` fixed-time and fixed-room rules to guarantee hard-constraint integrity; changing a mandatory fixed rule requires updating `data/constraints.txt` and reloading via Option 1.
5. **Fixed Data Directory (`data/`)**: Option 1 reads from the relative `data/` folder by default; to test an instructor-provided dataset during the live demo, place those 4 files in `data/` (backing up the sample files first).

---

## AI-Use Declaration

| Tool | Used For | How We Checked the Result |
| :--- | :--- | :--- |
| Antigravity (Gemini) | Designing Checkpoint 3 manual/CLI test scenarios and structuring the verification report table. | Every `PASS` entry (`TC-01`–`TC-21`) was executed live against the compiled `code-v6` bytecode with captured terminal output; unverified items (`TC-22`–`TC-24`) are explicitly marked `[PENDING MANUAL CHECK]` with zero fabricated results. |
