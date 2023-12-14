package hq.untanglethecloud.maybachteam.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {

        String title = "Instacar APIs by maybach-team";

        String description = """ 
                The Instagram for car lovers, RESTful service using springdoc-openapi and OpenAPI 3
                 Some useful links:
                   - [HACKATHON UNTANGLE THE CLOUD by Mercedes-Benz](https://www.mercedes-benz.io/untangle-the-cloud/)
                   - [GitHub Repository](https://github.com/UntangleTheCloudHQ/maybach-team)
                """;

        return new OpenAPI()
                .components(new Components())
                .info(new Info()
                        .title(title)
                        .description(description)
                        .contact(new Contact().email("jupsfan@gmail.com").url("https://github.com/UntangleTheCloudHQ/maybach-team"))
                        .version("1.0")
                );
    }
}