import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

final class NoteHttpServer implements AutoCloseable {
    private final HttpServer server;
    private final NoteStore store;

    NoteHttpServer(NoteStore store) throws IOException {
        this.store = store;
        server = HttpServer.create(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), 0);
        server.createContext("/notes/", this::dispatch);
        server.start();
    }

    int port() {
        return server.getAddress().getPort();
    }

    @Override
    public void close() {
        server.stop(0);
    }

    private void dispatch(HttpExchange exchange) throws IOException {
        try (exchange) {
            if (!"GET".equals(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().set("Allow", "GET");
                send(exchange, 405, "Use GET");
                return;
            }
            String path = exchange.getRequestURI().getPath();
            String suffix = path.substring("/notes/".length());
            if (!suffix.matches("[1-9][0-9]{0,9}")) {
                send(exchange, 404, "Note not found");
                return;
            }
            final int id;
            try {
                id = Integer.parseInt(suffix);
            } catch (NumberFormatException ex) {
                send(exchange, 404, "Note not found");
                return;
            }
            final java.util.Optional<String> note;
            try {
                note = store.find(id);
            } catch (SQLException ex) {
                send(exchange, 500, "Notes unavailable");
                return;
            }
            if (note.isPresent()) {
                send(exchange, 200, note.get());
            } else {
                send(exchange, 404, "Note not found");
            }
        }
    }

    private static void send(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (var output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }
}
