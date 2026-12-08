import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Optional;

final class NoteStore {
    private final String databaseUrl;

    NoteStore(Path path) {
        databaseUrl = "jdbc:sqlite:" + path.toAbsolutePath();
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(databaseUrl);
    }

    void initialize() throws SQLException {
        try (var connection = connect(); var statement = connection.createStatement()) {
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS notes (
                    id INTEGER PRIMARY KEY,
                    body TEXT NOT NULL
                )
                """);
        }
    }

    int add(String body) throws SQLException {
        if (body == null || body.isBlank() || body.length() > 512) {
            throw new IllegalArgumentException("Use a nonblank note with at most 512 characters.");
        }
        try (var connection = connect();
             var statement = connection.prepareStatement(
                 "INSERT INTO notes (body) VALUES (?) RETURNING id")) {
            statement.setString(1, body);
            try (var rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new SQLException("The insert did not return an ID.");
                }
                return rows.getInt(1);
            }
        }
    }

    Optional<String> find(int id) throws SQLException {
        try (var connection = connect();
             var statement = connection.prepareStatement("SELECT body FROM notes WHERE id = ?")) {
            statement.setInt(1, id);
            try (var rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(rows.getString("body")) : Optional.empty();
            }
        }
    }
}
