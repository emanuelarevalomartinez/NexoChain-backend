package com.nexo_chain.modules.seed.service;

import jakarta.persistence.EntityManager;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DatabaseCleanupService {

    private final JdbcTemplate jdbcTemplate;
    private final EntityManager entityManager;

    public DatabaseCleanupService(JdbcTemplate jdbcTemplate, EntityManager entityManager) {
        this.jdbcTemplate = jdbcTemplate;
        this.entityManager = entityManager;
    }

    @Transactional
    public void clearAll() {
        truncateTables(listTables());
        entityManager.clear();
    }

    @Transactional
    public void clearAllExceptUser(UUID userId) {
        List<String> tablesToTruncate = listTables().stream()
                .filter(table -> !"users".equals(table) && !"companies".equals(table))
                .toList();

        truncateTables(tablesToTruncate);

        jdbcTemplate.update("UPDATE users SET company_id = NULL WHERE id = ?", userId);
        jdbcTemplate.update("DELETE FROM users WHERE id <> ?", userId);
        jdbcTemplate.update("DELETE FROM companies");

        entityManager.clear();
    }

    private List<String> listTables() {
        return jdbcTemplate.queryForList(
                "SELECT tablename FROM pg_tables WHERE schemaname = current_schema()",
                String.class
        );
    }

    private void truncateTables(List<String> tables) {
        if (tables.isEmpty()) {
            return;
        }

        String tableList = tables.stream()
                .map(this::quoteIdentifier)
                .collect(Collectors.joining(", "));

        jdbcTemplate.execute("TRUNCATE TABLE " + tableList + " RESTART IDENTITY CASCADE");
    }

    private String quoteIdentifier(String identifier) {
        return "\"" + identifier.replace("\"", "\"\"") + "\"";
    }
}
