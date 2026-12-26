package com.pinjol.user_service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;

// Menerima request login
@RestController
public class AuthController {

    // data login yang dikirim
    record LoginRequest(@NotBlank String username, @NotBlank String password) {
    }

    // token yang dikembalikan
    record LoginResponse(String token) {
    }

    private final AuthService service;

    // Spring otomatis memasukkan service lewat constructor ini
    public AuthController(AuthService service) {
        this.service = service;
    }

    // POST /users/login : login admin
    @PostMapping("/users/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        // cek login, lalu kirim token
        return new LoginResponse(service.login(request.username(), request.password()));
    }
}
