package ua.chernihiv.lab3;

import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Пункт 1.3.2: виконання SQL-запиту, введеного вручну, БЕЗ захисту.
 * Рядок з форми передається в базу як є через Statement, тому можлива
 * SQL Injection: наприклад, кілька запитів через ";" або умова "OR 1=1".
 */
@Service
public class UnsafeSqlService {

    private final Database database;

    public UnsafeSqlService(Database database) {
        this.database = database;
    }

    public String execute(String sql) {
        StringBuilder html = new StringBuilder();
        try (Connection conn = database.getConnection();
             Statement stmt = conn.createStatement()) {

            boolean isResultSet = stmt.execute(sql);
            // Обробляємо всі результати: запит може містити кілька команд через ";"
            while (true) {
                if (isResultSet) {
                    html.append(ResultRenderer.table(stmt.getResultSet()));
                } else {
                    int count = stmt.getUpdateCount();
                    if (count == -1) {
                        break;
                    }
                    html.append(ResultRenderer.message("Запит виконано. Змінено рядків: " + count));
                }
                isResultSet = stmt.getMoreResults();
            }
        } catch (SQLException e) {
            html.append(ResultRenderer.error("Помилка SQL: " + e.getMessage()));
        }
        return html.toString();
    }
}
