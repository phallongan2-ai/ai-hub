package com.aicreator.aihub.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Safely widens tutorials.category from VARCHAR(12) to VARCHAR(32) on existing MySQL schemas
 * without destroying or altering existing records.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@ConditionalOnProperty(name = "spring.jpa.hibernate.ddl-auto", havingValue = "update")
public class TutorialSchemaMigration implements ApplicationRunner {

    private final JdbcTemplate jdbc;

    public TutorialSchemaMigration(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        Long maxLength = jdbc.query(
                """
                SELECT CHARACTER_MAXIMUM_LENGTH
                FROM information_schema.columns
                WHERE table_schema = DATABASE()
                  AND table_name = 'tutorials'
                  AND column_name = 'category'
                """,
                rs -> rs.next() ? rs.getLong(1) : null
        );
        if (maxLength != null && maxLength < 32L) {
            jdbc.execute("ALTER TABLE tutorials MODIFY COLUMN category VARCHAR(32) NOT NULL");
        }
    }
}
