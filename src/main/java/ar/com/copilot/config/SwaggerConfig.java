package ar.com.copilot.config;

import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("ContextFlow AI Copilot API")
                        .description("Reactive AI APIs for Developer Copilot & Resume Intelligence")
                        .version("1.0"));
    }
}