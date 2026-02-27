package br.com.renner;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class RunnerConfig {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Bean
    public CommandLineRunner startupRunner() {
        return args -> {

            jdbcTemplate.update("INSERT INTO CLIENT (ID, NAME, CREATED_DATE) VALUES (101, 'Fernando', NOW())");
            jdbcTemplate.update("INSERT INTO CLIENT (ID, NAME, CREATED_DATE) VALUES (102, 'Maria', NOW())");
            jdbcTemplate.update(
                    "INSERT INTO ACCOUNT (ID, CLIENT_ID, CREATED_DATE, BALANCE, VERSION) VALUES (101, 101, NOW(), 100, 0)");
            jdbcTemplate.update(
                    "INSERT INTO ACCOUNT (ID, CLIENT_ID, CREATED_DATE, BALANCE, VERSION) VALUES (102, 102, NOW(), 150, 0)");

            jdbcTemplate.update(
                    "INSERT INTO TRANSACTION (ID_TRANSACTION, CLIENT_ID, ACCOUNT_DESTINATION_ID, TRANSACTION_VALUE, CREATED_DATE, TRANSACTION_TYPE) VALUES (101, 101, 102, 50, NOW(), 'DEPOSIT')");
            jdbcTemplate.update(
                    "INSERT INTO TRANSACTION (ID_TRANSACTION, CLIENT_ID, ACCOUNT_DESTINATION_ID, TRANSACTION_VALUE, CREATED_DATE, TRANSACTION_TYPE) VALUES (102, 102, 101, 30, NOW(), 'DEPOSIT')");
        };
    }
}