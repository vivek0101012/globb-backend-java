package com.globb.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

/**
 * Verifies the Spring context wires up correctly (controllers, services,
 * repositories, security config, JWT beans, etc). Uses an in-memory H2
 * database purely so this test doesn't require a running MySQL instance —
 * the real app always talks to MySQL (see application.yml).
 */
@SpringBootTest
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:globb_test;DB_CLOSE_DELAY=-1;MODE=MySQL",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
})
class GlobbBackendApplicationTests {

    @Test
    void contextLoads() {
        // If the Spring context fails to start, this test fails.
    }
}
