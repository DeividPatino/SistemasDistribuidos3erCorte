package com.jcaa.usersmanagement.infrastructure.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = "spring.main.web-application-type=servlet")
@ActiveProfiles("local")
class LocalProfileStartupTest {

  @Autowired private JdbcTemplate jdbcTemplate;

  @Test
  void startsWithEmbeddedDatabaseAndSeedsAdministrator() {
    final Integer adminCount =
        jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM users WHERE id = ?",
            Integer.class,
            "00000000-0000-0000-0000-000000000001");

    assertThat(adminCount).isEqualTo(1);
  }
}
