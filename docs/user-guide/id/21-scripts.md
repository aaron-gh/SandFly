## Skrip dan label khusus {#scripts}

Skrip mengubah cara kerja SandFly di satu aplikasi atau di semua aplikasi, atau menambahkan perintah ke SandFly. Skrip dapat mengganti label atau menyembunyikan item, mengubah ucapan SandFly, menambahkan tindakan, gerakan, dan pintasan keyboard, serta menjalankan langkah-langkah saat sesuatu terjadi di layar. Anda dapat menginstal skrip buatan orang lain, atau membuat skrip di pembuat skrip tanpa menulis kode.

Label khusus adalah nama yang Anda berikan pada item yang belum memiliki nama atau memiliki nama yang salah, seperti tombol tanpa label.

Skrip hanya berjalan di ponsel dan tablet. Di jam tangan dan TV, SandFly mengucapkan "Skrip tidak tersedia di perangkat ini".

Untuk menulis skrip dalam bahasa Lua, lihat [](#api-scripting).

### Skrip {#scripts-overview}

**Skrip** di setelan SandFly menampilkan daftar skrip terinstal dalam dua kelompok:

- **Skrip aplikasi**: skrip yang berjalan di aplikasi yang ditentukannya.
- **Plugin global**: skrip yang berjalan di semua aplikasi.

Setiap skrip menampilkan status aktif, tempat berjalan, dan versi. Pilih skrip untuk membuka halamannya. Lihat [](#scripts-manage).

Layar **Skrip** juga memiliki:

- **Nonaktifkan semua skrip**: menghentikan semua skrip. Skrip tetap terinstal dan mempertahankan tombol beralih masing-masing.
- **Skrip baru**: membuat skrip di pembuat skrip. Lihat [](#scripts-builder).
- **Skrip baru dari kode**: menginstal skrip yang Anda masukkan sebagai kode. Lihat [](#scripts-code).
- **Buat skrip dengan SandFly Pro**: SandFly Pro menulis skrip berdasarkan deskripsi Anda. Lihat [](#scripts-builder-pro).
- **Impor skrip**: menginstal file skrip. Lihat [](#scripts-install).
- **Direktori SandFly**: skrip yang diunggah pengguna SandFly. Lihat [](#scripts-directory).
- **Sumber skrip**: menampilkan daftar tempat untuk menemukan skrip. Lihat [](#scripts-sources).
- **Perbarui skrip secara otomatis** dan **Periksa pembaruan**. Lihat [](#scripts-updates).
- **Tambahkan contoh skrip**: menginstal skrip yang mengucapkan nama setiap aplikasi yang Anda buka, sebagai skrip awal untuk dipelajari. Opsi ini ditampilkan hingga Anda menginstalnya.

Skrip tidak mengubah layar milik SandFly, seperti setelan SandFly. Skrip berhenti saat layar mati, kecuali skrip yang Anda izinkan tetap berjalan. Skrip juga berhenti saat SandFly dijeda.

### Menginstal skrip {#scripts-install}

Skrip berupa file `.lua` berukuran hingga 1 MB, atau file `.zip` berukuran hingga 5 MB yang berisi file `main.lua`.

Untuk menginstal file skrip:

1. Buka **Skrip** > **Impor skrip**.
2. Pilih file `.lua` atau `.zip`.
3. Tinjau dialog instalasi, lalu pilih **Instal**. Lihat [](#scripts-install-dialog).

Anda juga dapat membuka atau membagikan file skrip, atau tautan `https` ke file skrip, dengan **Instal skrip SandFly**, misalnya dari aplikasi perpesanan, pengelola file, atau daftar unduhan browser. Untuk tautan dari aplikasi lain, SandFly menampilkan alamatnya dan baru mengunduh skrip setelah Anda memilih **Unduh**. Tautan ke seluruh repositori tidak dapat digunakan: buka skrip di repositori, lalu bagikan tautan skrip tersebut.

#### Menemukan skrip di sumber skrip {#scripts-sources}

Sumber skrip adalah repositori skrip publik di GitHub, GitLab, Codeberg, Gitea, atau Bitbucket. **Skrip** > **Sumber skrip** menampilkan daftar sumber. Repositori skrip SandFly sudah tersedia dalam daftar secara default.

Untuk menambahkan sumber:

1. Buka **Skrip** > **Sumber skrip** > **Tambahkan sumber**.
2. Masukkan alamat repositori, atau cabang maupun folder di dalamnya, seperti `github.com/owner/repository`.
3. Pilih **Tambahkan**.

Pilih sebuah sumber untuk melihat daftar skripnya. Pilih skrip untuk mengunduhnya dan membuka dialog instalasi. Jika daftar gagal dimuat, pilih **Coba lagi**. **Hapus sumber** menghapus sumber dari daftar. Skrip yang sudah diinstal dari sumber tersebut tetap terinstal.

#### Direktori SandFly {#scripts-directory}

Direktori SandFly menyimpan skrip, tema suara, dan item SandFly seperti makro yang diunggah pengguna SandFly; untuk item, lihat [](#profiles-item-directory). **Skrip** > **Direktori SandFly** mencantumkan skrip di direktori beserta versi, status tanda tangan SandFly, pengunggah, kategori, penilaian, dan deskripsi setiap skrip. **Telusuri** mencari skrip menurut nama, penulis, atau pengunggah. **Kategori** mencantumkan skrip dari satu kategori, atau skrip tanpa kategori. **Urutkan menurut** mengatur urutan daftar: **Nama, A ke Z**, **Nama, Z ke A**, **Terakhir ditambahkan**, **Terakhir diperbarui**, **Penilaian tertinggi**, atau **Paling banyak diunduh**; urutan ini berlaku pada semua daftar di direktori. **Tampilkan lainnya** memuat 50 skrip berikutnya.

Pilih sebuah skrip, lalu:

- **Instal**: mengunduh skrip dan membuka dialog instal.
- **Ulasan**: mencantumkan ulasannya; lihat [](#scripts-directory-reviews).
- **Laporkan**: mengirim alasan ke developer SandFly, seperti malware atau konten yang tidak pantas ada di direktori.

Untuk mengunggah skrip, buka halamannya di **Skrip** lalu pilih **Unggah ke direktori SandFly**. Unggahan memerlukan akun SandFly; jika Anda belum masuk, SandFly meminta Anda masuk lebih dulu. Lihat [](#sandfly-account).

Sebelum setiap unggahan, SandFly menampilkan pesan tentang hak untuk menyebarkan. Unggah hanya konten buatan Anda atau konten yang boleh Anda bagikan. Untuk mengunggah, pilih **Setuju dan unggah**. Unggahan yang berisi file yang dicatat SandFly sebagai bukan milik pengunggah, seperti suara pembaca layar lain, ditolak, dan peringatan ditambahkan ke akun.

Skrip dikenali dari `id` di manifesnya. Akun pertama yang mengunggah sebuah `id` menjadi pemiliknya; hanya akun pemilik yang dapat mengunggah versi lebih baru. Setiap unggahan memerlukan `version` lebih tinggi dari versi sebelumnya. Unggahan yang isinya sama dengan skrip di direktori ditolak, walaupun `id` atau namanya berbeda.

Setelah mengunggah item tanpa kategori, pilih **Pilih kategori** untuk mencantumkannya di bawah salah satu kategori. Developer SandFly mengelola daftar kategori, dan dapat memindahkan unggahan ke kategori lain. Versi baru mempertahankan kategori versi sebelumnya.

Di bawah **Unggahan**, **Akun SandFly** dipakai saat masuk, mengubah nama yang ditampilkan pada unggahan, atau keluar. **Unggahan Anda** mencantumkan apa yang Anda unggah, beserta kategori, jumlah unduhan, dan penilaiannya; pilih salah satu unggahan, lalu **Ulasan** (membaca ulasan), **Kategori** (mengubah kategori), atau **Hapus** (menghapus unggahan dari direktori). Salinan yang terinstal tetap terinstal. **Notifikasi ulasan** mencantumkan notifikasi akun yang sedang masuk; lihat [](#scripts-directory-reviews).

Developer SandFly dapat menandatangani skrip di direktori, menghapus unggahan, dan memblokir akun agar tidak dapat mengunggah. Akun yang diblokir tetap dapat dipakai untuk Settings sync. Versi baru sebuah skrip belum ditandatangani sampai developer SandFly menandatanganinya. Lihat [](#scripts-updates).

Saat developer SandFly menghapus, memulihkan, menandatangani, atau membatalkan tanda tangan unggahan Anda, Anda menerima email di alamat akun SandFly Anda. **Unggahan Anda** menampilkan alasan penghapusan.

#### Ulasan di direktori SandFly {#scripts-directory-reviews}

Setiap skrip, tema suara, dan item di direktori SandFly dapat dinilai dari 1 sampai 5 bintang dan diulas. Daftar menampilkan penilaian rata-rata dan jumlah ulasan setiap unggahan. **Ulasan** mencantumkan ulasan sebuah unggahan, dimulai dari yang terbaru, masing-masing dengan penilaian, penulis, tanggal, versi yang diulas, dan tanggapan pengunggah.

- **Tulis ulasan**: pilih **Penilaian** dan masukkan **Teks ulasan** (boleh kosong). Ulasan memerlukan akun SandFly, dan setiap akun hanya dapat menulis satu ulasan per unggahan. Anda tidak dapat mengulas unggahan milik Anda. Setelah ditulis, **Ulasan Anda** dicantumkan paling atas.
- Pilih sebuah ulasan untuk membukanya. Pilih kembali ulasan tersebut untuk membuka **Edit ulasan** dan **Hapus ulasan** (khusus ulasan milik Anda), **Tanggapi** (khusus pengunggah item), atau **Laporkan**. Di bawah **Tanggapan**, pengunggah mengedit atau menghapus tanggapannya, dan orang lain melaporkannya.
- Setiap pengeditan disimpan. **Riwayat revisi ulasan** dan **Riwayat revisi tanggapan** mencantumkan setiap versi ulasan atau tanggapan, dengan tanggal dan penilaiannya; versi yang ditulis developer SandFly bertanda **diedit oleh SandFly**.
- Menghapus ulasan atau tanggapan Anda juga menghapus versi sebelumnya. Tanggapan pada ulasan yang dihapus ikut terhapus.

Developer SandFly dapat mengedit dan menghapus ulasan dan tanggapan, serta menghapus versi sebelumnya. Ulasan atau tanggapan yang dihapus SandFly ditampilkan kepada penulisnya sebagai **Dihapus oleh SandFly** beserta alasannya, dan tidak dapat diedit atau ditulis ulang.

**Notifikasi ulasan**, di bawah **Unggahan**, mencantumkan:

- ulasan baru dan yang diedit untuk unggahan Anda;
- tanggapan baru dan yang diedit untuk ulasan Anda;
- perubahan yang dibuat developer SandFly pada ulasan dan tanggapan Anda, beserta alasannya.

Pilih sebuah notifikasi untuk membuka ulasannya. Selama SandFly aktif dan ada akun yang masuk, SandFly memeriksa notifikasi baru setiap jam dan menampilkan masing-masing sebagai notifikasi Android di saluran **Direktori SandFly**; lebih dari 5 sekaligus ditampilkan sebagai satu notifikasi. Notifikasi dari sebelum akun masuk di ponsel ini tetap dicantumkan, tetapi tidak ditampilkan. Membuka **Notifikasi ulasan** menandai notifikasi tersebut sudah dibaca.

#### Meninjau skrip sebelum menginstal {#scripts-install-dialog}

Sebelum SandFly menginstal skrip, dialog instalasi menampilkan:

- Asal skrip: dari file, tautan, sumber skrip, direktori SandFly, atau **Disertakan dengan SandFly.**
- Apakah SandFly menandatangani skrip tersebut. SandFly menandatangani skrip di repositori SandFly, serta skrip di direktori SandFly yang sudah diperiksa developer SandFly. Skrip yang ditandatangani menampilkan **Ditandatangani oleh SandFly.** dari mana pun asalnya. Skrip lain menampilkan **Tidak ditandatangani oleh SandFly.** Skrip bertanda tangan yang diubah setelah ditandatangani menampilkan peringatan bahwa tanda tangannya tidak cocok. Nama penulis di dalam skrip ditulis bebas oleh pembuatnya. Hanya tanda tangan yang membuktikan bahwa skrip berasal dari SandFly.
- **Skrip ini dapat:** izin yang dibutuhkan skrip. Izin bertanda "Izinkan hanya untuk skrip tepercaya" memberi skrip akses ke data sensitif atau ke seluruh SandFly. Lihat [](#scripts-permissions).
- **Skrip ini menambahkan:** perintah yang ditambahkan skrip, beserta gerakan, tombol, item menu SandFly, dan kontrol pembacaannya.

Jika skrip dibuat untuk versi SandFly yang berbeda, dialog memberi tahu bahwa sebagian fitur mungkin tidak berfungsi, dan tombolnya menjadi **Tetap instal**.

Mengimpor skrip yang sudah terinstal memperbarui skrip tersebut tanpa menghapus data dan setelannya. Dialog menampilkan versi yang digantikan, mencantumkan izin baru, dan memberi peringatan jika versi baru memiliki penulis yang berbeda.

### Memperbarui skrip {#scripts-updates}

Jika **Perbarui skrip secara otomatis** aktif, sekali sehari SandFly memeriksa versi lebih baru di sumber setiap skrip terinstal. Untuk memeriksa sekarang, buka **Skrip** > **Periksa pembaruan**.

Saat **Perbarui skrip secara otomatis** aktif, SandFly menginstal versi lebih baru tanpa bertanya jika penulisnya sama, tidak memerlukan izin baru, dibuat untuk versi SandFly ini, dan berasal dari sumber skrip. Versi lebih baru dari repositori SandFly atau direktori SandFly hanya diinstal tanpa bertanya jika ditandatangani SandFly; versi bertanda tangan ini boleh memiliki penulis berbeda.

Skrip yang diinstal dari repositori SandFly diperbarui dari direktori SandFly setelah direktori memiliki skrip ber-ID sama dengan tanda tangan SandFly. Skrip yang diterbitkan SandFly kini dikelola di sana oleh orang lain. **Perbarui skrip secara otomatis** aktif secara default.

Versi lebih baru lainnya dicantumkan di bawah **Pembaruan** pada layar **Skrip**. Pilih salah satunya untuk membuka dialog instalasi.

### Mengelola skrip yang terinstal {#scripts-manage}

Buka **Skrip** lalu pilih skrip. Halaman skrip berisi:

- **Aktifkan**: mengaktifkan atau menonaktifkan skrip.
- **Tetap berjalan saat layar mati**: membuat skrip tetap berjalan saat layar mati, seperti untuk jam bicara. Hanya ditampilkan untuk skrip yang menyediakannya, dan nonaktif saat skrip pertama kali diinstal.
- Nama, deskripsi, versi, dan penulis skrip, serta tempat skrip berjalan.
- **Lihat kode**: menampilkan file `main.lua` skrip, beserta manifesnya. Lihat [](#scripts-code).
- **Edit kode**: mengubah kode skrip. Tidak ditampilkan untuk skrip yang dibuat di pembuat skrip. Lihat [](#scripts-code).
- **Edit di pembuat skrip**, untuk skrip yang dibuat di pembuat skrip, atau **Salin ke pembuat skrip** untuk skrip lain. Lihat [](#scripts-builder-manage).
- **Ubah dengan SandFly Pro**: ditampilkan untuk skrip yang dibuat di pembuat skrip, dengan SandFly Pro. Lihat [](#scripts-builder-pro).
- **Bagikan**: mengirim file skrip ke aplikasi lain melalui sheet berbagi Android: file `.lua`, atau file `.zip` untuk skrip yang terdiri dari beberapa file. File itu diinstal dengan **Impor skrip**.
- **Kompatibilitas**: ditampilkan jika skrip dibuat untuk versi SandFly yang berbeda.
- **Buka halaman beranda**: membuka halaman web skrip setelah Anda mengonfirmasi alamatnya.
- **Setelan**: setelan milik skrip, jika ada. Setelan perintah membuka daftar perintah gerakan, lengkap dengan kolom penelusuran; pilihan milik skrip berada di urutan pertama.
- **Izin**: tombol beralih untuk setiap izin yang dibutuhkan skrip. Lihat [](#scripts-permissions).
- **Perintah**: perintah milik skrip beserta gerakan dan tombolnya. Lihat [](#scripts-commands).
- **Jalankan lebih awal** dan **Jalankan lebih akhir**: urutan skrip yang mengubah ucapan yang sama. Skrip aplikasi selalu dijalankan lebih dulu.
- **Log**: output dan error skrip sejak SandFly mulai berjalan. Lihat [](#scripts-log).
- **Hapus data tersimpan**: menghapus data simpanan skrip, setelah Anda mengonfirmasi.
- **Hapus**: menghapus skrip beserta kode, data, dan setelannya setelah Anda mengonfirmasi.

#### Melihat dan mengedit kode skrip {#scripts-code}

**Lihat kode**, di halaman skrip, menampilkan file `main.lua` skrip, dengan manifes di awal. Teks ini dapat Anda baca per baris, kata, dan karakter, serta dapat dipilih.

**Edit kode**, di halaman skrip yang tidak dibuat di pembuat skrip, membuka file yang sama di kolom teks. **Simpan** memeriksa kode seperti **Impor skrip** memeriksa file skrip, lalu mengganti kode skrip yang terinstal. Skrip tetap mempertahankan tombol beralih, izin, gerakan, tombol, setelan, dan data tersimpannya, lalu berjalan kembali dengan kode baru. `id` di manifes harus tetap sama. Jika kode meminta izin yang sebelumnya tidak diminta skrip, dialog instalasi mencantumkannya terlebih dahulu. Lihat [](#scripts-install-dialog). File lain dari skrip yang berasal dari file `.zip` tetap seperti semula.

**Skrip baru dari kode**, di layar **Skrip**, membuka kolom teks kosong. Masukkan seluruh file `main.lua`, dengan `local manifest = { ... }` sebelum kodenya, lalu pilih **Simpan**. SandFly memeriksa kode seperti saat memeriksa file skrip dan menampilkan dialog instalasi. Manifes dengan `id` skrip yang sudah terinstal akan memperbarui skrip tersebut.

Jika kode tidak dapat diinstal, **Skrip tidak disimpan** menampilkan alasannya, dan kode tetap terbuka untuk diubah. Jika Anda kembali saat ada perubahan yang belum disimpan, **Buang perubahan?** terbuka: pilih **Buang** atau **Lanjutkan mengedit**.

Saat **Perbarui skrip secara otomatis** aktif, versi lebih baru dari sumber skrip akan menggantikan kode yang diubah dengan **Edit kode**. Lihat [](#scripts-updates).

Untuk menulis skrip, lihat [](#api-scripting).

#### Izin skrip {#scripts-permissions}

Skrip hanya dapat menggunakan izin yang tercantum di dalamnya. Di halaman skrip, di bawah **Izin**, Anda dapat menonaktifkan masing-masing izin. Menonaktifkan suatu izin akan menghentikan bagian skrip yang membutuhkannya.

Izin yang ada meliputi:

- **Membaca layar**
- **Mengklik, menggulir, mengetik, dan memindahkan fokus**
- **Menerima dan mengubah ucapan SandFly**
- **Membaca kolom sandi**: izin ini juga mencakup sandi yang disalin yang ditandai sensitif oleh aplikasi. Tanpa izin ini, makro skrip berhenti di langkah yang memakai `{clipboard}` atau menguji papan klip saat SandFly menemukan sandi seperti itu di sana. Untuk skrip yang dibuat di pembuat skrip, tambahkan izin ini di **Kode** > **Izin tambahan**.
- **Menambahkan gerakan, tombol, item menu, dan kontrol pembacaan, serta menjalankan perintah SandFly**
- **Menggunakan internet**
- **Membaca dan mengubah papan klip**
- **Kembali atau ke layar utama, membuka notifikasi, menampilkan daftar aplikasi, membuka aplikasi, setelan, dan tautan, mengirim intent ke aplikasi, mengubah volume, mode pendering, dan setelan perangkat seperti Wi-Fi dan senter, mengontrol media, menyetel pengatur waktu dan alarm, serta memulai panggilan dan pesan**
- **Membaca dan mengubah notifikasi yang diucapkan**
- **Melihat semua aktivitas di setiap aplikasi, termasuk pengetikan**
- **Menampilkan dialog di atas aplikasi apa pun**: skrip juga dapat membuka jendela khusus skrip, dengan nama skrip di daftar aplikasi terbaru.
- **Membaca, mengubah, dan menghapus file di penyimpanan bersama**: saat pertama kali Anda memakai bagian skrip yang memerlukannya, sebuah dialog menyatakan "Skrip ini memerlukan Akses semua file untuk SandFly." Pilih **Buka setelan**, lalu aktifkan Akses semua file untuk SandFly di setelan Android. Skrip yang menjalankan kode Java juga mendapat akses ini, dan dialog tersebut mencantumkannya. Folder aplikasi tidak termasuk. Memerlukan Android 11 atau lebih baru.
- **Menjalankan kode Java dengan semua akses SandFly, di setiap aplikasi**: skrip dengan izin ini tidak dibatasi izin lain.

Izinkan akses internet, papan klip, sandi, tindakan sistem, notifikasi, semua aktivitas, dialog, penyimpanan bersama, dan kode Java hanya untuk skrip dari orang yang Anda percaya.

#### Perintah skrip {#scripts-commands}

Skrip dapat menambahkan perintah yang bisa Anda jalankan dengan gerakan, pintasan keyboard, menu SandFly, atau kontrol pembacaan. Perintah dari skrip terinstal juga terdapat dalam kelompok **Skrip** di **Perintah**, tempat Anda dapat menetapkannya seperti perintah lainnya. Daftar perintah, seperti daftar untuk sebuah gerakan, **Gerakan di aplikasi**, pintasan keyboard, menu, makro, dan perintah suara, menampilkan skrip di bawah **Skrip**, masing-masing beserta perintahnya. Di tempat lain, seperti pada perintah yang dijalankan sebuah gerakan dan di hasil penelusuran, perintah skrip dinamai "Nama skrip: perintah". Lihat [](#commands).

Skrip juga dapat menambahkan kontrol pembacaan yang mencantumkan tindakan untuk item yang difokuskan, seperti kontrol pemutaran untuk pesan suara. **Kontrol pembacaan** mencantumkannya di bawah **Skrip**, tempat Anda dapat menambahkan, menghapus, dan memindahkannya. Lihat [](#commands-reading-control-groups).

Untuk mengubah gerakan dan tombol dari perintah skrip:

1. Buka **Skrip**, pilih skrip, lalu pilih perintah di bawah **Perintah**.
2. Pilih salah satu opsi berikut:
   - Gerakan atau tombol dalam daftar: **Nonaktifkan** mempertahankan perintah SandFly pada gerakan atau tombol tersebut. **Hapus** menghapusnya dari perintah.
   - **Lakukan gerakan atau tekan tombol**: menetapkan gerakan berikutnya yang Anda lakukan, atau tombol yang Anda tekan bersama tombol pengubah SandFly.
   - **Pilih gerakan**: menampilkan daftar gerakan.
   - **Ketik tombol**: masukkan tombol seperti `sf+shift+n`, `sf+t`, `s`, atau `shift+n`.
   - **Pulihkan default**: mengembalikan gerakan dan tombol default skrip. Ditampilkan setelah Anda mengubahnya.

Saat skrip berjalan, tombolnya didahulukan dari tombol SandFly, dan gerakannya didahulukan dari gerakan SandFly sesuai urutan di **Gerakan** > **Urutan gerakan**; lihat [](#gestures-order). Beberapa skrip hanya dimuat untuk menjalankan perintah. Perintah skrip seperti itu hanya ada di **Perintah**. Jika Anda menjalankan perintah dari skrip yang tidak sedang berjalan di layar saat ini, SandFly mengucapkan "Skrip tidak berjalan di layar ini".

#### Log dan error skrip {#scripts-log}

**Log**, di halaman skrip, mencantumkan output dan error skrip sejak SandFly mulai berjalan, lengkap dengan waktu setiap entri. **Salin log** menyalinnya, misalnya untuk dikirim ke penulis skrip. **Hapus log** mengosongkannya.

Skrip yang mengalami error berulang akan dinonaktifkan secara otomatis, dan SandFly mengucapkan "<nama> dinonaktifkan setelah error berulang. Lihat log-nya di Skrip."

### Menonaktifkan skrip {#scripts-turn-off}

- Untuk menonaktifkan satu skrip, matikan **Aktifkan** di halamannya.
- Untuk menonaktifkan semua skrip, aktifkan **Skrip** > **Nonaktifkan semua skrip**. Status tombol beralih setiap skrip tetap tersimpan, sehingga berlaku kembali saat Anda mengaktifkan skrip.

Perintah **Aktifkan atau nonaktifkan semua skrip**, di kelompok perintah **SandFly**, berfungsi sama dengan **Nonaktifkan semua skrip**, dan mengucapkan "Skrip nonaktif" atau "Skrip aktif". Gunakan perintah ini jika ada skrip yang membuat Anda tidak bisa menggunakan aplikasi. Lihat [](#commands).

### Membuat skrip {#scripts-builder}

Pembuat skrip membuat skrip tanpa kode. Untuk memulainya:

1. Buka **Skrip** > **Skrip baru**.
2. Masukkan nama, lalu pilih **Oke**.

Pembuat skrip terbuka. Setiap perubahan langsung disimpan dan berlaku. Bagian-bagian skrip dikelompokkan di layarnya:

- **Nama**: nama skrip.
- **Aplikasi**: aplikasi tempat skrip berjalan. Jika kosong, skrip berjalan di **Semua aplikasi**. **Tambahkan aplikasi** menambahkan aplikasi. Setiap aplikasi dapat dibatasi dengan **Hanya di aktivitas** atau **Hanya di jendela**.
- **Aturan**: mengubah item. Lihat [](#scripts-builder-rules).
- **Kontrol pembacaan**: kontrol pembacaan yang berpindah antaritem sejenis. **Tambahkan kontrol pembacaan** menambahkannya beserta item tujuannya.
- **Perintah**: langkah-langkah yang dijalankan melalui gerakan, tombol, menu SandFly, atau kontrol pembacaan. Lihat [](#scripts-builder-commands).
- **Pemicu**: langkah-langkah yang berjalan otomatis. Lihat [](#scripts-builder-triggers).
- **Perubahan ucapan**: mengubah ucapan SandFly. Lihat [](#scripts-builder-speech).
- **Setelan**, **Tentang**, dan **Kode**. Lihat [](#scripts-builder-settings).
- **Skrip**: **Ekspor skrip** dan **Gandakan skrip**. Lihat [](#scripts-builder-manage).

**Halaman skrip** membuka halaman skrip berisi tombol beralih, izin, dan log skrip. Bagian yang belum selesai menampilkan apa yang masih diperlukan, misalnya "Tidak digunakan: tetapkan item", dan tidak disertakan dalam skrip hingga selesai diatur.

#### Aturan {#scripts-builder-rules}

Aturan menentukan suatu item dan mengubahnya. Pilih **Tambahkan aturan** untuk membuat aturan.

**Item** menentukan item yang dikenai aturan, dengan pengujian yang sama seperti makro: teks dengan **Cocokkan di** dan **Ekspresi reguler**, jenis item, **Teks persis**, **ID sumber daya**, **ID sumber daya induk**, **Nama kelas**, **Peran**, **Status**, **Di dalam item**, dan **Berisi item di dalamnya**. Lihat [](#macros). **Gunakan item yang diperiksa** mengisi kolom-kolom ini dari item yang terakhir ditampilkan dengan **Periksa item yang difokuskan** atau **Salin detail item**. Lihat [](#scripts-inspect).

**Perubahan** menetapkan apa yang dilakukan aturan pada item:

- **Label**, **Ucapkan sebagai gantinya**, **Petunjuk penggunaan**, **Status**, **Peran**, dan **Judul**.
- **Sembunyikan**: **Sembunyikan item**, atau **Sembunyikan item dan item di dalamnya**.
- **Bisukan perubahan**: SandFly berhenti membacakan perubahan pada item, dengan pilihan untuk menyertakan item di dalamnya.
- **Baca sebagai satu item**: membacakan item beserta item di dalamnya sebagai satu kesatuan.
- **Urutan pembacaan**: **Baca sebelum item** atau **Baca setelah item**.
- **Ketuk dua kali mengaktifkan** item lain, **Angkat untuk mengaktifkan**, **Sentuh lama setelah (ms)**, dan **Ketuk di layar untuk mengaktifkan**.
- **Ubah ucapan**: menghapus, mengganti, atau mengubah urutan ucapan SandFly untuk item tersebut. Lihat [](#scripts-builder-speech).
- **Atur yang dibaca**: memilih bagian yang dibacakan SandFly untuk item, sesuai urutan. **Tambahkan bagian** menambahkan salah satu teks item, teks yang dimiliki item secara langsung, atau item di dalamnya.

**Tindakan** menambahkan entri ke menu Tindakan milik item. **Tambahkan tindakan** memilih **Fungsi**: **Ketuk item**, **Sentuh lama item**, **Pindahkan fokus ke item**, **Gulir maju item**, **Gulir mundur item**, **Ucapkan teks**, atau **Ucapkan teks item**, serta apakah tampil sebelum atau sesudah tindakan aplikasi. **Tombol di dalam sebagai tindakan** menjadikan tombol di dalam item sebagai tindakannya, dengan opsi **Tombol yang dikecualikan**.

Untuk merekam tindakan:

1. Di bawah **Tindakan**, pilih **Rekam tindakan**. Aplikasi tujuan skrip terbuka.
2. Tekan atau sentuh lama item yang disebutkan aturan, lalu setiap item setelahnya, seperti entri menu yang terbuka, dengan SandFly atau dengan sentuhan. Perintah **Tindakan sistem** yang Anda jalankan dengan gerakan, tombol, atau menu SandFly, seperti **Setelan Cepat**, **Notifikasi**, **Kembali**, dan **Layar utama**, juga menjadi langkah.
3. Buka notifikasi **Merekam tindakan**.
4. Pilih **Simpan**, atau **Rekam lagi**.

Penekanan dan perintah sebelum penekanan pada item aturan tidak direkam; jika item aturan tidak ditekan, perekaman berakhir dengan **Tidak ada langkah yang direkam**. Jika item aturan ada di layar tetapi tidak dapat ditekan, seperti ikon bilah status, perekaman dimulai dari perintah atau penekanan pertama. Penekanan di SandFly, System UI, dan aplikasi layar utama juga tidak direkam, kecuali item aturan berada di salah satunya. Penekanan pada notifikasi **Merekam tindakan** tidak pernah direkam. Penekanan di System UI direkam setelah perintah yang membuka panel notifikasi atau Setelan Cepat, sehingga sebuah tindakan dapat membuka Setelan Cepat lalu menekan sebuah ubin. Penekanan di aplikasi lain, seperti sheet berbagi, ikut direkam. Penekanan pada item tanpa ID atau label tidak direkam, karena saat dijalankan, tindakan tidak dapat menemukan item tersebut; langkah yang direkam lalu diakhiri dengan catatan. Perintah yang membuka panel notifikasi, Setelan Cepat, aplikasi terbaru, atau semua aplikasi di akhir perekaman tidak disimpan, karena perintah ini dipakai untuk mengakhiri perekaman. **Kembali** yang dijalankan tepat sebelum perekaman berakhir juga tidak disimpan. Sebelum perekaman dimulai, perintah yang dijalankan di layar SandFly, seperti **Layar utama** untuk keluar dari SandFly, tidak memulai perekaman, kecuali perintah yang membuka panel notifikasi atau Setelan Cepat. **Mulai ulang ponsel**, **Matikan ponsel**, dan tindakan sistem yang membuka jendela SandFly tidak direkam.

Saat sebuah tindakan berjalan, setiap langkah menunggu itemnya hingga 2 detik, dan langkah setelah sebuah perintah hingga 3 detik. Langkah yang menekan item di dalam item aturan mencari di seluruh layar setelah item aturan hilang, seperti setelah langkah yang membuka layar lain. Jika sebuah langkah tidak menemukan item, tindakan berhenti dan memutar suara. Kembali menutup apa yang dibuka langkah sebelumnya, dan log skrip menyebutkan langkah yang gagal.

Jika aturan merujuk pada item yang baru Anda periksa, kelompok **Item yang diperiksa** menyediakan **Baca sebagai satu item, dengan tombolnya sebagai tindakan** dan **Pilih yang dibaca**. Pilihan kedua mencantumkan bagian yang dibacakan SandFly untuk item; bagian yang tidak dicentang dihapus dari setiap item serupa. **Aturan untuk** menentukan apakah aturan berlaku bagi **Setiap baris seperti baris tempat item yang diperiksa berada** atau **Setiap item seperti item yang diperiksa**.

**Gandakan aturan** menyalin aturan di skrip yang sama, **Salin aturan ke skrip** menyalinnya ke skrip buatan lain, dan **Hapus aturan** menghapusnya.

#### Perintah {#scripts-builder-commands}

**Tambahkan perintah** menambahkan perintah baru beserta judulnya. Di layar perintah:

- **Langkah**: langkah-langkah yang dijalankan perintah, dibuat di editor yang sama dengan langkah makro. Lihat [](#macros).
- **Gerakan dan pintasan keyboard**: menetapkan perintah di ponsel ini. Lihat [](#scripts-commands).
- **Default saat dibagikan**: gerakan, tombol, **Di menu SandFly**, dan **Sebagai kontrol pembacaan** yang dimiliki perintah saat skrip diinstal di perangkat lain. **Lakukan gerakan**, di bagian atas daftar **Gerakan**, memilih gerakan yang Anda lakukan; lihat [](#gestures-perform).
- **Ganti nama** dan **Hapus**.

#### Pemicu {#scripts-builder-triggers}

**Tambahkan pemicu** menambahkan langkah yang berjalan secara otomatis:

- **Saat fokus berpindah ke item**
- **Saat aplikasi dibuka** dan **Saat aplikasi ditutup**
- **Saat jendela berubah**
- **Saat pengumuman berisi teks** dan **Saat notifikasi berisi teks**
- **Saat teks berubah**, **Saat layar berubah**, **Saat daftar digulir**, **Saat kursor berpindah**, **Saat item diklik**, **Saat item disentuh lama**, dan **Saat kolom teks mendapat fokus input**, untuk item apa pun atau satu item tertentu
- **Setiap sejumlah menit** dan **Setiap hari pada waktu tertentu**
- **Saat setelan tombol ditekan**
- **Saat perangkat audio terhubung** dan **Saat perangkat audio terputus**, dengan **Nama perangkat**: sebagian teks nama perangkat, atau kosong untuk semua perangkat. Langkah-langkahnya memiliki nilai `{audio.device}`, `{audio.type}`, dan `{audio.connected}`, seperti di [](#macros-audio-devices).

Pemicu berwaktu dan pemicu perangkat audio hanya berjalan saat skrip sedang berjalan. Untuk menjalankannya saat layar mati, aktifkan **Tetap berjalan saat layar mati** di **Tentang**, lalu di halaman skrip.

Pemicu tidak berjalan selama makro berjalan, seperti perintah yang langkah pertamanya membuka jendela atau memindahkan fokus. Perintah atau setelan tombol akan menghentikan makro yang sedang berjalan.

#### Perubahan ucapan {#scripts-builder-speech}

**Tambahkan perubahan ucapan** mengubah apa yang diucapkan SandFly. **Ucapan yang diubah** memilih **Ucapan untuk item**, **Notifikasi** (secara opsional dari satu **Aplikasi**), **Pengumuman**, atau **Semua ucapan**, dengan **Berisi teks (kosong: apa pun)**.

**Edit** menerapkan perubahan berikut secara berurutan: **Hapus teks**, **Ganti teks**, **Hapus bagian yang berulang**, **Hapus bagian yang berisi teks**, **Pertahankan bagian pertama**, **Ucapkan sebagai gantinya**, **Ucapkan di awal**, **Ucapkan di akhir**, dan **Jangan ucapkan apa pun**. Bagian adalah potongan teks di antara tanda koma. Di **Ucapkan sebagai gantinya**, **Ucapkan di awal**, dan **Ucapkan di akhir**, `{text}` mewakili apa yang seharusnya diucapkan SandFly. **Pratinjau pada item yang diperiksa** menampilkan hasilnya untuk item yang terakhir Anda periksa.

#### Setelan, Tentang, dan Kode {#scripts-builder-settings}

- **Setelan** > **Tambahkan setelan**: menambahkan **Beralih**, **Daftar**, **Teks**, **Angka**, **Tombol**, atau **Perintah** ke halaman skrip. Langkah-langkah dapat membaca nilai setelan, dan tombol menjalankan pemicu. Setelan perintah memungkinkan pengguna memilih perintah SandFly seperti untuk gerakan, dengan opsi milik setelan itu di urutan pertama; **Kode Lua** dapat menjalankannya dengan `sf.commands.run`.
- **Tentang**: **Deskripsi**, **Versi**, **Halaman beranda**, **Muat hanya untuk menjalankan perintah**, dan **Tetap berjalan saat layar mati**.
- **Kode**: **Kode Lua** yang ditambahkan di akhir skrip, serta **Izin tambahan** yang dibutuhkan kode tersebut. SandFly memeriksa error pada kode Lua sebelum menyimpannya.

#### Mengekspor, menduplikat, dan menyalin skrip {#scripts-builder-manage}

- **Ekspor skrip**, di pembuat skrip, menyimpan skrip sebagai file `.zip`. **Impor skrip** menginstalnya kembali, dan skrip tetap dapat diubah di pembuat skrip.
- **Gandakan skrip** membuat salinan skrip.
- **Salin ke pembuat skrip**, di halaman skrip yang tidak dibuat di pembuat skrip, membuat salinan yang dapat Anda ubah di pembuat skrip.
- **Edit di pembuat skrip**, di halaman skrip buatan pembuat skrip, membukanya kembali di pembuat skrip.

#### Membuat skrip dengan SandFly Pro {#scripts-builder-pro}

Dengan SandFly Pro, **Buat skrip dengan SandFly Pro** di layar **Skrip** menulis skrip berdasarkan deskripsi Anda tentang tugas skrip. **Ubah dengan SandFly Pro**, di halaman skrip buatan dan di pembuat skrip, mengubah skrip yang sudah ada. SandFly Pro membaca layar yang sedang tampil dan menguji skrip. Di notifikasinya, SandFly Pro menampilkan permintaan untuk membuka layar lain atau mencoba bagian skrip. Setelah permintaan dikerjakan, pilih **Selesai** atau **Balas** di notifikasi.

Skrip kemudian terbuka di pembuat skrip di bawah **Ditulis oleh SandFly Pro**, beserta ringkasan, **Terima**, **Minta perubahan**, dan **Buang**. Sebelum Anda menerimanya, skrip berjalan tanpa izin internet, penyimpanan bersama, dan kode Java. Membuat skrip memakai batas penggunaan bulanan SandFly Pro jauh lebih banyak dibandingkan tugas lainnya. Lihat [](#pro-scripts).

### Memeriksa item {#scripts-inspect}

Perintah berikut menampilkan detail yang digunakan skrip dan makro untuk mengenali item. Perintah ini ada di kelompok perintah **Setelan developer**. Secara default, perintah ini belum ditetapkan, dan dapat ditambahkan ke menu SandFly. Lihat [](#commands).

- **Periksa item yang difokuskan**: membuka jendela **Detail item** untuk item yang sedang difokuskan, berisi **Teks**, **Jenis item**, **Item di dalamnya**, **Detail skrip**, **Properti**, dan **Aplikasi**. Ketuk dua kali sebuah baris untuk menyalin nilainya. **Salin semua** menyalin semua detail. **Tambahkan aturan untuk item ini** menambahkan aturan item ke skrip buatan yang sudah ada atau ke skrip baru untuk aplikasinya, lalu membuka aturan tersebut.
- **Salin detail item**: menyalin detail yang sama sebagai teks, lalu mengucapkan "Detail item disalin".
- **Salin hierarki layar**: menyalin semua item di layar sebagai teks, satu baris per item, lalu menyebutkan jumlah item yang disalin.

SandFly mengucapkan "Tidak ada item yang difokuskan" jika tidak ada item yang dapat diperiksa.

### Label khusus {#scripts-labels}

Label khusus menggantikan nama suatu item, seperti tombol tanpa label di sebuah aplikasi. SandFly membacakan label setiap kali membacakan item. Anda dapat memberi label pada item yang memiliki ID sumber daya di aplikasi, dan pada kontrol tanpa label maupun ID sumber daya.

Label untuk kontrol tanpa ID sumber daya disimpan berdasarkan posisi kontrol: jalur dari item terdekat di atasnya yang memiliki ID sumber daya, atau dari bagian atas jendela, dengan jenis setiap item di sepanjang jalur dan urutannya di antara item sejenis. Dialog **Tambahkan label** menampilkan posisi ini. SandFly hanya membacakan label seperti ini selama kontrol tidak memiliki teks. Label tidak lagi dibacakan jika aplikasi mengubah item di antara kontrol dan item ber-ID sumber daya tersebut. Label justru dibacakan untuk kontrol lain jika aplikasi menambahkan atau menghapus item sejenis sebelum kontrol, atau menampilkan kontrol lain di posisi yang sama. Kontrol di halaman web tidak dapat diberi label dengan cara ini.

#### Menambahkan atau mengedit label {#scripts-labels-add}

1. Pindahkan fokus ke item.
2. Jalankan perintah **Tambahkan atau edit label**, di kelompok perintah **Aktivasi**. Lihat [](#commands).
3. Di dialog **Tambahkan label** atau **Ubah label**, masukkan label, lalu pilih **Oke**.

Untuk menghapus label, jalankan **Tambahkan atau edit label** pada item tersebut, lalu pilih **Hapus label**. SandFly mengucapkan "Tidak dapat memberi label" jika item tidak dapat diberi label.

Untuk memberi label item dari menu SandFly, aktifkan **Tambahkan atau edit label** di **Menu SandFly**. Opsi ini nonaktif secara default. Menu SandFly kemudian menampilkan **Label** untuk item yang dapat diberi label. Saat fokus berada di item tanpa label, SandFly memberi tahu bahwa label tersedia.

#### Mengelola label khusus {#scripts-labels-manage}

**Label khusus**, di setelan SandFly, mencantumkan aplikasi yang memiliki label khusus. Pilih aplikasi untuk melihat daftar labelnya beserta waktu terakhir diubah. Pilih label untuk mengedit atau menghapusnya.

#### Mengekspor dan mengimpor label khusus {#scripts-labels-export}

**Cadangkan dan pulihkan** > **Ekspor setelan** menyertakan label khusus. Lihat [](#profiles-export). Untuk membagikan label saja, ekspor ke sebuah file.

- **Ekspor label khusus**: menyimpan semua label khusus ke sebuah file dan membuka sheet berbagi Android, tempat Anda memilih tujuan pengiriman atau penyimpanannya. SandFly mengucapkan "Tidak ada yang diekspor. Anda belum menambahkan label apa pun" jika belum ada label.
- **Impor label khusus**: membaca file label. Di dialog **Impor label khusus ke SandFly**, jika label Anda dan label di file mengenai item yang sama, pilih **Ganti** untuk memakai label dari file, atau **Lewati** untuk mempertahankan label Anda.
- **Kembalikan label yang diimpor**: menghapus label yang baru diimpor dan mengembalikan label yang tergantikan oleh impor tersebut. Ditampilkan setelah proses impor.
