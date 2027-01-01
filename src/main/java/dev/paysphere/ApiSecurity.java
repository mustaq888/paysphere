package dev.paysphere;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
class ApiSecurity {
    @Bean
    UserDetailsService simulatorUser(
            @Value("${DEMO_USER}") String username,
            @Value("${DEMO_PASSWORD_HASH:}") String passwordHash,
            @Value("${DEMO_PASSWORD:}") String password) {
        if (passwordHash.isBlank() && (password.length() < 16 || password.length() > 72
                || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)) {
            throw new IllegalArgumentException("Configure DEMO_PASSWORD_HASH or a 16–72 byte DEMO_PASSWORD");
        }
        String encoded = passwordHash.isBlank()
            ? PasswordEncoderFactories.createDelegatingPasswordEncoder().encode(password)
            : passwordHash;
        return new InMemoryUserDetailsManager(User.withUsername(username)
            .password(encoded)
            .roles("USER")
            .build());
    }

    @Bean
    SecurityFilterChain api(HttpSecurity http) throws Exception {
        return http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
            .httpBasic(Customizer.withDefaults())
            .build();
    }
}
