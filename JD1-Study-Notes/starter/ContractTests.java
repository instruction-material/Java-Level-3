import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.time.Duration;

public final class ContractTests {
    public static void main(String[] args) throws Exception {
        var database = Files.createTempFile("study-notes-", ".db");
        try {
            var store = new NoteStore(database);
            store.initialize();
            int id = store.add("Rin's café notes");
            check(store.find(id).orElseThrow().equals("Rin's café notes"), "stored note");
            check(new NoteStore(database).find(id).equals(store.find(id)), "new store reads persisted note");
            check(store.find(id + 1).isEmpty(), "absent note");

            try (var server = new NoteHttpServer(store);
                 var client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build()) {
                String base = "http://127.0.0.1:" + server.port() + "/notes/";
                var response = call(client, base + id, "GET");
                check(response.statusCode() == 200, "found note status");
                check(response.body().equals("Rin's café notes"), "UTF-8 response");
                check(response.headers().firstValue("Content-Type").orElse("").equals(
                    "text/plain; charset=utf-8"), "media type and encoding");
                check(call(client, base + (id + 1), "GET").statusCode() == 404, "unknown note");
                check(call(client, base + id + "/extra", "GET").statusCode() == 404, "invalid path");
                var post = call(client, base + id, "POST");
                check(post.statusCode() == 405 && post.headers().firstValue("Allow").orElse("").equals("GET"),
                    "unsupported method");
            }
        } finally {
            Files.deleteIfExists(database);
        }
        System.out.println("Database and HTTP contract checks passed.");
    }

    private static HttpResponse<String> call(HttpClient client, String url, String method)
            throws Exception {
        var request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(2))
            .method(method, HttpRequest.BodyPublishers.noBody()).build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static void check(boolean condition, String label) {
        if (!condition) {
            throw new AssertionError(label);
        }
    }
}
