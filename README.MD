# Asisten Virtual Maju Jaya

**Asisten Virtual Maju Jaya** adalah sistem customer service toko berbasis web yang menggabungkan chatbot AI dengan manajemen katalog produk. Pelanggan dapat bertanya tentang nama produk, harga, stok, pengiriman, dan metode pembayaran melalui halaman obrolan. Administrator dapat mengelola produk dan data pengguna melalui antarmuka web.

Konteks katalog, termasuk harga dan jumlah stok, dibaca langsung dari repository setiap kali chatbot menjawab. Aplikasi menggunakan Google Gemini melalui Gemini Developer API jika `GEMINI_API_KEY` tersedia. Jika tidak, aplikasi tetap dapat dijalankan dalam mode demo berbasis aturan/kata kunci.

Proyek ini dibuat sebagai **Proyek UAS Pemrograman Berorientasi Objek (PBO)**.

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
| Vaadin Flow 25.3.4 | Framework UI Java berbasis komponen web |
| Vaadin Spring Boot Starter | Integrasi Vaadin dengan Spring Boot |
| PostgreSQL JDBC Driver | Koneksi database PostgreSQL saat aplikasi berjalan |
| H2 Database | Database in-memory untuk pengujian (`test` scope) |
| Jackson Databind | Pemrosesan data JSON |
| Spring Boot DevTools | Reload aplikasi saat pengembangan |
| Google Gemini Developer API | Penyedia jawaban AI melalui HTTP API |
| Maven | Build tool dan pengelola dependency |
| JUnit 5, Mockito, Spring Boot Test | Pengujian unit dan integrasi |

Versi Java dan dependency utama mengikuti `pom.xml`: Java 25, Spring Boot 4.1.2, serta Vaadin 25.3.4. Proyek menggunakan JDBC (`JdbcTemplate`), bukan JPA/Hibernate.

## Fitur Utama

### Autentikasi dan Pengguna
- Registrasi akun pengguna baru.
- Login dengan username dan password.
- Penyimpanan password menggunakan hash.
- Sesi login melalui Vaadin session dan cookie browser bertanda tangan; login diminta kembali setelah sesi browser berakhir.
- Pembatasan halaman dan fungsi berdasarkan role `ADMIN` dan `USER`.
- Akun root administrator dibuat otomatis saat aplikasi pertama dijalankan.
- Pengguna dapat mengubah nama lengkap, password, dan foto profil.

### Chat Customer Service
- Obrolan interaktif melalui halaman utama.
- Riwayat chat disimpan untuk setiap pengguna.
- Pertanyaan dibatasi maksimal 500 karakter.
- Tombol jawaban cepat untuk daftar produk, pengiriman, dan pembayaran.
- Indikator “Asisten sedang mengetik...” dan scroll otomatis saat pesan baru masuk.
- AI menerima katalog produk, harga, dan stok terbaru dari repository pada setiap pertanyaan; kebijakan toko disertakan dalam konteks sistem.
- Mode demo otomatis aktif jika `GEMINI_API_KEY` kosong.

### Manajemen Produk
- Menampilkan daftar, pencarian, dan pengurutan produk.
- Pengurutan berdasarkan nama, harga, atau stok.
- Admin dapat menambah, mengubah, dan menghapus produk melalui dialog; penghapusan meminta konfirmasi.
- Data produk mencakup nama, kategori, harga, stok, deskripsi, serta URL/path gambar.
- Seeder memastikan 20 produk contoh tersedia dalam kategori Aksesoris, Perlengkapan Rumah Tangga, Alat-Alat Motor, Pakaian, dan Elektronik; produk yang sudah ada tidak ditambahkan ulang.
- Filter kategori dapat dipakai bersamaan dengan pencarian teks dan pengurutan; admin juga dapat membuat tiga produk demo acak dari toolbar.
- Indikator stok menggunakan badge warna: hijau untuk stok minimal 10, kuning/oranye untuk stok 1–9, dan merah “Habis” untuk stok 0.
- Pengguna biasa dapat melihat katalog produk.
- Gambar dapat merujuk ke URL web atau path aplikasi. Produk tanpa gambar khusus menggunakan gambar bawaan yang sesuai.
- Foto katalog disimpan sebagai aset lokal; daftar sumber dan lisensinya tersedia di [PRODUCT_IMAGE_SOURCES.md](./PRODUCT_IMAGE_SOURCES.md).

### Administrasi
- Admin dapat melihat daftar seluruh pengguna beserta role-nya.
- Admin dapat membuka riwayat obrolan pengguna lain dalam mode read-only.
- Menu Pengguna hanya tampil dan dapat diakses oleh role administrator.

## Arsitektur

Proyek memisahkan tanggung jawab antarlapisan agar aturan bisnis tidak bergantung langsung pada tampilan atau teknologi database:

- **Model/Entity — `domain.entity`**: `Product`, `User`, `ChatMessage`, dan enum terkait merepresentasikan data inti domain. Entity menggunakan `record` untuk menyimpan data secara ringkas dan immutable.
- **Repository — `domain.repository`**: interface `IRepository`, `IProductRepository`, `IUserRepository`, dan `IChatRepository` mendefinisikan kontrak akses data. Implementasi JDBC berada di `adapter.repository`, misalnya `JdbcProductRepository`.
- **Service/Logika aplikasi — `usecase`**: `ProductUseCase`, `UserUseCase`, `AuthUseCase`, dan `ChatUseCase` mengatur validasi serta alur bisnis dengan menggunakan kontrak repository.
- **Gateway AI — `domain.gateway` dan `adapter.ai`**: `IAiGateway` menjadi abstraksi layanan AI; `GeminiAiGateway` mengakses Gemini dan `RuleBasedAiGateway` menjadi alternatif mode demo.
- **UI Views — `framework.view`**: `ChatView`, `ProductView`, `LoginView`, `ProfileView`, dan view lain membangun antarmuka Vaadin Flow. `MainLayout` menyediakan layout dan navigasi aplikasi.
- **Konfigurasi — `config`**: `AppConfig` menyusun dependency Spring dan data awal. `DotEnv` memuat konfigurasi dari file `.env`.

### Penerapan Konsep PBO

- **Abstraksi**: interface repository dan `IAiGateway` menyembunyikan detail penyimpanan maupun penyedia AI dari use case.
- **Enkapsulasi**: tanggung jawab validasi dan aturan bisnis diletakkan di kelas use case; akses database ditangani repository JDBC.
- **Pewarisan**: halaman Vaadin mewarisi komponen/layout Vaadin, misalnya `ChatView` dan `ProductView` dari `VerticalLayout`.
- **Polimorfisme**: `GeminiAiGateway` dan `RuleBasedAiGateway` dapat digunakan melalui kontrak `IAiGateway` yang sama.
- **Komposisi dan dependency injection**: use case disusun dengan repository/gateway yang dibutuhkan dan dependency dirangkai oleh Spring.

## Struktur Direktori

```text
.
├── pom.xml
├── README.MD
├── PRODUCT_IMAGE_SOURCES.md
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
│   │   │   │   ├── entity/
│   │   │   │   ├── repository/
│   │   │   │   ├── gateway/
│   │   │   │   └── exception/
│   │   │   ├── usecase/
│   │   │   ├── adapter/
│   │   │   │   ├── repository/
│   │   │   │   ├── ai/
│   │   │   │   ├── presenter/
│   │   │   │   └── storage/
│   │   │   └── framework/
│   │   │       ├── view/
│   │   │       └── auth/
│   │   ├── resources/
│   │   │   ├── application.yaml
│   │   │   └── META-INF/resources/
│   │   │       ├── images/
│   │   │       │   └── products/
│   │   │       └── styles.css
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
- PostgreSQL versi yang mendukung JDBC PostgreSQL
- Database `pbo2026_csbot`
- Browser modern, seperti Google Chrome
- Google Gemini API key (opsional)

Maven Wrapper (`mvnw`/`mvnw.cmd`) sudah disertakan, sehingga instalasi Maven terpisah tidak diperlukan.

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

Setelah file disalin, buka `.env` dan isi `GEMINI_API_KEY` dengan API key dari Google AI Studio. Biarkan nilainya kosong untuk menggunakan mode demo tanpa Gemini.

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

Untuk mengaktifkan Gemini, isi `GEMINI_API_KEY` dengan API key dari Google AI Studio. Jika ingin menjalankan mode demo, biarkan nilainya kosong. `DotEnv` memuat `.env` dari direktori kerja saat aplikasi dimulai; environment variable yang sudah tersedia di sistem tetap diprioritaskan.

Jangan membagikan atau melakukan commit terhadap file `.env`. File ini sudah dicantumkan dalam `.gitignore`.

## Menjalankan Aplikasi

Jalankan dari direktori root menggunakan Maven Wrapper.

Linux/macOS/Jenkins:

```bash
./mvnw spring-boot:run
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run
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
Ganti kredensial bawaan sebelum aplikasi digunakan di lingkungan selain lokal/demo.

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
./mvnw test
```

Di Windows, gunakan `.\mvnw.cmd test`.

Pengujian saat ini mencakup:

- `AppTest`
- `ChatUseCaseTest`
- `ProductUseCaseTest`
- `GeminiAiGatewayTest`

`ChatUseCaseTest` juga memverifikasi bahwa konteks pertanyaan berikutnya memakai jumlah stok terbaru dari repository.

## Build Production

Membangun aplikasi beserta frontend production:

```bash
./mvnw -Pproduction clean package
```

Di Windows, gunakan `.\mvnw.cmd -Pproduction clean package`.

Menjalankan file JAR hasil build:

```bash
java -jar target/ifs25012-p5-pbo2026-springboot-csbot-0.0.1-SNAPSHOT.jar
```

Pastikan environment variable database tetap tersedia saat menjalankan JAR tersebut.
