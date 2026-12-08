# Study Notes: SQLite and HTTP

Use the site IDE to edit or export the project. Run the checks locally with
JDK 21 and the [SQLite JDBC driver](https://github.com/xerial/sqlite-jdbc)
version 3.54.1.0. Put the driver JAR next to the Java files. Keep the driver
out of source control.

```sh
javac --release 21 -Xlint:all -Werror -d out *.java
java -cp "out:sqlite-jdbc-3.54.1.0.jar" ContractTests
```

On Windows use a semicolon between the two classpath entries. JDK 24 and later
may warn that this JDBC driver loads an embedded native SQLite library. The
project uses synthetic notes and creates and removes a temporary database.

1. Complete `NoteStore.find`. Use a prepared statement with a bound integer.
   Return the selected body in an `Optional`. Return an empty optional for
   a missing row and close the result set, statement, and connection.
2. Rerun the checks. The database checks should now pass, and the HTTP status
   check should report the remaining work.
3. Complete the final response branch in `NoteHttpServer.dispatch`. Use
   status 200 with the note body for a found ID and 404 for a missing ID.
4. Run the same checks again. Explain the difference between a missing record,
   an unsupported request method, and a database connection failure.

The HTTP server listens only on loopback, on an automatically selected port.
The tests use timeouts and clean up their processes and temporary files.
