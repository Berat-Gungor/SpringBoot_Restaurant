package com.example.restaurant.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    // Constructor Injection (İsim hatasını da burada düzelttim Berat)
    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. CSRF korumasını kapatıyoruz
                .csrf(csrf -> csrf.disable())

                // 2. Kapı izinlerini ayarlıyoruz
                .authorizeHttpRequests(auth -> auth
                        // 🔓 Bu iki kapı HERKESE AÇIK (Üye olma ve Giriş yapma)
                        .requestMatchers("/api/users", "/api/users/login").permitAll()

                        // 🔒 Geri kalan tüm URL'ler (Sipariş, ödeme, masa vs.) BİLETLİ (Token zorunlu!)
                        .anyRequest().authenticated()
                )

                // 🎯 HATA VEREN YERİ BURADA GÜNCELLEDİK:
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 4. Bizim yazdığımız JWT Bekçisini öne alıyoruz
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}