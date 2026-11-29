package com.batchbeam.common.connection;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Properties;

/**
 * Factory for JDBC connections to a tenant project's database: through Supavisor (the direct db.&lt;ref&gt; host is
 * IPv6-only, unreachable from Railway), as the integration's read-only role. Shared by the API and the worker so the
 * URL/username format lives in one place. Immutable and never holds nulls. The password is passed per call — each
 * service decrypts it with its own key handling.
 */
public record ReaderConnectionFactory(String projectRef, String poolerPrefix, String role) {

    public ReaderConnectionFactory {
        requireText(projectRef, "projectRef");
        requireText(poolerPrefix, "poolerPrefix");
        requireText(role, "role");
    }

    public java.sql.Connection open(String password, int loginTimeoutSeconds) throws SQLException {
        Properties props = new Properties();
        props.setProperty("user", username());
        props.setProperty("password", password);
        props.setProperty("loginTimeout", String.valueOf(loginTimeoutSeconds));
        return DriverManager.getConnection(jdbcUrl(), props);
    }

    // stringtype=unspecified lets Postgres type string parameters from context: a date filter value compared to a
    // timestamptz column would otherwise be sent as varchar and fail with "operator does not exist".
    public String jdbcUrl() {
        return "jdbc:postgresql://" + poolerPrefix + ".pooler.supabase.com:5432/postgres?prepareThreshold=0&stringtype=unspecified";
    }

    /** Supavisor resolves the tenant from the {@code <role>.<projectRef>} username. */
    public String username() {
        return role + "." + projectRef;
    }

    private static void requireText(String value, String name) {
        if (Objects.requireNonNull(value, name + " is required").isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
    }
}
