package ru.bauman.orbitamarket.gateway;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthGatewayFilter extends AbstractGatewayFilterFactory<Object> {

    private final SecretKey secretKey;
    private final WebClient usersClient;
    private final ReactiveRedisTemplate<String, String> redis;
    private final Duration cacheTtl;

    public JwtAuthGatewayFilter(
            @Value("${jwt.secret}") String secret,
            @Value("${gateway.routes.users}") String usersUri,
            @Value("${auth.cache-ttl-seconds}") long cacheTtlSeconds,
            ReactiveRedisTemplate<String, String> redis
    ) {
        super(Object.class);
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.usersClient = WebClient.create(usersUri);
        this.redis = redis;
        this.cacheTtl = Duration.ofSeconds(cacheTtlSeconds);
    }

    @Override
    public GatewayFilter apply(Object config) {
        return (ServerWebExchange exchange, GatewayFilterChain chain) -> {
            String header = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (header == null || !header.startsWith("Bearer ")) {
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }
            String token = header.substring(7);
            String path = exchange.getRequest().getPath().value();

            Claims claims;
            try {
                claims = Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload();
            } catch (Exception e) {
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }

            String uid = claims.getSubject();
            String cacheKey = "auth:" + uid + ":" + path;

            return redis.opsForValue().get(cacheKey)
                    .switchIfEmpty(checkAndCache(token, path, cacheKey))
                    .flatMap(result -> {
                        if ("DENIED".equals(result)) {
                            exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                            return exchange.getResponse().setComplete();
                        }
                        ServerWebExchange mutated = exchange.mutate()
                                .request(r -> r.header("X-User-Uid", result))
                                .build();
                        return chain.filter(mutated);
                    });
        };
    }

    private Mono<String> checkAndCache(String token, String path, String cacheKey) {
        return usersClient.post()
                .uri("/auth/authorize")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .bodyValue(Map.of("path", path))
                .retrieve()
                .bodyToMono(AuthorizeResponse.class)
                .flatMap(resp -> {
                    String value = resp.allowed() ? resp.uid().toString() : "DENIED";
                    return redis.opsForValue().set(cacheKey, value, cacheTtl).thenReturn(value);
                });
    }

    private record AuthorizeResponse(boolean allowed, java.util.UUID uid) {}

    @Override
    public String name() {
        return "JwtAuth";
    }
}
