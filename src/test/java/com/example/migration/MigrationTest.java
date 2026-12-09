package com.example.migration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.DataIntegrityViolationException;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest(properties="spring.flyway.enabled=false")
class MigrationTest {
 @Autowired JdbcTemplate jdbc;
 @Test void versionsApplied() {
  assertEquals(java.util.List.of("1","2","3"), jdbc.queryForList("SELECT version FROM flyway_schema_history WHERE success AND version IS NOT NULL ORDER BY installed_rank", String.class));
 }
 @Test void seedData() {
  assertEquals(java.util.List.of("alice@example.com","bob@example.com","charlie@example.com"), jdbc.queryForList("SELECT email FROM users ORDER BY email", String.class));
 }
 @Test void indexExists() {
  assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM pg_indexes WHERE schemaname='public' AND tablename='users' AND indexname='idx_users_name'", Integer.class));
 }
 @Test void constraintsEnforced() {
  assertThrows(DataIntegrityViolationException.class, () -> jdbc.update("INSERT INTO users(name,email) VALUES (?,?)", "Duplicate", "alice@example.com"));
  assertThrows(DataIntegrityViolationException.class, () -> jdbc.update("INSERT INTO users(name,email) VALUES (?,?)", null, "new@example.com"));
 }
}
