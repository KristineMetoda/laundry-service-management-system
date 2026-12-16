# Laundry Service Management System

A Java Swing desktop application designed to manage laundry business operations, including customer management, laundry services, orders, payments, receipts, and daily reports. The Laundry Care interface also provides transaction history and date-range sales and revenue reporting.

## Technologies Used

- Java 17 compatibility
- Java Swing
- Visual Studio Code
- Java Collections Framework

## Project Structure

| Path | Purpose |
|---|---|
| `src/app` | Application entry point |
| `src/model` | Business entities and report models |
| `src/manager` | Business logic and record management |
| `src/view` | Graphical interface |
| `src/view/components` | Reusable Swing components |
| `src/test` | Automated and interactive tests |
| `docs` | Project documentation, diagrams and screenshots |

## Development Environment

JDK 17 or newer, a graphical desktop, and (for IDE execution) Visual Studio Code with Extension Pack for Java. No external Java libraries or database are required.

## How to Run

1. Open the project folder in Visual Studio Code.
2. Locate `src/app/Main.java`.
3. Click **Run** above the `main` method.

Alternatively, from the project root in Windows PowerShell:

```powershell
javac --release 17 -encoding UTF-8 -d bin (Get-ChildItem -Path src -Recurse -Filter *.java).FullName
if ($LASTEXITCODE -eq 0) { java -cp bin app.Main }
```

## Documentation

- [Technical documentation](docs/TECHNICAL_DOCUMENTATION.md)
- [User guide](docs/USER_GUIDE.md)
- [Implemented architecture and UML](docs/IMPLEMENTED_SYSTEM_DESIGN.md)
- [Actual application screenshots](docs/SCREENSHOT_INDEX.md)
- [System testing and bug fixing report](docs/SYSTEM_TESTING_AND_BUG_FIXING_REPORT.md)

Original project scope, architecture, UML and development reports remain in `docs` as historical references.

![Laundry Care dashboard](docs/screenshots/16-dashboard-final.png)

## Project Status

The integrated desktop application implements seven navigation modules, receipt generation and two reporting submodules. The final documentation review compiled the source and reran ten automated suites: 543 checks passed, zero failed. Interactive UIComponentTest is excluded. A Swing row sorter warning remains under future maintenance.

Records are in-memory only and disappear on exit. Payments are manually recorded; physical receipt printing has not been independently verified. See the technical documentation for limitations and proposed improvements.