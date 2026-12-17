# FinTrack Pro

A desktop personal-finance tracker built with **Java 17** and **Swing**.

## Features
- Add income and expense transactions
- Edit and delete transactions
- Filter transactions by type and search description/category
- Monthly budget with overspending warning
- Dashboard totals: income, expenses, balance
- CSV persistence (data remains after closing the app)
- Export transactions to CSV
- Monthly budget settings persist between sessions
- Basic automated self-test

## Requirements
- JDK 17 or newer

## Run (Windows / macOS / Linux)
From the project root:

```bash
javac -d out src/main/java/com/fintrack/*.java
java -cp out com.fintrack.FinTrackApp
```

Or use the included `run.sh` on macOS/Linux:

```bash
chmod +x run.sh
./run.sh
```

On Windows, run `run.bat`.

## Run the self-test
```bash
javac -d out src/main/java/com/fintrack/*.java src/test/java/com/fintrack/*.java
java -cp out com.fintrack.FinTrackSelfTest
```

## Data storage
The app stores data in `~/.fintrack-pro/transactions.csv` and the monthly budget in
`~/.fintrack-pro/settings.properties`. This keeps user data outside the source folder.

## Project structure
```text
FinTrack-Pro/
├── src/main/java/com/fintrack/
│   ├── FinTrackApp.java
│   ├── FinanceService.java
│   ├── Transaction.java
│   ├── TransactionType.java
│   └── CsvRepository.java
├── src/test/java/com/fintrack/
│   └── FinTrackSelfTest.java
├── run.sh
├── run.bat
├── .gitignore
└── README.md
```

## Notes
This is a learning/demo application, not a banking product. It does not connect to banks
or process payments.
