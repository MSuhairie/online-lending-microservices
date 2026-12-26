package com.pinjol.user_service;

import jakarta.persistence.*;

// Mewakili tabel app_user (kata "user" sudah dipakai PostgreSQL, jadi diberi nama lain)
@Entity
@Table(name = "app_user")
public class AppUser {

    // primary key, nomornya dibuat otomatis oleh database
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // nama lengkap nasabah
    private String name;
    // NIK, tidak boleh sama antar nasabah
    @Column(unique = true)
    private String nik;
    // nomor HP
    private String phone;
    // password yang sudah diacak (hash), bukan password asli
    private String passwordHash;

    // constructor kosong, wajib untuk JPA
    protected AppUser() {
    }

    // dipakai saat mendaftarkan nasabah baru
    public AppUser(String name, String nik, String phone, String passwordHash) {
        // isi data nasabah dari parameter
        this.name = name;
        this.nik = nik;
        this.phone = phone;
        this.passwordHash = passwordHash;
    }

    // sengaja tidak diawali "get" supaya tidak ikut tampil di JSON
    public String passwordHash() { return passwordHash; }

    // getter: untuk membaca data, juga dipakai saat diubah menjadi JSON
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getNik() { return nik; }
    public String getPhone() { return phone; }
}