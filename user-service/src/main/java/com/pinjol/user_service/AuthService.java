package com.pinjol.user_service;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

// Mengecek login admin atau nasabah dan membuat token JWT
@Service
public class AuthService {

    // alat untuk membuat dan menandatangani token
    private final JwtEncoder encoder;
    // password admin, diambil dari konfigurasi
    private final String adminPassword;
    // untuk mencari nasabah
    private final UserRepository repository;
    // untuk mencocokkan password dengan hash
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(@Value("${app.jwt.secret}") String secret,
                       @Value("${app.admin.password}") String adminPassword,
                       UserRepository repository) {
        // simpan repository
        this.repository = repository;
        // ubah teks secret menjadi kunci HMAC (minimal 32 karakter)
        var key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        // siapkan pembuat token dengan kunci tersebut
        this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
        // simpan password admin
        this.adminPassword = adminPassword;
    }

    // admin login dengan "admin", nasabah login dengan NIK
    public String login(String username, String password) {
        // jalur admin
        if ("admin".equals(username)) {
            // password admin harus cocok
            if (!adminPassword.equals(password)) {
                throw unauthorized();
            }
            // token untuk admin
            return createToken("admin", "ADMIN");
        }
        // jalur nasabah: cari berdasarkan NIK
        AppUser user = repository.findByNik(username).orElseThrow(this::unauthorized);
        // tolak jika belum punya password atau password salah
        if (user.passwordHash() == null || !passwordEncoder.matches(password, user.passwordHash())) {
            throw unauthorized();
        }
        // pemilik token adalah id nasabah
        return createToken(String.valueOf(user.getId()), "USER");
    }

    // pesan yang sama untuk semua kegagalan, supaya NIK terdaftar tidak bisa ditebak
    private ResponseStatusException unauthorized() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Username atau password salah");
    }

    // membuat token berisi pemilik dan perannya
    private String createToken(String subject, String role) {
        // catat waktu sekarang
        Instant now = Instant.now();
        // isi token: pemilik, peran, waktu dibuat, dan kedaluwarsa (1 jam)
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(subject)
                .claim("roles", List.of(role))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(3600))
                .build();
        // algoritma tanda tangan token
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        // buat token lalu ambil teksnya
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}