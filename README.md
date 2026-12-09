# Personal Expense Tracker (1BCS302 – Java Micro-Project)

A console-based, object-oriented **Personal Expense Tracker** built in Java that demonstrates practical implementation of all five modules of the **1BCS302** Java syllabus.

## Features

- **Expense Management**: Add, view, search (by ID or category), update, and delete expenses across three types (`FixedExpense`, `VariableExpense`, and `SpecializedFixedExpense`).
- **Monthly Budget Tracking & Alerts**: Set monthly budgets (Jan–Dec) stored in primitive arrays, calculate remaining budget & utilization percentage, and receive `BudgetStatus` alerts:
  - `WITHIN`: Spending is `< 80%` of the monthly budget.
  - `NEAR`: Spending is `>= 80%` and `<= 100%` of the monthly budget.
  - `EXCEEDED`: Spending is `> 100%` of the monthly budget.
- **Reporting & Financial Insights**: Uses the `Reporting` interface (default, static, and private helper methods) and the `ExpenseReport.SummarySection` inner class to display total, monthly, category-wise, highest, lowest, average, and fixed-vs-variable insights in **INR**.
- **Multithreaded Reports**: Runs concurrent worker threads (`MonthlySummaryThread` and `CategorySummaryThread`) with thread priority, state inspection, `isAlive()`, and `join()`.
- **File-Based Persistence**: Automatically saves and loads expense records (`data/expenses.txt`) and monthly budgets (`data/budgets.txt`) between sessions.
- **Syllabus Concepts Demonstration**: Built-in Menu Option **12** demonstrates polymorphism, recursion, interface methods, exception chaining, controlled uncaught exceptions, enums, and wrapper boxing/unboxing.

## Project Structure

```text
PersonalExpenseTracker/
├── data/                       # Persistent storage (expenses.txt, budgets.txt)
├── bin/                        # Compiled .class files
└── src/
    ├── app/
    │   ├── Main.java           # Application entry point
    │   ├── MenuManager.java    # Interactive 13-option console UI
    │   └── TestRunner.java     # Automated 20-scenario verification suite
    ├── model/
    │   ├── Expense.java
    │   ├── FixedExpense.java
    │   ├── VariableExpense.java
    │   ├── SpecializedFixedExpense.java
    │   └── BudgetStatus.java
    ├── service/
    │   ├── ExpenseService.java
    │   ├── BudgetService.java
    │   ├── ReportService.java
    │   ├── ExpenseThread.java
    │   └── ConceptDemoService.java
    ├── report/
    │   ├── Reporting.java
    │   └── ExpenseReport.java
    └── exceptions/
        ├── InvalidExpenseException.java
        └── InvalidCategoryException.java
```

## Getting Started from Scratch (New System Setup)

Follow these steps to set up and run the project on any new Windows, macOS, or Linux machine.

### 1. Prerequisites: Install Java (JDK 11 or Newer)

This project requires **Java Development Kit (JDK) 11 or higher** (tested on **OpenJDK 21**) because it uses `private` interface methods (Java 9+) and `java.time.LocalDate`. No external libraries or build tools (Maven/Gradle) are required.

First, check if Java and the Java compiler are already installed:

```bash
java -version
javac -version
```

If both commands print a version (11 or higher), skip to **Step 2**. Otherwise, install a JDK:

- **Windows (via Winget)**:
  ```powershell
  winget install Microsoft.OpenJDK.21 --accept-package-agreements --accept-source-agreements
  ```
  *(Restart your terminal after installation so `java` and `javac` are added to `PATH`.)*
- **macOS (via Homebrew)**:
  ```bash
  brew install openjdk@21
  ```
- **Ubuntu / Debian Linux**:
  ```bash
  sudo apt update
  sudo apt install -y openjdk-21-jdk
  ```

### 2. Get the Project Files

Clone the repository (or extract the project zip) and navigate into the `PersonalExpenseTracker` directory:

```bash
git clone <repository-url>
cd minijava1/PersonalExpenseTracker
```

*(If you already have the folder locally, simply open a terminal inside `PersonalExpenseTracker`.)*

### 3. Compile and Run the Application

Always run commands from inside the **`PersonalExpenseTracker`** directory so that `data/expenses.txt` and `data/budgets.txt` are resolved in the expected folder.

#### Option A: Windows (PowerShell)
```powershell
New-Item -ItemType Directory -Force -Path bin | Out-Null
$files = Get-ChildItem -Path src -Filter *.java -Recurse | ForEach-Object { $_.FullName }
javac -d bin $files
java -cp bin app.Main
```

#### Option B: Windows (Command Prompt / `cmd.exe`)
```bat
if not exist bin mkdir bin
dir /s /B src\*.java > sources.txt
javac -d bin @sources.txt
del sources.txt
java -cp bin app.Main
```

#### Option C: Linux / macOS (Bash / Zsh)
```bash
mkdir -p bin
javac -d bin $(find src -name "*.java")
java -cp bin app.Main
```

### 4. Run the Automated Test Suite (20 Scenarios)

After compiling into `bin/`, run the built-in verification suite:

```bash
java -cp bin app.TestRunner
```

Expected output ends with:
```text
=== TEST SUMMARY: 20 PASSED, 0 FAILED ===
```

### 5. Data Persistence & Resetting Data

- Expense records are automatically saved to `PersonalExpenseTracker/data/expenses.txt` and monthly budgets to `PersonalExpenseTracker/data/budgets.txt`.
- To start with a clean slate on any system, delete the files inside `PersonalExpenseTracker/data/` before launching `app.Main`.

### 6. Troubleshooting

- **`javac` is not recognized / command not found**: Ensure a JDK (not just a JRE) is installed and its `bin` folder is in your system `PATH` (or invoke `javac` using its full path, e.g., `"C:\Program Files\Microsoft\jdk-21...\bin\javac.exe"`).
- **`UnsupportedClassVersionError`**: You compiled with a newer JDK and are running with an older `java` runtime. Delete `bin/` and recompile, or ensure `java -version` and `javac -version` match.
- **Data not loading**: Verify you are running `java -cp bin app.Main` from inside the `PersonalExpenseTracker` folder, not from `src/` or the parent repository root.

## Documentation

- [JAVA_CONCEPT_MAPPING.md](JAVA_CONCEPT_MAPPING.md) – Full mapping of 1BCS302 Modules 1–5 to source files and methods.
- [PROJECT_REPORT.md](PROJECT_REPORT.md) – Complete university project report, test results, sample console execution, and presentation outline.
