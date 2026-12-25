package com.wipro.apigateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Routing rules. A request to the gateway is matched by path, the "/api" prefix is removed
 * (stripPrefix(1)) and the request is forwarded to the service found in Eureka.
 * "lb://student-service" = look up student-service in Eureka and load-balance across its instances.
 *
 *   GET http://localhost:8080/api/students/1      ->  student-service  GET /students/1
 *   GET http://localhost:8080/api/courses         ->  course-service   GET /courses
 *   GET http://localhost:8080/api/marks/student/1 ->  marks-service    GET /marks/student/1
 */
@Configuration
public class GatewayRoutesConfig {

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("student-service", r -> r.path("/api/students/**", "/api/departments/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://student-service"))
                .route("course-service", r -> r.path("/api/courses/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://course-service"))
                .route("marks-service", r -> r.path("/api/marks/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://marks-service"))
                .build();
    }
}
