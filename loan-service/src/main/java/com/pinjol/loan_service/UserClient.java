package com.pinjol.loan_service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

// Bertugas memanggil user-service lewat HTTP
@Component
public class UserClient {

    private final RestClient restClient;

    // alamat user-service dibaca dari application.properties
    public UserClient(@Value("${user-service.url}") String baseUrl) {
        // siapkan HTTP client dengan alamat dasar user-service
        this.restClient = RestClient.create(baseUrl);
    }

    // memastikan nasabah ada sebelum pinjaman diterima
    public void checkUserExists(Long userId) {
        try {
            // panggil GET /users/{id}; isi respons tidak dipakai
            restClient.get().uri("/users/{id}", userId).retrieve().toBodilessEntity();
        } catch (HttpClientErrorException.NotFound e) {
            // user-service menjawab 404
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nasabah tidak ditemukan");
        } catch (ResourceAccessException e) {
            // user-service mati atau tidak bisa dihubungi
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "user-service tidak bisa dihubungi");
        }
    }
}