package com.pinjol.repayment_service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

// Aturan bisnis cicilan
@Service
public class RepaymentService {

    // denda 0,1% dari cicilan per hari terlambat
    private static final BigDecimal LATE_RATE = new BigDecimal("0.001");

    private final InstallmentRepository repository;

    // Spring otomatis memasukkan repository lewat constructor ini
    public RepaymentService(InstallmentRepository repository) {
        this.repository = repository;
    }

    // membuat jadwal cicilan setelah pinjaman disetujui
    @Transactional
    public void createSchedule(Long loanId, Long userId, int tenor, BigDecimal monthly) {
        // pesan yang sama bisa datang dua kali, jangan buat jadwal ganda
        if (repository.existsByLoanId(loanId)) {
            return;
        }
        // tanggal hari ini sebagai awal jadwal
        LocalDate start = LocalDate.now();
        // buat satu cicilan untuk setiap bulan
        for (int no = 1; no <= tenor; no++) {
            // jatuh tempo = hari ini + sekian bulan
            repository.save(new Installment(loanId, userId, no, start.plusMonths(no), monthly));
        }
    }

    // mengambil jadwal satu pinjaman
    public List<Installment> schedule(Long loanId) {
        // urut dari cicilan pertama
        return repository.findByLoanIdOrderByInstallmentNo(loanId);
    }

    // membayar cicilan paling awal yang belum dibayar
    @Transactional
    public Installment pay(Long loanId, LocalDate date) {
        // kirim 404 jika tidak ada tagihan
        Installment next = repository.findFirstByLoanIdAndPaidDateIsNullOrderByInstallmentNo(loanId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tidak ada tagihan"));
        // tandai lunas beserta dendanya
        next.pay(date, penalty(next, date));
        // simpan perubahan
        return repository.save(next);
    }

    // menghitung denda keterlambatan
    private BigDecimal penalty(Installment item, LocalDate date) {
        // jumlah hari setelah jatuh tempo, minimal 0
        long daysLate = Math.max(0, ChronoUnit.DAYS.between(item.getDueDate(), date));
        // denda = cicilan x 0,1% x hari, dibulatkan ke atas
        return item.getAmount().multiply(LATE_RATE).multiply(BigDecimal.valueOf(daysLate))
                .setScale(0, RoundingMode.UP);
    }
}