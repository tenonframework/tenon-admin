package org.tenonframework.admin.config;

import org.h2.tools.RunScript;

import javax.sql.DataSource;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;

/**
 * Initializes the embedded H2 schema exactly once at application startup.
 *
 * <p>Do not use JDBC URL {@code INIT=RUNSCRIPT}: HikariCP runs INIT on every new physical
 * connection, so the seed inserts would fail with primary key violations once connections
 * are recycled, exhausting the pool.
 */
public final class H2SchemaInitializer {

    private static boolean initialized = false;

    private H2SchemaInitializer() {
    }

    public static synchronized void ensureInitialized(DataSource dataSource) {
        if (initialized)
            return;
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            if (!"H2".equalsIgnoreCase(metaData.getDatabaseProductName())) {
                initialized = true;
                return;
            }
            if (tableExists(metaData, "SYS_USER")) {
                initialized = true;
                return;
            }
            InputStream stream = H2SchemaInitializer.class.getClassLoader()
                    .getResourceAsStream("db/schema-h2.sql");
            if (stream == null)
                throw new IllegalStateException("Missing classpath resource: db/schema-h2.sql");
            try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                RunScript.execute(connection, reader);
            }
            initialized = true;
        }
        catch (Exception e) {
            throw new IllegalStateException("Failed to initialize H2 schema", e);
        }
    }

    private static boolean tableExists(DatabaseMetaData metaData, String tableName) throws Exception {
        try (ResultSet tables = metaData.getTables(null, null, tableName, new String[] { "TABLE" })) {
            return tables.next();
        }
    }
}
