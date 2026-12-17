package com.fintrack;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class CsvRepository {
    private final Path file;

    public CsvRepository(Path file) { this.file = file; }

    public List<Transaction> load() throws IOException {
        List<Transaction> result = new ArrayList<>();
        if (!Files.exists(file)) return result;
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).isBlank()) continue;
            List<String> v = parseLine(lines.get(i));
            if (v.size() != 6) continue;
            try {
                result.add(new Transaction(v.get(0), LocalDate.parse(v.get(1)),
                    TransactionType.valueOf(v.get(2)), v.get(3), v.get(4),
                    Double.parseDouble(v.get(5))));
            } catch (RuntimeException ignored) { }
        }
        return result;
    }

    public void save(List<Transaction> transactions) throws IOException {
        Path parent = file.getParent();
        if (parent != null) Files.createDirectories(parent);
        List<String> lines = new ArrayList<>();
        lines.add("id,date,type,category,description,amount");
        for (Transaction t : transactions) {
            lines.add(csv(t.getId()) + "," + csv(t.getDate().toString()) + ","
                + csv(t.getType().name()) + "," + csv(t.getCategory()) + ","
                + csv(t.getDescription()) + "," + t.getAmount());
        }
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.write(temp, lines, StandardCharsets.UTF_8,
            StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        try {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private static List<String> parseLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"'); i++;
                } else quoted = !quoted;
            } else if (c == ',' && !quoted) {
                values.add(current.toString()); current.setLength(0);
            } else current.append(c);
        }
        values.add(current.toString());
        return values;
    }
}
