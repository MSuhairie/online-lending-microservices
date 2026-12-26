package com.pinjol.repayment_service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

// Membuat jadwal cicilan saat ada pinjaman disetujui
@Component
public class LoanApprovedListener {

    // untuk menulis pesan ke terminal
    private static final Logger log = LoggerFactory.getLogger(LoanApprovedListener.class);

    private final RepaymentService service;

    // Spring otomatis memasukkan service lewat constructor ini
    public LoanApprovedListener(RepaymentService service) {
        this.service = service;
    }

    // groupId berbeda dari disbursement, jadi keduanya menerima pesan yang sama
    @KafkaListener(topics = "loan-approved", groupId = "repayment")
    public void onApproved(String message) {
        // isi: loanId,userId,amount,tenor,cicilan
        String[] data = message.split(",");
        // pesan format lama belum punya tenor dan cicilan, lewati
        if (data.length < 5) {
            log.warn("Pesan format lama dilewati: {}", message);
            return;
        }
        // ubah teks menjadi angka
        Long loanId = Long.valueOf(data[0]);
        // pinjaman lama bisa tidak punya pemilik
        Long userId = "null".equals(data[1]) ? null : Long.valueOf(data[1]);
        int tenor = Integer.parseInt(data[3]);
        BigDecimal monthly = new BigDecimal(data[4]);
        // buat jadwal cicilan
        service.createSchedule(loanId, userId, tenor, monthly);
        // catat di terminal
        log.info("Jadwal {} cicilan untuk pinjaman #{}", tenor, loanId);
    }
}