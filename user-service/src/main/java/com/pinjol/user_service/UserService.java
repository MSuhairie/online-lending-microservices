package com.pinjol.user_service;

import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// Berisi aturan bisnis nasabah
@Service
public class UserService {

    // data pendaftaran yang dikirim nasabah beserta validasinya
    record RegisterRequest(
            @NotBlank String name,
            @NotNull @Pattern(regexp = "\\d{16}") String nik,
            @NotNull @Pattern(regexp = "08\\d{8,11}") String phone,
            @NotNull @Size(min = 8, max = 64) String password) {
    }

    private final UserRepository repository;
    // pengacak password satu arah
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // Spring otomatis memasukkan repository lewat constructor ini
    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    // mendaftarkan nasabah baru
    public AppUser register(RegisterRequest request) {
        // tolak dengan 409 jika NIK sudah dipakai
        if (repository.existsByNik(request.nik())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "NIK sudah terdaftar");
        }
        // simpan nasabah baru (INSERT)
        return repository.save(new AppUser(request.name(), request.nik(), request.phone(),
                // password diacak dulu sebelum disimpan
                passwordEncoder.encode(request.password())));
    }

    // mengambil semua nasabah
    public List<AppUser> list() {
        // SELECT semua baris
        return repository.findAll();
    }

    // mengambil satu nasabah berdasarkan id
    public AppUser get(Long id) {
        // kirim 404 jika tidak ditemukan
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Nasabah tidak ditemukan"));
    }
}