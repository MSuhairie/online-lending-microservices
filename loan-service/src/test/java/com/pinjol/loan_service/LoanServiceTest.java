package com.pinjol.loan_service;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// Menguji LoanService tanpa database dan tanpa user-service
class LoanServiceTest {

    // repository tiruan, tidak menyentuh database
    private final LoanRepository repository = mock(LoanRepository.class);
    // pemanggil user-service tiruan
    private final UserClient userClient = mock(UserClient.class);
    // tabel outbox tiruan
    private final OutboxRepository outbox = mock(OutboxRepository.class);
    // service asli yang diuji, diberi benda tiruan di atas
    private final LoanService service = new LoanService(repository, userClient, outbox);

    // hitungan yang hasilnya bulat
    @Test
    void cicilanEnamBulan() {
        // hitung pinjaman 6 juta selama 6 bulan
        var result = service.simulate(new LoanService.SimulateRequest(new BigDecimal("6000000"), 6));
        // cicilan per bulan harus 1.060.000
        assertThat(result.monthlyInstallment()).isEqualByComparingTo("1060000");
        // total bayar harus 6.360.000
        assertThat(result.totalPayment()).isEqualByComparingTo("6360000");
    }

    // hitungan yang perlu dibulatkan
    @Test
    void cicilanDibulatkanKeAtas() {
        // hitung pinjaman 2 juta selama 12 bulan
        var result = service.simulate(new LoanService.SimulateRequest(new BigDecimal("2000000"), 12));
        // 166.666,67 dibulatkan jadi 166.667, ditambah bunga 20.000
        assertThat(result.monthlyInstallment()).isEqualByComparingTo("186667");
    }

    // pengajuan ditolak jika nasabah tidak ada
    @Test
    void tidakDisimpanJikaNasabahTidakAda() {
        // buat userClient tiruan melempar error untuk id 999
        doThrow(new RuntimeException("Nasabah tidak ditemukan")).when(userClient).checkUserExists(999L);
        // data pengajuan dengan nasabah yang tidak ada
        var request = new LoanService.ApplyRequest(999L, new BigDecimal("6000000"), 6);
        // pengajuan harus gagal
        assertThatThrownBy(() -> service.apply(request)).isInstanceOf(RuntimeException.class);
        // pastikan tidak ada data yang disimpan
        verify(repository, never()).save(any());
    }

    // pinjaman hanya boleh diputuskan sekali
    @Test
    void tidakBisaDiputuskanDuaKali() {
        // buat pinjaman baru berstatus PENDING
        var loan = new Loan(1L, new BigDecimal("6000000"), 6, new BigDecimal("1060000"));
        // keputusan pertama berhasil
        loan.decide("APPROVED");
        // keputusan kedua harus ditolak
        assertThatThrownBy(() -> loan.decide("REJECTED")).isInstanceOf(IllegalStateException.class);
        // status tetap APPROVED
        assertThat(loan.getStatus()).isEqualTo("APPROVED");
    }

    // id yang tidak ada menghasilkan error
    @Test
    void errorJikaPinjamanTidakDitemukan() {
        // repository tiruan menjawab data kosong
        when(repository.findById(99L)).thenReturn(Optional.empty());
        // ubah status harus melempar ResponseStatusException (404)
        assertThatThrownBy(() -> service.changeStatus(99L, "APPROVED"))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("404");
    }

    // menyiapkan satu pinjaman PENDING di repository tiruan
    private void pinjamanPending() {
        // pinjaman contoh
        var loan = new Loan(1L, new BigDecimal("6000000"), 6, new BigDecimal("1060000"));
        // dicari dengan id 1 akan ketemu
        when(repository.findById(1L)).thenReturn(Optional.of(loan));
        // save mengembalikan objek yang sama
        when(repository.save(loan)).thenReturn(loan);
    }

    // approve harus menaruh pesan di outbox
    @Test
    void approveMenyimpanPesanOutbox() {
        pinjamanPending();
        // setujui pinjaman
        service.changeStatus(1L, "APPROVED");
        // tepat satu pesan disimpan
        verify(outbox).save(any());
    }

    // reject tidak menghasilkan pesan
    @Test
    void rejectTanpaPesanOutbox() {
        pinjamanPending();
        // tolak pinjaman
        service.changeStatus(1L, "REJECTED");
        // tidak ada pesan yang disimpan
        verify(outbox, never()).save(any());
    }
}