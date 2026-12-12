
package com.wajba.configuration.swagger;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Describes the whole Wajba API to Swagger UI / OpenAPI: title, overview text, tags and the
 * authentication scheme. Per-endpoint details live on the controllers and DTOs.
 *
 * Open the documentation at:
 *  - Swagger UI : /swagger-ui.html
 *  - OpenAPI JSON: /v3/api-docs   (YAML: /v3/api-docs.yaml)
 */
@Configuration
public class OpenApiConfiguration
{
    /** Name of the bearer-token scheme. Endpoints that need a login use @SecurityRequirement(name = BEARER_SCHEME). */
    public static final String BEARER_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI wajbaOpenApi(@Value("${info.app.version:1.0.0}") String applicationVersion)
    {
        return new OpenAPI()
                .info(new Info()
                        .title("Wajba Restaurant API")
                        .version(applicationVersion)
                        .description("""
                                **Wajba** is a restaurant ordering and delivery platform. Customers create an account, \
                                browse the menu, place an order, pay for it and follow it while the kitchen prepares it. \
                                Restaurant staff (admins) manage the menu and stock, move orders through the kitchen and \
                                read reports.
 
                                ### Conventions
                                - **Base path:** `/api/v1`. Breaking changes will ship under a new version prefix.
                                - **Format:** requests and responses are JSON.
                                - **Errors:** `{ "errorCode": <HTTP status>, "message": "..." }`. Validation errors (400) \
                                also carry an `errors` list with one entry per invalid field.
                                - **Rate limiting:** every `/api/**` endpoint is limited per client (IP address, or user \
                                once logged in). Above the limit the API answers **429**. Successful responses carry \
                                `X-RateLimiter-Limit` and `X-RateLimiter-Remaining` headers.
                                - **Authentication:** endpoints that need a login expect \
                                `Authorization: Bearer <accessToken>`. Use the **Authorize** button to set it for \
                                "Try it out".
 
                                ### Available now
                                - **Authentication:** customer registration (`POST /auth/register`).
 
                                More modules (login, menu, orders, payments, feedback, analytics) are added phase by phase.
                                """)
                        .contact(new Contact().name("Wajba backend team")))
                .addTagsItem(new Tag()
                        .name("Authentication")
                        .description("Account registration and verification, and (in later phases) login, token refresh and logout."))
                .components(new Components()
                        .addSecuritySchemes(BEARER_SCHEME, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT access token obtained from the login endpoint (available in a later phase). "
                                        + "Paste only the token; the `Bearer ` prefix is added for you.")));
    }
}

