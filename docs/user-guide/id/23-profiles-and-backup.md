## Profil setelan dan pencadangan {#profiles}

Profil setelan adalah sekumpulan setelan bernama. Saat profil aktif, SandFly memakai setelan profil sebagai pengganti setelan Anda, baik di semua tempat maupun hanya di aplikasi dan situasi tertentu. **Cadangkan dan pulihkan** menyimpan semua setelan SandFly ke sebuah file dan memulihkannya dari file. File item hanya memuat jenis item tertentu, seperti makro atau profil gerakan, untuk dibagikan atau dipindahkan ke ponsel lain.

Untuk profil gerakan, yang hanya mengubah gerakan, lihat [](#gestures). Untuk profil suara, lihat [](#speech).

### Profil setelan {#profiles-settings-profiles}

Profil setelan hanya menyimpan setelan yang diubah di dalamnya. Setelan lain tetap memakai nilai tanpa profil. **Profil setelan**, di setelan SandFly, mencantumkan daftar profil dan menandai profil yang sedang aktif dengan **Digunakan**.

Profil dapat digunakan dengan dua cara:

- **Gunakan sekarang** menggunakan profil di semua tempat, sampai Anda menghentikannya. Dengan cara ini, hanya satu profil dapat digunakan dalam satu waktu. Lihat [](#profiles-use).
- **Gunakan otomatis** dan **Aplikasi** menggunakan profil di konten web, selama pembacaan berkelanjutan, saat mengedit teks, dalam mode pemilihan, saat perintah braille ditampilkan, di aplikasi yang Anda pilih, atau saat keyboard yang Anda pilih ditampilkan. Lihat [](#profiles-automatic).

Profil dapat menyimpan setelan utama SandFly, setelan keyboard braille, dan setelan penampil braille, termasuk gerakan, pintasan keyboard, profil gerakan, dan profil gerakan yang sedang digunakan. Profil tidak menyimpan kunci API, lisensi SandFly Pro, waktu pemeriksaan pembaruan terakhir, skrip yang terinstal beserta setelannya, draf tema suara, atau status ponsel ini, seperti tutorial dan dialog yang sudah pernah ditampilkan.

### Mode BlackBerry {#profiles-blackberry-mode}

**Mode BlackBerry**, di bagian bawah **Profil setelan**, membuat SandFly bekerja mirip dengan BlackBerry 10 Screen Reader. Gerakan, tombol, dan suara mode ini mungkin terasa asing jika Anda belum pernah menggunakan BlackBerry 10. Mengaktifkan setelan ini membuka dialog **Aktifkan mode BlackBerry?**. Pilih **Aktifkan** untuk mengonfirmasi. Pada kali pertama, SandFly membuat profil setelan, **Mode BlackBerry**, dan langsung menggunakannya. Profil ini mengatur:

- **Gerakan** > **Tata letak gerakan** ke **Gerakan BlackBerry**, dengan **SandFly menangani geser dua jari** aktif. Lihat [](#gestures-layout).
- Pada ponsel berkeyboard, **Peta tombol BlackBerry**. Lihat [](#keyboards-phones).
- Tema suara **BlackBerry**, yang diinstal SandFly. Tema ini berisi suara SandFly, bukan suara BlackBerry 10: tanpa suara saat fokus berpindah, dan dengan suara untuk perubahan layar, klik, pengguliran, akhir daftar, error, serta keyboard yang ditampilkan atau disembunyikan. **Suara dan getaran kontrol** nonaktif. Lihat [](#sound).
- SandFly tidak mengucapkan petunjuk penggunaan, posisi dalam daftar dan kisi, tindakan yang tersedia, atau pengumuman saat keyboard ditampilkan dan disembunyikan. Jenis kontrol tetap diucapkan, dan perubahan nada tetap aktif.

Setelan lainnya tetap seperti semula. Untuk mengubah apa yang diatur mode BlackBerry, ubah setelan profil **Mode BlackBerry**. Lihat [](#profiles-change-settings). Menonaktifkan mode BlackBerry menghentikan penggunaan profil. Saat mode diaktifkan kembali, profil digunakan beserta perubahan Anda. Untuk memulai dari setelan default, hapus profil tersebut. **Aktifkan atau nonaktifkan mode BlackBerry**, di bawah **SandFly** pada layar **Perintah**, melakukan hal yang sama dari gerakan atau tombol, dan juga membuka dialog konfirmasi sebelum mengaktifkan mode.

Mode BlackBerry digunakan di semua tempat, sama seperti profil yang digunakan dengan **Gunakan sekarang**, sehingga menggantikan profil lain yang digunakan dengan cara itu.

### Menambahkan profil setelan {#profiles-add}

1. Buka **Profil setelan** > **Profil setelan baru**.
2. Masukkan nama, atau biarkan kolom kosong untuk menggunakan nama yang disarankan, seperti "Profil 2".
3. Pilih **Oke**.

Profil baru belum mengatur setelan apa pun. Untuk menambahkan setelan ke dalamnya, lihat [](#profiles-change-settings).

### Mengubah setelan profil {#profiles-change-settings}

1. Buka **Profil setelan** lalu pilih profil.
2. Pilih **Ubah setelan**.

SandFly mengucapkan "Perubahan masuk ke <nama>" dan membuka setelan SandFly dengan profil tersebut diterapkan. Setiap setelan yang Anda ubah masuk ke profil ini. Saat Anda kembali ke layar profil atau ke **Profil setelan**, atau membuka aplikasi lain, SandFly mengucapkan "Perubahan disimpan ke <nama>".

Perubahan pada setelan yang diatur profil aktif juga disimpan ke profil tersebut, misalnya kecepatan bicara yang diubah dengan kontrol pembacaan. Setelan lain yang Anda ubah berlaku tanpa profil.

Untuk melihat setelan dalam sebuah profil, buka layar profil tersebut. **Setelan dalam profil ini** mencantumkan setiap setelan berdasarkan judul dan letaknya di setelan SandFly. Untuk menghapus setelan dari profil, pilih setelan, lalu pilih **Hapus**. Setelan kemudian kembali ke nilai tanpa profil.

### Menggunakan profil sekarang {#profiles-use}

1. Buka **Profil setelan** lalu pilih profil.
2. Pilih **Gunakan sekarang**.

Profil digunakan di semua tempat, termasuk di setelan SandFly. Untuk berhenti menggunakannya, pilih **Berhenti menggunakan** di layar yang sama.

Perintah berikut, di grup perintah **SandFly**, memilih profil yang digunakan di semua tempat. Secara default, perintah ini belum ditetapkan. Lihat [](#commands).

- **Pilih profil setelan**: membuka menu berisi **Tidak ada profil setelan** dan daftar profil.
- **Profil setelan berikutnya** dan **Profil setelan sebelumnya**: berpindah melalui daftar profil dan **Tidak ada profil setelan**.

SandFly mengucapkan nama profil, seperti "Profil membaca", atau "Tidak ada profil setelan".

### Menggunakan profil secara otomatis {#profiles-automatic}

Di layar profil:

- **Gunakan otomatis** > **Konten web**: menggunakan profil saat fokus berada di konten web.
- **Gunakan otomatis** > **Pembacaan berkelanjutan**: menggunakan profil selama pembacaan berkelanjutan, seperti Baca dari atas.
- **Gunakan otomatis** > **Pengeditan teks**: menggunakan profil saat fokus berada di kolom teks, atau di keyboard yang mengetik di dalamnya.
- **Gunakan otomatis** > **Mode pemilihan teks**: menggunakan profil saat mode pemilihan aktif. Lihat [](#typing-select-text).
- **Gunakan otomatis** > **Perintah braille**: menggunakan profil saat perintah braille ditampilkan di layar, termasuk pencarian aplikasi dan **Temukan teks** yang dimulai dari sana. Penggunaan berhenti saat perintah braille ditutup, juga saat ditutup untuk keyboard braille. Memerlukan Android 11 atau lebih baru. Lihat [](#braille-commands).
- **Aplikasi** > **Tambahkan aplikasi**: menggunakan profil saat aplikasi yang Anda pilih ditampilkan. Untuk menghapus aplikasi, pilih aplikasi tersebut, lalu pilih **Hapus**.
- **Keyboard** > **Tambahkan keyboard**: menggunakan profil saat keyboard yang Anda pilih ditampilkan. Daftar ini memuat keyboard yang diaktifkan di setelan Android. Untuk menghapus keyboard, pilih keyboard tersebut, lalu pilih **Hapus**.

Profil otomatis tidak berlaku di setelan SandFly, sehingga layar setelan tetap menampilkan setelan Anda tanpa profil. Profil juga tidak digunakan saat SandFly nonaktif.

#### Saat beberapa profil mengatur setelan yang sama {#profiles-order}

Beberapa profil dapat aktif bersamaan. Jika beberapa profil mengatur setelan yang sama, profil dari **Gunakan sekarang** didahulukan, lalu profil yang lebih tinggi di daftar **Profil setelan**. Untuk mengubah urutannya, gunakan **Pindahkan ke atas** dan **Pindahkan ke bawah** di layar profil.

### Mengganti nama, memindahkan, atau menghapus profil {#profiles-manage}

Layar profil juga memiliki:

- **Ganti nama**: mengubah nama profil.
- **Pindahkan ke atas** dan **Pindahkan ke bawah**: memindahkan urutan profil di daftar.
- **Ekspor ke file**: menyimpan profil ke file item. Lihat [](#profiles-item-files).
- **Hapus**: menghapus profil, setelah Anda mengonfirmasi.

### Mencadangkan dan memulihkan setelan {#profiles-backup}

**Cadangkan dan pulihkan** menyimpan semua setelan SandFly dan konten buatan Anda ke file, serta menggantinya dengan isi file, misalnya untuk menyiapkan ponsel lain dengan cara yang sama. **Ekspor setelan**, **Impor setelan**, dan **Referensi format file ekspor** tidak tersedia di jam tangan.

Pada build dengan SandFly Pro, **Cadangkan dan pulihkan** juga memiliki **Sinkronisasi setelan**, yang menjaga setelan tetap sama di beberapa perangkat. Lihat [](#pro-sync).

#### Mengekspor setelan {#profiles-export}

1. Buka **Cadangkan dan pulihkan** > **Ekspor setelan**.
2. Pilih lokasi untuk menyimpan file. Nama yang disarankan adalah `sandfly-settings.zip`.

SandFly mengucapkan "Setelan diekspor. Kunci API tidak disertakan".

File .zip tersebut menyimpan setiap setelan SandFly, serta:

- Label khusus.
- Profil setelan. Setelan disimpan sebagaimana adanya tanpa profil, dan profil disimpan secara terpisah.
- Skrip yang terinstal.
- Tema suara, dan suara yang Anda ubah di tema Backtalk.
- Gambar wallpaper.

File ini tidak menyertakan:

- Kunci API, agar Anda dapat membagikan atau menyinkronkan file tersebut.
- Lisensi SandFly Pro. Di ponsel lain, aktifkan SandFly Pro sebagai perangkat tersendiri. Lihat [](#pro).
- Waktu pemeriksaan pembaruan terakhir.
- Model AI dan pengenalan ucapan yang diunduh, log, dan laporan masalah.
- Draf tema suara.
- Info masuk akun SandFly.
- Penanda tempat. Lihat [](#reading-place-markers-manage).
- Kata sandi saluran NVDA Remote dan sertifikat relai yang dipercayai di ponsel ini. Lihat [](#nvda-remote-settings).

#### Mengimpor setelan {#profiles-import}

1. Buka **Cadangkan dan pulihkan** > **Impor setelan**.
2. Pilih file setelan.

Setelan di dalam file menggantikan setelan Anda, dan SandFly mengucapkan "Setelan diimpor". Setelan yang tidak ada di dalam file, serta kunci API di ponsel ini, tetap seperti semula. Profil setelan yang sedang aktif diterapkan kembali di atas setelan yang diimpor.

Label khusus, profil setelan, skrip, dan tema suara di dalam file ditambahkan. Masing-masing menggantikan data di ponsel ini yang memiliki item, nama, atau ID sama. Item lainnya tetap ada. Gambar wallpaper di dalam file menggantikan gambar wallpaper ponsel ini.

**Impor setelan** juga membaca file setelan berekstensi .json yang diekspor oleh versi SandFly sebelumnya, serta file setelan yang diekspor dari Backtalk. Setelan dari file Backtalk menggantikan setelan SandFly, dan setelan yang hanya dimiliki SandFly tetap seperti semula.

Jika SandFly mengucapkan "File ini bukan file setelan SandFly atau Backtalk, atau tidak dapat dibaca", berarti file tersebut bukan file setelan atau rusak, ukuran file .json lebih dari 5 MB, atau ukuran file .zip melebihi 300 MB setelah diekstrak. Tidak ada yang diubah.

### File item {#profiles-item-files}

File item menyimpan item SandFly dari satu atau beberapa jenis, tanpa setelan lainnya. Anda dapat mengekspor item, membagikannya, mengeditnya, menulisnya secara manual atau dengan obrolan AI, lalu mengimpornya di ponsel mana saja yang memiliki SandFly. File item bukan file setelan: **Impor setelan** tidak membacanya, dan **Impor dari file** tidak membaca file setelan.

Setiap layar berikut memiliki **Ekspor ke file** dan **Impor dari file**:

| Item | Layar |
| --- | --- |
| Makro | **Makro** |
| Gerakan | **Gerakan** (mengekspor tata letak gerakan yang sedang digunakan sebagai profil gerakan) |
| Profil gerakan | **Gerakan** > **Profil gerakan** |
| Gerakan di aplikasi | **Gerakan** > **Gerakan di aplikasi** |
| Pintasan keyboard di aplikasi | **Pintasan keyboard** > **Pintasan keyboard di aplikasi** |
| Peta tombol | **Pintasan keyboard** (mengekspor peta tombol yang sedang digunakan) |
| Profil setelan | **Profil setelan** |
| Kamus ucapan | **Ucapan** > **Kamus ucapan** |
| Kamus simbol | **Ucapan** > **Kamus simbol** |
| Kamus braille | **Braille** > **Kamus braille** |
| Karakter braille kustom | **Braille** > **Keyboard braille** > **Karakter braille kustom** |
| Perintah suara kustom | **Perintah suara** |

File item tidak tersedia di jam tangan.

#### Mengekspor item ke file {#profiles-item-export}

1. Buka layar item tersebut.
2. Pilih **Ekspor ke file**.
3. Pilih lokasi untuk menyimpan file.

**Ekspor ke file** di layar daftar menyimpan setiap item dalam daftar. Di layar satu item, seperti profil setelan, opsi ini hanya menyimpan item tersebut. SandFly mengucapkan "Diekspor", atau "Tidak dapat mengekspor".

#### Mengimpor item dari file {#profiles-item-import}

1. Buka salah satu layar pada tabel di [](#profiles-item-files).
2. Pilih **Impor dari file**.
3. Pilih file item.

SandFly mengimpor semua item dalam file, dari layar mana pun Anda mengimpornya, kecuali di layar **Gerakan**, tempat profil gerakan mengubah gerakan pada tata letak yang sedang digunakan; lihat [](#gestures-files). SandFly menyebutkan apa yang diimpor, seperti "Mengimpor 2 makro, 1 profil gerakan". Item yang diimpor menggantikan item sejenis dengan nama yang sama, tanpa membedakan huruf besar/kecil. Item lainnya tetap ada. Entri kamus menggantikan entri dengan teks pencarian yang sama di aplikasi dan mesin text-to-speech yang sama. Jika entri seperti itu memiliki pengganti yang berbeda, SandFly menanyakannya terlebih dahulu: **Ganti** mengimpor entri dari file sebagai gantinya, dan **Pertahankan yang ada** mempertahankan entri di ponsel ini dan hanya mengimpor entri lainnya. Karakter braille kustom menggantikan karakter dengan teks yang sama di tabel braille yang sama. Perintah suara kustom menggantikan perintah dengan frasa yang sama. Peta tombol yang diimpor selalu menjadi peta tombol kustom.

Setelah impor selesai, SandFly mencantumkan apa yang dilewati, seperti perintah, gerakan, tombol, dan setelan yang tidak dikenal, serta ekspresi reguler yang ditolak. Jika file yang dipilih adalah file setelan, SandFly mengucapkan "Ini adalah file setelan. Impor melalui Cadangkan dan pulihkan > Impor setelan". File item adalah teks UTF-8; SandFly tidak mengimpor file dengan encoding lain, dan mengucapkan "File ini bukan teks UTF-8 dan tidak diimpor". Pesan tentang file yang tidak diimpor, atau tentang item yang dilewati, ditampilkan dalam dialog.

#### Membagikan item di direktori SandFly {#profiles-item-directory}

Makro, profil gerakan, peta tombol, serta gerakan dan pintasan keyboard sebuah aplikasi dapat diunggah ke direktori SandFly, tempat pengguna SandFly lain menemukan dan menginstalnya. Unggahan memerlukan akun SandFly; lihat [](#sandfly-account).

Untuk mengunggah item:

1. Buka layar item: sebuah makro, profil gerakan, aplikasi di **Gerakan di aplikasi** atau **Pintasan keyboard di aplikasi**, atau **Pintasan keyboard** dengan peta tombol yang sedang digunakan.
2. Pilih **Unggah ke direktori SandFly**.
3. Ketik **Deskripsi**, atau biarkan kosong, lalu pilih **Oke**.
4. Baca pesan tentang hak untuk menyebarkan, lalu pilih **Setuju dan unggah**.

Unggahan menyertakan makro yang dijalankan item, termasuk makro yang dijalankan oleh makro tersebut. Unggahan setiap akun dikenali dari jenis dan namanya, dan unggahan aplikasi dari nama paketnya. Unggahan ulang dengan nama atau aplikasi yang sama menjadi versi berikutnya dari unggahan Anda, dengan nomor 1, 2, dan seterusnya. Unggahan yang sama dengan versi terakhirnya ditolak. Pengguna lain dapat mengunggah item dengan nama yang sama; masing-masing menjadi item terpisah.

Untuk menginstal item, pilih **Direktori SandFly** di layar **Makro**, **Profil gerakan**, **Gerakan di aplikasi**, atau **Pintasan keyboard di aplikasi**, atau di bawah **Peta tombol** di layar **Pintasan keyboard**. Di layar sebuah aplikasi, **Direktori SandFly** mencantumkan unggahan untuk aplikasi itu. Pilih sebuah item, lalu **Instal**, **Ulasan**, atau **Laporkan**. Menginstal akan mengimpor item dan makronya seperti **Impor dari file**. Jika instalasi akan menggantikan item bernama sama di ponsel ini, SandFly mencantumkan item tersebut dan bertanya lebih dulu; pilih **Ganti** untuk menginstal.

Item yang diinstal dari direktori, dan item yang Anda unggah, menampilkan versinya di daftar. Saat versi lebih baru diunggah, item dicantumkan di bawah **Pembaruan** di bagian atas daftar. Pilih item, lalu **Instal** untuk memperbaruinya. Item yang terinstal tidak diperbarui secara otomatis.

**Telusuri**, **Kategori**, **Urutkan menurut**, **Tampilkan lainnya**, **Akun SandFly**, **Unggahan Anda**, dan **Notifikasi ulasan** bekerja seperti pada skrip; lihat [](#scripts-directory). Untuk ulasan, lihat [](#scripts-directory-reviews).

#### Menulis file item {#profiles-item-reference}

**Cadangkan dan pulihkan** > **Referensi format file ekspor** menyimpan dokumen `sandfly-file-format.md` yang menjelaskan file item, diikuti daftar gerakan, perintah, dan setelan ponsel ini beserta nilai masing-masing setelan saat ini. Agar obrolan AI menulis item untuk Anda, berikan file ini bersama deskripsi item yang diinginkan, simpan balasannya sebagai file, lalu impor dengan **Impor dari file**.

Formatnya dijelaskan di [](#api-item-files).
