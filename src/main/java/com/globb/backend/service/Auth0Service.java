package com.globb.backend.service;

import java.util.Map;

import com.globb.backend.exception.Auth0NotConfiguredException;
import com.globb.backend.exception.InvalidGoogleTokenException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;


@Service
public class Auth0Service {

    private static final Logger log = LoggerFactory.getLogger(Auth0Service.class);

    private final RestTemplate restTemplate;
    private final String auth0Domain;

    public Auth0Service(RestTemplate restTemplate, @Value("${auth0.domain:}") String auth0Domain) {
        this.restTemplate = restTemplate;
        this.auth0Domain = auth0Domain;
    }

    public record Auth0Profile(String sub, String email, String name) {
    }

    public Auth0Profile fetchUserInfo(String accessToken) {
        if (!StringUtils.hasText(auth0Domain)) {
            log.error("AUTH0_DOMAIN is not configured on the server.");
            throw new Auth0NotConfiguredException();
        }

        String url = "https://" + auth0Domain + "/userinfo";
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                url, HttpMethod.GET, new HttpEntity<>(headers), Map.class
            );

            HttpStatusCode statusCode = response.getStatusCode();
            Map<?, ?> body = response.getBody();
            if (!statusCode.is2xxSuccessful() || body == null) {
                throw new InvalidGoogleTokenException();
            }

            String sub = asString(body.get("sub"));
            String email = asString(body.get("email"));
            String name = asString(body.get("name"));
            return new Auth0Profile(sub, email, name);
        } catch (RestClientException ex) {
            log.warn("Auth0 /userinfo call failed: {}", ex.getMessage());
            throw new InvalidGoogleTokenException();
        }
    }

    private String asString(Object value) {
        return value == null ? null : value.toString();
    }
}
