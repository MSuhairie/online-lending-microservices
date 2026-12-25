package com.pinjol.loan_service;

import com.pinjol.loan_service.LoanService.ApplyRequest;
import com.pinjol.loan_service.LoanService.SimulateRequest;
import com.pinjol.loan_service.LoanService.SimulateResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Menerima request HTTP dan meneruskannya ke LoanService
@RestController
@RequestMapping("/loans")
public class LoanController {

    private final LoanService service;

    // Spring otomatis memasukkan service lewat constructor ini
    public LoanController(LoanService service) {
        this.service = service;
    }

    // POST /loans/simulate : simulasi cicilan
    @PostMapping("/simulate")
    public SimulateResponse simulate(@Valid @RequestBody SimulateRequest request) {
        // minta service menghitung cicilan
        return service.simulate(request);
    }

    // POST /loans : ajukan pinjaman
    @PostMapping
    public Loan apply(@Valid @RequestBody ApplyRequest request) {
        // minta service menyimpan pengajuan
        return service.apply(request);
    }

    // GET /loans : daftar pinjaman
    @GetMapping
    public List<Loan> list() {
        // minta service mengambil semua data
        return service.list();
    }

    // PUT /loans/{id}/approve : setujui pinjaman
    @PutMapping("/{id}/approve")
    public Loan approve(@PathVariable("id") Long id) {
        // ubah status pinjaman menjadi APPROVED
        return service.changeStatus(id, "APPROVED");
    }

    // PUT /loans/{id}/reject : tolak pinjaman
    @PutMapping("/{id}/reject")
    public Loan reject(@PathVariable("id") Long id) {
        // ubah status pinjaman menjadi REJECTED
        return service.changeStatus(id, "REJECTED");
    }
}