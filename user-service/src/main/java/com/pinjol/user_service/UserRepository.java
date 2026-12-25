package com.pinjol.user_service;

import org.springframework.data.jpa.repository.JpaRepository;

// Akses database tabel app_user
public interface UserRepository extends JpaRepository<AppUser, Long> {

    // cek apakah NIK sudah terdaftar; query dibuat Spring dari nama method
    boolean existsByNik(String nik);
}
