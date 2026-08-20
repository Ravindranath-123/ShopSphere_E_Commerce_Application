package com.shopsphere.gateway.config;

import java.net.URI;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.server.WebFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public WebFilter swaggerRedirectFilter() {
        return (exchange, chain) -> {
            String path = exchange.getRequest().getURI().getPath();
            if ("/swagger-ui/index.html".equalsIgnoreCase(path) || "/swagger-ui/".equalsIgnoreCase(path) || "/swagger-ui".equalsIgnoreCase(path)) {
                exchange.getResponse().setStatusCode(HttpStatus.FOUND);
                exchange.getResponse().getHeaders().setLocation(URI.create("/swagger-ui.html"));
                return exchange.getResponse().setComplete();
            }
            return chain.filter(exchange);
        };
    }

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {

        return http
                .csrf(csrf -> csrf.disable())
                .authorizeExchange(exchange -> exchange
                        .pathMatchers("/auth/**").permitAll()
                        // ✅ Allow Swagger UI and API docs through the gateway
                        .pathMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/webjars/**",
                                "/*/v3/api-docs"          // per-service api-docs proxied by gateway
                        ).permitAll()
                        .anyExchange().permitAll() // gateway handles auth via filter
                )
                .build();
    }
}