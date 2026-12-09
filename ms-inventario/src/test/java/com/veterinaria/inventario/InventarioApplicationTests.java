package com.veterinaria.inventario;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Disabled("Requiere PostgreSQL y Eureka en ejecucion")
class InventarioApplicationTests {

    @Test
    void contextLoads() {
    }
}
