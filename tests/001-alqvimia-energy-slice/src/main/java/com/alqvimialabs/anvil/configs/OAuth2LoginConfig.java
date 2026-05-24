package com.alqvimialabs.anvil.configs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestCustomizers;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;

/**
 * Adds the Auth0 `audience` parameter to the authorization request so the
 * resulting access token includes RBAC permissions. Without this, Auth0
 * returns an opaque token and the permissions claim is missing.
 *
 * Only active outside the dev profile because dev uses DevSecurityConfig
 * (no OAuth2 login wired in).
 */
@Configuration
@Profile("!dev")
public class OAuth2LoginConfig {

    @Value("${auth0.audience:}")
    private String audience;

    @Bean
    public OAuth2AuthorizationRequestResolver authorizationRequestResolver(
            ClientRegistrationRepository clientRegistrationRepository) {
        DefaultOAuth2AuthorizationRequestResolver resolver =
            new DefaultOAuth2AuthorizationRequestResolver(
                clientRegistrationRepository, "/oauth2/authorization");
        resolver.setAuthorizationRequestCustomizer(
            OAuth2AuthorizationRequestCustomizers.withPkce()
                .andThen(customizer ->
                    customizer.additionalParameters(params ->
                        params.put("audience", audience))));
        return resolver;
    }
}
