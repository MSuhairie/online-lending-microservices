package com.pinjol.loan_service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

// Secara berkala mengirim isi tabel outbox ke Kafka
@Component
@EnableScheduling
public class OutboxPublisher {

    // untuk menulis pesan ke terminal
    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);

    private final OutboxRepository repository;
    private final KafkaTemplate<String, String> kafka;

    // Spring otomatis memasukkan repository dan KafkaTemplate
    public OutboxPublisher(OutboxRepository repository, KafkaTemplate<String, String> kafka) {
        this.repository = repository;
        this.kafka = kafka;
    }

    // dijalankan otomatis, 3 detik setelah putaran sebelumnya selesai
    @Scheduled(fixedDelay = 3000)
    public void publishPending() {
        // ambil pesan yang belum terkirim, urut dari yang tertua
        for (OutboxMessage message : repository.findTop50BySentAtIsNullOrderById()) {
            try {
                // kirim dan tunggu sampai Kafka memastikan sudah diterima
                kafka.send(message.getTopic(), message.getMessageKey(), message.getPayload())
                        .get(10, TimeUnit.SECONDS);
                // tandai terkirim lalu simpan
                message.markSent();
                repository.save(message);
                log.info("Terkirim ke Kafka: {}", message.getPayload());
            } catch (InterruptedException e) {
                // aplikasi sedang dimatikan, hentikan
                Thread.currentThread().interrupt();
                return;
            } catch (Exception e) {
                // Kafka bermasalah: biarkan di outbox, dicoba lagi di putaran berikutnya
                log.warn("Gagal kirim ke Kafka, akan dicoba lagi: {} ({})", message.getPayload(), e.getMessage());
                return;
            }
        }
    }
}
