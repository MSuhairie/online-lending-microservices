# Online Lending Microservices

Proyek belajar Spring Boot microservice: simulasi pinjaman online dari pendaftaran sampai pembayaran cicilan. Semua data hanya simulasi.

## Arsitektur

```
Klien → api-gateway ─┬─ loan-service ──> Kafka ─┬─> disbursement-service
                     │       │                  └─> repayment-service
                     │       └─> user-service (cek nasabah)
                     ├─ user-service
                     └─ repayment-service
```

| Service | Port | Database | Fungsi |
|---|---|---|---|
| api-gateway | 9000 | - | Pintu masuk semua request |
| loan-service | 8080 | loan_db | Simulasi, pengajuan, approve/reject |
| user-service | 8081 | user_db | Data nasabah dan login admin |
| repayment-service | 8082 | repayment_db | Jadwal cicilan, pembayaran, denda |
| disbursement-service | - | - | Simulasi pencairan lewat Kafka |

## Teknologi

Java 25, Spring Boot 4.2, Spring Cloud Gateway, Spring Data JPA, PostgreSQL, Apache Kafka, Spring Security (JWT), Resilience4j, JUnit dan Mockito.

## Persiapan

1. Pasang JDK 25, PostgreSQL, dan Docker Desktop.
2. Buat user dan database:
   ```sql
   CREATE USER pinjol WITH PASSWORD 'password-anda';
   CREATE DATABASE loan_db OWNER pinjol;
   CREATE DATABASE user_db OWNER pinjol;
   CREATE DATABASE repayment_db OWNER pinjol;
   ```
3. Buat environment variable:

   | Nama | Isi |
   |---|---|
   | `DB_PASSWORD` | password user `pinjol` |
   | `JWT_SECRET` | teks acak minimal 32 karakter |
   | `ADMIN_PASSWORD` | password login admin |

## Menjalankan

Nyalakan Kafka:

```powershell
docker compose up -d kafka
```

Lalu jalankan tiap service di terminal terpisah:

```powershell
cd nama-service
.\mvnw spring-boot:run
```

## Endpoint (lewat http://localhost:9000)

| Method | URL | Keterangan |
|---|---|---|
| POST | `/users` | Daftar nasabah |
| GET | `/users`, `/users/{id}` | Lihat nasabah |
| POST | `/users/login` | Login admin, menghasilkan token |
| POST | `/loans/simulate` | Simulasi cicilan |
| POST | `/loans` | Ajukan pinjaman |
| GET | `/loans` | Daftar pinjaman |
| PUT | `/loans/{id}/approve` | Setujui (perlu token admin) |
| PUT | `/loans/{id}/reject` | Tolak (perlu token admin) |
| GET | `/repayments/{loanId}` | Jadwal cicilan |
| POST | `/repayments/{loanId}/pay` | Bayar satu cicilan |

## Test

```powershell
cd loan-service
.\mvnw test "-Dtest=LoanServiceTest"
```

## Keterbatasan

- Endpoint pembayaran belum memakai login.
- Data nasabah (termasuk NIK) masih bisa dibaca tanpa login, jadi gunakan data palsu.
- Parameter `?date=` pada pembayaran hanya untuk mencoba denda dan harus dihapus untuk pemakaian nyata.
- Pesan Kafka bisa hilang jika Kafka mati saat approve (belum memakai pola Outbox).
