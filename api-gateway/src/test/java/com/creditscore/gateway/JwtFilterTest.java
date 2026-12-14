package com.creditscore.gateway;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class JwtFilterTest {

    private static final String SECRET = "unit-test-secret-unit-test-secret-1234";
    private final JwtAuthenticationGatewayFilter filter = new JwtAuthenticationGatewayFilter(SECRET);

    private boolean passes(MockServerWebExchange exchange) {
        AtomicBoolean called = new AtomicBoolean(false);
        GatewayFilterChain chain = ex -> { called.set(true); return Mono.empty(); };
        filter.filter(exchange, chain).block();
        return called.get();
    }

    @Test
    void requestWithoutTokenIsRejected() {
        MockServerWebExchange ex = MockServerWebExchange.from(MockServerHttpRequest.get("/api/scores/1/latest").build());
        assertFalse(passes(ex));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getResponse().getStatusCode());
    }

    @Test
    void loginIsPublic() {
        MockServerWebExchange ex = MockServerWebExchange.from(MockServerHttpRequest.post("/api/users/login").build());
        assertTrue(passes(ex));
    }

    @Test
    void validTokenIsForwarded() {
        String token = Jwts.builder().setSubject("alice").claim("uid", 3)
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)), SignatureAlgorithm.HS256).compact();
        MockServerWebExchange ex = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/scores/3/latest").header("Authorization", "Bearer " + token).build());
        assertTrue(passes(ex));
    }

    @Test
    void garbageTokenIsRejected() {
        MockServerWebExchange ex = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/scores/3/latest").header("Authorization", "Bearer not.a.jwt").build());
        assertFalse(passes(ex));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getResponse().getStatusCode());
    }
}
