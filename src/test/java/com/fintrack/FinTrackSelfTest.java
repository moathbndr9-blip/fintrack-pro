package com.fintrack;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;

public final class FinTrackSelfTest {
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("fintrack-test");
        Path csv = dir.resolve("transactions.csv");
        Path settings = dir.resolve("settings.properties");
        FinanceService service = new FinanceService(new CsvRepository(csv), settings);

        service.add(Transaction.create(LocalDate.of(2026, 12, 1),
            TransactionType.INCOME, "Salary", "December salary", 5000));
        service.add(Transaction.create(LocalDate.of(2026, 12, 2),
            TransactionType.EXPENSE, "Food", "Groceries", 250));

        YearMonth month = YearMonth.of(2026, 12);
        check(service.total(TransactionType.INCOME, month) == 5000, "income total");
        check(service.total(TransactionType.EXPENSE, month) == 250, "expense total");
        check(service.balance(month) == 4750, "balance");

        service.setMonthlyBudget(1200);
        FinanceService loaded = new FinanceService(new CsvRepository(csv), settings);
        check(loaded.getTransactions().size() == 2, "transaction persistence");
        check(loaded.getMonthlyBudget() == 1200, "budget persistence");

        Transaction salary = loaded.getTransactions().stream()
            .filter(t -> t.getType() == TransactionType.INCOME).findFirst().orElseThrow();
        loaded.delete(salary.getId());
        check(loaded.getTransactions().size() == 1, "delete transaction");

        System.out.println("PASS: all FinTrack Pro self-tests passed.");
    }

    private static void check(boolean condition, String name) {
        if (!condition) throw new AssertionError("Failed: " + name);
    }
}
