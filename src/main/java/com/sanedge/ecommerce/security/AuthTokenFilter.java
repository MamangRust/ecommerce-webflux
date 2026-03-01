package com.sanedge.ecommerce.security;

import java.util.List;

import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;

import com.sanedge.ecommerce.service.impl.UserDetailImplService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Component
public class AuthTokenFilter implements WebFilter {

    private final JwtProvider jwtProvider;
    private final UserDetailImplService userService;

    private static final List<String> PUBLIC_PATHS = List.of(
            "/api/test",
            "/static/",
            "/api/auth/login",
            "/api/auth/register",
            "/v3/api-docs",
            "/swagger-ui",
            "/swagger-ui.html",
            "/api-docs"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        // Lewati filter untuk public endpoint
        boolean isPublic = PUBLIC_PATHS.stream().anyMatch(path::startsWith);
        if (isPublic) {
            log.debug("Skipping JWT filter for public path: {}", path);
            return chain.filter(exchange);
        }

        String token = parseJwt(exchange.getRequest());

        if (token == null || !jwtProvider.validateAccessToken(token)) {
            log.debug("No valid JWT token, continuing without authentication");
            return chain.filter(exchange);
        }

        String username = jwtProvider.getUsernameAccessToken(token);
        log.debug("Token valid for username: {}", username);

        return userService.findByUsername(username)
                .flatMap(userDetails -> {
                    var authentication = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());

                    return chain.filter(exchange)
                            .contextWrite(ReactiveSecurityContextHolder.withAuthentication(authentication));
                })
                .onErrorResume(e -> {
                    log.error("Cannot set user authentication: {}", e.getMessage());
                    return chain.filter(exchange);
                });
    }

    private String parseJwt(ServerHttpRequest request) {
        String authHeader = request.getHeaders().getFirst("Authorization");
        if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }
}