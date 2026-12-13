package com.hrm.gateway.filter;

import io.jsonwebtoken.Claims;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Global filter (Chain of Responsibility): xác thực JWT một lần tại Gateway,
 * sau đó chuyển thông tin người dùng xuống các service qua header X-User-*.
 */
@Component
public class AuthenticationFilter implements GlobalFilter, Ordered {

    private static final List<String> OPEN_PATHS = List.of(
            "/api/auth/login", "/actuator");

    private static final List<String> IDENTITY_HEADERS = List.of(
            "X-User-Id", "X-User-Name", "X-User-Role", "X-Employee-Id");

    private final JwtUtil jwtUtil;

    public AuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        if (request.getMethod() == HttpMethod.OPTIONS
                || OPEN_PATHS.stream().anyMatch(path::startsWith)) {
            // không tin các header định danh do client tự gửi lên
            ServerHttpRequest cleaned = request.mutate()
                    .headers(h -> IDENTITY_HEADERS.forEach(h::remove)).build();
            return chain.filter(exchange.mutate().request(cleaned).build());
        }

        String header = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith("Bearer ")) {
            return reject(exchange, HttpStatus.UNAUTHORIZED);
        }

        try {
            Claims claims = jwtUtil.parse(header.substring(7));
            String role = claims.get("role", String.class);

            // Phân quyền thô theo vai trò tại biên hệ thống
            if (path.startsWith("/api/payroll/calculate") && !"ADMIN".equals(role) && !"HR".equals(role)) {
                return reject(exchange, HttpStatus.FORBIDDEN);
            }

            Object eid = claims.get("eid");
            ServerHttpRequest mutated = request.mutate()
                    .headers(h -> {
                        // xóa header giả mạo từ client trước khi gán giá trị tin cậy
                        IDENTITY_HEADERS.forEach(h::remove);
                        h.set("X-User-Id", String.valueOf(claims.get("uid")));
                        h.set("X-User-Name", claims.getSubject());
                        h.set("X-User-Role", role);
                        if (eid != null) {
                            h.set("X-Employee-Id", String.valueOf(eid));
                        }
                    })
                    .build();
            return chain.filter(exchange.mutate().request(mutated).build());
        } catch (Exception ex) {
            return reject(exchange, HttpStatus.UNAUTHORIZED);
        }
    }

    private Mono<Void> reject(ServerWebExchange exchange, HttpStatus status) {
        exchange.getResponse().setStatusCode(status);
        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
