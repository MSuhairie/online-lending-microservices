package com.pinjol.repayment_service;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// Menguji RepaymentService tanpa database
class RepaymentServiceTest {

    // repository tiruan
    private final InstallmentRepository repository = mock(InstallmentRepository.class);
    // service asli yang diuji
    private final RepaymentService service = new RepaymentService(repository);
    // tanggal jatuh tempo yang dipakai di semua test denda
    private final LocalDate due = LocalDate.of(2027, 1, 27);

    // membayar satu cicilan 1.236.667 pada tanggal tertentu
    private Installment payOn(LocalDate date) {
        // cicilan contoh untuk pinjaman 10
        var item = new Installment(10L, 3L, 1, due, new BigDecimal("1236667"));
        // repository mengembalikan cicilan tersebut sebagai tagihan berikutnya
        when(repository.findFirstByLoanIdAndPaidDateIsNullOrderByInstallmentNo(10L)).thenReturn(Optional.of(item));
        // save mengembalikan objek yang disimpan
        when(repository.save(item)).thenReturn(item);
        // jalankan pembayaran
        return service.pay(10L, date);
    }

    // bayar tepat di hari jatuh tempo tidak kena denda
    @Test
    void tepatWaktuTanpaDenda() {
        // denda harus 0
        assertThat(payOn(due).getPenalty()).isEqualByComparingTo("0");
    }

    // bayar lebih awal tidak menghasilkan denda negatif
    @Test
    void bayarLebihAwalTanpaDenda() {
        // denda tetap 0
        assertThat(payOn(due.minusDays(31)).getPenalty()).isEqualByComparingTo("0");
    }

    // terlambat 10 hari kena denda
    @Test
    void terlambatSepuluhHari() {
        // 1.236.667 x 0,1% x 10 = 12.366,67 dibulatkan ke atas
        assertThat(payOn(due.plusDays(10)).getPenalty()).isEqualByComparingTo("12367");
    }

    // tidak ada tagihan menghasilkan 404
    @Test
    void errorJikaTidakAdaTagihan() {
        // repository menjawab kosong
        when(repository.findFirstByLoanIdAndPaidDateIsNullOrderByInstallmentNo(99L)).thenReturn(Optional.empty());
        // pembayaran harus gagal
        assertThatThrownBy(() -> service.pay(99L, due))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("404");
    }

    // jumlah baris jadwal sama dengan tenor
    @Test
    void jadwalSesuaiTenor() {
        // buat jadwal 6 bulan
        service.createSchedule(10L, 3L, 6, new BigDecimal("1236667"));
        // harus ada 6 kali simpan
        verify(repository, times(6)).save(any());
    }

    // pesan Kafka ganda tidak membuat jadwal dua kali
    @Test
    void jadwalTidakGanda() {
        // jadwal pinjaman 10 sudah ada
        when(repository.existsByLoanId(10L)).thenReturn(true);
        // coba buat lagi
        service.createSchedule(10L, 3L, 6, new BigDecimal("1236667"));
        // tidak boleh ada yang disimpan
        verify(repository, never()).save(any());
    }
}