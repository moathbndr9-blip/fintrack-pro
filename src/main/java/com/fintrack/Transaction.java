package com.fintrack;

import java.time.LocalDate;
import java.util.UUID;

public final class Transaction {
    private final String id;
    private final LocalDate date;
    private final TransactionType type;
    private final String category;
    private final String description;
    private final double amount;

    public Transaction(String id, LocalDate date, TransactionType type,
                       String category, String description, double amount) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("ID is required");
        if (date == null) throw new IllegalArgumentException("Date is required");
        if (type == null) throw new IllegalArgumentException("Type is required");
        if (category == null || category.isBlank()) throw new IllegalArgumentException("Category is required");
        if (description == null || description.isBlank()) throw new IllegalArgumentException("Description is required");
        if (!Double.isFinite(amount) || amount <= 0) throw new IllegalArgumentException("Amount must be greater than zero");
        this.id = id;
        this.date = date;
        this.type = type;
        this.category = category.trim();
        this.description = description.trim();
        this.amount = Math.round(amount * 100.0) / 100.0;
    }

    public static Transaction create(LocalDate date, TransactionType type,
                                     String category, String description, double amount) {
        return new Transaction(UUID.randomUUID().toString(), date, type, category, description, amount);
    }

    public String getId() { return id; }
    public LocalDate getDate() { return date; }
    public TransactionType getType() { return type; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public double getAmount() { return amount; }

    public Transaction withValues(LocalDate newDate, TransactionType newType,
                                  String newCategory, String newDescription, double newAmount) {
        return new Transaction(id, newDate, newType, newCategory, newDescription, newAmount);
    }
}
