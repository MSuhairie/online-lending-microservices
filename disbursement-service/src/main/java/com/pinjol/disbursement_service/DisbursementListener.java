package com.pinjol.disbursement_service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

// Menerima pesan pinjaman disetujui lalu mencairkan dana (simulasi)
@Component
public class DisbursementListener {

    // untuk menulis pesan ke terminal
    private static final Logger log = LoggerFactory.getLogger(DisbursementListener.class);

    private final DisbursementRepository repository;

    // Spring otomatis memasukkan repository lewat constructor ini
    public DisbursementListener(DisbursementRepository repository) {
        this.repository = repository;
    }

    // otomatis dipanggil setiap ada pesan baru di topic loan-approved
    @KafkaListener(topics = "loan-approved", groupId = "disbursement")
    public void disburse(String message) {
        // pecah pesan "loanId,userId,amount,..." menjadi beberapa bagian
        String[] data = message.split(",");
        // id pinjaman
        Long loanId = Long.valueOf(data[0]);
        // pesan ganda: sudah pernah dicairkan, jangan ulangi
        if (repository.existsByLoanId(loanId)) {
            log.warn("Pinjaman #{} sudah dicairkan, pesan diabaikan", loanId);
            return;
        }
        // pinjaman lama bisa tidak punya pemilik
        Long userId = "null".equals(data[1]) ? null : Long.valueOf(data[1]);
        // catat dulu di database
        repository.save(new Disbursement(loanId, userId, new BigDecimal(data[2])));
        // simulasi pencairan: cukup dicatat di terminal
        log.info("Mencairkan Rp{} untuk nasabah {} (pinjaman #{})", data[2], data[1], loanId);
    }
}