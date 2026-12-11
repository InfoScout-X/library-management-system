package com.library;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import static org.assertj.core.api.Assertions.assertThat;
@SpringBootTest
@ActiveProfiles("test")
class SchemaValidationTest {
  @Autowired
  private JdbcTemplate jdbc;
  @Test
  void schemaTablesExistAndAreEmpty() {
    assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM books", Integer.class)).isEqualTo(0);
    assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM members", Integer.class)).isEqualTo(0);
    assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM borrow_records", Integer.class)).isEqualTo(0);
  }
}
