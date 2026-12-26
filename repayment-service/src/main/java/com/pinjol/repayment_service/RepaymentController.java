package com.pinjol.repayment_service;

import org.springframework.web.bind.annotation.*;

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
    public List<Installment> schedule(@PathVariable("loanId") Long loanId) {
        // minta service mengambil jadwal
        return service.schedule(loanId);
    }

    // POST /repayments/{loanId}/pay : bayar satu cicilan
    // tanggal bayar selalu dari jam server, klien tidak bisa mengaturnya
    @PostMapping("/{loanId}/pay")
    public Installment pay(@PathVariable("loanId") Long loanId) {
        // minta service membayar dengan tanggal hari ini
        return service.pay(loanId, LocalDate.now());
    }
}