package com.pinjol.loan_service;

import jakarta.persistence.*;
import java.math.BigDecimal;

// Mewakili tabel loan; satu objek = satu baris data
@Entity
public class Loan {

    // Primary key yang nomornya dibuat otomatis oleh database
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // id nasabah di user-service
    private Long userId;
    // jumlah yang dipinjam
    private BigDecimal amount;
    // lama cicilan dalam bulan
    private int tenor;
    // cicilan per bulan
    private BigDecimal monthlyInstallment;
    // PENDING, APPROVED, atau REJECTED
    private String status;

    // Constructor kosong, wajib untuk JPA
    protected Loan() {
    }

    // Dipakai saat membuat pengajuan baru
    public Loan(Long userId, BigDecimal amount, int tenor, BigDecimal monthlyInstallment) {
        // isi data pinjaman dari parameter
        this.userId = userId;
        this.amount = amount;
        this.tenor = tenor;
        this.monthlyInstallment = monthlyInstallment;
        // pengajuan baru selalu menunggu keputusan
        this.status = "PENDING";
    }

    // Mengubah status, hanya boleh jika masih PENDING
    public void decide(String newStatus) {
        // tolak perubahan jika sudah pernah diputuskan
        if (!"PENDING".equals(status)) {
            throw new IllegalStateException("Pinjaman sudah diproses");
        }
        // ganti status lama dengan yang baru
        this.status = newStatus;
    }

    // Getter: untuk membaca data, juga dipakai saat diubah menjadi JSON
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public BigDecimal getAmount() { return amount; }
    public int getTenor() { return tenor; }
    public BigDecimal getMonthlyInstallment() { return monthlyInstallment; }
    public String getStatus() { return status; }
}