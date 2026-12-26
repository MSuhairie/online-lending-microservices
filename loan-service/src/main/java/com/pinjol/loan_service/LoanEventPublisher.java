package com.pinjol.loan_service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

// Mengirim kejadian pinjaman ke Kafka
@Component
public class LoanEventPublisher {

    // untuk menulis pesan ke terminal
    private static final Logger log = LoggerFactory.getLogger(LoanEventPublisher.class);

    // alat bawaan Spring untuk mengirim pesan Kafka
    private final KafkaTemplate<String, String> kafka;

    // Spring otomatis memasukkan KafkaTemplate lewat constructor ini
    public LoanEventPublisher(KafkaTemplate<String, String> kafka) {
        this.kafka = kafka;
    }

    // dijalankan hanya setelah perubahan di database berhasil disimpan
    @TransactionalEventListener
    public void onApproved(LoanApproved event) {
        // isi pesan: id pinjaman, id nasabah, nominal, tenor, cicilan per bulan
        String message = event.loanId() + "," + event.userId() + "," + event.amount().toPlainString()
                + "," + event.tenor() + "," + event.monthlyInstallment().toPlainString();
        // kirim ke topic loan-approved, dengan id pinjaman sebagai kunci
        kafka.send("loan-approved", String.valueOf(event.loanId()), message)
                // catat hasil pengiriman
                .whenComplete((result, error) -> {
                    if (error == null) {
                        // pengiriman berhasil
                        log.info("Terkirim ke Kafka: {}", message);
                    } else {
                        // pengiriman gagal
                        log.error("Gagal kirim ke Kafka: {}", message, error);
                    }
                });
    }
}