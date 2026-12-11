package com.family.ordering;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.datasource.password=test-only",
        "app.jwt.secret=AAECAwQFBgcICQoLDA0ODxAREhMUFRYXGBkaGxwdHh8=",
        "BOOTSTRAP_ADMIN_PASSWORD="
})
class FamilyOrderingApplicationTests {

    @Test
    void contextLoads() {
    }
}
