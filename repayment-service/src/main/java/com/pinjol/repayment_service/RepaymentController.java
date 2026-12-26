package com.pinjol.repayment_service;

import org.springframework.format.annotation.DateTimeFormat;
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
    // parameter date hanya untuk mencoba denda saat belajar
    @PostMapping("/{loanId}/pay")
    public Installment pay(@PathVariable("loanId") Long loanId,
                           @RequestParam(name = "date", required = false)
                           @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        // kalau date kosong, pakai hari ini
        return service.pay(loanId, date == null ? LocalDate.now() : date);
    }
}
