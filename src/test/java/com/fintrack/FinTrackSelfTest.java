package com.fintrack;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;

public final class FinTrackSelfTest {
    private static int passed;

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("fintrack-test-");
        Path csv = dir.resolve("transactions.csv");
        Path settings = dir.resolve("settings.properties");
        YearMonth december = YearMonth.of(2026, 12);

        FinanceService service = new FinanceService(new CsvRepository(csv), settings);
        Transaction salary = Transaction.create(LocalDate.of(2026, 12, 1),
            TransactionType.INCOME, "Salary", "December salary", 5000.00);
        Transaction lunch = Transaction.create(LocalDate.of(2026, 12, 2),
            TransactionType.EXPENSE, "Food, Drinks", "Lunch with \\"the team\\"", 45.50);
        Transaction rent = Transaction.create(LocalDate.of(2026, 11, 28),
            TransactionType.EXPENSE, "Housing", "November rent", 1200.00);

        service.add(salary);
        service.add(lunch);
        service.add(rent);

        check("monthly income", close(service.total(TransactionType.INCOME, december), 5000.00));
        check("monthly expenses", close(service.total(TransactionType.EXPENSE, december), 45.50));
        check("monthly balance", close(service.balance(december), 4954.50));
        check("month filter", service.search("", null, december).size() == 2);
        check("category search", service.search("food", null, null).size() == 1);
        check("type filter", service.search("", TransactionType.INCOME, null).size() == 1);

        service.setMonthlyBudget(1000.00);
        FinanceService loaded = new FinanceService(new CsvRepository(csv), settings);
        check("transaction persistence", loaded.getTransactions().size() == 3);
        check("budget persistence", close(loaded.getMonthlyBudget(), 1000.00));

        Transaction restoredLunch = loaded.getTransactions().stream()
            .filter(t -> t.getId().equals(lunch.getId())).findFirst().orElseThrow();
        check("CSV preserves commas and quotes",
            restoredLunch.getCategory().equals("Food, Drinks")
                && restoredLunch.getDescription().equals("Lunch with \\"the team\\""));

        Transaction revisedLunch = restoredLunch.withValues(
            restoredLunch.getDate(), restoredLunch.getType(),
            restoredLunch.getCategory(), "Team lunch", 60.00);
        loaded.update(revisedLunch);
        check("update transaction",
            close(loaded.total(TransactionType.EXPENSE, december), 60.00));

        loaded.delete(rent.getId());
        check("delete transaction", loaded.getTransactions().size() == 2);

        boolean rejectedZero = false;
        try {
            Transaction.create(LocalDate.now(), TransactionType.EXPENSE,
                "Test", "Zero amount", 0.0);
        } catch (IllegalArgumentException expected) {
            rejectedZero = true;
        }
        check("reject zero amount", rejectedZero);

        boolean rejectedNegativeBudget = false;
        try {
            loaded.setMonthlyBudget(-1.0);
        } catch (IllegalArgumentException expected) {
            rejectedNegativeBudget = true;
        }
        check("reject negative budget", rejectedNegativeBudget);

        System.out.println("All " + passed + " FinTrack Pro checks passed.");
    }

    private static boolean close(double actual, double expected) {
        return Math.abs(actual - expected) < 0.000001;
    }

    private static void check(String name, boolean condition) {
        if (!condition) throw new AssertionError("FAILED: " + name);
        passed++;
        System.out.println("PASS: " + name);
    }
}
