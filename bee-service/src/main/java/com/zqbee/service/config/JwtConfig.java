package com.zqbee.service.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {

    private String secret = "bee-management-system-secret-key-for-jwt-token-generation";
    private long expiration = 86400000;
    private String header = "Authorization";
    private String prefix = "Bearer ";
}
