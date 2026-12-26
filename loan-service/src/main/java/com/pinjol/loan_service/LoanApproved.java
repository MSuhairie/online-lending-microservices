package com.pinjol.loan_service;

import java.math.BigDecimal;

// Data kejadian "pinjaman disetujui"
public record LoanApproved(Long loanId, Long userId, BigDecimal amount,
                           int tenor, BigDecimal monthlyInstallment) {
}