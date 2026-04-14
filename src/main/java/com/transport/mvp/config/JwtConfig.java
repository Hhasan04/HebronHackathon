package com.transport.mvp.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * JWT configuration properties.
 * Reads jwt settings from application.properties under the "app.jwt" prefix.
 */
@Configuration
@ConfigurationProperties(prefix = "app.jwt")
@Data
public class JwtConfig {

    /** Secret key used for signing JWT tokens. Must be kept secure in production. */
    private String secret;

    /** Token expiration time in milliseconds. Default: 86400000 (24 hours). */
    private long expirationMs = 86400000L;
}
