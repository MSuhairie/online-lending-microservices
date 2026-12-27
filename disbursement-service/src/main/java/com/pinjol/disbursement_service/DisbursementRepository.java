package com.pinjol.disbursement_service;

import org.springframework.data.jpa.repository.JpaRepository;

// Akses database tabel disbursement
public interface DisbursementRepository extends JpaRepository<Disbursement, Long> {

    // apakah pinjaman ini sudah pernah dicairkan
    boolean existsByLoanId(Long loanId);
}