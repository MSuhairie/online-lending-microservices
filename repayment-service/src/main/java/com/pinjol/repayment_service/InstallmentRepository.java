package com.pinjol.repayment_service;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

// Akses database tabel installment
public interface InstallmentRepository extends JpaRepository<Installment, Long> {

    // apakah jadwal pinjaman ini sudah pernah dibuat
    boolean existsByLoanId(Long loanId);

    // semua cicilan satu pinjaman, urut dari yang pertama
    List<Installment> findByLoanIdOrderByInstallmentNo(Long loanId);

    // cicilan paling awal yang belum dibayar
    Optional<Installment> findFirstByLoanIdAndPaidDateIsNullOrderByInstallmentNo(Long loanId);
}
