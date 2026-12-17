package com.fintrack;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

public final class FinTrackApp extends JFrame {
    private final FinanceService service;
    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"Date", "Type", "Category", "Description", "Amount (SAR)"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField search = new JTextField(16);
    private final JComboBox<String> filter = new JComboBox<>(new String[]{"All", "Income", "Expense"});
    private final JLabel income = new JLabel(), expenses = new JLabel(), balance = new JLabel();
    private final JLabel budgetStatus = new JLabel("Set a monthly budget to track spending.");

    public FinTrackApp() throws IOException {
        Path data = Path.of(System.getProperty("user.home"), ".fintrack-pro", "transactions.csv");
        service = new FinanceService(new CsvRepository(data));
        setTitle("FinTrack Pro | Personal Finance");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setSize(1050, 680);
        setLocationRelativeTo(null);
        buildUi();
        refresh();
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBorder(new EmptyBorder(20, 22, 20, 22));
        root.setBackground(new Color(245, 247, 250));
        setContentPane(root);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("FinTrack Pro");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        JLabel subtitle = new JLabel("Your money, clearly organized");
        subtitle.setForeground(new Color(100, 110, 125));
        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 3));
        heading.setOpaque(false);
        heading.add(title);
        heading.add(subtitle);
        JButton budget = new JButton("Set monthly budget");
        budget.addActionListener(e -> setBudget());
        header.add(heading, BorderLayout.WEST);
        header.add(budget, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(12, 14));
        center.setOpaque(false);
        JPanel cards = new JPanel(new GridLayout(1, 3, 12, 0));
        cards.setOpaque(false);
        cards.add(card("MONTHLY INCOME", income, new Color(20, 130, 90)));
        cards.add(card("MONTHLY EXPENSES", expenses, new Color(190, 75, 75)));
        cards.add(card("MONTHLY BALANCE", balance, new Color(55, 95, 175)));
        center.add(cards, BorderLayout.NORTH);

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        tools.setOpaque(false);
        JButton searchButton = new JButton("Search");
        JButton clear = new JButton("Clear");
        searchButton.addActionListener(e -> refresh());
        clear.addActionListener(e -> { search.setText(""); filter.setSelectedIndex(0); refresh(); });
        filter.addActionListener(e -> refresh());
        tools.add(new JLabel("Search:"));
        tools.add(search);
        tools.add(filter);
        tools.add(searchButton);
        tools.add(clear);

        table.setRowHeight(30);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(table);
        JPanel listing = new JPanel(new BorderLayout(0, 8));
        listing.setOpaque(false);
        listing.add(tools, BorderLayout.NORTH);
        listing.add(scroll, BorderLayout.CENTER);
        center.add(listing, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(budgetStatus, BorderLayout.WEST);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton add = new JButton("Add");
        JButton edit = new JButton("Edit");
        JButton delete = new JButton("Delete");
        JButton export = new JButton("Export CSV");
        add.addActionListener(e -> editDialog(null));
        edit.addActionListener(e -> editSelected());
        delete.addActionListener(e -> deleteSelected());
        export.addActionListener(e -> exportCsv());
        actions.add(add); actions.add(edit); actions.add(delete); actions.add(export);
        bottom.add(actions, BorderLayout.EAST);
        center.add(bottom, BorderLayout.SOUTH);
        root.add(center, BorderLayout.CENTER);
    }

    private JPanel card(String caption, JLabel value, Color color) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 8));
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(225, 229, 235)),
            new EmptyBorder(14, 16, 14, 16)));
        p.setBackground(Color.WHITE);
        JLabel label = new JLabel(caption);
        label.setForeground(new Color(105, 115, 130));
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        value.setFont(new Font("SansSerif", Font.BOLD, 22));
        value.setForeground(color);
        p.add(label); p.add(value);
        return p;
    }

    private void refresh() {
        YearMonth month = YearMonth.now();
        income.setText(money(service.total(TransactionType.INCOME, month)));
        expenses.setText(money(service.total(TransactionType.EXPENSE, month)));
        balance.setText(money(service.balance(month)));
        double budget = service.getMonthlyBudget();
        if (budget > 0) {
            double remaining = budget - service.total(TransactionType.EXPENSE, month);
            budgetStatus.setText(remaining >= 0 ? "Budget remaining: " + money(remaining)
                : "Budget exceeded by: " + money(-remaining));
            budgetStatus.setForeground(remaining >= 0 ? new Color(20, 130, 90) : new Color(190, 75, 75));
        } else {
            budgetStatus.setText("Set a monthly budget to track spending.");
            budgetStatus.setForeground(new Color(95, 105, 120));
        }

        TransactionType selected = switch (filter.getSelectedIndex()) {
            case 1 -> TransactionType.INCOME;
            case 2 -> TransactionType.EXPENSE;
            default -> null;
        };
        List<Transaction> rows = service.search(search.getText(), selected, null);
        model.setRowCount(0);
        for (Transaction t : rows) {
            model.addRow(new Object[]{t.getDate(), t.getType(), t.getCategory(),
                t.getDescription(), String.format("%.2f", t.getAmount())});
        }
        table.putClientProperty("ids", rows.stream().map(Transaction::getId).toArray(String[]::new));
    }

    private void editDialog(Transaction old) {
        JTextField date = new JTextField(old == null ? LocalDate.now().toString() : old.getDate().toString());
        JComboBox<TransactionType> type = new JComboBox<>(TransactionType.values());
        JTextField category = new JTextField(old == null ? "" : old.getCategory());
        JTextField description = new JTextField(old == null ? "" : old.getDescription());
        JTextField amount = new JTextField(old == null ? "" : Double.toString(old.getAmount()));
        if (old != null) type.setSelectedItem(old.getType());
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Date (YYYY-MM-DD):")); form.add(date);
        form.add(new JLabel("Type:")); form.add(type);
        form.add(new JLabel("Category:")); form.add(category);
        form.add(new JLabel("Description:")); form.add(description);
        form.add(new JLabel("Amount (SAR):")); form.add(amount);
        int choice = JOptionPane.showConfirmDialog(this, form,
            old == null ? "Add transaction" : "Edit transaction", JOptionPane.OK_CANCEL_OPTION);
        if (choice != JOptionPane.OK_OPTION) return;
        try {
            Transaction t = old == null
                ? Transaction.create(LocalDate.parse(date.getText().trim()),
                    (TransactionType) type.getSelectedItem(), category.getText(),
                    description.getText(), Double.parseDouble(amount.getText().trim()))
                : old.withValues(LocalDate.parse(date.getText().trim()),
                    (TransactionType) type.getSelectedItem(), category.getText(),
                    description.getText(), Double.parseDouble(amount.getText().trim()));
            if (old == null) service.add(t); else service.update(t);
            refresh();
        } catch (Exception ex) {
            error("Check the date, category, description and positive amount.");
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { info("Select a transaction first."); return; }
        String[] ids = (String[]) table.getClientProperty("ids");
        service.getTransactions().stream().filter(t -> t.getId().equals(ids[row]))
            .findFirst().ifPresent(t -> editDialog(t));
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { info("Select a transaction first."); return; }
        if (JOptionPane.showConfirmDialog(this, "Delete selected transaction?",
            "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        String[] ids = (String[]) table.getClientProperty("ids");
        try { service.delete(ids[row]); refresh(); }
        catch (IOException ex) { error("Could not delete transaction: " + ex.getMessage()); }
    }

    private void setBudget() {
        String value = JOptionPane.showInputDialog(this, "Monthly budget in SAR:",
            Double.toString(service.getMonthlyBudget()));
        if (value == null) return;
        try { service.setMonthlyBudget(Double.parseDouble(value.trim())); refresh(); }
        catch (Exception ex) { error("Enter a valid budget amount (zero or greater)."); }
    }

    private void exportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("fintrack-export.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            new CsvRepository(chooser.getSelectedFile().toPath()).save(service.getTransactions());
            info("CSV export completed.");
        } catch (IOException ex) { error("Could not export: " + ex.getMessage()); }
    }

    private String money(double amount) { return String.format("SAR %,.2f", amount); }
    private void info(String message) {
        JOptionPane.showMessageDialog(this, message, "FinTrack Pro", JOptionPane.INFORMATION_MESSAGE);
    }
    private void error(String message) {
        JOptionPane.showMessageDialog(this, message, "FinTrack Pro", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { new FinTrackApp().setVisible(true); }
            catch (IOException ex) {
                JOptionPane.showMessageDialog(null, "Could not load data: " + ex.getMessage());
            }
        });
    }
}
