package com.fintrack;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Properties;

public final class FinanceService {
    private final CsvRepository repository;
    private final List<Transaction> transactions = new ArrayList<>();
    private final Path settingsFile;
    private double monthlyBudget;

    public FinanceService(CsvRepository repository) throws IOException {
        this(repository, Path.of(System.getProperty("user.home"), ".fintrack-pro", "settings.properties"));
    }

    public FinanceService(CsvRepository repository, Path settingsFile) throws IOException {
        this.repository = repository;
        this.settingsFile = settingsFile;
        transactions.addAll(repository.load());
        loadSettings();
    }

    public List<Transaction> getTransactions() {
        return transactions.stream()
            .sorted(Comparator.comparing(Transaction::getDate).reversed()).toList();
    }

    public void add(Transaction transaction) throws IOException {
        transactions.add(transaction);
        persist();
    }

    public void update(Transaction replacement) throws IOException {
        for (int i = 0; i < transactions.size(); i++) {
            if (transactions.get(i).getId().equals(replacement.getId())) {
                transactions.set(i, replacement);
                persist();
                return;
            }
        }
        throw new IllegalArgumentException("Transaction not found");
    }

    public void delete(String id) throws IOException {
        if (transactions.removeIf(t -> t.getId().equals(id))) persist();
    }

    public double total(TransactionType type, YearMonth month) {
        return transactions.stream()
            .filter(t -> t.getType() == type && YearMonth.from(t.getDate()).equals(month))
            .mapToDouble(Transaction::getAmount).sum();
    }

    public double balance(YearMonth month) {
        return total(TransactionType.INCOME, month) - total(TransactionType.EXPENSE, month);
    }

    public double getMonthlyBudget() { return monthlyBudget; }

    public void setMonthlyBudget(double budget) throws IOException {
        if (!Double.isFinite(budget) || budget < 0)
            throw new IllegalArgumentException("Budget cannot be negative");
        monthlyBudget = Math.round(budget * 100.0) / 100.0;
        saveSettings();
    }

    private void loadSettings() throws IOException {
        if (settingsFile == null || !Files.exists(settingsFile)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(settingsFile)) { p.load(in); }
        try {
            monthlyBudget = Double.parseDouble(p.getProperty("monthlyBudget", "0"));
            if (!Double.isFinite(monthlyBudget) || monthlyBudget < 0) monthlyBudget = 0;
        } catch (NumberFormatException ex) { monthlyBudget = 0; }
    }

    private void saveSettings() throws IOException {
        if (settingsFile == null) return;
        Path parent = settingsFile.getParent();
        if (parent != null) Files.createDirectories(parent);
        Properties p = new Properties();
        p.setProperty("monthlyBudget", Double.toString(monthlyBudget));
        try (OutputStream out = Files.newOutputStream(settingsFile)) {
            p.store(out, "FinTrack Pro settings");
        }
    }

    public List<Transaction> search(String query, TransactionType type, YearMonth month) {
        String q = query == null ? "" : query.trim().toLowerCase();
        return getTransactions().stream()
            .filter(t -> type == null || t.getType() == type)
            .filter(t -> month == null || YearMonth.from(t.getDate()).equals(month))
            .filter(t -> q.isEmpty() || t.getDescription().toLowerCase().contains(q)
                || t.getCategory().toLowerCase().contains(q))
            .toList();
    }

    private void persist() throws IOException { repository.save(transactions); }
}
