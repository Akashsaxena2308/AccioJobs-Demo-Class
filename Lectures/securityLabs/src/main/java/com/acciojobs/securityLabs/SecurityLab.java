package com.acciojobs.securityLabs;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityLab {

    //SSO --> Single Sign on
    // USER DETAILS --> JOHN / JANE --> JOHN@123 / JANE@123 --> ADMIN / USER
    @Bean
    UserDetailsService users(PasswordEncoder passwordEncoder) {

        UserDetails user1 = User
                .withUsername("John")
                .password(passwordEncoder.encode("John@123"))
                .roles("ADMIN")
                .build();

        UserDetails user2 = User
                .withUsername("Jane")
                .password(passwordEncoder.encode("Jane@123"))
                .roles("USER")
                .build();

        // USER --> Password
        // Password --> Hash Function (key1) --> Hash1
        // Hash1 --> Hash function(key2) --> Hash2

        // B Crypt Encoder

        return new InMemoryUserDetailsManager(user1, user2);
    }

    @Bean
    PasswordEncoder passwords(){
        return new BCryptPasswordEncoder();
    }

    // SECURITY FILTER CHAIN
    @Bean
    @Profile("!jwt")
    SecurityFilterChain rules(HttpSecurity http){
        return http.authorizeHttpRequests(routes ->
                routes
                .requestMatchers("/security/public").permitAll() // LOGGED IN / NOT LOGGED IN / ADMIN / USER ROLE
                .requestMatchers("/security/admin").hasRole("ADMIN")// USER LOGGED IN --> ADMIN ROLE
                .requestMatchers("/security/me").authenticated() // USER LOGGED IN ---> USER / ADMIN
                .anyRequest().denyAll())
                .httpBasic(Customizer.withDefaults())
                .build();
    }
}

// --> public
// --> admin
// --> me
