package com.acciojobs.securityLabs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Configuration
@Profile("jwt")
public class JwtLab {

    // JWT TOKEN

    // PASSWORD --> TOKEN

    // SECURITY KEY
    // key - GZekkuB+/SbiTXnpQ6pJO+uux0PV+NILdtrs/WMYsx8=
    @Bean
    SecretKey labKey(@Value("${LAB_JWT_KEY}") String encoded){
        byte[] bytes = Base64.getDecoder().decode(encoded);
        if(bytes.length < 32){
            throw new IllegalArgumentException("Use a key of at least 32 bytes");
        }

        return new SecretKeySpec(bytes, "HmacSHA256");
    }


    // ENCODER
    @Bean
    JwtEncoder jwtEncoder(SecretKey key){
        return NimbusJwtEncoder
                .withSecretKey(key)
                .algorithm(MacAlgorithm.HS256)
                .build();
    }

    // DECODER
    @Bean
    JwtDecoder jwtDecoder(SecretKey key){
        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(key)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("security-lab"));
        return decoder;
    }

    @Bean
    @Order(1)
    SecurityFilterChain issueToken(HttpSecurity http){
        return http.securityMatcher("/security/login")
                .authorizeHttpRequests(routes ->
                        routes.anyRequest().authenticated())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(Customizer.withDefaults())
                .build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain useToken(HttpSecurity http){
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();

        roles.setAuthoritiesClaimName("roles");
        roles.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter jwt = new JwtAuthenticationConverter();
        jwt.setJwtGrantedAuthoritiesConverter(roles);

        return http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(routes -> routes
                        .requestMatchers("/security/public").permitAll() // LOGGED IN / NOT LOGGED IN / ADMIN / USER ROLE
                        .requestMatchers("/security/admin").hasRole("ADMIN")// USER LOGGED IN --> ADMIN ROLE
                        .requestMatchers("/security/me").authenticated() // USER LOGGED IN ---> USER / ADMIN
                        .anyRequest().denyAll())
                .oauth2ResourceServer(resource -> resource.jwt(
                        config -> config.jwtAuthenticationConverter(jwt)
                ))
                .build();
    }
}

//SECURITY FILTER CHAIN --> INTERFACE --> CLASS  --> OBJECT/BEAN

//BEAN --> STEREOTYPE ANNOTATIONS
// --> CONFIGURATION CLASS --> @BEAN --> METHODS --> RETURN --> BEAN
