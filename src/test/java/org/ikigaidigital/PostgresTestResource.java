package org.ikigaidigital;

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;

public class PostgresTestResource implements QuarkusTestResourceLifecycleManager {
    private static PostgreSQLContainer container;

    @Override
    public Map<String, String> start() {
        if (container == null || !container.isRunning()) {
            container = new PostgreSQLContainer("postgres:19")
                    .withDatabaseName("time_deposits")
                    .withUsername("postgres")
                    .withPassword("postgres");
            container.start();
        }
        return Map.of(
                "quarkus.datasource.jdbc.url", container.getJdbcUrl(),
                "quarkus.datasource.username", container.getUsername(),
                "quarkus.datasource.password", container.getPassword());
    }

    @Override
    public void stop() {
        if (container != null) {
            container.stop();
            container = null;
        }
    }

    public static Connection openConnection() throws SQLException {
        return DriverManager.getConnection(
                container.getJdbcUrl(), container.getUsername(), container.getPassword());
    }
}
