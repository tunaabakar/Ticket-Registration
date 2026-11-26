# Ticket-Registration

Aplikasi desktop berbasis Java Swing untuk mendaftarkan tiket konser. Data disimpan di MySQL melalui JDBC (MySQL Connector/J), dan semua proses database dijalankan di thread terpisah supaya tampilan tidak membeku.

**Ridho Hidayat**
**F1D02410089**

## Screenshot

![Tampilan Registrasi](<images/Screenshot 2026-11-27 014226.png>)
![Tampilan List Teregistrasi](<images/Screenshot 2026-11-27 014306.png>)

## Fitur

- **Register**: isi nama, pilih kategori tiket (VIP, Festival, Reguler), dan jumlah tiket (1 sampai 6), lalu simpan.
- **Registered List**: menampilkan semua pendaftar dalam tabel (No, Name, Category, Qty, Total), diurutkan dari yang terbaru. Kolom **No** adalah nomor urut yang selalu rapi (1, 2, 3, ...) meskipun ada data yang dihapus.
- **Reload**: membaca ulang data dari database, berguna jika data berubah di luar aplikasi. Setelah Save, Edit, dan Delete, tabel sudah dimuat ulang otomatis.
- **Edit**: ubah kategori dan jumlah tiket dari baris yang dipilih. Total harga dihitung ulang otomatis.
- **Delete**: hapus baris yang dipilih setelah konfirmasi.
- **Status bar** di bawah menampilkan proses yang sedang berjalan ("Saving...", "Loading...") dan ringkasan jumlah pendaftar beserta total pendapatan.
- Validasi: nama tidak boleh kosong, dan edit/hapus mengharuskan baris dipilih lebih dulu.

### Harga tiket (fiktif)

| Kategori | Harga per tiket |
|----------|-----------------|
| VIP      | Rp 1.500.000    |
| Festival | Rp 900.000      |
| Reguler  | Rp 500.000      |

Total = harga kategori x jumlah tiket.

## Struktur kode

| File | Peran |
|------|-------|
| `TiketApp.java` | Satu jendela (JFrame) berisi tampilan dan semua aksi CRUD. Pindah halaman memakai `CardLayout` lewat tombol di bagian atas. Menyimpan ID asli tiap baris di list `daftarId`. Berisi `main`. |
| `TiketDAO.java` | Semua kode database (tanpa kode GUI): koneksi, pembuatan tabel, dan operasi create, read, update, delete. |
| `Tugas.java` | Pembantu threading: menjalankan pekerjaan database di thread terpisah, lalu mengembalikan hasilnya ke thread GUI. |
| `BackgroundPanel.java` | Panel untuk gambar latar (hanya tampilan). |

## Cara kerja

### Pola thread

Semua aksi yang menyentuh database melewati method `kerjakan(...)` di `TiketApp`:

1. Tombol terkait dinonaktifkan dan status bar menampilkan keterangan proses.
2. `Tugas.jalankan(...)` menjalankan kode database di `Thread` baru.
3. Hasilnya dikirim kembali lewat `SwingUtilities.invokeLater`, sehingga perubahan tampilan aman dilakukan di thread GUI. Jika terjadi error, pesannya ditampilkan di status bar.

### Database (`TiketDAO`)

- Memakai `PreparedStatement` agar aman dari SQL injection.
- Operasi tulis (insert, update, delete) dijalankan dalam transaksi: `commit` jika berhasil dan `rollback` jika gagal.
- Operasi baca memakai `ResultSet` dan mengembalikan `List<Object[]>` dengan isi `{id, nama, kategori, jumlah, total}`.
- Total harga dihitung di sisi Java oleh method `harga(kategori) * jumlah`.

### Nomor urut dan ID

Kolom pertama tabel adalah **nomor urut** yang dibuat di sisi tampilan (`muat()` di `TiketApp`), bukan ID database. ID asli dari kolom `id` disimpan terpisah di list `daftarId`, urutannya sama dengan baris tabel. Saat Edit atau Delete, program mengambil ID dari `daftarId.get(baris)`, sehingga data yang diubah atau dihapus selalu tepat.

Alasannya, `AUTO_INCREMENT` di MySQL hanya naik dan tidak mundur ketika baris dihapus, jadi ID database bisa melompat (misalnya 2, 5, 6). Dengan nomor urut di tampilan, ID database tetap stabil dan tabel tetap rapi.

### Tabel

Database `mygo_db` dan tabel `tiket` dibuat otomatis saat aplikasi pertama kali dijalankan (`createDatabaseIfNotExist=true` pada URL dan `buatTabel()` di DAO).

```sql
CREATE TABLE IF NOT EXISTS tiket (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    nama     VARCHAR(50) NOT NULL,
    kategori VARCHAR(20) NOT NULL,
    jumlah   INT NOT NULL,
    total    BIGINT NOT NULL
);
```

## Catatan

- Jika status bar menampilkan "Communications link failure", artinya MySQL belum berjalan atau tidak bisa dihubungi di alamat yang tertera pada `URL`.
- Nama pendaftar tidak bisa diubah lewat Edit. Hanya kategori dan jumlah tiket yang bisa diubah.