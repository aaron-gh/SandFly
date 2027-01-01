## Makro {#macros}

Makro adalah daftar langkah bernama yang dijalankan SandFly secara berurutan. Langkahnya dapat berupa perintah, ketukan pada item, teks yang diketik, jeda tunggu, atau langkah yang memeriksa layar lalu mengulangi atau melewati langkah lain. Setiap makro adalah sebuah perintah, sehingga gerakan, pintasan keyboard, item menu, perintah suara, atau pintasan layar utama dapat menjalankannya.

Anda membuat makro di **Makro** pada setelan SandFly, dengan menambahkan langkah atau dengan merekam tindakan Anda. Di jam tangan, makro tidak menyediakan langkah yang memerlukan build ponsel. Lihat [](#devices-watch-settings). Skrip dapat melakukan lebih banyak hal daripada makro. Lihat [](#scripts).

### Membuat makro {#macros-add}

1. Di setelan SandFly, pilih **Makro**.
2. Pilih **Tambahkan makro** dan masukkan nama. SandFly membuka layar makro baru.
3. Pilih **Tambahkan langkah**, pilih jenis langkah, lalu tentukan apa yang dilakukan langkah ini. Lihat [](#macros-steps).
4. Ulangi langkah 3 untuk setiap langkah.
5. Untuk mencoba makro, pilih **Jalankan sekarang**.
6. Untuk menjalankannya dengan gerakan atau pintasan keyboard, pilih **Gerakan dan pintasan keyboard**. Lihat [](#commands-assign).

Untuk membuat langkah dengan merekam tindakan Anda, lihat [](#macros-record).

Untuk membuat makro yang hanya berjalan di aplikasi yang sedang tampil, buka menu SandFly dan pilih **Tambahkan makro untuk aplikasi ini**, atau jalankan perintah dengan nama yang sama. SandFly membuka daftar makro aplikasi tersebut di **Makro** dan meminta nama makro baru. Item ini tidak ditampilkan di layar kunci atau saat SandFly sedang tampil. **Tambahkan makro** di kategori **Makro** pada layar sebuah aplikasi di **Gerakan** > **Gerakan di aplikasi** melakukan hal yang sama untuk aplikasi itu; lihat [](#gestures-in-apps).

### Layar Makro {#macros-screen}

Layar **Makro** memiliki:

- **Tambahkan makro**: membuat makro untuk semua aplikasi.
- **Tambahkan folder**: membuat folder untuk makro dan membukanya. Lihat [](#macros-folders).
- **Tambahkan aplikasi**: memilih aplikasi dan membuka daftar makronya. Di daftar ini, **Tambahkan makro** membuat makro yang hanya berjalan di aplikasi pilihan Anda.
- **Impor dari file** dan **Ekspor ke file**: membaca makro dari file, atau menyimpan semua makro ke file. Pada daftar milik suatu aplikasi, **Ekspor ke file** menyimpan makro aplikasi tersebut. Lihat [](#api-item-files).
- **Direktori SandFly**: makro yang diunggah pengguna SandFly. Lihat [](#profiles-item-directory).
- **Tampilkan sebagai**: menampilkan folder, aplikasi, dan makro di layar Makro sebagai **Daftar** atau **Kisi**. **Daftar** secara default. Dalam kisi, folder, aplikasi, dan makro menjadi sel, sedangkan judul dan tindakan tetap membentang selebar layar.
- **Kolom**: saat **Tampilkan sebagai** disetel ke **Kisi**, jumlah sel dalam satu baris: **Otomatis**, atau 2 hingga 6. **Otomatis** (default) menghasilkan dua kolom, atau tiga kolom di layar selebar minimal 600 dp.
- **Folder**: folder makro untuk semua aplikasi, beserta jumlah makro di setiap folder.
- **Semua aplikasi**: makro untuk semua aplikasi, di luar folder.
- **Aplikasi**: setiap aplikasi dengan makro, beserta jumlah makronya. Pilih aplikasi untuk membuka daftarnya.

Daftar makro suatu aplikasi memiliki **Tambahkan makro**, **Tambahkan folder**, **Ekspor ke file**, folder makro aplikasi, dan makro aplikasi di luar folder.

Setiap makro di daftar memiliki tindakan aksesibilitas **Pindahkan ke atas**, **Pindahkan ke bawah**, **Pindahkan ke paling atas**, **Pindahkan ke paling bawah**, dan **Pindahkan sebelum…**, yang memindahkannya di daftar itu. **Pindahkan sebelum…** mencantumkan makro lain di daftar, lalu memindahkan makro tepat sebelum makro yang Anda pilih. Makro yang dipindahkan berada tepat sebelum atau sesudah makro yang dilewatinya, juga di menu **Tindakan**, menu foldernya, dan kategori **Makro** pada **Perintah**.

Makro juga disimpan dalam cadangan setelan. Lihat [](#profiles).

#### Folder {#macros-folders}

Folder mengelompokkan makro dalam sebuah daftar. Makro untuk semua aplikasi dan makro tiap aplikasi memiliki kumpulan folder masing-masing. Gerakan, pintasan keyboard, perintah suara, menu, dan pintasan layar utama tetap menjalankan makro di dalam folder seperti sebelumnya. Folder juga merupakan perintah untuk membuka menu berisi makro di dalam folder. Lihat [](#macros-folder-command).

Untuk memasukkan makro ke folder, pilih **Folder** di layar makro, lalu pilih folder. **Tanpa folder** mengeluarkan makro dari foldernya, dan **Tambahkan folder** membuat folder lalu memasukkan makro ke dalamnya. Mengubah **Aplikasi** sebuah makro akan mengeluarkannya dari folder.

Layar sebuah folder memiliki:

- **Tambahkan makro**: membuat makro di dalam folder.
- **Ekspor ke file**: menyimpan makro di dalam folder. Lihat [](#api-item-files).
- **Gerakan dan pintasan keyboard**: gerakan, pintasan keyboard, dan menu yang membuka menu folder. Lihat [](#macros-folder-command).
- **Tampilkan menu sebagai**: menampilkan menu folder sebagai **Daftar** atau **Kisi**. Saat disetel ke **Kisi**, **Kolom** muncul setelahnya dan mengatur jumlah kolom. Lihat [](#commands-menu-grid).
- **Ganti nama**: mengganti nama folder. Jika nama baru sama dengan nama folder lain di daftar, makro di dalam folder ini pindah ke folder bernama sama, dan gerakan, tombol, serta menu folder ini dihapus.
- **Hapus folder**: menghapus folder setelah Anda mengonfirmasi. Makro di dalamnya tidak dihapus, tetapi dikeluarkan dari folder. Gerakan, tombol, dan menu yang membuka folder ini juga dihapus.
- Makro di dalam folder.

Folder disimpan dalam file item, cadangan setelan, dan Sinkronisasi setelan. Makro yang diimpor dari file tanpa folder tetap berada di folder makro yang digantikannya. Unggahan ke direktori SandFly tidak menyertakan folder.

#### Menjalankan makro dari folder {#macros-folder-command}

Setiap folder adalah perintah di kategori **Makro**: **Folder makro** diikuti nama folder, lalu nama aplikasi untuk folder milik sebuah aplikasi. Perintah ini membuka menu berisi makro di dalam folder, sesuai urutannya di layar folder. Memilih sebuah makro akan menjalankannya. Folder tanpa makro mengucapkan "Tidak ada item menu."

Untuk menetapkan gerakan atau pintasan keyboard ke sebuah folder:

1. Di setelan SandFly, pilih **Makro**, lalu pilih folder. Untuk folder milik sebuah aplikasi, pilih aplikasinya lebih dulu.
2. Pilih **Gerakan dan pintasan keyboard**.
3. Pilih **Tambahkan gerakan**, atau pilih **Pintasan keyboard**. Lihat [](#commands-assign).

Di layar yang sama, **Tambahkan ke menu SandFly** dan **Tambahkan ke menu tepi** menambahkan folder ke sebuah menu. Di menu SandFly dan di menu kustom, folder menjadi submenu berisi makronya. Folder juga ada di kategori **Makro** pada **Perintah**, serta pada daftar perintah menu, kontrol pembacaan kustom, dan perintah suara.

Menu folder disusun saat dibuka, sehingga makro yang baru ditambahkan ke folder juga tercantum. Gerakan, tombol, dan menu folder tetap dipertahankan saat folder diganti namanya.

### Layar makro {#macros-macro-screen}

Layar sebuah makro memiliki:

- **Jalankan sekarang**: menjalankan makro. Saat SandFly nonaktif, item ini menampilkan "SandFly nonaktif".
- **Tambahkan langkah**: menambahkan langkah. Di bawahnya, SandFly menunjukkan posisi langkah baru: **Di akhir**, **Di awal**, atau setelah suatu langkah. Langkah baru masuk setelah langkah yang terakhir Anda tambahkan. Jadi, langkah yang ditambahkan setelah **Jika** atau perulangan masuk ke dalam bloknya.
- **Rekam langkah**: merekam langkah di posisi yang sama dengan **Tambahkan langkah**. Lihat [](#macros-record).
- **Jalankan hanya jika**: kondisi yang harus terpenuhi agar makro berjalan. **Selalu** secara default. Jika kondisi tidak terpenuhi, makro tidak melakukan apa pun, dan **Jalankan sekarang** mengucapkan "Makro tidak dijalankan. Jalankan hanya jika: tidak terpenuhi". Lihat [](#macros-conditions).
- **Aplikasi**: aplikasi tempat makro berjalan, atau **Semua aplikasi** (default). Makro dengan aplikasi tertentu hanya berjalan saat aplikasinya sedang tampil. Di tempat lain, **Jalankan sekarang** mengucapkan "Makro tidak dijalankan. Hanya berjalan di" diikuti nama aplikasi.
- **Folder**: folder tempat makro dicantumkan, atau **Tanpa folder**. Lihat [](#macros-folders).
- **Jalankan saat perangkat audio terhubung** dan **Jalankan saat perangkat audio terputus**: menjalankan makro saat perangkat audio terhubung atau terputus: **Perangkat apa pun**, **Perangkat Bluetooth**, **Headphone berkabel**, yang mencakup perangkat audio USB, atau satu perangkat tertentu berdasarkan nama. Daftar ini menyebutkan perangkat yang sedang terhubung dan yang pernah terhubung sebelumnya. **Nonaktif** secara default. Lihat [](#macros-audio-devices).
- **Tampilkan di Tindakan**: mencantumkan makro di menu **Tindakan** dan di kontrol pembacaan **Tindakan** untuk setiap item di aplikasi makro, setelah tindakan bawaan aplikasi. Untuk makro **Semua aplikasi**, makro dicantumkan di setiap aplikasi. Memilih makro di sana akan menjalankannya. Nonaktif secara default.
- **Tampilkan di Tindakan hanya jika**: ditampilkan saat **Tampilkan di Tindakan** aktif. Setelan ini berisi kondisi yang harus dipenuhi item yang difokuskan agar makro dicantumkan. Dengan kondisi, makro dihitung sebagai tindakan item untuk **Ubah kontrol pembacaan secara otomatis**, sehingga kontrol pembacaan **Tindakan** dipilih pada item itu. Tanpa kondisi, makro tidak dihitung sebagai tindakan item.
- **Berhenti tanpa suara saat Tidak ditemukan atau Waktu habis**: makro berhenti tanpa ucapan saat item suatu langkah tidak ditemukan atau **Tunggu sampai** kehabisan waktu. Nonaktif secara default.
- **Langkah**: daftar langkah secara berurutan. Langkah di dalam blok **Jika** atau perulangan ditampilkan menjorok ke dalam.
- **Gerakan dan pintasan keyboard**: gerakan, tombol panah, sel braille, dan pintasan keyboard yang menjalankan makro.
- **Tambahkan ke layar utama**: menambahkan pintasan layar utama yang menjalankan makro di layar mana pun Anda membukanya. Mengganti nama makro juga mengganti nama pintasan. Menghapus makro akan menonaktifkan pintasannya. Tidak semua peluncur mendukung pintasan.
- **Ganti nama**, **Ekspor ke file**, **Unggah ke direktori SandFly**, dan **Hapus makro**. Unggahan juga menyertakan makro lain yang dijalankan makro ini. Lihat [](#profiles-item-directory).

Pilih langkah untuk tindakan berikut. Tindakan ini juga tersedia sebagai tindakan aksesibilitas pada setiap langkah: **Edit**, **Tambahkan langkah setelah**, **Pindahkan ke atas**, **Pindahkan ke bawah**, **Pindahkan ke paling atas**, **Pindahkan ke paling bawah**, **Pindahkan sebelum…**, dan **Hapus**. **Pindahkan sebelum…** mencantumkan langkah lainnya dan memindahkan langkah tepat sebelum langkah yang Anda pilih. Menghapus **Jika** atau perulangan juga menghapus langkah **Jika tidak, jika**, **Jika tidak**, dan langkah penutupnya, tetapi langkah di dalamnya tetap dipertahankan. Satu makro memiliki maksimal 200 langkah.

Jika blok makro tidak berpasangan, seperti **Jika** tanpa **Akhir jika**, layar menampilkan langkah dan masalahnya di bawah **Langkah**, dan makro tidak dijalankan.

### Langkah {#macros-steps}

**Tambahkan langkah** menyediakan langkah-langkah berikut:

- **Jalankan perintah**: menjalankan perintah apa pun selain makro. Pilih kategori, lalu pilih perintah.
- **Ketuk item**: mengaktifkan item pertama di layar yang teks atau deskripsinya memuat teks tertentu, tanpa membedakan huruf besar/kecil. Item yang seluruh teksnya cocok didahulukan. SandFly menunggu item muncul selama waktu yang diatur di **Lama menunggu item (detik)**, 3 detik secara default.
- **Ketuk di posisi**: mengetuk layar pada koordinat X dan Y dalam piksel dari kiri atas. Memerlukan Android 11 ke atas.
- **Sentuh lama item**: menyentuh bagian tengah item selama **Lama menahan (detik)**, 1 detik secara default, lalu mengangkat jari di tempat, atau menggeser ke atas, bawah, kiri, atau kanan sejauh jarak tertentu dalam dp sebelum mengangkat jari. Langkah ini berguna untuk tombol yang bekerja selama ditahan, seperti tombol pesan suara di aplikasi chat. Memerlukan Android 11 atau lebih baru.
- **Fokus ke item**: menemukan item dengan cara yang sama seperti **Ketuk item**, lalu memindahkan fokus aksesibilitas ke item dan membacakannya.
- **Ucapkan item**: menemukan item dengan cara yang sama seperti **Ketuk item**, lalu membacakan nama item tanpa memindahkan fokus.
- **Sentuh lama atau gulir item**: menyentuh lama, menggulir maju, atau menggulir mundur suatu item beberapa kali. Jika item tidak mendukung tindakan yang dipilih, SandFly memakai item terdekat yang mendukungnya, seperti bilah geser. Jika teks item dikosongkan, pengguliran dilakukan pada daftar terbesar di layar.
- **Ucapkan teks**: membacakan sebuah teks.
- **Ketik teks**: mengetikkan teks di kolom teks yang difokuskan, pada posisi kursor. Dengan **Ganti teks di kolom**, teks langkah ini menggantikan seluruh isi kolom.
- **Buka aplikasi**: membuka sebuah aplikasi.
- **Langkah lainnya**: langkah yang bekerja di luar layar. Lihat [](#macros-more-steps).
- **Tunggu**: menunggu sejumlah detik, hingga 600 detik.
- **Tunggu sampai**: menunggu hingga suatu kondisi terpenuhi. **Lama menunggu (detik)** adalah 10 detik secara default. Makro berhenti jika waktu habis.
- **Jika**, **Jika tidak, jika**, **Jika tidak**, dan **Akhir jika**: menjalankan langkah pada cabang pertama yang kondisinya terpenuhi. Lihat [](#macros-if).
- **Ulangi**, **Ulangi selama**, **Akhir ulangi**, dan **Keluar dari perulangan**: menjalankan langkah lebih dari sekali. Lihat [](#macros-repeat).
- **Hentikan makro**: menghentikan makro.

Jika suatu langkah gagal, SandFly mengucapkan "Makro dihentikan. Gagal:" diikuti nama langkah, lalu makro berhenti. Jika item suatu langkah tidak ditemukan, SandFly mengucapkan "Makro dihentikan. Tidak ditemukan:" diikuti teks item yang dicari. **Tunggu sampai** yang kehabisan waktu mengucapkan "Makro dihentikan. Waktu habis:" diikuti nama langkah. Jika **Berhenti tanpa suara saat Tidak ditemukan atau Waktu habis** aktif, makro berhenti tanpa ucapan dalam kedua kasus ini.

#### Menemukan item {#macros-find-items}

Langkah dan pengujian yang mencari item memiliki kolom berikut:

- **Teks item**: teks yang dicari.
- **Ekspresi reguler**: memperlakukan **Teks item** sebagai ekspresi reguler, yang dicocokkan di bagian mana pun dari teks tanpa membedakan huruf besar/kecil. Grup berulang tidak boleh berisi pengulangan atau `|`, seperti `(a+)+`. Lihat [](#speech-regular-expressions).
- **Cocokkan di**: tempat pencarian. **Teks apa pun** (default), atau hanya **Teks**, **Deskripsi**, **Petunjuk**, **Status**, **Tooltip**, atau **ID sumber daya**. ID sumber daya cocok dengan atau tanpa nama paket, sehingga `send` cocok dengan `com.example:id/send`.
- **Jenis item**, kecuali di **Fokus ada di dalam item**: **Jenis apa pun** (default), atau hanya item yang **Dapat diklik**, **Dapat disentuh lama**, **Dapat diedit**, **Dapat digulir**, **Dapat disesuaikan**, **Dapat dicentang**, **Dicentang**, **Dipilih**, **Judul**, atau **Diaktifkan**. Dengan **Dapat diklik**, **Ketuk item** mengetuk tombol, bukan judul dengan teks yang sama. Pada pengujian, jenis item ditanyakan setelah teks.

Untuk melihat isi setiap kolom dan jenis item dari suatu item, gunakan **Periksa item yang difokuskan**. Lihat [](#macros-inspect).

#### Langkah lainnya {#macros-more-steps}

- **Putar suara**: memutar salah satu suara SandFly.
- **Getar** dan **Putar nada**.
- **Salin teks**: menyalin teks ke papan klip.
- **Buka tautan**: membuka sebuah alamat.
- **Buka halaman setelan**: membuka halaman setelan Android, seperti Wi-Fi, Bluetooth, atau Baterai.
- **Bagikan teks**: membuka layar berbagi dengan sebuah teks.
- **Setel volume**: menyetel volume suatu aliran audio dalam persen, seperti media, dering, atau aksesibilitas.
- **Setel mode pendering**: normal, getar, atau senyap.
- **Setelan perangkat**: mengubah kontrol pada panel setelan cepat SandFly, seperti Wi-Fi, senter, Jangan Ganggu, atau kecerahan. Untuk tombol beralih, gunakan **Aktifkan**, **Nonaktifkan**, atau **Aktifkan atau nonaktifkan**. Untuk penggeser, gunakan angka, persentase seperti 50%, atau +1 atau -1. Untuk pilihan, gunakan salah satu opsi atau `next`. Lihat [](#display).
- **Tombol media**: **Putar atau jeda**, **Putar**, **Jeda**, **Berikutnya**, **Sebelumnya**, **Berhenti**, **Mundur**, atau **Maju cepat**.
- **Setel pengatur waktu**: jumlah detik, hingga 86.400, dengan label opsional.
- **Setel alarm**: waktu seperti 08:30, dengan label opsional.
- **Telepon**: menelepon nomor telepon.
- **Kirim pesan**: menulis pesan ke nomor telepon.
- **Buka kamera**: untuk foto atau video.
- **Tekan tombol**: menekan tombol keyboard, seperti `tab enter`. Memerlukan Shizuku. Lihat [](#updates-shizuku).
- **Tampilkan pesan**: menampilkan dialog berisi teks, dan menunggu hingga Anda menutupnya.
- **Setel nilai**: menyimpan teks sebagai nilai dengan sebuah nama.
- **Ambil isi tautan**: mengambil teks dari alamat https dan menyimpannya sebagai nilai.
- **Terjemahkan teks**: menerjemahkan teks ke bahasa perangkat dan menyimpannya sebagai nilai. Lihat [](#translation).
- **Tanya AI**: mengirim teks, seperti `Ringkas ini: {clipboard}`, ke layanan AI yang sedang digunakan dan menyimpan jawaban sebagai nilai. Hanya teks, tanpa tangkapan layar. Dengan SandFly Pro, permintaan ini dihitung ke jatah bulanan. Jika tidak ada layanan AI atau permintaan gagal, makro berhenti. Lihat [](#descriptions-ai-services).

Nama nilai menggunakan huruf, angka, titik, tanda hubung, dan garis bawah. Nilai tetap tersimpan setelah makro selesai, dan dipakai bersama oleh semua makro Anda.

Teks pada **Ucapkan teks**, **Ketik teks**, dan langkah-langkah di atas dapat memuat nilai sebagai `{name}`. Teks ini juga dapat memuat nilai bawaan berikut, yang tersedia setiap kali makro berjalan: `{item}` (teks item yang difokuskan), `{clipboard}`, `{time}`, `{date}`, `{battery}` (level baterai), `{audio}` (nama perangkat audio yang terhubung, seperti headphone Bluetooth, dipisahkan koma), serta `{device.wifi}` dan sejenisnya (status setelan perangkat).

Untuk menambahkan nilai ke sebuah teks, pilih **Sisipkan nilai** di bawah kolom teks, lalu pilih nilai. Nilai yang disimpan langkah-langkah Anda dicantumkan lebih dulu. SandFly mengetik nama nilai di posisi kursor, di dalam kurung kurawal. Sebuah teks dapat berisi hingga 10.000 karakter, begitu juga sebuah nilai.

### Kondisi {#macros-conditions}

Kondisi adalah daftar pengujian. **Jika**, **Jika tidak, jika**, **Ulangi selama**, **Tunggu sampai**, **Jalankan hanya jika**, dan **Tampilkan di Tindakan hanya jika** masing-masing memiliki satu kondisi. Pilih langkah atau setelan tersebut untuk membuka kondisinya.

Layar kondisi memiliki **Tambahkan pengujian** dan **Pengujian**. Untuk **Tunggu sampai**, layar ini juga memiliki **Lama menunggu (detik)**. Kondisi tanpa pengujian selalu terpenuhi.

Jenis pengujian yang tersedia:

- **Item di layar**: ada item di layar dengan teks tertentu, dan dengan jenis item tertentu jika Anda memilihnya. Lihat [](#macros-find-items).
- **Item yang difokuskan**: item dengan fokus aksesibilitas, atau item di dalamnya, memiliki teks, jenis item, atau keduanya. Teks bersifat opsional.
- **Fokus ada di dalam item**: item yang difokuskan berada di dalam item dengan teks tertentu, atau merupakan item tersebut, seperti pemutar video yang dicari melalui ID sumber dayanya.
- **Aplikasi di depan**: suatu aplikasi sedang tampil di depan.
- **Keyboard ditampilkan**: keyboard di layar sedang ditampilkan.
- **Layar terkunci**: layar kunci sedang ditampilkan.
- **Nilai**: suatu nilai memuat teks tertentu. Jika **Berisi** kosong, pengujian ini memeriksa apakah nilai sudah disetel. Nama nilai juga dapat berupa salah satu nilai yang tersedia setiap kali makro berjalan, tanpa kurung kurawal, seperti `battery`, `audio`, atau `device.bluetooth`. Setelan perangkat yang berupa tombol beralih bernilai `on` atau `off`, sehingga `device.bluetooth` menunjukkan apakah Bluetooth aktif, bukan apakah ada perangkat yang terhubung. `audio` disetel selama ada perangkat audio yang terhubung. Dengan **Ekspresi reguler**, teks yang dicari diperlakukan sebagai ekspresi reguler dan dicocokkan di bagian mana pun dari nilai, tanpa membedakan huruf besar/kecil. Lihat [](#speech-regular-expressions).

Saat kondisi sudah memiliki pengujian, **Tambahkan pengujian** terlebih dahulu menanyakan **Gabungkan dengan "dan"** atau **Gabungkan dengan "atau"**. Pilih pengujian untuk tindakan berikut:

- **Edit**.
- **Ubah ke**: membalik pengujian, seperti **Keyboard disembunyikan**, **Layar tidak terkunci**, **Tidak ada item di layar**, atau **Aplikasi tidak di depan**.
- **Gabungkan dengan "dan"** atau **Gabungkan dengan "atau"**, untuk pengujian setelah yang pertama.
- **Pindahkan ke atas**, **Pindahkan ke bawah**, **Pindahkan ke paling atas**, **Pindahkan ke paling bawah**, **Pindahkan sebelum…**, dan **Hapus**.

"Dan" didahulukan daripada "atau". Artinya, kondisi terpenuhi jika semua pengujian dalam salah satu kelompok yang dipisahkan oleh "atau" terpenuhi. Satu kondisi memiliki maksimal 20 pengujian.

#### Jika {#macros-if}

**Tambahkan langkah** > **Jika** meminta sebuah pengujian lalu menambahkan **Jika** beserta **Akhir jika**. Langkah yang Anda tambahkan berikutnya masuk di antara keduanya. **Jika tidak, jika** menambahkan cabang lain dengan kondisi. **Jika tidak** menambahkan cabang yang dijalankan saat tidak ada kondisi sebelumnya yang terpenuhi. **Jika tidak, jika** atau **Jika tidak** yang ditambahkan tepat setelah **Akhir jika** dimasukkan sebelum **Akhir jika** tersebut.

#### Ulangi {#macros-repeat}

- **Ulangi**: menjalankan langkah hingga **Akhir ulangi** sejumlah kali, dari 1 hingga 1.000.
- **Ulangi selama**: menjalankan langkah hingga **Akhir ulangi** selama kondisi terpenuhi, maksimal 1.000 kali dalam satu kali makro dijalankan. Setelah 1.000 kali, SandFly mengucapkan "Makro dihentikan. Diulang 1000 kali:" diikuti nama langkah, lalu makro berhenti. Jika langkah yang mencari item gagal di dalam **Ulangi selama** dan kondisinya tidak lagi terpenuhi, perulangan berakhir dan makro berlanjut setelah **Akhir ulangi**.
- **Keluar dari perulangan**: melanjutkan ke langkah setelah **Akhir ulangi** milik perulangan yang memuat langkah ini.

**Tambahkan langkah** menambahkan blok perulangan beserta **Akhir ulangi**, dan langkah yang Anda tambahkan berikutnya masuk ke dalamnya.

Untuk menggulir daftar hingga suatu item muncul lalu membukanya:

1. Tambahkan **Ulangi selama** dengan pengujian **Item di layar** dan teks item yang dicari, lalu pilih **Ubah ke** agar pengujian menjadi **Tidak ada item di layar**.
2. Tambahkan **Sentuh lama atau gulir item** dengan pilihan **Gulir maju**, tanpa teks item.
3. Setelah **Akhir ulangi**, tambahkan **Ketuk item** dengan teks item yang sama.

### Merekam makro {#macros-record}

SandFly dapat merekam langkah makro sementara Anda melakukannya di aplikasi.

Untuk merekam makro baru:

1. Buka layar tempat makro dimulai.
2. Gunakan perintah **Rekam makro** di kategori **Makro**. Tetapkan ke gerakan terlebih dahulu, atau tambahkan ke menu SandFly. Lihat [](#commands-assign) dan [](#commands-edit-menu).
3. SandFly membuat makro bernama "Rekaman" diikuti tanggal dan waktu, lalu menampilkan notifikasi **Merekam langkah makro**.
4. Lakukan langkah-langkahnya.
5. Untuk berhenti, gunakan **Rekam makro** lagi, gunakan **Hentikan makro**, atau buka notifikasi perekaman. SandFly membuka makro baru dan mencantumkan langkah yang terekam.
6. Pilih **Simpan** untuk menambahkan langkah, **Rekam lagi** untuk mengulang dari awal, atau **Batal**. **Batal** menghapus makro rekaman.

Untuk merekam langkah ke dalam makro yang sudah ada, pilih **Rekam langkah** di layar makro. SandFly kembali ke aplikasi yang terbuka sebelum setelan, atau membuka aplikasi milik makro, lalu mulai merekam. Langkah masuk ke posisi yang sama dengan **Tambahkan langkah**.

SandFly merekam ketukan dan sentuhan lama pada item (langsung dengan jari atau melalui SandFly), pengguliran, teks yang diketik, aplikasi yang dibuka dari peluncur, serta perintah **Kembali**, **Layar utama**, **Aplikasi terbaru**, **Notifikasi**, **Setelan Cepat**, **Semua aplikasi**, **Pilih semua**, **Salin**, **Potong**, dan **Tempel**. Perintah notifikasi, Setelan Cepat, aplikasi terbaru, atau semua aplikasi yang Anda gunakan di akhir untuk menghentikan perekaman tidak ikut direkam. Teks yang diketik di kolom sandi dan tindakan di layar SandFly tidak direkam.

Langkah yang direkam juga menangkap maksud tindakan Anda:

- Pengguliran dalam daftar yang diikuti ketukan pada salah satu itemnya menjadi **Ulangi selama** yang menggulir hingga item ada di layar, diikuti ketukan pada item.
- Satu tindakan, atau rangkaian tindakan, yang dilakukan beberapa kali berturut-turut menjadi **Ulangi**. Jika item pertama yang ditekan sudah hilang setelah tekanan terakhir, rangkaian ini menjadi **Ulangi selama** item pertama ada di layar.
- Ketukan yang mengaktifkan tombol beralih atau kotak centang hanya dijalankan saat statusnya nonaktif. Ketukan yang menonaktifkannya hanya dijalankan saat statusnya aktif.
- Ketukan di peluncur yang membuka aplikasi menjadi **Buka aplikasi**.
- Jika tindakan pertama dilakukan di aplikasi yang tampil saat perekaman dimulai, makro lebih dulu membuka aplikasi tersebut bila belum tampil.

Langkah yang direkam mencari item berdasarkan seluruh teksnya, dalam bentuk ekspresi reguler. Anda dapat mengedit langkah rekaman agar item ditemukan berdasarkan sebagian teks.

### Menjalankan makro {#macros-run}

- Gerakan, pintasan keyboard, tombol panah, atau sel braille yang ditetapkan ke makro. Lihat [](#commands-assign).
- Item menu: tambahkan makro ke menu SandFly, menu kustom, atau kontrol pembacaan kustom dari kategori **Makro**. Lihat [](#commands).
- Menu atau kontrol pembacaan **Tindakan**, jika **Tampilkan di Tindakan** aktif.
- Pintasan layar utama, dengan **Tambahkan ke layar utama**.
- Perintah suara: ucapkan nama makro, atau "jalankan makro" diikuti nama makro. Perintah suara kustom juga dapat menjalankan makro. Lihat [](#voice-commands).
- Perangkat audio yang terhubung atau terputus, dengan **Jalankan saat perangkat audio terhubung** atau **Jalankan saat perangkat audio terputus**. Lihat [](#macros-audio-devices).
- **Jalankan sekarang** di layar makro.

Di kategori **Makro** pada daftar perintah, seperti saat Anda menambahkan gerakan, pintasan keyboard, atau tombol penampil braille, makro dicantumkan menurut folder dan aplikasi, dengan urutan berikut:

- Setiap folder makro untuk semua aplikasi, dengan nama **Folder makro** diikuti nama folder.
- **Semua aplikasi**: makro untuk semua aplikasi, di luar folder.
- Per aplikasi: setiap folder aplikasi, dengan nama **Folder makro** diikuti nama folder dan nama aplikasi, lalu nama aplikasi, berisi makro aplikasi di luar folder.
- **Makro**: perintah folder, **Hentikan makro**, dan **Rekam makro**.

Memulai makro akan menghentikan makro lain yang sedang berjalan. Perintah **Hentikan makro** menghentikan makro yang sedang berjalan. Menghapus makro juga menghapusnya dari gerakan, tombol, dan menu yang menjalankannya.

### Menjalankan makro saat perangkat audio terhubung {#macros-audio-devices}

Untuk menjalankan makro saat headphone terhubung, misalnya makro dengan langkah **Ucapkan teks** yang mengucapkan `{battery}` dan langkah yang menjalankan perintah **Baca notifikasi**:

1. Buka makro.
2. Pilih **Jalankan saat perangkat audio terhubung**.
3. Pilih **Perangkat apa pun**, **Perangkat Bluetooth**, **Headphone berkabel**, atau nama perangkatnya.

Makro berjalan sekitar 1,5 detik setelah perangkat terhubung, baik saat layar menyala maupun mati, dan juga saat ponsel terkunci. Perangkat yang terputus lalu terhubung kembali dalam 1,5 detik tersebut tidak menjalankan makro. Makro tidak berjalan untuk perangkat yang sudah terhubung saat SandFly dimulai, saat SandFly dijeda, atau saat makro lain sedang berjalan. **Jalankan hanya jika** dan **Aplikasi** tetap berlaku. Beberapa makro untuk satu perangkat berjalan satu per satu.

Makro yang dijalankan dengan cara ini memiliki nilai berikut: `{audio.device}` (nama perangkat), `{audio.type}` (`bluetooth` atau `wired`), dan `{audio.connected}` (`on` saat perangkat terhubung, dan `off` saat terputus).

### Memeriksa item untuk makro {#macros-inspect}

**Periksa item yang difokuskan**, perintah di kategori **Setelan developer**, membuka **Detail item** untuk item yang difokuskan. Jendela ini memiliki judul berikut:

- **Teks**: teks, deskripsi, petunjuk, dan status item, diberi nama seperti pada **Cocokkan di**.
- **Jenis item**: jenis item yang dimiliki item tersebut, seperti **Dapat diklik** atau **Judul**.
- **Item di dalamnya**: teks item di dalamnya.
- **Detail skrip**: ID sumber daya, peran, kelas, dan detail lain yang digunakan skrip.
- **Properti**: status, seperti dicentang, dapat difokuskan, atau sandi; tindakan, beserta label yang diberikan aplikasi; baris dan kolom dalam daftar atau tabel; batas di layar; jenis dan judul jendela; jumlah item yang langsung berada di dalamnya; dan kedalaman, yaitu jumlah item yang membungkus item tersebut.
- **Aplikasi**: aplikasi, aktivitas, dan jendela.

Aktifkan suatu baris untuk menyalin nilainya. **Salin semua** menyalin semua detail sebagai teks. Pada versi build dengan dukungan skrip, **Tambahkan aturan untuk item ini** membuka pembuat skrip dengan item tersebut. Lihat [](#scripts).

**Salin detail item** menyalin detail yang sama tanpa membuka jendela, dan mengucapkan "Detail item disalin". **Salin hierarki layar** menyalin semua item di layar sebagai teks, satu baris per item beserta kelas, ID, peran, status, dan teksnya. Hasilnya berguna untuk menulis skrip.

**Periksa item yang difokuskan**, **Salin detail item**, dan **Salin hierarki layar** dapat ditambahkan ke menu SandFly. Ketiganya nonaktif secara default. Untuk memeriksa item, pindahkan fokus ke item, buka menu SandFly, lalu pilih **Periksa item yang difokuskan**. Jendela akan menampilkan item yang difokuskan sebelum menu dibuka.
