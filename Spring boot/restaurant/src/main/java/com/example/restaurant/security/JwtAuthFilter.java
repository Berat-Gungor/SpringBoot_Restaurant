package com.example.restaurant.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    // constructor injection
    public JwtAuthFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // 1. Gelen isteğin kafasından (Header) "Authorization" isimli bölümü çekiyoruz
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userEmail;

        // 2. KONTROL: Eğer bilet yoksa veya bilet "Bearer " ile başlamıyorsa, bu isteği kontrol etmeden sal gitsin
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3. "Bearer eyJhbGci..." yazısındaki "Bearer " kısmını (7 karakter) kesip sadece saf bilet kodunu alıyoruz
        jwt = authHeader.substring(7);

        // 4. Biletin içinden kullanıcının emailini okuyoruz
        userEmail = jwtService.extractEmail(jwt);

        // 5. KONTROL: Eğer email bulunduysa ve sistem bu adamı daha önce doğrulamadıysa (oturum açılmadıysa) içeri alım işlemlerini başlatıyoruz
        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // 6. Bilet gerçekten geçerli mi (Süresi bitmiş mi, mühür sahte mi) kontrol ediyoruz
            if (jwtService.validateToken(jwt, userEmail)) {

                // 7. Eğer bilet geçerliyse Spring Security'nin anlayacağı cinsten bir "Giriş Kartı" hazırlıyoruz
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userEmail,
                        null,
                        null // Şimdilik rolleri boş geçiyoruz, ileride ekleyeceğiz
                );

                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // 8. Bu Giriş Kartını Spring'in hafızasına (Context) atıyoruz. Artık sistem bu adamı "Giriş Yapmış" sayacak.
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // 9. İşlemler bitti, isteği bir sonraki adıma (yani Controller'a veya diğer filtrelere) yolcu ediyoruz
        filterChain.doFilter(request, response);
    }
}