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

            jdbcTemplate.execute("create index if not exists idx_finance_entries_account_id on finance_entries(account_id)");
            if (!foreignKeyExists(jdbcTemplate, "finance_entries", "fk_finance_entries_account")) {
                jdbcTemplate.execute("alter table finance_entries add constraint fk_finance_entries_account foreign key (account_id) references accounts(id)");
            }
            if (columnAllowsNull(jdbcTemplate, "finance_entries", "account_id")) {
                jdbcTemplate.execute("alter table finance_entries alter column account_id set not null");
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

    private boolean foreignKeyExists(JdbcTemplate jdbcTemplate, String table, String constraintName) {
        Integer count = jdbcTemplate.queryForObject(
                "select count(*) from information_schema.table_constraints where table_name = ? and constraint_name = ? and constraint_type = 'FOREIGN KEY'",
                Integer.class,
                table,
                constraintName
        );
        return count != null && count > 0;
    }

    private boolean columnAllowsNull(JdbcTemplate jdbcTemplate, String table, String column) {
        String nullable = jdbcTemplate.queryForObject(
                "select is_nullable from information_schema.columns where table_name = ? and column_name = ?",
                String.class,
                table,
                column
        );
        return nullable == null || "YES".equalsIgnoreCase(nullable);
    }
}
