package ua.chernihiv.lab3;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * При старті застосунку створює таблиці варіанту 13 «Ігрові чемпіонати»
 * (чемпіонат -> команди -> учасники) і заповнює їх початковими даними.
 */
@Component
public class DatabaseInitializer implements CommandLineRunner {

    private final Database database;

    public DatabaseInitializer(Database database) {
        this.database = database;
    }

    @Override
    public void run(String... args) throws Exception {
        try (Connection conn = database.getConnection();
             Statement stmt = conn.createStatement()) {

            // Корінь дерева: чемпіонат
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS championship ("
                    + "id INTEGER PRIMARY KEY, "
                    + "name VARCHAR(100) NOT NULL, "
                    + "season INTEGER, "
                    + "city VARCHAR(50))");

            // 1-й рівень: команди чемпіонату
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS team ("
                    + "id INTEGER PRIMARY KEY, "
                    + "name VARCHAR(100) NOT NULL, "
                    + "city VARCHAR(50), "
                    + "championship_id INTEGER REFERENCES championship(id) ON DELETE CASCADE)");

            // 2-й рівень: учасники команди
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS participant ("
                    + "id INTEGER PRIMARY KEY, "
                    + "first_name VARCHAR(50) NOT NULL, "
                    + "last_name VARCHAR(50) NOT NULL, "
                    + "role VARCHAR(50), "
                    + "team_id INTEGER REFERENCES team(id) ON DELETE CASCADE)");

            // Початкові дані додаємо лише в порожню базу, пакетом запитів
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM championship")) {
                rs.next();
                if (rs.getInt(1) == 0) {
                    stmt.addBatch("INSERT INTO championship VALUES (1, 'Кубок Чернігова', 2026, 'Чернігів')");
                    stmt.addBatch("INSERT INTO championship VALUES (2, 'Чемпіонат України', 2026, 'Київ')");
                    stmt.addBatch("INSERT INTO team VALUES (1, 'Знавці', 'Чернігів', 1)");
                    stmt.addBatch("INSERT INTO team VALUES (2, 'Ерудити', 'Ніжин', 1)");
                    stmt.addBatch("INSERT INTO team VALUES (3, 'Сфінкс', 'Київ', 2)");
                    stmt.addBatch("INSERT INTO participant VALUES (1, 'Дмитро', 'Лівер', 'капітан', 1)");
                    stmt.addBatch("INSERT INTO participant VALUES (2, 'Олена', 'Коваль', 'гравець', 1)");
                    stmt.addBatch("INSERT INTO participant VALUES (3, 'Андрій', 'Мельник', 'капітан', 2)");
                    stmt.addBatch("INSERT INTO participant VALUES (4, 'Ірина', 'Бондар', 'гравець', 2)");
                    stmt.addBatch("INSERT INTO participant VALUES (5, 'Максим', 'Ткаченко', 'капітан', 3)");
                    stmt.executeBatch();
                    System.out.println("Таблиці створено і заповнено початковими даними");
                }
            }
        }
    }
}
