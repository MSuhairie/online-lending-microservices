package com.pinjol.repayment_service;

import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

// Aturan saat pesan Kafka gagal diproses
@Configuration
public class KafkaErrorConfig {

    // Spring Boot otomatis memakai bean ini untuk semua @KafkaListener di service ini
    @Bean
    DefaultErrorHandler errorHandler(KafkaTemplate<String, String> kafka) {
        // pindahkan pesan yang menyerah ke topic khusus (partisi -1 = dipilih otomatis)
        var recoverer = new DeadLetterPublishingRecoverer(kafka,
                (record, error) -> new TopicPartition("loan-approved-repayment-dlt", -1));
        // ulangi sampai 5 kali dengan jeda 5 detik
        var handler = new DefaultErrorHandler(recoverer, new FixedBackOff(5000, 5));
        // isi pesan yang rusak tidak akan membaik, jadi tidak perlu diulang
        handler.addNotRetryableExceptions(NumberFormatException.class);
        return handler;
    }
}