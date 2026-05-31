package com.vezone;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:context;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "vezone.identity.jwt-secret=test-context-secret-with-more-than-thirty-two-bytes",
        "vezone.identity.bootstrap-admin-email=",
        "vezone.identity.bootstrap-admin-password="
})
class VeZoneApplicationTests {

    @Test
    void contextLoads() {
    }
}
