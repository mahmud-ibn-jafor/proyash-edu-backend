package com.proyashedu.identity.infrastructure.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@Setter
@Getter
@ConfigurationProperties(prefix = "app.security.jwt")
public class JwtProperties {

    private String issuer;

    private Duration accessTokenExpiration;

    private Duration refreshTokenExpiration;

    private String privateKeyLocation;

    private String publicKeyLocation;




}