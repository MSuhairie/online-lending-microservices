package com.pinjol.loan_service;

import jakarta.persistence.*;
import java.time.Instant;

// Satu pesan yang harus dikirim ke Kafka (tabel outbox)
@Entity
@Table(name = "outbox")
public class OutboxMessage {

    // primary key otomatis, sekaligus urutan pengiriman
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // topic Kafka tujuan
    private String topic;
    // kunci pesan (id pinjaman)
    private String messageKey;
    // isi pesan
    private String payload;
    // waktu pesan dibuat
    private Instant createdAt;
    // waktu terkirim, kosong berarti belum terkirim
    private Instant sentAt;

    // constructor kosong, wajib untuk JPA
    protected OutboxMessage() {
    }

    // membuat pesan baru yang belum terkirim
    public OutboxMessage(String topic, String messageKey, String payload) {
        // isi data pesan dari parameter
        this.topic = topic;
        this.messageKey = messageKey;
        this.payload = payload;
        // catat waktu dibuat
        this.createdAt = Instant.now();
    }

    // menandai pesan sudah terkirim
    public void markSent() {
        this.sentAt = Instant.now();
    }

    // getter: untuk membaca data pesan
    public String getTopic() { return topic; }
    public String getMessageKey() { return messageKey; }
    public String getPayload() { return payload; }
}
