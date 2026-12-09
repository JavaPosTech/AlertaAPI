package br.com.fiap.alertaapi.infra.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AlertaAPI")
                        .version("1.0.0")
                        .description("Microsserviço do Zelo que recebe os alertas de prazo, decide quem deve ser avisado e por qual canal, envia os avisos e guarda o histórico de cada envio."));
    }
}