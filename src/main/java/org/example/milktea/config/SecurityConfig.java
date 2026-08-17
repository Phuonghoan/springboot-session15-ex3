package org.example.milktea.config;

import org.example.milktea.security.CustomUserDetailsService;
import org.example.milktea.security.JwtAuthenticationEntryPoint;
import org.example.milktea.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpMethod;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider
    authenticationProvider(
            CustomUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder
    ) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(
                        userDetailsService
                );

        provider.setPasswordEncoder(
                passwordEncoder
        );

        return provider;
    }


    @Bean
    public AuthenticationManager
    authenticationManager(
            AuthenticationProvider provider
    ) {

        return new ProviderManager(
                provider
        );
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationProvider provider,
            JwtAuthenticationFilter jwtFilter,
            JwtAuthenticationEntryPoint entryPoint
    ) throws Exception {

        http

                .csrf(
                        AbstractHttpConfigurer::disable
                )

                .formLogin(
                        AbstractHttpConfigurer::disable
                )

                .httpBasic(
                        AbstractHttpConfigurer::disable
                )

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authenticationProvider(
                        provider
                )

                .exceptionHandling(exception ->
                        exception
                                .authenticationEntryPoint(
                                        entryPoint
                                )
                )

                .authorizeHttpRequests(auth -> auth

                        // =============================
                        // AUTH PUBLIC
                        // =============================

                        .requestMatchers(
                                "/api/auth/**"
                        )
                        .permitAll()


                        // =============================
                        // PRODUCTS GET PUBLIC
                        // =============================

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/products",
                                "/api/products/**"
                        )
                        .permitAll()


                        // =============================
                        // PRODUCTS ADMIN / STAFF
                        // =============================

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/products"
                        )
                        .hasAnyAuthority(
                                "ROLE_ADMIN",
                                "ROLE_STAFF"
                        )

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/products/**"
                        )
                        .hasAnyAuthority(
                                "ROLE_ADMIN",
                                "ROLE_STAFF"
                        )

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/products/**"
                        )
                        .hasAnyAuthority(
                                "ROLE_ADMIN",
                                "ROLE_STAFF"
                        )


                        // =============================
                        // CUSTOMER CREATE ORDER
                        // =============================

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/orders"
                        )
                        .hasAuthority(
                                "ROLE_CUSTOMER"
                        )


                        // =============================
                        // CUSTOMER MY ORDER HISTORY
                        // IMPORTANT: đặt /my trước /api/orders
                        // =============================

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/orders/my"
                        )
                        .hasAuthority(
                                "ROLE_CUSTOMER"
                        )


                        // =============================
                        // STAFF / ADMIN GET ALL ORDERS
                        // =============================

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/orders"
                        )
                        .hasAnyAuthority(
                                "ROLE_STAFF",
                                "ROLE_ADMIN"
                        )


                        // =============================
                        // STAFF UPDATE STATUS
                        // =============================

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/orders/*/status"
                        )
                        .hasAuthority(
                                "ROLE_STAFF"
                        )


                        // =============================
                        // OTHER APIs
                        // =============================

                        .anyRequest()
                        .authenticated()
                )
                .addFilterBefore(
                        jwtFilter,
                        UsernamePasswordAuthenticationFilter.class
                );
        return http.build();
    }
}
