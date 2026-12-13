package com.acciojobs.securityLabs;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/security")
@RequiredArgsConstructor
public class SecurityController {

    private final JwtEncoder jwtEncoder;

    @GetMapping
    public String demoController(){
        return "This is my demo controller!";
    }

    @GetMapping("/public")
    public String publicController(){
        return "This is a public controller";
    }

    @GetMapping("/admin")
    public String adminController(){
        return "This is an admin controller";
    }

    @GetMapping("/me")
    public String authenticatedController(){
        return "This is an authenticated controller";
    }

    @GetMapping("/login")
    Map<String, String> token(Authentication user){
        Instant now = Instant.now();

        List<String> roles = new ArrayList<>();
        user.getAuthorities().forEach(
                authority -> {
                    if(authority.getAuthority().startsWith("ROLE_")){
                        roles.add(authority.getAuthority().substring(5));
                    }
                }
        );

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("security-lab")
                .subject(user.getName())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(300))
                .claim("roles", roles)
                .build();

        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims
        )).getTokenValue();

        return Map.of("Access token", token);
    }
}
