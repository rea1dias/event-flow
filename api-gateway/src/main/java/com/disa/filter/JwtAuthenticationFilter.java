package com.disa.filter;

import com.disa.config.PublicRoutes;
import com.disa.jwt.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

import static com.disa.jwt.JwtHeaders.*;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final PublicRoutes routes;
    private final JwtService service;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        if (routes.isPublic(exchange)) {
            return chain.filter(exchange);
        }
        String authHeader = exchange.getRequest().getHeaders().getFirst(AUTH_HEADER);
        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
        String token = authHeader.substring(BEARER_PREFIX.length());
        try {
            Claims claims = service.extractClaims(token);
            String userId = service.extractUserId(claims);
            String email = service.extractEmail(claims);
            List<String> roles = service.extractRoles(claims);

            ServerWebExchange mutableExchange = exchange.mutate()
                    .request(r -> r.headers(headers -> {
                        headers.remove(USER_ID);
                        headers.remove(USER_EMAIL);
                        headers.remove(USER_ROLES);
                        headers.set(USER_ID, userId);
                        headers.set(USER_EMAIL, email);
                        headers.set(USER_ROLES, roles.isEmpty() ? "" : String.join(",", roles));
                    }))
                    .build();
            return chain.filter(mutableExchange);
        } catch (JwtException | IllegalArgumentException e) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
