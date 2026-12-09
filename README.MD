# CS Bot Toko

CS Bot Toko adalah aplikasi customer service berbasis web yang membantu pelanggan mendapatkan informasi produk, harga, stok, pengiriman, serta metode pembayaran secara interaktif. Aplikasi dibangun menggunakan Spring Boot dan Vaadin dengan PostgreSQL sebagai penyimpanan data.

Jawaban dapat menggunakan Google Gemini melalui Gemini Developer API, tetapi aplikasi tetap memiliki mode demo berbasis kata kunci apabila API key belum diisi sehingga tetap dapat dijalankan untuk keperluan presentasi.

## Identitas Pengembang

| Keterangan | Data |
|---|---|
| Nama | **[Isi Nama Lengkap Kamu]** |
| NIM | **[Isi NIM Kamu]** |
| Mata Kuliah | Pemrograman Berorientasi Objek (PBO) |
| Kegiatan | UAS 2026 |

## Teknologi dan Library

| Teknologi / Library | Keterangan |
|---|---|
| Java 25 | Bahasa pemrograman utama |
| Spring Boot 4.1.2 | Framework backend dan dependency injection |
| Spring Boot JDBC | Akses database melalui `JdbcTemplate` |
| Vaadin 25.3.4 | Framework UI Java berbasis komponen web |
| Vaadin Spring Boot Starter | Integrasi Vaadin dengan Spring Boot |
| PostgreSQL Driver | Driver JDBC untuk database PostgreSQL |
| H2 Database | Database untuk pengujian |
| Jackson Databind | Pemrosesan data JSON |
| Spring Boot DevTools | Reload aplikasi saat pengembangan |
| Google Gemini Developer API | Sumber jawaban AI pada chat customer service |
| Maven | Build tool dan pengelola dependency |
| JUnit 5 / Spring Boot Test | Pengujian unit dan integrasi |

## Fitur Utama

### Autentikasi dan Pengguna
- Registrasi akun pengguna baru.
- Login dengan username dan password.
- Penyimpanan password menggunakan hash.
- Sesi login melalui Vaadin session dan cookie bertanda tangan.
- Pembatasan halaman dan fungsi berdasarkan role `ADMIN` dan `USER`.
- Akun root administrator dibuat otomatis saat aplikasi pertama dijalankan.
- Pengguna dapat mengubah nama lengkap, password, dan foto profil.

### Chat Customer Service
- Obrolan interaktif melalui halaman utama.
- Riwayat chat disimpan untuk setiap pengguna.
- Pertanyaan dibatasi maksimal 500 karakter.
- Tombol jawaban cepat untuk daftar produk, pengiriman, dan pembayaran.
- Loading indicator saat jawaban AI diproses.
- AI menerima konteks katalog produk dan kebijakan toko dari database.
- Mode demo otomatis aktif jika `GEMINI_API_KEY` kosong.

### Manajemen Produk
- Menampilkan daftar, pencarian, dan pengurutan produk.
- Pengurutan berdasarkan nama, harga, atau stok.
- Admin dapat menambah, mengubah, menghapus, dan mengunggah gambar produk.
- Pengguna biasa dapat melihat katalog produk.
- Gambar produk dari unggahan tersimpan pada direktori `uploads/`.
- Menyediakan gambar bawaan berdasarkan kategori ketika gambar produk belum diunggah.

### Administrasi
- Admin dapat melihat daftar seluruh pengguna beserta role-nya.
- Admin dapat membuka riwayat obrolan pengguna lain dalam mode read-only.
- Menu Pengguna hanya tampil dan dapat diakses oleh role administrator.

## Arsitektur

Proyek menerapkan pemisahan tanggung jawab dengan pendekatan berlapis:

- `framework`: Route, tampilan Vaadin, autentikasi session, dan integrasi UI.
- `usecase`: Logika aplikasi, validasi, dan orkestrasi proses.
- `domain`: Entity, interface repository/gateway, enum, serta exception.
- `adapter`: Implementasi repository JDBC, gateway Gemini/demo, penyimpanan file, dan presenter.
- `config`: Wiring dependency Spring dan seed data awal.

## Struktur Direktori

```text
.
├── pom.xml
├── README.md
├── .env.example
├── .gitignore
├── Jenkinsfile
├── uploads/                    # File gambar yang diunggah
├── src/
│   ├── main/
│   │   ├── java/org/delcom/ifs25012springbootcsbot/
│   │   │   ├── App.java
│   │   │   ├── DotEnv.java
│   │   │   ├── config/
│   │   │   ├── domain/
│   │   │   ├── usecase/
│   │   │   ├── adapter/
│   │   │   └── framework/
│   │   ├── resources/
│   │   │   ├── application.yaml
│   │   │   └── META-INF/resources/
│   │   └── frontend/
│   │       └── generated/
│   └── test/
│       ├── java/
│       └── resources/
└── target/                     # Hasil build Maven
```

## Prasyarat

Pastikan perangkat sudah memiliki:

- Java Development Kit (JDK) versi 25
- Apache Maven
- PostgreSQL versi yang mendukung JDBC PostgreSQL
- Database `pbo2026_csbot`
- Browser modern, seperti Google Chrome
- Google Gemini API key (opsional)

## Persiapan Database PostgreSQL

1. Jalankan layanan PostgreSQL.
2. Buat database:

```sql
CREATE DATABASE pbo2026_csbot;
```

3. Pastikan username dan password PostgreSQL tersedia.
4. Tabel `users`, `products`, dan `chat_messages` dibuat otomatis oleh `SchemaInitializer`.
5. Saat startup, aplikasi juga menambahkan akun admin dan produk awal jika data belum tersedia.

## Instalasi dan Konfigurasi

1. Masuk ke direktori proyek.

```bash
cd "c:\Users\MSII\Documents\SEMESTER 3\PBO\PROYEK UAS\ifs25012-PROYEK-pbo2026-springboot-csbot"
```

2. Salin `.env.example` menjadi `.env`.

PowerShell:

```powershell
Copy-Item .env.example .env
```

Command Prompt:

```bat
copy .env.example .env
```

Linux/macOS atau Git Bash:

```bash
cp .env.example .env
```

3. Isi nilai pada `.env` sesuai PostgreSQL lokal:

```dotenv
APP_PORT=8080

DB_CONNECTION=pgsql
DB_HOST=localhost
DB_PORT=5432
DB_DATABASE=pbo2026_csbot
DB_USERNAME=postgres
DB_PASSWORD=isi_password_postgresql_kamu

ROOT_USERNAME=admin
ROOT_PASSWORD=admin

UPLOAD_DIR=uploads
STORE_NAME=Toko Maju Jaya

# Kosongkan untuk mode demo
GEMINI_API_KEY=
AI_MODEL=gemini-3.5-flash-lite
```

Variabel `.env` yang digunakan aplikasi:

| Variabel | Fungsi |
|---|---|
| `APP_PORT` | Port aplikasi web, default `8080` |
| `DB_HOST` | Host PostgreSQL |
| `DB_PORT` | Port PostgreSQL, umumnya `5432` |
| `DB_DATABASE` | Nama database |
| `DB_USERNAME` | Username PostgreSQL |
| `DB_PASSWORD` | Password PostgreSQL |
| `ROOT_USERNAME` | Username akun admin awal |
| `ROOT_PASSWORD` | Password akun admin awal |
| `UPLOAD_DIR` | Direktori penyimpanan file unggahan |
| `STORE_NAME` | Nama toko yang digunakan oleh AI |
| `GEMINI_API_KEY` | API key Gemini; kosongkan untuk mode demo |
| `AI_MODEL` | Nama model Gemini |

Jangan membagikan atau melakukan commit terhadap file `.env`. File ini sudah dicantumkan dalam `.gitignore`.

## Menjalankan Aplikasi

Jalankan dari direktori root:

```bash
mvn spring-boot:run
```

Setelah aplikasi berhasil dijalankan, buka:

```text
http://localhost:8080
```

Port dapat disesuaikan melalui `APP_PORT` pada file `.env`.

Login administrator bawaan:

| Username | Password |
|---|---|
| `admin` | `admin` |

Nilai tersebut dapat diubah melalui variabel `ROOT_USERNAME` dan `ROOT_PASSWORD` pada `.env` sebelum akun awal dibuat.

## Mode Demo dan Gemini

Jika `GEMINI_API_KEY` dikosongkan, aplikasi menggunakan `RuleBasedAiGateway` untuk menjawab pertanyaan umum berbasis kata kunci.

Untuk mengaktifkan Gemini:

1. Buat API key dari Google AI Studio.
2. Isi `GEMINI_API_KEY` pada `.env`.
3. Sesuaikan `AI_MODEL` jika diperlukan.
4. Jalankan ulang aplikasi.

API key tidak boleh ditulis langsung ke source code atau dibagikan melalui repository publik.

## Jalur Halaman Aplikasi

| Jalur | Halaman | Akses |
|---|---|---|
| `/login` | Login | Publik |
| `/register` | Registrasi pengguna | Publik |
| `/` | Chat customer service | Pengguna login |
| `/profile` | Profil pengguna | Pengguna login |
| `/products` | Daftar dan manajemen produk | Semua pengguna login; CRUD untuk admin |
| `/users` | Daftar pengguna | Admin |
| `/user-chats?userId=<id>` | Riwayat chat pengguna | Admin, read-only |

## Menjalankan Pengujian

Menjalankan seluruh pengujian Maven:

```bash
mvn test
```

Pengujian saat ini mencakup:

- `AppTest`
- `ChatUseCaseTest`
- `GeminiAiGatewayTest`

## Build Production

Membangun aplikasi beserta frontend production:

```bash
mvn -Pproduction clean package
```

Menjalankan file JAR hasil build:

```bash
java -jar target/ifs25012-p5-pbo2026-springboot-csbot-0.0.1-SNAPSHOT.jar
```

Pastikan environment variable database tetap tersedia saat menjalankan JAR tersebut.
