package ar.uba.fi.ingsoft1.product_example.config.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;


@Configuration
@EnableWebSecurity(debug = false)
public class SecurityConfig {
    
    public static final String[] PUBLIC_ENDPOINTS = {
        "/users", 
        "/users/verification", 
        "/users/resend-verification", 
        "/users/password-reset-request",
        "/users/password-reset",
        "/users/password-reset/validate-token",
        "/sessions"
    };

    private final JwtAuthFilter authFilter;
    private final OrderAuthorizationFilter orderAuthorizationFilter;

    @Autowired
    SecurityConfig(JwtAuthFilter authFilter, OrderAuthorizationFilter orderAuthorizationFilter) {
        this.authFilter = authFilter;
        this.orderAuthorizationFilter = orderAuthorizationFilter;
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/swagger-ui/**").permitAll()
                        .requestMatchers("/v3/api-docs/**").permitAll()
                        .requestMatchers(PUBLIC_ENDPOINTS).permitAll()
                        .requestMatchers("/menu/**").hasAnyRole("ADMIN", "USER")
                        .requestMatchers(HttpMethod.PUT, "/order/*/status").hasAnyRole("ADMIN", "CHEF")
                        .requestMatchers(HttpMethod.GET, "/order/clients/**").hasRole("USER")
                        .requestMatchers("/order/**").permitAll()
                        .requestMatchers("/ingredients/**").hasRole("ADMIN")
                        .requestMatchers("/stock/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/brands").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/products").hasRole("ADMIN")
                        .requestMatchers("/brands/**").authenticated()
                        .requestMatchers("/products/**").authenticated()
                        .requestMatchers("/stats/**").hasRole("ADMIN")
                        .requestMatchers("/promotions/involved-product-ids").permitAll()
                        .requestMatchers("/promotions/apply").authenticated()
                        .requestMatchers("/promotions/active").authenticated()
                        .requestMatchers("/promotions/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/users/admin").hasRole("ADMIN")
                        // allow both /users/modify/role and /api/users/modify/role
                        .requestMatchers("/users/modify/role", "/users/modify/role/**", "/api/users/modify/role", "/api/users/modify/role/**").hasRole("ADMIN")
                        // allow both /users/me and /users/modify (and any subpaths), including /api/* prefix
                        .requestMatchers("/users/me", "/api/users/me").permitAll()
                        .requestMatchers("/users/modify", "/users/modify/**", "/api/users/modify", "/api/users/modify/**").permitAll()
                        .anyRequest().denyAll())
                .sessionManagement(sessionManager -> sessionManager
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(authFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(orderAuthorizationFilter, JwtAuthFilter.class)
                .build();
    }

    @Bean
    UrlBasedCorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("*"));
        configuration.setAllowedMethods(List.of("*"));
        configuration.setAllowedHeaders(List.of("*"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
