package com.pinjol.repayment_service;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

// Menerima request HTTP soal cicilan
@RestController
@RequestMapping("/repayments")
public class RepaymentController {

    private final RepaymentService service;

    // Spring otomatis memasukkan service lewat constructor ini
    public RepaymentController(RepaymentService service) {
        this.service = service;
    }

    // GET /repayments/{loanId} : lihat jadwal cicilan
    @GetMapping("/{loanId}")
    public List<Installment> schedule(@PathVariable("loanId") Long loanId, Authentication auth) {
        // minta service mengambil jadwal
        List<Installment> items = service.schedule(loanId);
        // cek apakah yang login adalah admin
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        // cek apakah jadwal ini milik yang login
        boolean owner = !items.isEmpty() && auth.getName().equals(String.valueOf(items.get(0).getUserId()));
        // selain admin dan pemilik ditolak
        if (!admin && !owner) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Bukan jadwal Anda");
        }
        // kirim jadwal
        return items;
    }

    // POST /repayments/{loanId}/pay : bayar satu cicilan
    // tanggal bayar selalu dari jam server, klien tidak bisa mengaturnya
    @PostMapping("/{loanId}/pay")
    public Installment pay(@PathVariable("loanId") Long loanId) {
        // minta service membayar dengan tanggal hari ini
        return service.pay(loanId, LocalDate.now());
    }
}