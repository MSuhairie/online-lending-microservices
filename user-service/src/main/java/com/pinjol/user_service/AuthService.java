package com.pinjol.user_service;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

// Mengecek login admin dan membuat token JWT
@Service
public class AuthService {

    // alat untuk membuat dan menandatangani token
    private final JwtEncoder encoder;
    // password admin, diambil dari konfigurasi
    private final String adminPassword;

    public AuthService(@Value("${app.jwt.secret}") String secret,
                       @Value("${app.admin.password}") String adminPassword) {
        // ubah teks secret menjadi kunci HMAC (minimal 32 karakter)
        var key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        // siapkan pembuat token dengan kunci tersebut
        this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
        // simpan password admin
        this.adminPassword = adminPassword;
    }

    // memeriksa username dan password, lalu mengembalikan token
    public String login(String username, String password) {
        // tolak dengan 401 jika username atau password salah
        if (!"admin".equals(username) || !adminPassword.equals(password)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Username atau password salah");
        }
        // catat waktu sekarang
        Instant now = Instant.now();
        // isi token: pemilik, peran, waktu dibuat, dan kedaluwarsa (1 jam)
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(username)
                .claim("roles", List.of("ADMIN"))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(3600))
                .build();
        // algoritma tanda tangan token
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        // buat token lalu ambil teksnya
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
