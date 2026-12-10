package ua.chernihiv.lab3;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.HtmlUtils;

/**
 * Веб-сторінка з формою вводу запиту і результатом під формою.
 */
@RestController
public class QueryController {

    private final UnsafeSqlService unsafeSqlService;
    private final SafeCommandService safeCommandService;

    public QueryController(UnsafeSqlService unsafeSqlService, SafeCommandService safeCommandService) {
        this.unsafeSqlService = unsafeSqlService;
        this.safeCommandService = safeCommandService;
    }

    @GetMapping(value = "/", produces = "text/html;charset=UTF-8")
    public String form() {
        return page("", "");
    }

    @PostMapping(value = "/", produces = "text/html;charset=UTF-8")
    public String execute(@RequestParam String query) {
        // ===== 1.3.2: застосунок БЕЗ захисту від SQL Injection =====
        // String result = unsafeSqlService.execute(query);

        // ===== 1.3.3: застосунок ІЗ захистом від SQL Injection =====
        String result = safeCommandService.execute(query);

        return page(query, result);
    }

    private String page(String query, String result) {
        return """
                <!DOCTYPE html>
                <html lang="uk">
                <head>
                  <meta charset="UTF-8">
                  <title>Ігрові чемпіонати — JDBC</title>
                  <style>
                    body { font-family: Arial; margin: 30px; }
                    textarea { width: 800px; height: 90px; font-family: Consolas, monospace; font-size: 15px; }
                    button { font-size: 16px; margin-top: 8px; }
                    table { border-collapse: collapse; margin-top: 10px; }
                    th, td { border: 1px solid #999; padding: 4px 10px; }
                    th { background: #e8e8e8; }
                    .ok { color: green; font-weight: bold; }
                    .error { color: red; font-weight: bold; }
                    .hint { color: #555; font-size: 14px; }
                  </style>
                </head>
                <body>
                  <h1>Варіант 13 «Ігрові чемпіонати»</h1>
                  <p class="hint">Таблиці: championship (id, name, season, city) →
                     team (id, name, city, championship_id) →
                     participant (id, first_name, last_name, role, team_id)</p>
                  <form method="post" action="/">
                    <textarea name="query" placeholder="Введіть запит">%s</textarea><br>
                    <button type="submit">Виконати</button>
                  </form>
                  <h3>Результат:</h3>
                  %s
                </body>
                </html>
                """.formatted(HtmlUtils.htmlEscape(query), result);
    }
}
