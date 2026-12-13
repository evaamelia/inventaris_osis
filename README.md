# Sistem Peminjaman Barang Inventaris OSIS

Aplikasi desktop (Java Swing + MySQL/MariaDB) untuk mengelola peminjaman dan pengembalian barang inventaris di
Sekretariat OSIS **SMK Pertiwi Kuningan**, mulai dari pengajuan, persetujuan, penyerahan, hingga pengembalian beserta denda.
Proyek mata kuliah Pemrograman Desktop (TINFCW242108), Universitas Kuningan.

| | |
|---|---|
| Pembuat | Eva Amelia (NIM 20250810016) |
| Mata kuliah | Pemrograman Desktop (TINFCW242108) |
| Dosen pengampu | Rio Andriyat Krisdiawan, S.Kom., M.Kom. |
| Program studi | S1 Teknik Informatika, Universitas Kuningan |
| Periode | 2026 Ganjil (Tahap 3: Pelaporan dan Produk Akhir) |

## Status modul
| Modul | Status |
|---|---|
| Login, kata sandi di-hash SHA-256, logout | Selesai |
| Tiga peran: **Admin**, **Petugas Piket**, **Peminjam** (menu dan dashboard per peran) | Selesai |
| Data master (CRUD + cari, form berbentuk modal): Barang, Kelas, Pengguna | Selesai |
| Transaksi peminjaman: Ajukan, Validasi, Serahkan, Pengembalian (commit/rollback) | Selesai |
| Denda keterlambatan otomatis, catatan kondisi, dan sanksi barang rusak | Selesai |
| Riwayat peminjaman dan daftar inventaris | Selesai |
| Laporan JasperReports (3 laporan, preview dan ekspor PDF) | Selesai |

## Peran dan hak akses
| | Admin | Petugas Piket | Peminjam |
|---|---|---|---|
| Dashboard | ringkasan inventaris dan peminjaman | tugas piket | peminjaman miliknya |
| Data Barang, Kelas, Pengguna | kelola | - | - |
| Daftar inventaris | lewat Data Barang | lihat | pilih saat mengajukan |
| Pengajuan peminjaman | setujui atau tolak | - | ajukan, batalkan yang masih Pending |
| Penyerahan dan pengembalian | - | catat | - |
| Riwayat | semua transaksi | semua transaksi | miliknya |
| Laporan | ya | - | - |

| Peran | Menu (sidebar) |
|---|---|
| Admin | Dashboard, Data Barang, Data Kelas, Data Pengguna, Validasi Pengajuan, Riwayat Peminjaman, Laporan |
| Petugas Piket | Dashboard, Daftar Inventaris, Serahkan, Pengembalian, Riwayat Peminjaman |
| Peminjam | Dashboard, Ajukan Peminjaman, Peminjaman Saya, Riwayat |

Peran dikenali otomatis dari akun, tidak ada pilihan peran di form login. Akun Petugas Piket dibuat oleh Admin di menu
**Data Pengguna**. Sebelum login tersedia halaman **Beranda** (Tentang Kami, Cara Meminjam, Alur Peminjaman, Kontak).

## Alur peminjaman
`Pending` -> `Disetujui` atau `Ditolak` -> `Dipinjam` -> `Selesai`

- Masa peminjaman maksimal **3 hari** dari tanggal pinjam.
- Penolakan wajib disertai alasan.
- Stok berkurang saat barang diserahkan dan kembali saat pengembalian dikonfirmasi.
- Denda keterlambatan **Rp5.000 per hari per transaksi**, dihitung otomatis (hari libur ikut dihitung).
- Barang rusak wajib diberi catatan kondisi dan sanksi.

## Sumber data
| Data | Sumber |
|---|---|
| Nama, NIS, dan kelas siswa contoh (`data_sample_pengguna.sql`) | Daftar absensi 2025/2026 |
| Tanggal lahir dan kata sandi siswa contoh | **Karangan**, hanya untuk contoh |
| Data barang, kelas, dan akun bawaan | Data awal untuk pengujian dan presentasi |

Berkas data siswa memuat nama dan NIS. Jangan diunggah ke repositori publik tanpa izin pihak sekolah.

## Akun awal
| Username | Kata sandi | Peran | Nama |
|---|---|---|---|
| `ADMIN` | `fadlanadmin` | Admin | Fadlan |
| `242510066157` | `piket1` | Petugas Piket | Abifa Shidqi Ali |
| `242510066159` | `piket2` | Petugas Piket | Ali Hafidz Nurhasan |
| `siswa1` | `siswa123` | Peminjam | Aditya Pratama (XI TKJ) |
| `siswa2` | `siswa123` | Peminjam | Siti Nurhaliza (XI LP) |

Akun siswa contoh tambahan memakai NIS sebagai username; kata sandinya ada di `database/daftar_akun_sample.csv`.
Akun ini hanya untuk pengujian dan presentasi; ganti kata sandi sebelum dipakai sungguhan.

## Basis data
Database `inventaris_osis` berisi 5 tabel: `kelas`, `pengguna`, `barang`, `peminjaman`, dan `peminjaman_detail`.

| Berkas | Kegunaan |
|---|---|
| `database/inventaris_osis.sql` | Instalasi baru: struktur dan data awal. **Menghapus dan membuat ulang database.** |
| `database/data_sample_pengguna.sql` | Opsional: 50 akun siswa contoh |
| `database/update_denda.sql` | Untuk database lama: menambah kolom denda tanpa menghapus data |

## Laporan JasperReports (menu **Laporan**, khusus Admin)
| No | Laporan | Isi |
|---|---|---|
| 1 | Rekapitulasi Peminjaman per Periode | peminjam, barang, tanggal, keterlambatan, kondisi, denda, sanksi, dan total |
| 2 | Barang Belum Dikembalikan (Jatuh Tempo) | peminjaman yang melewati rencana kembali |
| 3 | Kondisi dan Frekuensi Penggunaan Barang | kondisi barang dan seberapa sering dipinjam |

Templat ada di folder `reports/`.

## Struktur
```
PeminjamanInventarisOSIS/
|-- database/                 skrip SQL dan daftar akun contoh
|-- lib/                      JDBC MySQL, JasperReports, dan pustaka pendukung
|-- reports/                  templat laporan .jrxml
|-- src/
|   |-- App.java              titik masuk
|   |-- config/Koneksi.java   koneksi JDBC dari db.properties
|   |-- model/                kelas data
|   |-- dao/                  akses data: semua query aplikasi (PreparedStatement)
|   |-- util/                 hash, sesi, komponen dan gaya tampilan, laporan
|   `-- view/                 halaman Swing, tanpa SQL
|-- db.properties             pengaturan koneksi
`-- build.bat                 kompilasi dan kemas JAR ke folder dist/
```

## Teknologi
Java (JDK 17 atau 21), Swing, MySQL / MariaDB (JDBC, MySQL Connector/J 9.1.0), SHA-256, JasperReports 6.21.3,
OpenPDF.

## Menjalankan
1. Nyalakan **MySQL** di XAMPP (nyalakan juga Apache untuk membuka phpMyAdmin).
2. Di phpMyAdmin, tab **Import**, impor `database/inventaris_osis.sql`. Bila perlu, impor juga
   `database/data_sample_pengguna.sql`.
3. Sesuaikan `db.properties` (host, port, nama database, user, password).
4. Buka folder proyek di VS Code dengan **Extension Pack for Java**, lalu jalankan `src/App.java`.
5. Masuk dengan salah satu akun awal di atas.

## Uji alur cepat
1. `siswa1` -> **Ajukan Peminjaman** -> status *Pending*.
2. `ADMIN` -> **Validasi Pengajuan** -> Setujui.
3. `242510066157` -> **Serahkan** -> status *Dipinjam*.
4. `242510066157` -> **Pengembalian** -> Proses Pengembalian -> status *Selesai*.
5. `ADMIN` -> **Laporan** -> Preview atau Ekspor PDF.

## Membuat JAR
Jalankan `build.bat` (perlu `javac` dan `jar` di PATH). Hasilnya folder `dist/` berisi JAR, `lib/`, `reports/`,
`db.properties`, dan `jalankan.bat`. Jalankan aplikasi lewat `dist/jalankan.bat`. Di komputer lain, sesuaikan
`db.properties` agar mengarah ke server MySQL yang dipakai.
