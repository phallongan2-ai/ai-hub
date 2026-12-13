package com.aicreator.aihub;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "DB_PASSWORD", matches = ".+")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.jpa.hibernate.ddl-auto=none", "aihub.admin-bootstrap=false",
        "aihub.seed-samples=false", "aihub.deal-backfill=false",
        "aihub.featured-backfill=false", "aihub.tutorial02-backfill=false"
})
class AiHubDatabaseTests {

    @Autowired
    private DataSource dataSource;

    @Test
    void connectsToAiHubDatabaseOnMySql8() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metadata = connection.getMetaData();
            assertThat(metadata.getDatabaseProductName()).isEqualTo("MySQL");
            assertThat(metadata.getDatabaseMajorVersion()).isEqualTo(8);
            assertThat(connection.getCatalog()).isEqualTo("ai_hub_db");
        }
    }
}
