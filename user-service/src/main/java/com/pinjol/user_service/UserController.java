package com.pinjol.user_service;

import com.pinjol.user_service.UserService.RegisterRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Menerima request HTTP dan meneruskannya ke UserService
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService service;

    // Spring otomatis memasukkan service lewat constructor ini
    public UserController(UserService service) {
        this.service = service;
    }

    // POST /users : daftar nasabah baru
    @PostMapping
    public AppUser register(@Valid @RequestBody RegisterRequest request) {
        // minta service menyimpan nasabah
        return service.register(request);
    }

    // GET /users : daftar semua nasabah
    @GetMapping
    public List<AppUser> list() {
        // minta service mengambil semua data
        return service.list();
    }

    // GET /users/{id} : detail satu nasabah
    @GetMapping("/{id}")
    public AppUser get(@PathVariable("id") Long id) {
        // minta service mencari berdasarkan id
        return service.get(id);
    }
}
