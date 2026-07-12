package ru.bauman.orbitamarket.users.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "jwt")
@Getter
@Setter
public class JwtProperties {

    private static final long MILLIS_PER_SECOND = 1000L;

    private long accessTokenExpiration;
    private long refreshTokenExpiration;
    private String secret;

    public long getAccessTokenExpirationMs() {
        return accessTokenExpiration * MILLIS_PER_SECOND;
    }

    public long getRefreshTokenExpirationMs() {
        return refreshTokenExpiration * MILLIS_PER_SECOND;
    }
}
