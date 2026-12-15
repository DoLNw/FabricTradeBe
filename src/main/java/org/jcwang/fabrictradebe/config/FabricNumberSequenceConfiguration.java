package org.jcwang.fabrictradebe.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class FabricNumberSequenceConfiguration {
    @Bean
    ApplicationRunner createFabricNumberSequenceTable(JdbcTemplate jdbcTemplate) {
        return args -> jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS fabric_no_sequence (
                    sequence_key VARCHAR(64) NOT NULL,
                    current_value BIGINT NOT NULL,
                    PRIMARY KEY (sequence_key)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                """);
    }
}
