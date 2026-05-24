package com.alqvimialabs.anvil.configs;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Logs the user out of Auth0 in addition to invalidating the local session.
 * Builds a returnTo URL pointing at the frontend so the user lands on a
 * known page instead of Auth0's default logout screen.
 */
@Component
@Slf4j
public class Auth0LogoutHandler implements LogoutHandler {

    @Value("${okta.oauth2.issuer:}")
    private String issuer;

    @Value("${okta.oauth2.client-id:}")
    private String clientId;

    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        if (request.getSession(false) != null) {
            request.getSession().invalidate();
        }

        try {
            String issuerNormalised = issuer.endsWith("/") ? issuer : issuer + "/";
            String returnTo = URLEncoder.encode(frontendUrl, StandardCharsets.UTF_8);
            String logoutUrl = issuerNormalised + "v2/logout?client_id=" + clientId + "&returnTo=" + returnTo;

            response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
            response.setHeader("Pragma", "no-cache");
            response.setHeader("Expires", "0");

            response.sendRedirect(logoutUrl);
        } catch (IOException e) {
            log.warn("Failed to redirect to Auth0 logout: {}", e.getMessage());
        }
    }
}
