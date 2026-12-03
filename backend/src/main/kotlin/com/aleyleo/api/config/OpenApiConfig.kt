package com.aleyleo.api.config

import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.Operation
import io.swagger.v3.oas.models.PathItem
import io.swagger.v3.oas.models.media.StringSchema
import io.swagger.v3.oas.models.parameters.Parameter
import io.swagger.v3.oas.models.responses.ApiResponse
import io.swagger.v3.oas.models.responses.ApiResponses
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.security.SecurityRequirement
import io.swagger.v3.oas.models.security.SecurityScheme
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

// BE-19: documentación de la API con springdoc. Se abre en http://localhost:8080/swagger-ui.html
// springdoc lee los controllers solo; aquí se agrega el título y el botón "Authorize" para el token JWT.
@Configuration
class OpenApiConfig {

    @Bean
    fun openApi(): OpenAPI = OpenAPI()
        .info(
            Info()
                .title("API Ale y Leo")
                .version("1.0")
                .description(
                    "Backend de la tienda de artesanías Ale y Leo. Para probar los endpoints con sesión: " +
                        "haz login en POST /api/auth/login, copia el token y pégalo en \"Authorize\"."
                )
        )
        // Esquema "Bearer": Swagger envía el header Authorization: Bearer <token>.
        .components(
            Components().addSecuritySchemes(
                "jwt",
                SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")
            )
        )
        .addSecurityItem(SecurityRequirement().addList("jwt"))
        // Endpoint 27: las imágenes las sirve WebConfig como archivos (no es un controller),
        // así que springdoc no lo ve solo y se agrega a mano. Es público: no pide token.
        .path(
            "/uploads/{archivo}",
            PathItem().get(
                Operation()
                    .summary("Imagen subida (por ejemplo art-6.jpg o usuario-2.png)")
                    .addTagsItem("imagenes")
                    .security(emptyList())
                    .addParametersItem(Parameter().name("archivo").`in`("path").required(true).schema(StringSchema()))
                    .responses(
                        ApiResponses()
                            .addApiResponse("200", ApiResponse().description("La imagen JPG o PNG"))
                            .addApiResponse("404", ApiResponse().description("La imagen no existe"))
                    )
            )
        )
}
