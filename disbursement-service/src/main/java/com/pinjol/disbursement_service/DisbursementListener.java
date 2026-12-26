package com.pinjol.disbursement_service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

// Menerima pesan pinjaman disetujui lalu mencairkan dana (simulasi)
@Component
public class DisbursementListener {

    // untuk menulis pesan ke terminal
    private static final Logger log = LoggerFactory.getLogger(DisbursementListener.class);

    // otomatis dipanggil setiap ada pesan baru di topic loan-approved
    @KafkaListener(topics = "loan-approved", groupId = "disbursement")
    public void disburse(String message) {
        // pecah pesan "loanId,userId,amount" menjadi tiga bagian
        String[] data = message.split(",");
        // simulasi pencairan: cukup dicatat di terminal
        log.info("Mencairkan Rp{} untuk nasabah {} (pinjaman #{})", data[2], data[1], data[0]);
    }
}