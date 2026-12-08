# Study Notes: SQLite and HTTP

Use JDK 21 and the [SQLite JDBC driver](https://github.com/xerial/sqlite-jdbc)
version 3.54.1.0. Put the driver JAR alongside the Java files.

```sh
javac --release 21 -Xlint:all -Werror -d out *.java
java -cp "out:sqlite-jdbc-3.54.1.0.jar" ContractTests
```

On Windows use a semicolon between the classpath entries. The checks create
a temporary database and use `HttpClient` against a server bound to loopback.
They verify persistence, a missing record, the UTF-8 note response, invalid
paths, and method rejection. JDK 24 and later may warn about the driver's
embedded native SQLite library.

The program binds note text in the insert statement and binds the ID in
the lookup statement. The HTTP handler answers with 200 for a found record,
404 for an absent record or invalid path, 405 for an unsupported method,
and 500 if the store cannot respond.
