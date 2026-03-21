package com.finanzas.app;

import com.finanzas.app.model.Account;
import com.finanzas.app.model.AccountType;
import com.finanzas.app.model.User;
import com.finanzas.app.repository.AccountRepository;
import com.finanzas.app.repository.UserRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

@Configuration
public class LegacyDataMigrationConfig {
    @Bean
    ApplicationRunner legacyFinanceMigration(JdbcTemplate jdbcTemplate,
                                             UserRepository userRepository,
                                             AccountRepository accountRepository) {
        return args -> {
            if (!columnExists(jdbcTemplate, "finance_entries", "account_id")) {
                jdbcTemplate.execute("alter table finance_entries add column account_id bigint");
            }

            List<User> users = userRepository.findAll();
            for (User user : users) {
                Account defaultAccount = accountRepository.findByUserOrderByNameAsc(user).stream().findFirst()
                        .orElseGet(() -> accountRepository.save(new Account(user, "General", AccountType.EFECTIVO, "#c7663b")));
                jdbcTemplate.update("update finance_entries set account_id = ? where user_id = ? and account_id is null", defaultAccount.getId(), user.getId());
            }
        };
    }

    private boolean columnExists(JdbcTemplate jdbcTemplate, String table, String column) {
        Integer count = jdbcTemplate.queryForObject(
                "select count(*) from information_schema.columns where table_name = ? and column_name = ?",
                Integer.class,
                table,
                column
        );
        return count != null && count > 0;
    }
}