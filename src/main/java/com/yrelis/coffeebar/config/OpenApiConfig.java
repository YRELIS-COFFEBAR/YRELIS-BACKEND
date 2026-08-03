package com.yrelis.coffeebar.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Configuración de OpenAPI / Swagger UI. */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI yrelisOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Yrelis CoffeeBar API")
                        .description(
                                "API de pedidos y pagos de Yrelis CoffeeBar. "
                                        + "Registra pedidos, consulta el menú y procesa pagos "
                                        + "con Izipay (Yape, Plin y tarjeta Visa).")
                        .version("v1.0.0")
                        .contact(new Contact().name("Yrelis CoffeeBar").email("soporte@yrelis.pe"))
                        .license(new License().name("MIT").url("https://opensource.org/license/mit")));
    }
}
