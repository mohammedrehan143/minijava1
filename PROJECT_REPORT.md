# Personal Expense Tracker (1BCS302) – Project Report, Test Results & Presentation Outline

## 1. Project Report

### 1.1 Abstract
The **Personal Expense Tracker** is a console-based Java application developed for the **1BCS302** Java micro-project. It enables users to record, search, update, delete, and analyze personal expenses in **INR**, manage monthly budgets with automated threshold alerts, generate structured financial reports, and execute concurrent summary calculations using multithreading. Every concept across all five modules of the 1BCS302 syllabus is integrated into working application logic.

### 1.2 Objectives
- Provide a clean, crash-resistant, menu-driven console interface with 13 interactive options.
- Model real-world expense categories (`FixedExpense`, `VariableExpense`, `SpecializedFixedExpense`) using an abstract `Expense` hierarchy and runtime polymorphism.
- Track monthly budgets and expenditures using primitive arrays (`double[12]`) and evaluate `BudgetStatus` (`WITHIN`, `NEAR`, `EXCEEDED`).
- Persist expense records and budgets across restarts using file-based storage (`data/expenses.txt` and `data/budgets.txt`).
- Demonstrate checked/unchecked custom exceptions, exception chaining, nested `try-catch-finally`, controlled uncaught exceptions, recursive counting, inner classes, interface default/static/private methods, wrapper boxing/unboxing, and multithreading.

### 1.3 System Architecture
The application follows a 5-package layered architecture under `PersonalExpenseTracker/src/`:
- **`app`**: `Main.java` (entry point), `MenuManager.java` (13-option console UI and input validation), `TestRunner.java` (automated 20-scenario test suite).
- **`model`**: `Expense.java` (abstract base), `FixedExpense.java`, `VariableExpense.java`, `SpecializedFixedExpense.java`, `BudgetStatus.java` (enum).
- **`service`**: `ExpenseService.java` (CRUD, overloaded search/totals, recursion, persistence), `BudgetService.java` (12-month arrays, budget comparison), `ReportService.java` (report coordination & insights), `ExpenseThread.java` (worker threads), `ConceptDemoService.java` (syllabus demo runner).
- **`report`**: `Reporting.java` (interface with abstract, default, static, and private helper methods), `ExpenseReport.java` (implements `Reporting` with inner class `SummarySection`).
- **`exceptions`**: `InvalidExpenseException.java` (checked), `InvalidCategoryException.java` (unchecked).

### 1.4 Budget Threshold Definition
The `NEAR` threshold in `BudgetService.NEAR_THRESHOLD_RATIO` is defined as **80% (`0.80`)**:
- **`WITHIN`**: `spent / budget < 0.80` — Spending is safely within budget.
- **`NEAR`**: `0.80 <= spent / budget <= 1.00` — Spending is approaching the budget limit.
- **`EXCEEDED`**: `spent / budget > 1.00` — Spending has crossed the monthly budget.

---

## 2. Test Cases and Test Results

Executed via `app.TestRunner` on OpenJDK 21 (`21.0.13.1`):

| # | Test Scenario | Expected Outcome | Observed Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| 1 | Adding valid expenses (`Fixed`, `Variable`, `SpecializedFixed`) | 3 records added with auto-incremented IDs | 3 records added | PASS |
| 2 | Adding a negative expense (`-100.0`) | Throws checked `InvalidExpenseException` | Caught `InvalidExpenseException` | PASS |
| 3 | Entering an invalid category (`"Spaceship"`) | Throws unchecked `InvalidCategoryException` | Caught `InvalidCategoryException` | PASS |
| 4 | Searching for an existing expense (ID & Category) | Returns matching `Expense` / list | Found `"Hostel Rent"` and 1 `"Food"` record | PASS |
| 5 | Searching for a nonexistent expense | Returns `null` / empty list | Returned `null` and empty list | PASS |
| 6 | Updating an expense | Fields updated and validated | Amount updated to `8500.0` | PASS |
| 7 | Deleting an expense | Record removed from list | Size reduced from 3 to 2 | PASS |
| 8 | Monthly budget within limit (`10375 / 20000`) | `BudgetStatus.WITHIN` | `WITHIN` | PASS |
| 9 | Monthly budget approaching limit (`10375 / 12000`) | `BudgetStatus.NEAR` | `NEAR` | PASS |
| 10 | Monthly budget exceeded (`10375 / 10000`) | `BudgetStatus.EXCEEDED` | `EXCEEDED` | PASS |
| 11 | Empty expense records | Total `0.0`, highest/lowest `null` | Verified empty state safely | PASS |
| 12 | Invalid numeric input parsing | `InvalidExpenseException` with `NumberFormatException` cause | Caught chained `NumberFormatException` | PASS |
| 13 | Exception chaining (`parseDate("invalid-date")`) | `InvalidExpenseException` with non-null `getCause()` | Root cause preserved | PASS |
| 14 | Recursive record counting | Total `3`, `"Housing"` count `1` | Returned `3` and `1` | PASS |
| 15 | Runtime polymorphism | `Expense` ref computes `1600.0` (`1500 + 100` late fee) | Returned `1600.0` (`SpecializedFixed`) | PASS |
| 16 | Interface methods (`default`, `static`, `private`) | `calculatePercentage(50, 200) == 25.0`, formatted header | Verified all interface helpers | PASS |
| 17 | Multithreaded report execution | Both threads compute monthly & category summaries | Non-empty outputs generated | PASS |
| 18 | Thread joining and state inspection | `NEW` -> `RUNNABLE` -> `TERMINATED`, `isAlive` false after `join()` | Verified lifecycle states | PASS |
| 19 | Boxing and unboxing | `Double` autoboxed/unboxed arithmetic `500 + 250 == 750.0` | Verified `750.0` | PASS |
| 20 | Data persistence after restart | Fresh services reload 3 expenses & budget `10000.0` | Reloaded 3 expenses & `10000.0` | PASS |
| + | Controlled uncaught exception | Isolated thread `ArithmeticException` caught by `UncaughtExceptionHandler` | Captured without crashing main app | PASS |

**Summary:** `20 PASSED, 0 FAILED` (plus controlled uncaught exception verification).

---

## 3. Sample Console Execution

Excerpt from running `java -cp bin app.Main`:

```text
Loaded 0 expense record(s) from storage.

========================================================================
               PERSONAL EXPENSE TRACKER (1BCS302) - MAIN MENU
========================================================================
  1.  Add Expense
  2.  View All Expenses
  ...
  11. Run Multithreaded Reports
  12. Java Concepts Demonstration
  13. Exit
========================================================================
Enter your choice (1-13): 8
Enter Month (1-12): 12
Enter Budget Amount (INR): 15000
Success: Budget for DECEMBER set to INR 15,000.00.

Enter your choice (1-13): 1
Title: Electricity Bill
Amount (INR): 2200
Category: Utilities
Date (YYYY-MM-DD, press Enter for today): 2026-12-08
Description: BESCOM
Type code (F/V/S): S
Vendor / Institution Name: BESCOM
Late Fee (INR, 0 if none): 100
Is this essential? (true/false): true
Success: Expense added with ID 3.
BUDGET ALERT [DECEMBER]: Spending is approaching the budget limit (80% - 100%).

Enter your choice (1-13): 11
--- Multithreaded Report Execution ---
Before start() -> MonthlySummaryThread: state=NEW, isAlive=false, priority=10
Before start() -> CategorySummaryThread: state=NEW, isAlive=false, priority=5
After start()  -> MonthlySummaryThread: state=RUNNABLE, isAlive=true
After start()  -> CategorySummaryThread: state=RUNNABLE, isAlive=true
After join()   -> MonthlySummaryThread: state=TERMINATED, isAlive=false
After join()   -> CategorySummaryThread: state=TERMINATED, isAlive=false

--- Combined Thread Outputs ---
[MonthlySummaryThread | Priority: 10] Monthly Expense Summary:
  DECEMBER   : Spent INR 12,560.00 | Budget INR 15,000.00
[CategorySummaryThread | Priority: 5] Category-wise Expense Summary:
  Food            : INR 1,260.00
  Utilities       : INR 2,300.00
  Housing         : INR 9,000.00
```

---

## 4. Presentation Outline (10 Slides)

1. **Title Slide**: Personal Expense Tracker (1BCS302 Java Micro-Project) – Problem Statement & Objectives.
2. **System Architecture**: 5-Package Design (`app`, `model`, `service`, `report`, `exceptions`) & Separation of Concerns.
3. **Module 1 – Java Fundamentals**: `double[12]` Budget & Expense Arrays, Loops, Operators, Type Casting, Input Validation.
4. **Module 2 – Classes & Objects**: `Expense` Encapsulation, Overloaded Constructors/Search/Totals, Static Counters, Recursion, `SummarySection` Inner Class.
5. **Module 3 – Inheritance & Polymorphism**: `Expense` -> `FixedExpense` / `VariableExpense` -> `SpecializedFixedExpense` & Runtime Dispatch (`calculateEffectiveAmount()`).
6. **Module 4 – Packages, Interfaces & Exceptions**: `Reporting` Interface (`default`, `static`, `private`), Checked vs Unchecked Custom Exceptions, Chaining, Nested `try-catch-finally`, Controlled Uncaught Exception.
7. **Module 5 – Multithreading & Advanced Java**: `ExpenseThread` (`MonthlySummaryThread` & `CategorySummaryThread`), Priority, `getState()`, `isAlive()`, `join()`, `BudgetStatus` Enum, Wrapper Boxing/Unboxing.
8. **Data Persistence & UI**: File-based storage (`expenses.txt`, `budgets.txt`), INR formatting, Confirmation prompts.
9. **Testing & Verification**: 20/20 Automated Test Cases Passing + Live Console Demo (Menu Options 1–12).
10. **Conclusion & Future Scope**: Summary of Learnings & Possible Extensions (CSV/PDF export, GUI/JavaFX, SQLite).
