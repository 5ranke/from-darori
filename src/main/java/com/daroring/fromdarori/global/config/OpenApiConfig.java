package com.daroring.fromdarori.global.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem.HttpMethod;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String ADMIN_BEARER = "adminBearer";
    private static final String ADMIN_PREFIX = "/api/v1/admin/";
    private static final String ADMIN_AUTH_PREFIX = ADMIN_PREFIX + "auth/";

    @Bean
    OpenAPI daroriOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("From. 다로리 API")
                        .version("v1")
                        .description("마을 소식, 주민 제보, 뉴스레터와 구독 관리를 위한 API입니다."))
                .components(new Components().addSecuritySchemes(ADMIN_BEARER, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("운영자 로그인 응답의 액세스 토큰을 입력합니다.")));
    }

    @Bean
    OpenApiCustomizer documentAdminAuthentication() {
        return openApi -> openApi.getPaths().forEach((path, pathItem) -> {
            if (!path.startsWith(ADMIN_PREFIX)) {
                return;
            }
            pathItem.readOperationsMap().forEach((method, operation) -> {
                boolean authEntryPoint = method == HttpMethod.POST
                        && (path.equals(ADMIN_AUTH_PREFIX + "login")
                        || path.equals(ADMIN_AUTH_PREFIX + "refresh")
                        || path.equals(ADMIN_AUTH_PREFIX + "logout"));
                if (!authEntryPoint) {
                    operation.addSecurityItem(new SecurityRequirement().addList(ADMIN_BEARER));
                }
            });
        });
    }
}
