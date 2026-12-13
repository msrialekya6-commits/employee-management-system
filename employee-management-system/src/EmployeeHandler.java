import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

/**
 * REST API for employees:
 *   GET    /api/employees?search=abc   -> list / search
 *   POST   /api/employees              -> add
 *   PUT    /api/employees?id=1         -> update
 *   DELETE /api/employees?id=1         -> delete
 */
public class EmployeeHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange ex) throws IOException {
        try {
            Map<String, String> query = parse(ex.getRequestURI().getRawQuery());
            switch (ex.getRequestMethod()) {
                case "GET" -> send(ex, 200, list(query.getOrDefault("search", "").trim()));
                case "POST" -> {
                    add(fields(parse(body(ex))));
                    send(ex, 201, msg("message", "Employee added"));
                }
                case "PUT" -> {
                    int rows = update(Integer.parseInt(query.get("id")), fields(parse(body(ex))));
                    if (rows == 0) send(ex, 404, msg("error", "Employee not found"));
                    else send(ex, 200, msg("message", "Employee updated"));
                }
                case "DELETE" -> {
                    int rows = delete(Integer.parseInt(query.get("id")));
                    if (rows == 0) send(ex, 404, msg("error", "Employee not found"));
                    else send(ex, 200, msg("message", "Employee deleted"));
                }
                default -> send(ex, 405, msg("error", "Method not allowed"));
            }
        } catch (IllegalArgumentException e) {            // bad input
            send(ex, 400, msg("error", e.getMessage()));
        } catch (SQLIntegrityConstraintViolationException e) { // duplicate email
            send(ex, 409, msg("error", "An employee with this email already exists"));
        } catch (SQLException e) {
            e.printStackTrace();
            send(ex, 500, msg("error", "Database error. Check the server console."));
        }
    }

    // ---------- database operations (PreparedStatement = safe from SQL injection) ----------

    private String list(String search) throws SQLException {
        String sql = "SELECT id, name, email, phone, department, designation, salary FROM employees "
                   + "WHERE name LIKE ? OR department LIKE ? ORDER BY id DESC";
        StringBuilder json = new StringBuilder("[");
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + search + "%");
            ps.setString(2, "%" + search + "%");
            try (ResultSet rs = ps.executeQuery()) {
                boolean first = true;
                while (rs.next()) {
                    if (!first) json.append(",");
                    first = false;
                    json.append("{")
                        .append("\"id\":").append(rs.getInt("id")).append(",")
                        .append("\"name\":").append(q(rs.getString("name"))).append(",")
                        .append("\"email\":").append(q(rs.getString("email"))).append(",")
                        .append("\"phone\":").append(q(rs.getString("phone"))).append(",")
                        .append("\"department\":").append(q(rs.getString("department"))).append(",")
                        .append("\"designation\":").append(q(rs.getString("designation"))).append(",")
                        .append("\"salary\":").append(rs.getBigDecimal("salary").toPlainString())
                        .append("}");
                }
            }
        }
        return json.append("]").toString();
    }

    private void add(Object[] v) throws SQLException {
        String sql = "INSERT INTO employees (name, email, phone, department, designation, salary) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, v);
            ps.executeUpdate();
        }
    }

    private int update(int id, Object[] v) throws SQLException {
        String sql = "UPDATE employees SET name=?, email=?, phone=?, department=?, designation=?, salary=? "
                   + "WHERE id=?";
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, v);
            ps.setInt(7, id);
            return ps.executeUpdate();
        }
    }

    private int delete(int id) throws SQLException {
        try (Connection c = Db.get();
             PreparedStatement ps = c.prepareStatement("DELETE FROM employees WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    private void bind(PreparedStatement ps, Object[] v) throws SQLException {
        for (int i = 0; i < v.length; i++) ps.setObject(i + 1, v[i]);
    }

    // ---------- validation ----------

    private Object[] fields(Map<String, String> f) {
        String name = required(f, "name");
        String email = required(f, "email");
        String department = required(f, "department");
        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))
            throw new IllegalArgumentException("Enter a valid email address");

        String phone = f.getOrDefault("phone", "").trim();
        if (!phone.isEmpty() && !phone.matches("[0-9+\\- ]{7,15}"))
            throw new IllegalArgumentException("Enter a valid phone number");

        String designation = f.getOrDefault("designation", "").trim();

        String s = f.getOrDefault("salary", "").trim();
        if (s.isEmpty()) s = "0";
        BigDecimal salary;
        try {
            salary = new BigDecimal(s);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Salary must be a number");
        }
        if (salary.signum() < 0) throw new IllegalArgumentException("Salary cannot be negative");

        return new Object[]{name, email, phone, department, designation, salary};
    }

    private String required(Map<String, String> f, String key) {
        String v = f.getOrDefault(key, "").trim();
        if (v.isEmpty()) throw new IllegalArgumentException(key + " is required");
        return v;
    }

    // ---------- helpers ----------

    private Map<String, String> parse(String s) {
        Map<String, String> map = new HashMap<>();
        if (s == null || s.isEmpty()) return map;
        for (String pair : s.split("&")) {
            String[] kv = pair.split("=", 2);
            String k = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String v = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            map.put(k, v);
        }
        return map;
    }

    private String body(HttpExchange ex) throws IOException {
        return new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    private String msg(String key, String text) {
        return "{" + q(key) + ":" + q(text) + "}";
    }

    /** Turns a Java string into a safe JSON string. */
    private String q(String s) {
        if (s == null) return "\"\"";
        StringBuilder sb = new StringBuilder("\"");
        for (char ch : s.toCharArray()) {
            switch (ch) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (ch < 0x20) sb.append(String.format("\\u%04x", (int) ch));
                    else sb.append(ch);
                }
            }
        }
        return sb.append("\"").toString();
    }

    private void send(HttpExchange ex, int code, String json) throws IOException {
        byte[] data = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(code, data.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(data);
        }
    }
}
