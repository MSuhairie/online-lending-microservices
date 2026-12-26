package com.pinjol.repayment_service;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

// Satu baris cicilan di tabel installment
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"loanId", "installmentNo"}))
public class Installment {

    // primary key otomatis
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // mencegah dua pembayaran bersamaan menimpa baris yang sama
    @Version
    private Long version;
    // id pinjaman di loan-service
    private Long loanId;
    // id nasabah pemilik cicilan
    private Long userId;
    // cicilan ke berapa
    private int installmentNo;
    // tanggal jatuh tempo
    private LocalDate dueDate;
    // jumlah cicilan
    private BigDecimal amount;
    // tanggal dibayar, kosong berarti belum dibayar
    private LocalDate paidDate;
    // denda keterlambatan
    private BigDecimal penalty;

    // constructor kosong, wajib untuk JPA
    protected Installment() {
    }

    // membuat cicilan baru yang belum dibayar
    public Installment(Long loanId, Long userId, int installmentNo, LocalDate dueDate, BigDecimal amount) {
        // isi data cicilan dari parameter
        this.loanId = loanId;
        this.userId = userId;
        this.installmentNo = installmentNo;
        this.dueDate = dueDate;
        this.amount = amount;
        // awalnya belum ada denda
        this.penalty = BigDecimal.ZERO;
    }

    // menandai cicilan sudah dibayar
    public void pay(LocalDate date, BigDecimal lateFee) {
        // simpan tanggal bayar
        this.paidDate = date;
        // simpan denda
        this.penalty = lateFee;
    }

    // getter: untuk membaca data dan diubah menjadi JSON
    public Long getId() { return id; }
    public Long getLoanId() { return loanId; }
    public Long getUserId() { return userId; }
    public int getInstallmentNo() { return installmentNo; }
    public LocalDate getDueDate() { return dueDate; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getPaidDate() { return paidDate; }
    public BigDecimal getPenalty() { return penalty; }
}