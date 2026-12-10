package ua.chernihiv.lab3;

import org.springframework.web.util.HtmlUtils;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

/**
 * Перетворює результат запиту (ResultSet) на HTML-таблицю.
 */
public final class ResultRenderer {

    private ResultRenderer() {
    }

    public static String table(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int columns = meta.getColumnCount();
        StringBuilder html = new StringBuilder("<table><tr>");
        for (int i = 1; i <= columns; i++) {
            html.append("<th>").append(escape(meta.getColumnLabel(i))).append("</th>");
        }
        html.append("</tr>");
        int rows = 0;
        while (rs.next()) {
            rows++;
            html.append("<tr>");
            for (int i = 1; i <= columns; i++) {
                html.append("<td>").append(escape(rs.getString(i))).append("</td>");
            }
            html.append("</tr>");
        }
        html.append("</table><p>Знайдено рядків: ").append(rows).append("</p>");
        return html.toString();
    }

    public static String message(String text) {
        return "<p class=\"ok\">" + escape(text) + "</p>";
    }

    public static String error(String text) {
        return "<p class=\"error\">" + escape(text) + "</p>";
    }

    public static String escape(String text) {
        return text == null ? "NULL" : HtmlUtils.htmlEscape(text);
    }
}
