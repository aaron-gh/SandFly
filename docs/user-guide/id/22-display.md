## Tampilan, aplikasi terbaru, dan setelan cepat {#display}

**Tampilan** di setelan SandFly mengatur indikator fokus, animasi layar, dan wallpaper SandFly. Bab ini juga membahas cara menyembunyikan layar, kecerahan layar, daftar aplikasi terbaru SandFly (**Aplikasi terbaru**), layar terpisah, dan panel setelan cepat SandFly (**Setelan cepat**).

### Mengubah indikator fokus {#display-focus-indicator}

Indikator fokus adalah bingkai yang digambar SandFly di sekeliling item yang memiliki fokus aksesibilitas. Setelannya berada di **Tampilan** > **Indikator fokus**, pada Android 12 dan yang lebih baru:

- **Tampilkan indikator fokus**: menggambar bingkai. Aktif secara default.
- **Batas tebal**: menggambar bingkai yang lebih lebar.
- **Warna**: warna bingkai: **Default**, **Merah**, **Oranye**, **Kuning**, **Hijau**, **Biru**, atau **Abu-abu**.

Perintah **Tampilkan indikator fokus**, di kelompok perintah **SandFly**, mengaktifkan atau menonaktifkan indikator fokus. Lihat [](#commands).

### Mematikan animasi {#display-animations}

**Tampilan** > **Matikan animasi** mematikan animasi jendela di seluruh ponsel, sehingga SandFly dapat membacakan layar baru lebih cepat. Setelan ini aktif secara default. SandFly mematikan animasi di Android 13 dan yang lebih baru, lalu mengembalikannya seperti semula saat Anda menonaktifkan setelan ini atau menonaktifkan SandFly.

### Menyembunyikan layar {#display-hide-screen}

Fitur sembunyikan layar membuat tampilan layar menjadi hitam, termasuk bilah navigasi, agar orang di sekitar Anda tidak dapat melihat isinya. SandFly dan aplikasi tetap berjalan seperti biasa.

Untuk menyembunyikan layar:

1. Buka menu SandFly. Lihat [](#commands).
2. Pilih **Sembunyikan atau tampilkan layar**.
3. Di dialog **Sembunyikan layar?**, pilih **Oke**.

SandFly mengucapkan "Layar disembunyikan" dan memutar suara. Untuk menampilkan layar kembali, pilih **Sembunyikan atau tampilkan layar** di menu SandFly lagi. SandFly mengucapkan "Menampilkan layar".

Anda juga dapat menyembunyikan dan menampilkan layar dengan:

- Perintah **Sembunyikan atau tampilkan layar**, di kelompok perintah **SandFly**, yang dapat Anda tetapkan ke gerakan atau pintasan keyboard. Lihat [](#commands).
- Kontrol pembacaan **Sembunyikan layar**, nonaktif secara default. Aktifkan di **Kontrol pembacaan**, lalu geser ke atas atau ke bawah untuk menyembunyikan atau menampilkan layar.

Agar dialog tidak muncul setiap kali, matikan **Selalu tampilkan peringatan ini** di dialog tersebut. SandFly kemudian hanya mengucapkan "Layar disembunyikan", tanpa petunjuk cara menampilkan layar kembali.

Saat layar disembunyikan, SandFly menurunkan kecerahan tampilan ke tingkat terendah.

Catatan: Layar tetap tersembunyi setelah SandFly dimulai ulang, kecuali jika SandFly dinonaktifkan kurang dari 10 detik setelah menyembunyikan layar: saat dimulai berikutnya, SandFly menonaktifkan fitur sembunyikan layar dan mengucapkan "Sembunyikan layar nonaktif. SandFly dinonaktifkan tepat setelah layar disembunyikan." Fitur sembunyikan layar tidak tersedia saat ponsel terkunci. Sebelum Android 14, deskripsi gambar tidak tersedia saat layar disembunyikan.

Untuk mengubah suara saat menyembunyikan dan menampilkan layar, lihat [](#sound). Agar SandFly mengucapkan "Layar disembunyikan" saat layar menyala, lihat [](#verbosity).

### Membiarkan layar tetap menyala {#display-keep-screen-on}

Perintah **Biarkan layar menyala atau izinkan waktu tunggu layar**, di kelompok perintah **SandFly**, mencegah layar mati setelah waktu tunggu layar Android, lalu mengaktifkan waktu tunggu itu lagi. SandFly mengucapkan "Layar tetap menyala" atau "Waktu tunggu layar diizinkan". Tetapkan perintah ini ke gerakan, pintasan keyboard, tekanan tombol volume, Tugas Cepat, atau menu SandFly; lihat [](#commands).

Selama layar dibiarkan menyala, tombol daya tetap mematikan layar. Di layar kunci, layar mati sesuai waktu tunggu seperti biasa; setelah Anda membuka kunci perangkat, layar kembali dibiarkan menyala, sampai Anda menjalankan perintah itu lagi, menjeda SandFly, atau mematikan SandFly. Tidak memerlukan izin.

### Mengubah kecerahan layar {#display-brightness}

Kontrol pembacaan **Kecerahan** mengubah kecerahan layar sistem, bahkan saat layar sedang disembunyikan. Kontrol ini aktif secara default di **Kontrol pembacaan**.

1. Geser ke atas atau ke bawah untuk memilih kontrol pembacaan hingga SandFly mengucapkan "Kecerahan". Lihat [](#reading).
2. Geser ke atas untuk membuat layar lebih terang, atau geser ke bawah untuk membuatnya lebih redup.

Setiap langkah mengubah kecerahan sebesar 10 persen dari penggeser kecerahan sistem, dan SandFly menyebutkan tingkat yang baru, misalnya "Kecerahan 40 persen." SandFly memerlukan izin **Ubah setelan sistem** untuk mengubah kecerahan, dan akan membuka layar Android untuk mengizinkannya pada kali pertama. Saat kecerahan adaptif aktif, SandFly mengucapkan "Nonaktifkan kecerahan adaptif untuk mengubah kecerahan."

### Menggunakan SandFly sebagai wallpaper {#display-wallpaper}

Beberapa ponsel, seperti ponsel Vivo, menghentikan SandFly di latar belakang meskipun sudah dikecualikan dari pengoptimalan baterai. Android menjaga wallpaper yang sedang aktif agar tetap berjalan, dan memulainya ulang jika berhenti. SandFly memiliki wallpaper animasi yang berjalan di dalam SandFly sendiri, sehingga di ponsel-ponsel tersebut SandFly tetap berjalan selama menjadi wallpaper.

1. Buka **Tampilan** > **Gunakan SandFly sebagai wallpaper**.
2. Pada layar wallpaper Android yang terbuka, tetapkan sebagai wallpaper.

Selama SandFly menjadi wallpaper, setelan tersebut menampilkan "SandFly adalah wallpaper". Wallpaper tersebut berwarna hitam. Untuk menampilkan gambar sebagai gantinya, buka **Tampilan** > **Gambar wallpaper** lalu pilih gambar. SandFly mengucapkan "Gambar wallpaper disetel", atau "Tidak dapat menggunakan gambar ini".

Setelan ini hanya tersedia di ponsel dan tablet.

### Aplikasi terbaru SandFly {#display-overview}

Aplikasi terbaru SandFly menampilkan daftar aplikasi terbaru dalam satu kolom atau kisi yang dibacakan SandFly secara berurutan. Daftar ini terbuka menggantikan aplikasi terbaru sistem saat Anda mengaktifkan **Aplikasi terbaru** > **Gunakan aplikasi terbaru SandFly**. Setelan ini nonaktif secara default.

Dengan Shizuku atau root, aplikasi terbaru SandFly mencantumkan aplikasi terbaru dari sistem. Lihat [](#updates). Tanpa keduanya, daftar ini mencantumkan 20 aplikasi terakhir yang muncul di depan sejak SandFly dimulai, dan membuka aplikasi yang Anda pilih. Aplikasi yang tidak memiliki ikon di layar utama tidak ada di daftar ini, dan aplikasi di profil kerja terbuka di profil pribadi. SandFly menyimpan daftar ini di perangkat, hanya di memori, dan menghapusnya saat Anda mematikan SandFly. Selama daftar berisi kurang dari dua aplikasi, aplikasi terbaru sistem yang terbuka, dan SandFly mengucapkan "Shizuku tidak berjalan" atau "Shizuku tidak mengizinkan SandFly". Di layar kunci, aplikasi terbaru sistem yang terbuka.

Setelan lainnya di **Aplikasi terbaru** adalah:

- **Aplikasi terbaru di bagian bawah**: menempatkan aplikasi terbaru di bagian paling akhir, dan membuka daftar yang sudah digulir ke paling bawah. Nonaktif secara default.
- **Kolom**: 1 menampilkan daftar. 2, 3, atau 4 menampilkan kisi dengan jumlah kolom tersebut. Nilai default adalah 1.

Setelan ini tidak tersedia di TV.

#### Menggunakan aplikasi terbaru {#display-overview-use}

Saat **Gunakan aplikasi terbaru SandFly** aktif, perintah **Aplikasi terbaru**, di **Tindakan sistem**, membuka aplikasi terbaru SandFly alih-alih aplikasi terbaru sistem. Aplikasi terbaru SandFly juga terbuka di atas aplikasi terbaru sistem saat Anda membuka aplikasi terbaru sistem melalui gerakan navigasi atau tombol Aplikasi Terbaru.

Di dalam daftar aplikasi terbaru:

- Ketuk dua kali sebuah aplikasi untuk beralih ke aplikasi tersebut.
- Buka menu Tindakan pada sebuah aplikasi untuk **Tutup**, **Layar terpisah**, dan **Info aplikasi**. **Layar terpisah** menampilkan aplikasi tersebut dalam layar terpisah di samping aplikasi asal saat daftar aplikasi terbaru dibuka. **Info aplikasi** membuka halaman Info aplikasi Android dari aplikasi tersebut.
- Pada keyboard fisik, tekan Delete untuk menutup aplikasi yang difokuskan.
- **Tutup semua**, di kiri bawah, menutup semua aplikasi terbaru.
- **Aplikasi terbaru sistem**, di kanan bawah, membuka aplikasi terbaru sistem.

**Tutup**, **Layar terpisah**, tombol Delete, dan **Tutup semua** memerlukan Shizuku atau root.

Jalankan perintah **Aplikasi terbaru** lagi saat daftar aplikasi terbaru sedang terbuka untuk beralih ke aplikasi sebelumnya. Perintah **Aplikasi terbaru sistem** membuka aplikasi terbaru sistem meskipun **Gunakan aplikasi terbaru SandFly** aktif.

#### Beralih antaraplikasi terbaru {#display-switch-apps}

Perintah berikut berada di **Tindakan sistem**, belum ditetapkan secara default. Lihat [](#commands).

- **Aplikasi sebelumnya**: membuka aplikasi yang digunakan sebelum aplikasi saat ini. Jalankan lagi untuk mundur lebih jauh. SandFly mengucapkan nama setiap aplikasi, dan "Tidak ada aplikasi sebelumnya" di akhir daftar.
- **Aplikasi berikutnya**: maju lagi, setelah **Aplikasi sebelumnya**. SandFly mengucapkan "Tidak ada aplikasi berikutnya" di aplikasi paling baru.
- **Buka aplikasi terakhir**: beralih ke aplikasi yang digunakan sebelum aplikasi saat ini. Jalankan lagi untuk beralih kembali.

Urutan aplikasi tetap sama sampai Anda membuka layar utama atau membuka aplikasi dengan cara lain. Aplikasi di depan lalu menjadi aplikasi paling baru.

Tanpa Shizuku atau root, perintah ini memakai daftar aplikasi yang dijelaskan di [](#display-overview). Jika daftar itu tidak memiliki aplikasi sebelumnya, seperti setelah SandFly dimulai, **Aplikasi sebelumnya** dan **Buka aplikasi terakhir** membuka aplikasi terbaru sistem dan beralih ke aplikasi sebelumnya dari sana.

**Aplikasi sebelumnya** bernama **Aplikasi lebih lama** di beberapa versi, dan **Aplikasi berikutnya** bernama **Aplikasi lebih baru**. Gerakan, pintasan keyboard, dan perintah suara yang memakai nama ini tetap berfungsi.

Saat **Gunakan aplikasi terbaru SandFly** aktif dan Shizuku berjalan, Alt+Tab pada keyboard fisik dapat beralih aplikasi tanpa membuka jendela:

1. Tahan Alt lalu tekan Tab. SandFly menyebutkan nama aplikasi sebelum aplikasi saat ini.
2. Tekan Tab lagi untuk berpindah ke aplikasi yang lebih lama, atau Shift+Tab untuk mundur kembali.
3. Lepaskan Alt untuk beralih ke aplikasi yang disebutkan SandFly. Untuk tetap di aplikasi saat ini, tekan Escape sebelum Anda melepaskan Alt.

Alt+Tab tidak tersedia jika Alt ditetapkan sebagai tombol SandFly. Lihat [](#keyboards).

Layar SandFly, seperti setelan SandFly, dikeluarkan dari daftar aplikasi terbaru saat Anda membuka layar utama setelah menggunakan aplikasi lain. Di banyak ponsel, **Tutup semua** di aplikasi terbaru sistem mengakhiri setiap aplikasi yang ditutupnya, sehingga SandFly akan berhenti sampai Android memulainya lagi. Layar SandFly yang merupakan aplikasi terakhir yang digunakan tetap ada, begitu juga jendela yang dibuka skrip dan layar untuk mengedit teks, seperti balasan untuk notifikasi. Tidak berlaku di jam tangan dan TV.

#### Layar terpisah {#display-split-screen}

Untuk membuka dua aplikasi dalam layar terpisah, gunakan **Layar terpisah** di menu Tindakan milik aplikasi pada aplikasi terbaru SandFly. Lihat [](#display-overview-use).

Saat layar terpisah ditampilkan, menu SandFly memiliki item **Layar terpisah**, berisi **Pindah ke pemisah** serta tindakan pemisah seperti ukurannya dan menukar posisi aplikasi. Perintah **Layar terpisah**, di **Tindakan sistem**, membuka menu yang sama, dan mengucapkan "Tidak dalam layar terpisah" saat layar terpisah tidak aktif. Dalam layar terpisah, tombol Kembali dan tombol yang diketikkan dikirim ke aplikasi tempat terakhir kali Anda memindahkan fokus.

### Panel setelan cepat SandFly {#display-quick-settings}

Panel setelan cepat SandFly adalah kisi berisi tombol beralih, penggeser, dan tombol yang dapat Anda pilih dan atur susunannya. Panel ini terbuka menggantikan setelan cepat sistem saat Anda mengaktifkan **Setelan cepat** > **Gunakan setelan cepat SandFly**. Setelan ini nonaktif secara default.

#### Menggunakan panel setelan cepat {#display-quick-settings-use}

Perintah **Setelan Cepat**, di **Tindakan sistem**, membuka panel ini. Tombol **Setelan cepat** di daftar notifikasi SandFly juga membukanya. Lihat [](#notifications). Di layar kunci, setelan cepat sistem yang terbuka sebagai gantinya.

Di dalam panel:

- SandFly menyebutkan baris dan kolom setiap item, namanya, dan statusnya, seperti jaringan Wi-Fi yang terhubung.
- Ketuk dua kali tombol beralih untuk mengaktifkan atau menonaktifkannya. Ketuk dua kali item dengan beberapa pilihan nilai, seperti **Mode suara** atau **Batas waktu layar**, untuk berpindah ke nilai berikutnya.
- Geser ke atas atau ke bawah pada penggeser, seperti **Kecerahan** atau **Volume media**, untuk menggerakkannya satu langkah.
- Ketuk dua kali lalu tahan sebuah item, atau gunakan tindakan **Buka setelan**, untuk membuka setelan Android yang terkait.
- **Edit** membuka layar untuk memilih item. Lihat [](#display-quick-settings-edit).
- **Setelan cepat sistem** membuka setelan cepat sistem.

Perintah **Setelan cepat sistem** membuka setelan cepat sistem meskipun **Gunakan setelan cepat SandFly** aktif.

Android hanya mengizinkan sistem dan shell mengubah beberapa setelan tertentu. Saat Shizuku berjalan, SandFly dapat mengaktifkan dan menonaktifkan sendiri Wi-Fi, Bluetooth, data seluler, hotspot, mode pesawat, lokasi, NFC, penghemat baterai, tema gelap, penghemat data, serta akses mikrofon dan kamera, dan memberi dirinya sendiri izin yang diperlukan untuk kontrol lainnya. Tanpa Shizuku, tombol beralih ini akan membuka halaman setelan Android terkait. Lihat [](#updates).

SandFly mengaktifkan ubin aplikasi dan ubin sistem di setelan cepat sistem: SandFly membuka setelan cepat sistem, mengaktifkan ubin tersebut, menutup setelan cepat tanpa membacakannya, lalu menyebutkan status baru ubin itu. Tanpa Shizuku, ubin hanya berfungsi jika ada di setelan cepat sistem, dan SandFly mengucapkan "<nama> tidak ada dalam setelan cepat sistem" jika tidak dapat menemukan kotaknya. Saat Shizuku berjalan, SandFly terlebih dahulu menambahkan ubin aplikasi ke setelan cepat sistem jika belum ada di sana, dan mengaktifkannya melalui Shizuku jika ubin tersebut tidak ditemukan di sana.

#### Memilih item yang ditampilkan di panel {#display-quick-settings-edit}

Buka **Setelan cepat** > **Panel setelan cepat**, atau pilih **Edit** di dalam panel. Layar ini mencantumkan item-item di panel, masing-masing beserta baris dan kolomnya.

- **Tambahkan kontrol**: mencantumkan kontrol SandFly yang belum ada di panel: Wi-Fi, Bluetooth, data seluler, hotspot, mode pesawat, penghemat data, Jangan Ganggu, mode suara, senter, kecerahan senter, lokasi, putar otomatis, penghemat baterai, tema gelap, Cahaya Malam, Ekstra redup, inversi warna, koreksi warna, NFC, akses mikrofon, akses kamera, kecerahan, kecerahan adaptif, batas waktu layar, ukuran font, ukuran tampilan, media, output media, volume media, volume panggilan, volume dering, volume notifikasi, volume alarm, volume aksesibilitas, volume sistem, alarm berikutnya, baterai, Setelan, dan menu daya. Kontrol yang tidak dimiliki ponsel tidak dicantumkan.
- **Tambahkan ubin aplikasi**: mencantumkan ubin setelan cepat yang disediakan aplikasi terinstal.
- **Tambahkan ubin sistem**: mencantumkan ubin dari setelan cepat sistem. Ubin sistem yang sudah memiliki kontrol SandFly, seperti Hotspot, ditambahkan sebagai kontrol tersebut. Jika Shizuku berjalan, SandFly memberi dirinya sendiri akses DUMP dan akses penggunaan, lalu membaca daftarnya dari sistem. Jika tidak, SandFly mencarinya di setelan cepat sistem, yang memerlukan beberapa detik.
- **Jumlah kolom**: jumlah kolom dalam kisi, dari 1 hingga 4. Nilai default adalah 2.

Untuk memindahkan atau menghapus item, ketuk dua kali item tersebut, atau gunakan tindakannya:

- **Pindahkan**: mencantumkan sel-sel kisi. Item akan menempati sel yang Anda pilih, dan item di antaranya bergeser satu sel untuk memberi ruang. SandFly menyebutkan berapa banyak item yang berpindah.
- **Hapus**: menghapus item dari panel.

Secara default, panel berisi Wi-Fi, Bluetooth, data seluler, mode pesawat, Jangan Ganggu, mode suara, senter, lokasi, putar otomatis, penghemat baterai, kecerahan, volume media, volume dering, volume aksesibilitas, media, dan baterai.
