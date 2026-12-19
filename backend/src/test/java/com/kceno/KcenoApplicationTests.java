package com.kceno;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/** Arranca la aplicación entera: Flyway crea el esquema e Hibernate lo valida contra las entidades. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class KcenoApplicationTests {

    @Test
    void contextLoads() {
    }
}
