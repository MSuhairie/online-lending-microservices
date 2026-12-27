package com.pinjol.loan_service;

import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

// Berisi aturan bisnis pinjaman
@Service
public class LoanService {

    // bunga flat 1% per bulan
    private static final BigDecimal RATE = new BigDecimal("0.01");

    // Data yang dikirim nasabah, beserta batas nominal dan tenor
    record SimulateRequest(
            @NotNull @Min(500_000) @Max(20_000_000) BigDecimal amount,
            @Min(1) @Max(12) int tenor) {
    }

    // Data pengajuan: sama seperti simulasi, ditambah id nasabah
    record ApplyRequest(
            @NotNull Long userId,
            @NotNull @Min(500_000) @Max(20_000_000) BigDecimal amount,
            @Min(1) @Max(12) int tenor) {
    }

    // Hasil hitungan yang dikembalikan
    record SimulateResponse(BigDecimal monthlyInstallment, BigDecimal totalPayment) {
    }

    private final LoanRepository repository;

    private final UserClient userClient;

    // tempat menyimpan pesan yang menunggu dikirim ke Kafka
    private final OutboxRepository outbox;

    // Spring otomatis memasukkan repository, userClient, dan outbox lewat constructor ini
    public LoanService(LoanRepository repository, UserClient userClient, OutboxRepository outbox) {
        this.repository = repository;
        this.userClient = userClient;
        this.outbox = outbox;
    }

    // Menghitung cicilan tanpa menyimpan ke database
    public SimulateResponse simulate(SimulateRequest request) {
        // tenor diubah ke BigDecimal supaya bisa dipakai menghitung
        BigDecimal months = BigDecimal.valueOf(request.tenor());
        // cicilan pokok = nominal dibagi tenor, dibulatkan ke atas
        BigDecimal principal = request.amount().divide(months, 0, RoundingMode.UP);
        // bunga per bulan = nominal x 1%, dibulatkan ke atas
        BigDecimal interest = request.amount().multiply(RATE).setScale(0, RoundingMode.UP);
        // cicilan per bulan = pokok + bunga
        BigDecimal monthly = principal.add(interest);
        // kirim cicilan bulanan dan total bayar (cicilan x tenor)
        return new SimulateResponse(monthly, monthly.multiply(months));
    }

    // Menghitung cicilan lalu menyimpan pengajuan (status PENDING)
    public Loan apply(ApplyRequest request) {
        // tolak jika nasabah tidak terdaftar di user-service
        userClient.checkUserExists(request.userId());
        // pakai rumus simulasi supaya angkanya sama
        SimulateResponse result = simulate(new SimulateRequest(request.amount(), request.tenor()));
        // buat objek pinjaman lalu simpan (INSERT)
        return repository.save(new Loan(request.userId(), request.amount(), request.tenor(), result.monthlyInstallment()));
    }

    // Mengambil semua data pinjaman
    public List<Loan> list() {
        // SELECT semua baris di tabel loan
        return repository.findAll();
    }

    // Menyetujui atau menolak pinjaman; 404 jika tidak ada, 409 jika sudah diproses
    // mengambil pinjaman milik satu nasabah
    public List<Loan> listByUser(Long userId) {
        // SELECT berdasarkan userId
        return repository.findByUserId(userId);
    }

    @Transactional
    public Loan changeStatus(Long id, String status) {
        // cari pinjaman berdasarkan id, kalau tidak ada kirim 404
        Loan loan = repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Pinjaman tidak ditemukan"));
        // coba ubah status; kalau sudah diproses kirim 409
        try {
            loan.decide(status);
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
        // simpan perubahan status (UPDATE)
        Loan saved = repository.save(loan);
        // hanya pinjaman APPROVED yang perlu dicairkan
        if ("APPROVED".equals(status)) {
            // isi pesan: loanId,userId,amount,tenor,cicilan
            String message = saved.getId() + "," + saved.getUserId() + "," + saved.getAmount().toPlainString()
                    + "," + saved.getTenor() + "," + saved.getMonthlyInstallment().toPlainString();
            // simpan pesan di transaksi yang sama dengan status, belum dikirim ke Kafka
            outbox.save(new OutboxMessage("loan-approved", String.valueOf(saved.getId()), message));
        }
        // kembalikan data terbaru
        return saved;
    }
}