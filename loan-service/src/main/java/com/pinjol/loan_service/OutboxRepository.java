package com.pinjol.loan_service;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// Akses database tabel outbox
public interface OutboxRepository extends JpaRepository<OutboxMessage, Long> {

    // maksimal 50 pesan tertua yang belum terkirim
    List<OutboxMessage> findTop50BySentAtIsNullOrderById();
}
