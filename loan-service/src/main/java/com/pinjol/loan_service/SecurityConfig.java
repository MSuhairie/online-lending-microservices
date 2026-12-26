package com.pinjol.loan_service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

// Aturan keamanan loan-service
@Configuration
public class SecurityConfig {

    // menentukan endpoint mana yang butuh login
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // CSRF dimatikan karena API memakai token, bukan cookie
                .csrf(csrf -> csrf.disable())
                // server tidak menyimpan sesi login
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // approve dan reject hanya untuk ADMIN
                        .requestMatchers(HttpMethod.PUT, "/loans/*/approve", "/loans/*/reject").hasRole("ADMIN")
                        // mengajukan dan melihat pinjaman wajib login
                        .requestMatchers(HttpMethod.POST, "/loans").authenticated()
                        .requestMatchers(HttpMethod.GET, "/loans").authenticated()
                        // endpoint lain (misalnya simulasi) tetap terbuka
                        .anyRequest().permitAll())
                // baca token dari header Authorization: Bearer
                .oauth2ResourceServer(o -> o.jwt(j -> j.jwtAuthenticationConverter(converter())));
        // hasilkan aturan keamanan
        return http.build();
    }

    // memeriksa tanda tangan dan masa berlaku token
    @Bean
    JwtDecoder jwtDecoder(@Value("${app.jwt.secret}") String secret) {
        // kunci harus sama dengan yang dipakai user-service
        var key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        // buat pemeriksa token HS256
        return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
    }

    // mengubah isi "roles" di token menjadi hak akses Spring
    private JwtAuthenticationConverter converter() {
        var roles = new JwtGrantedAuthoritiesConverter();
        // nama kolom peran di dalam token
        roles.setAuthoritiesClaimName("roles");
        // hasRole("ADMIN") mencari ROLE_ADMIN
        roles.setAuthorityPrefix("ROLE_");
        var result = new JwtAuthenticationConverter();
        // pakai pembaca peran di atas
        result.setJwtGrantedAuthoritiesConverter(roles);
        return result;
    }
}