package ua.chernihiv.lab3;

import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Пункт 1.3.3: виконання команд ІЗ захистом від SQL Injection.
 * Формат команди: insert team(id='4', name='Логіка', city='Суми', championship_id='2')
 * Назва таблиці та полів перевіряються за білим списком, а значення
 * передаються в базу лише як параметри PreparedStatement.
 */
@Service
public class SafeCommandService {

    // команда, таблиця, параметри в дужках
    private static final Pattern COMMAND = Pattern.compile(
            "^\\s*(insert|read|update|delete)\\s+(\\w+)\\s*\\((.*)\\)\\s*;?\\s*$",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    // пара поле='значення' (підтримуються лапки ' та ’)
    private static final Pattern PAIR = Pattern.compile(
            "\\s*(\\w+)\\s*=\\s*['‘’]([^'‘’]*)['‘’]\\s*(,|$)");

    // Білий список таблиць і полів: поле -> тип (true = число)
    private static final Map<String, Map<String, Boolean>> TABLES = new LinkedHashMap<>();

    static {
        Map<String, Boolean> championship = new LinkedHashMap<>();
        championship.put("id", true);
        championship.put("name", false);
        championship.put("season", true);
        championship.put("city", false);
        TABLES.put("championship", championship);

        Map<String, Boolean> team = new LinkedHashMap<>();
        team.put("id", true);
        team.put("name", false);
        team.put("city", false);
        team.put("championship_id", true);
        TABLES.put("team", team);

        Map<String, Boolean> participant = new LinkedHashMap<>();
        participant.put("id", true);
        participant.put("first_name", false);
        participant.put("last_name", false);
        participant.put("role", false);
        participant.put("team_id", true);
        TABLES.put("participant", participant);
    }

    private final Database database;

    public SafeCommandService(Database database) {
        this.database = database;
    }

    public String execute(String command) {
        try {
            Matcher m = COMMAND.matcher(command);
            if (!m.matches()) {
                throw new IllegalArgumentException(
                        "Невідома команда. Формат: insert|read|update|delete таблиця(поле='значення', ...)");
            }
            String action = m.group(1).toLowerCase();
            String table = m.group(2).toLowerCase();
            Map<String, Boolean> columns = TABLES.get(table);
            if (columns == null) {
                throw new IllegalArgumentException("Невідома таблиця: " + table
                        + ". Доступні: " + TABLES.keySet());
            }
            Map<String, Object> values = parseValues(m.group(3), columns);

            return switch (action) {
                case "insert" -> insert(table, values);
                case "read" -> read(table, values);
                case "update" -> update(table, values);
                case "delete" -> delete(table, values);
                default -> throw new IllegalArgumentException("Невідома команда: " + action);
            };
        } catch (IllegalArgumentException e) {
            return ResultRenderer.error("Помилка команди: " + e.getMessage());
        } catch (SQLException e) {
            return ResultRenderer.error("Помилка SQL: " + e.getMessage());
        }
    }

    // Розбір рядка id='1', name='Taras' у пари поле -> значення з перевіркою полів і типів
    private Map<String, Object> parseValues(String args, Map<String, Boolean> columns) {
        Map<String, Object> values = new LinkedHashMap<>();
        if (args.isBlank()) {
            return values;
        }
        Matcher pair = PAIR.matcher(args);
        int pos = 0;
        while (pos < args.length()) {
            pair.region(pos, args.length());
            if (!pair.lookingAt()) {
                throw new IllegalArgumentException("Некоректні параметри: " + args.substring(pos).trim());
            }
            String column = pair.group(1).toLowerCase();
            String value = pair.group(2);
            if (!columns.containsKey(column)) {
                throw new IllegalArgumentException("Невідоме поле: " + column
                        + ". Доступні: " + columns.keySet());
            }
            if (columns.get(column)) {
                try {
                    values.put(column, Integer.parseInt(value.trim()));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Поле " + column + " має бути числом, отримано: " + value);
                }
            } else {
                values.put(column, value);
            }
            pos = pair.end();
            if (pair.group(3).isEmpty()) {
                break;
            }
        }
        return values;
    }

    private String insert(String table, Map<String, Object> values) throws SQLException {
        requireId(values);
        String cols = String.join(", ", values.keySet());
        String marks = String.join(", ", values.keySet().stream().map(k -> "?").toList());
        String sql = "INSERT INTO " + table + " (" + cols + ") VALUES (" + marks + ")";
        int count = executeUpdate(sql, new ArrayList<>(values.values()));
        return ResultRenderer.message("Додано записів: " + count);
    }

    private String read(String table, Map<String, Object> values) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM " + table);
        if (!values.isEmpty()) {
            List<String> conditions = values.keySet().stream().map(k -> k + " = ?").toList();
            sql.append(" WHERE ").append(String.join(" AND ", conditions));
        }
        sql.append(" ORDER BY id");
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            setParams(ps, new ArrayList<>(values.values()));
            return ResultRenderer.table(ps.executeQuery());
        }
    }

    private String update(String table, Map<String, Object> values) throws SQLException {
        Object id = requireId(values);
        Map<String, Object> changes = new LinkedHashMap<>(values);
        changes.remove("id");
        if (changes.isEmpty()) {
            throw new IllegalArgumentException("Вкажіть хоча б одне поле для зміни, крім id");
        }
        List<String> sets = changes.keySet().stream().map(k -> k + " = ?").toList();
        String sql = "UPDATE " + table + " SET " + String.join(", ", sets) + " WHERE id = ?";
        List<Object> params = new ArrayList<>(changes.values());
        params.add(id);
        int count = executeUpdate(sql, params);
        return ResultRenderer.message("Змінено записів: " + count);
    }

    private String delete(String table, Map<String, Object> values) throws SQLException {
        Object id = requireId(values);
        if (values.size() != 1) {
            throw new IllegalArgumentException("Для видалення вкажіть лише id");
        }
        int count = executeUpdate("DELETE FROM " + table + " WHERE id = ?", List.of(id));
        return ResultRenderer.message("Видалено записів: " + count);
    }

    private Object requireId(Map<String, Object> values) {
        Object id = values.get("id");
        if (id == null) {
            throw new IllegalArgumentException("Не вказано id (primary key)");
        }
        return id;
    }

    private int executeUpdate(String sql, List<Object> params) throws SQLException {
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setParams(ps, params);
            return ps.executeUpdate();
        }
    }

    private void setParams(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
    }
}
