package com.pinjol.disbursement_service;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

// Catatan pencairan; satu pinjaman hanya boleh punya satu baris
@Entity
public class Disbursement {

    // primary key otomatis
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // unique: database menolak pinjaman yang sama dua kali
    @Column(unique = true, nullable = false)
    private Long loanId;
    // nasabah penerima dana
    private Long userId;
    // jumlah yang dicairkan
    private BigDecimal amount;
    // waktu pencairan
    private Instant createdAt;

    // constructor kosong, wajib untuk JPA
    protected Disbursement() {
    }

    // membuat catatan pencairan baru
    public Disbursement(Long loanId, Long userId, BigDecimal amount) {
        // isi data dari parameter
        this.loanId = loanId;
        this.userId = userId;
        this.amount = amount;
        // catat waktu sekarang
        this.createdAt = Instant.now();
    }
}