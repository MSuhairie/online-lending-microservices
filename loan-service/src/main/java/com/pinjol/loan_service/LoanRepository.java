package com.pinjol.loan_service;

import org.springframework.data.jpa.repository.JpaRepository;

// Akses database tabel loan; method save, findAll, findById dibuatkan otomatis oleh Spring
public interface LoanRepository extends JpaRepository<Loan, Long> {
}