package cz.rest.dao.csv;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class CsvStore {
    private final Path directory;
    private final ReentrantLock lock = new ReentrantLock();
    private final List<String> tables = List.of("category", "ingredient", "stock_delivery", "recipe",
            "recipe_ingredient", "meal_plan", "meal_plan_item", "app_user");

    public CsvStore(String directory) {
        this.directory = Path.of(directory);
        try {
            Files.createDirectories(this.directory);
            for (String table : tables) {
                if (Files.notExists(file(table))) Files.createFile(file(table));
            }
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
        if (read("app_user").isEmpty()) {
            write("app_user", List.of(row(1, "admin", "admin", "ADMIN"), row(2, "user", "user", "USER")));
        }
    }

    private Path file(String table) {
        return directory.resolve(table + ".csv");
    }

    public void lock() { lock.lock(); }
    public void unlock() { lock.unlock(); }

    public List<String[]> read(String table) {
        lock();
        try {
            return parse(Files.readString(file(table)));
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        } finally {
            unlock();
        }
    }

    public void write(String table, List<String[]> rows) {
        lock();
        try {
            StringBuilder text = new StringBuilder();
            for (String[] row : rows) {
                for (int i = 0; i < row.length; i++) {
                    if (i > 0) text.append(';');
                    text.append('"').append(row[i].replace("\"", "\"\"")).append('"');
                }
                text.append('\n');
            }
            Files.writeString(file(table), text);
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        } finally {
            unlock();
        }
    }

    // Uvozovky umožňují uložit i postup receptu obsahující středníky a nové řádky.
    private List<String[]> parse(String text) {
        List<String[]> rows = new ArrayList<>();
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < text.length(); i++) {
            char character = text.charAt(i);
            if (character == '"') {
                if (quoted && i + 1 < text.length() && text.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (character == ';' && !quoted) {
                fields.add(field.toString());
                field.setLength(0);
            } else if (character == '\n' && !quoted) {
                fields.add(field.toString());
                rows.add(fields.toArray(String[]::new));
                fields.clear();
                field.setLength(0);
            } else if (character != '\r' || quoted) {
                field.append(character);
            }
        }
        if (!fields.isEmpty() || !field.isEmpty()) {
            fields.add(field.toString());
            rows.add(fields.toArray(String[]::new));
        }
        return rows;
    }

    public int nextId(List<String[]> rows) {
        int id = 1;
        for (String[] row : rows) id = Math.max(id, Math.incrementExact(Integer.parseInt(row[0])));
        return id;
    }

    public String[] requireRow(String table, int id) {
        for (String[] row : read(table)) {
            if (Integer.parseInt(row[0]) == id) return row;
        }
        throw new IllegalArgumentException("Záznam neexistuje: " + table + " #" + id);
    }

    public void uniqueName(List<String[]> rows, String name) {
        if (name.isBlank()) throw new IllegalArgumentException("Vyplňte název.");
        for (String[] row : rows) {
            if (row[1].equals(name)) throw new IllegalArgumentException("Tento název již existuje.");
        }
    }

    public static String[] row(Object... values) {
        String[] result = new String[values.length];
        for (int i = 0; i < values.length; i++) result[i] = values[i].toString();
        return result;
    }

    public Map<String, String> snapshot() {
        Map<String, String> snapshot = new HashMap<>();
        try {
            for (String table : tables) snapshot.put(table, Files.readString(file(table)));
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
        return snapshot;
    }

    public void restore(Map<String, String> snapshot) {
        try {
            for (var entry : snapshot.entrySet()) Files.writeString(file(entry.getKey()), entry.getValue());
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }
}
