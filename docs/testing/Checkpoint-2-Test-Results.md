# SENG 271 – Checkpoint 2 Test Results (`code-v4`)
**Project:** Department Course Timetable Management System  
**Team:** Team 04 (Elif Şavlı & Zeynep Beyza Koca)  
**Test Environment:** macOS / Windows CLI (`javac -d out src/*.java && java -cp out Main`)  

## Functional & Constraint Verification Test Cases

| Test ID | Req / Constraint | Test Scenario & Input | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-01** | `FR-01`..`FR-04` | Select Option `1` to load `instructors.txt`, `rooms.csv`, `courses.csv`, and `constraints.txt`. | Load 5 instructors, 4 rooms, 6 valid courses, and 4 valid rules. | Loaded 5 instructors, 4 rooms, 6 courses, 4 constraints with summary output. | **PASS** |
| **TC-02** | `FR-05`, `NFR-01` | Malformed numeric value in `courses.csv` line 8 (`SENG402` theory hours = `"three"`). | Skip corrupted row, print line-number warning, and continue without crashing. | Logged warning for `courses.csv line 8: Non-numeric value` and skipped safely. | **PASS** |
| **TC-03** | `FR-05` | Undefined course code in `constraints.txt` line 5 (`SENG499`). | Ignore rule, log diagnostic warning with line number, and continue. | Logged warning for `constraints.txt line 5: Unknown courseCode 'SENG499'`. | **PASS** |
| **TC-04** | `NFR-01` | Select Option `2` before loading data, Option `4` before generating, or enter `"test"`. | Reject out-of-order commands and non-numeric input gracefully without exception crash. | Displayed informative guard messages and remained in interactive menu loop. | **PASS** |
| **TC-05** | `FR-06`, `HC-08` | Mandatory fixed rules: `SENG301-T` (`Wed 13:00-16:00`) and `SENG401-L` (`FIXED_ROOM B202`). | Lock both sessions to their specified time/room during Stage 1 prior to general placement. | `SENG301-T` placed at `Wed 13:00-16:00 (A101)`; `SENG401-L` placed in `B202`. | **PASS** |
| **TC-06** | `HC-01` | Same instructor (`I01` – Dr. Kaya) assigned to both `SENG101-T` (3h) and `SENG203-T` (3h). | Prevent simultaneous instructor booking; shift second course to non-overlapping slot. | `SENG101-T` placed `Mon 09:00-12:00`; `SENG203-T` shifted to `Tue 09:00-12:00`. | **PASS** |
| **TC-07** | `HC-03` | Same student cohort (`Year 2`) enrolled in `SENG201-T`, `SENG203-T`, and `SENG203-L`. | Ensure zero overlapping sessions for Year 2 students across Mon–Fri `09:00–17:00`. | Scheduled at `Mon 12:00-15:00`, `Tue 09:00-12:00`, and `Mon 15:00-17:00` with no clash. | **PASS** |
| **TC-08** | `HC-05`, `HC-06` | `SENG101-L` (70 students) and `SENG201-L` (55 students) require `Laboratory` (max `B202` = 50). | Reject undersized labs and classify both sessions under `NO ROOM` in Screen 5. | Both flagged under `[1] NO ROOM` with exact student count vs. capacity reason. | **PASS** |
| **TC-09** | `HC-07`, `HC-08` | `SENG305-T` fixed to `Fri 09:00-12:00`, while instructor `I04` (Dr. Sahin) is unavailable on Fridays. | Reject conflicting mandatory assignment and report under `CONSTRAINT CONFLICTS`. | Flagged under `[2] CONSTRAINT CONFLICTS` explaining `HC-08` / instructor conflict. | **PASS** |
| **TC-10** | `SC-01`..`SC-04` | `I05` (Dr. Aksoy) prefers `09:00-12:00`; `SENG203-L` has `ALLOW_LAB_BEFORE_THEORY | true`. | Place `SENG401` in morning slots, keep blocks contiguous, and honor lab-before-theory exception. | `SENG401-T` (`Mon 09:00-11:00`) & `SENG401-L` (`Tue 09:00-11:00`) placed in preferred slots; 0 warnings. | **PASS** |
| **TC-11** | `FR-09`, `FR-10` | Execute Option `3` (Year `2`) and Option `4` after timetable generation. | Render formatted Mon–Fri weekly grid for Year 2 and chronological list of all 7 scheduled sessions. | Accurate ASCII grid (`Screen 4`) and 7-row session list printed cleanly. | **PASS** |
| **TC-12** | `FR-11` | Execute Option `5` to view unscheduled sessions and soft constraint warnings. | Separate `NO ROOM` vs `CONSTRAINT CONFLICTS` and display soft constraint warning section. | Printed categorized report (`Screen 5`) with 2 `NO ROOM` and 1 `CONSTRAINT` entries. | **PASS** |
