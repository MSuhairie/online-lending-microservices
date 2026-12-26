package com.pinjol.loan_service;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;

// Memanggil user-service dengan batas waktu dan circuit breaker
@Component
public class UserClient {

    // untuk menulis pesan ke terminal
    private static final Logger log = LoggerFactory.getLogger(UserClient.class);

    private final RestClient restClient;
    // "sekring" yang memutus panggilan jika user-service terus gagal
    private final CircuitBreaker breaker;

    // alamat user-service dibaca dari application.properties
    public UserClient(@Value("${user-service.url}") String baseUrl) {
        // pengatur koneksi HTTP
        var factory = new SimpleClientHttpRequestFactory();
        // maksimal 2 detik untuk tersambung
        factory.setConnectTimeout(Duration.ofSeconds(2));
        // maksimal 3 detik menunggu jawaban
        factory.setReadTimeout(Duration.ofSeconds(3));
        // buat HTTP client dengan alamat dan batas waktu di atas
        this.restClient = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();

        // aturan circuit breaker
        var config = CircuitBreakerConfig.custom()
                // yang dinilai 5 panggilan terakhir
                .slidingWindowSize(5)
                // mulai menilai setelah 3 panggilan
                .minimumNumberOfCalls(3)
                // putus jika 50% atau lebih gagal
                .failureRateThreshold(50)
                // tunggu 10 detik sebelum mencoba lagi
                .waitDurationInOpenState(Duration.ofSeconds(10))
                // jawaban 4xx bukan kegagalan service, jadi tidak dihitung
                .ignoreExceptions(HttpClientErrorException.class)
                .build();
        // buat circuit breaker bernama userService
        this.breaker = CircuitBreaker.of("userService", config);
    }

    // memastikan nasabah ada sebelum pinjaman diterima
    public void checkUserExists(Long userId) {
        // ambil token milik orang yang sedang mengajukan pinjaman
        var auth = (JwtAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();
        String token = auth.getToken().getTokenValue();
        try {
            // panggilan dijalankan di dalam pengawasan circuit breaker
            breaker.executeRunnable(() ->
                    restClient.get().uri("/users/{id}", userId)
                            // teruskan token ke user-service
                            .headers(h -> h.setBearerAuth(token))
                            .retrieve().toBodilessEntity());
        } catch (HttpClientErrorException.NotFound e) {
            // user-service menjawab 404
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nasabah tidak ditemukan");
        } catch (HttpClientErrorException e) {
            // user-service menolak token atau akses
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Akses ditolak user-service");
        } catch (CallNotPermittedException e) {
            // sekring terbuka: langsung tolak tanpa memanggil user-service
            log.warn("Circuit breaker {}: panggilan tidak diteruskan", breaker.getState());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "user-service sedang dihentikan sementara");
        } catch (RestClientException e) {
            // service mati, terlalu lambat, atau menjawab error
            log.warn("user-service gagal dipanggil, status sekring: {}", breaker.getState());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "user-service tidak bisa dihubungi");
        }
    }
}