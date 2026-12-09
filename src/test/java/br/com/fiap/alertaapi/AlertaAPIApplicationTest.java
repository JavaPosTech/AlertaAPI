package br.com.fiap.alertaapi;

import br.com.fiap.alertaapi.config.AbstractControllerTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AlertaAPIApplicationTest extends AbstractControllerTest {

    @Test
    void healthTest() throws Exception {
        testGet("/actuator/health");
    }
}