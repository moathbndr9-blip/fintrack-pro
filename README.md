# FinTrack Pro

A desktop personal-finance tracker built with **Java 17** and **Swing**.

## Features

- Record income and expenses with a date, category, description, and amount
- Edit and delete transactions
- Search by category or description
- Filter transactions by type
- View monthly income, expenses, and net balance
- Set a monthly spending budget and see remaining or exceeded budget
- Persist transactions and budget settings between sessions
- Export transactions to a CSV file
- Validate transaction dates and positive amounts

## Requirements

- JDK 17 or newer
- Windows, macOS, or Linux with a graphical desktop environment

## Run the application

### macOS / Linux

```bash
chmod +x run.sh
./run.sh
```

### Windows

Double-click `run.bat` or run it from Command Prompt.

## Build an executable JAR

### macOS / Linux

```bash
chmod +x build.sh
./build.sh
java -jar build/fintrack-pro.jar
```

### Windows

Run `build.bat`, then launch `build\fintrack-pro.jar` with Java 17 or newer.

## Run automated tests

### macOS / Linux

```bash
chmod +x test.sh
./test.sh
```

### Windows

Run `test.bat` from Command Prompt.

The self-test checks monthly totals, balance calculation, search and filters, CSV persistence (including commas and quotes), budget persistence, transaction updates/deletion, and invalid values.

## Data storage

The application stores data locally in:

- `~/.fintrack-pro/transactions.csv` — transactions
- `~/.fintrack-pro/settings.properties` — monthly budget

The data folder is outside the source repository, so rebuilding or updating the app does not overwrite personal records.

## Project structure

```text
FinTrack-Pro/
├── .github/workflows/ci.yml
├── src/
│   ├── main/java/com/fintrack/
│   │   ├── FinTrackApp.java
│   │   ├── FinanceService.java
│   │   ├── Transaction.java
│   │   ├── TransactionType.java
│   │   └── CsvRepository.java
│   └── test/java/com/fintrack/
│       └── FinTrackSelfTest.java
├── run.sh
├── run.bat
├── build.sh
├── build.bat
├── test.sh
├── test.bat
├── .gitignore
└── README.md
```

## Continuous integration

GitHub Actions runs the self-tests, builds the executable JAR, and uploads it as a workflow artifact on pushes and pull requests to `main`.

## Limitations

This is a local learning/demo application. It does not connect to banks, process payments, or encrypt the local CSV data. It currently uses CSV files rather than a relational database.
