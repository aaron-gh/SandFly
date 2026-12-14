## Terjemahan {#translation}

SandFly dapat menerjemahkan frasa terakhir yang diucapkannya dan teks di dalam kolom teks. Dengan terjemahan otomatis, SandFly juga menerjemahkan semua ucapan dan notifikasi dalam bahasa lain. Terjemahan dibuat di ponsel, atau oleh layanan terjemahan atau layanan AI yang Anda pilih. Setelannya berada di **Terjemahan**.

### Menerjemahkan frasa terakhir yang diucapkan {#translation-last-phrase}

**Terjemahkan frasa terakhir yang diucapkan** menerjemahkan apa yang terakhir diucapkan SandFly lalu membacakan terjemahannya. Jika fokus berada di kolom teks, perintah ini menerjemahkan isi kolom teks tersebut, kecuali pada kolom sandi.

Perintah ini ada di kategori **Membaca** di **Perintah** dan tidak memiliki gerakan secara default. Tetapkan perintah ini ke gerakan atau tombol di sana. Lihat [](#commands).

1. Pindahkan fokus ke suatu item, atau biarkan SandFly membacakan sesuatu.
2. Jalankan **Terjemahkan frasa terakhir yang diucapkan**.

SandFly membacakan terjemahannya. Jika teks sudah berada dalam bahasa target, SandFly mengucapkan "Sudah dalam bahasa" diikuti nama bahasanya. Jika tidak ada yang bisa diterjemahkan, SandFly mengucapkan "Tidak ada yang perlu diterjemahkan". Dengan **On-device (ML Kit)** dan **Deteksi bahasa**, teks yang hurufnya berasal dari dua aksara, seperti teks bahasa Inggris dengan perannya diucapkan dalam bahasa Arab, diterjemahkan dari bahasa aksara yang memiliki sebagian besar hurufnya.

Jika Anda menjalankan perintah ini lagi tepat setelahnya, SandFly menerjemahkan kembali teks asli yang sama, bukan hasil terjemahannya, sehingga perubahan bahasa yang Anda lakukan di antaranya langsung berlaku. Suatu terjemahan disimpan hingga teks atau setelan berubah, sehingga menjalankan perintah lagi tidak mengirim teks ulang ke layanan.

Hasil terjemahan ditambahkan ke riwayat ucapan, sehingga perintah untuk mengulang, mengeja, dan menyalin frasa terakhir yang diucapkan dapat bekerja padanya. Teks yang lebih dari 5.000 karakter akan dipotong.

### Menerjemahkan teks yang Anda tulis {#translation-text-field}

**Terjemahkan kolom teks** mengganti teks di kolom teks yang difokuskan dengan terjemahannya, yang dibuat oleh layanan terjemahan. Jika ada teks yang dipilih, hanya pilihan itu yang diterjemahkan. Perintah ini tidak tersedia di kolom sandi.

Perintah ini ada di kategori **Pengeditan teks** di **Perintah** dan tidak memiliki gerakan secara default.

1. Tulis teks di kolom teks. Untuk menerjemahkan sebagian, pilih bagian itu.
2. Jalankan **Terjemahkan kolom teks**.
3. Pilih bahasa dari daftar. Bahasa yang pernah dipilih ditampilkan lebih dulu.

SandFly membacakan terjemahannya. Untuk mengembalikan teks seperti semula, jalankan perintah itu lagi sebelum Anda mengubah teks atau memilih bagian mana pun darinya.

Agar selalu memakai bahasa yang sama, pilih bahasa itu di **Terjemahan** > **Terjemahkan kolom teks ke**. Default-nya adalah **Tanyakan setiap kali**. Bahasa teks dideteksi; **Terjemahkan dari** dan **Terjemahkan ke** tidak berlaku.

Teks yang lebih dari 5.000 karakter tidak diterjemahkan; pilih sebagian saja. Jika teks berubah saat sedang diterjemahkan, teks itu tidak diganti.

### Memilih layanan terjemahan {#translation-service}

1. Buka **Terjemahan** > **Layanan terjemahan**.
2. Pilih mesin penerjemah.

Daftar ini berisi, sesuai urutan berikut:

- **On-device (ML Kit)**: menerjemahkan di ponsel menggunakan bahasa yang telah diunduh. Default di ponsel. Tidak tersedia di jam tangan. Lihat [](#translation-on-device).
- Model yang hanya menerjemahkan, seperti **Hy-MT3 1.8B**, beserta ukuran dan memori yang dibutuhkan. Lihat [](#translation-on-device-model).
- Model AI di perangkat yang sudah diunduh, seperti **Gemma 4 E2B**. Lihat [](#translation-on-device-model).
- **Sama dengan Layanan AI**: yang digunakan oleh **Layanan AI**, yaitu model AI di perangkat saat **Gunakan AI di perangkat** aktif, atau jika tidak, layanan AI yang sedang digunakan, seperti SandFly Pro, Gemini, atau Claude. Default di jam tangan. Lihat [](#descriptions-ai-services).
- Layanan AI yang sudah disiapkan, seperti **Gemini** atau **Claude**. Setelah memilih layanan, pilih modelnya: **Model di setelan** _layanan_, model dari daftar layanan itu, atau **Masukkan nama model**. SandFly Pro tidak memiliki pilihan model. Layanan ini tetap menerjemahkan saat **Gunakan AI di perangkat** aktif.
- **Google Cloud Translation**, **DeepL**, dan **Microsoft Translator**: memerlukan kunci API Anda sendiri dari masing-masing layanan.
- **LibreTranslate**: memerlukan alamat server LibreTranslate, seperti `https://libretranslate.com` atau server Anda sendiri, serta kunci API jika server membutuhkannya.

**Layanan terjemahan** menampilkan mesin penerjemah yang dipilih, beserta model layanan AI jika layanan AI dipilih. Saat Anda memilih layanan yang memerlukan kunci API atau alamat, SandFly langsung memintanya. Setelan layanan tersebut kemudian muncul dalam kategorinya sendiri di layar **Terjemahan**, misalnya **Setelan DeepL**:

- Item kunci API, seperti **Kunci API DeepL**: tempel kunci lalu pilih **Simpan**. Untuk menghapusnya, kosongkan kolom lalu pilih **Simpan**.
- **Alamat**, untuk LibreTranslate: alamat server. Harus diawali dengan `https://`.
- **Wilayah**, untuk Microsoft Translator: region Azure dari resource Translator Anda, seperti `westeurope`. Biarkan kosong untuk resource global (**Global**).

Layanan yang belum siap menampilkan "belum disiapkan" setelah namanya. Layanan AI yang tidak lagi disiapkan menampilkan "belum disiapkan", dan layanan di **Layanan AI** yang digunakan. Teks yang Anda terjemahkan akan dikirim ke layanan tersebut, kecuali saat menggunakan **On-device (ML Kit)**, model di perangkat, atau **Sama dengan Layanan AI** dengan AI di perangkat aktif. Kunci API tetap tersimpan di ponsel: setelan yang diekspor tidak menyertakannya.

### Model AI di perangkat untuk terjemahan {#translation-on-device-model}

Model yang dipilih di **Layanan terjemahan** menerjemahkan di ponsel, baik saat **Gunakan AI di perangkat** aktif maupun nonaktif, dan tidak memerlukan model AI di perangkat lainnya. Model ini tidak digunakan untuk **Deskripsikan gambar** atau permintaan lain, kecuali jika model ini juga merupakan model AI di perangkat.

Model AI di perangkat yang sudah diunduh ditampilkan dalam daftar. Unduh model tersebut di **Layanan AI** > **AI di perangkat**. Lihat [](#descriptions-on-device-download). Jika model yang dipilih dihapus, **Layanan terjemahan** menjadi **Sama dengan Layanan AI**.

**Hy-MT3 1.8B** (1,8 GB, eksperimental) adalah model terjemahan dari Tencent untuk sekitar 100 bahasa. Model ini memerlukan memori sekitar 4 GB, dan ditampilkan dalam daftar jika memori ponsel mencukupi atau model sudah diunduh. Jika Anda memilihnya dan model belum diunduh, SandFly mengunduhnya; jika Anda memakai data seluler, SandFly bertanya terlebih dahulu. **Layanan terjemahan** menampilkan progres unduhan, dan terjemahan menggunakan **Sama dengan Layanan AI** hingga unduhan selesai. Hapus model ini di **Layanan AI** > **AI di perangkat** > **Kelola model**.

**Hy-MT3 1.8B** hanya diberi tahu bahasa target. Jika **Terjemahkan dari** disetel ke **Deteksi bahasa** dan **Terjemahkan teks dalam bahasa target ke** disetel ke suatu bahasa, SandFly mengenali bahasa teks di ponsel, seperti pada **On-device (ML Kit)**, lalu menerjemahkan teks yang sudah dalam bahasa target ke bahasa tersebut. Teks yang lebih dari 1.500 karakter dipotong menjadi 1.500 karakter pertamanya.

Hanya satu model AI di perangkat yang dimuat dalam satu waktu. Jika model untuk terjemahan berbeda dari model AI di perangkat, terjemahan akan mengeluarkan model AI di perangkat dari memori dan memuat model untuk terjemahan, dan permintaan berikutnya untuk model AI di perangkat, seperti **Deskripsikan gambar**, akan mengeluarkannya lagi. Model yang dimuat tetap berada di memori sesuai setelan **Biarkan model pengenalan tetap dimuat**. Lihat [](#descriptions-model-settings).

### Memilih model AI di perangkat untuk terjemahan {#translation-on-device-model}

Saat **Layanan terjemahan** adalah **Layanan AI** dan **Gunakan AI di perangkat** aktif, terjemahan dibuat oleh model AI di perangkat. **Model di perangkat untuk terjemahan**, di bawah **Layanan AI untuk terjemahan**, menentukan modelnya:

1. Buka **Terjemahan** > **Model di perangkat untuk terjemahan**.
2. Pilih **Sama dengan AI di perangkat** (default), yang menggunakan model di **Layanan AI** > **AI di perangkat** > **Model**, atau model yang sudah diunduh.

Daftar ini hanya menampilkan model yang sudah diunduh. Unduh model di **Layanan AI** > **AI di perangkat**. Lihat [](#descriptions-on-device-download). Jika model yang dipilih dihapus, terjemahan kembali menggunakan model AI di perangkat.

Hanya satu model AI di perangkat yang dimuat pada satu waktu. Jika model untuk terjemahan berbeda dengan model AI di perangkat, terjemahan akan melepas model AI di perangkat dari memori dan memuat model untuk terjemahan, dan permintaan berikutnya untuk model AI di perangkat, seperti **Deskripsikan gambar**, akan melepasnya lagi. Model yang sedang dimuat tetap berada di memori sesuai setelan **Biarkan model pengenalan tetap dimuat**. Lihat [](#descriptions-model-settings).

### Memilih bahasa {#translation-languages}

- **Terjemahkan dari**: **Deteksi bahasa** (default) atau bahasa tertentu.
- **Terjemahkan ke**: **Bahasa perangkat** (default) atau bahasa tertentu.
- **Terjemahkan teks dalam bahasa target ke**: bahasa kedua untuk teks yang sudah dalam bahasa target, atau **Jangan terjemahkan** (default). Misalnya, penutur bahasa Inggris yang membaca bahasa Jerman dan Inggris dapat memilih bahasa Jerman di sini. Hanya ditampilkan saat **Terjemahkan dari** disetel ke **Deteksi bahasa**.
- **Tukar bahasa**: menukar bahasa pada **Terjemahkan dari** dan **Terjemahkan ke**, lalu SandFly menyebutkan pasangan bahasa yang baru. Hanya ditampilkan saat **Terjemahkan dari** disetel ke bahasa tertentu.

Dengan **On-device (ML Kit)**, daftar hanya menampilkan bahasa yang didukung oleh terjemahan di perangkat. Deteksi bahasa berjalan di ponsel. Pada kali pertama, SandFly mungkin mengucapkan "Deteksi bahasa sedang diunduh. Coba lagi sebentar lagi."

### Bahasa di perangkat {#translation-on-device}

Jika **On-device (ML Kit)** dipilih sebagai layanan terjemahan atau layanan terjemahan otomatis, kategori **Setelan On-device (ML Kit)** memiliki item berikut:

- **Bahasa di perangkat**: menampilkan daftar bahasa dan bahasa mana yang sudah diunduh. Pilih bahasa yang belum diunduh untuk mengunduhnya (sekitar 30 MB), atau pilih bahasa yang sudah diunduh untuk menghapusnya.
- **Unduh semua bahasa**: mengunduh setiap bahasa yang belum diunduh satu per satu, setelah menampilkan dialog berisi jumlah dan ukurannya. Selama pengunduhan, item ini menampilkan jumlah yang sudah selesai, dan SandFly mengumumkan setiap seperempat progres selama layar **Terjemahan** terbuka. Pengunduhan tetap berlanjut setelah Anda meninggalkan layar. Pilih item ini lagi untuk menghentikannya.
- **Unduh bahasa hanya melalui Wi-Fi** (nonaktif secara default): bahasa hanya diunduh saat terhubung ke Wi-Fi.

Bahasa yang belum diunduh akan diunduh saat pertama kali diperlukan, bersama bahasa Inggris. Bahasa Inggris menjadi perantara untuk menerjemahkan pasangan bahasa lain. SandFly menyebutkan bahasa yang sedang diunduh.

### Terjemahan otomatis {#translation-automatic}

Kategori **Terjemahan otomatis** memiliki setelan berikut:

- **Terjemahan otomatis** (nonaktif secara default): ucapan dalam bahasa selain **Terjemahkan ke** diterjemahkan sebelum SandFly membacakannya, termasuk notifikasi.
- **Terjemahkan notifikasi** (nonaktif secara default): hanya menerjemahkan notifikasi saat **Terjemahan otomatis** nonaktif.
- **Layanan terjemahan otomatis**: **On-device (ML Kit)**, **Google Cloud Translation**, **DeepL**, **Microsoft Translator**, atau **LibreTranslate**. Model dan layanan AI tidak ditawarkan. Default-nya adalah layanan terjemahan yang dipilih, atau **On-device (ML Kit)** jika layanan terjemahan adalah model atau layanan AI.
- **Bahasa yang tidak diterjemahkan**: bahasa yang dibacakan SandFly apa adanya, seperti bahasa yang Anda pahami. Kosong secara default.

Dua setelan terakhir tersedia saat **Terjemahan otomatis** atau **Terjemahkan notifikasi** aktif.

Untuk mengaktifkan dan menonaktifkan terjemahan otomatis tanpa membuka setelan, gunakan kontrol pembacaan **Terjemahan otomatis**. Kontrol ini nonaktif secara default. Aktifkan di **Kontrol pembacaan**. Lihat [](#commands).

#### Cara kerja terjemahan otomatis {#translation-automatic-details}

SandFly mengenali bahasa setiap ucapan di ponsel. Teks berikut dibacakan apa adanya dan tidak dikirim ke layanan: teks dalam bahasa target, teks dalam salah satu **Bahasa yang tidak diterjemahkan**, dan, saat **Terjemahkan dari** disetel ke bahasa tertentu, teks dalam bahasa lain mana pun. Teks kurang dari tiga huruf tidak diperiksa.

Suara dan getaran untuk sebuah ucapan langsung diputar, lalu kata-katanya menyusul setelah terjemahan siap. Terjemahan yang memakan waktu lebih dari 3 detik atau gagal akan digantikan oleh teks asli. SandFly menyimpan terjemahan terbaru sehingga kembali ke item sebelumnya tidak menerjemahkannya ulang.

Dengan **On-device (ML Kit)**, bahasa yang belum diunduh mulai diunduh begitu SandFly yakin akan bahasanya. Selama diunduh, ucapan dibacakan tanpa diterjemahkan. Setelah selesai diunduh, SandFly membacakan ulang item tempat Anda berada dalam bentuk terjemahan, kecuali Anda sudah berpindah. Notifikasi menunggu pengunduhan hingga 30 detik.

Notifikasi diterjemahkan sebelum masuk antrean, sehingga urutannya tetap terjaga. Notifikasi yang dibacakan dengan profil suara tetap memakai suara profil tersebut. Notifikasi pribadi tidak diterjemahkan, sehingga teksnya tidak pernah dikirim ke layanan mana pun. Lihat [](#notifications).

### Cara terjemahan dibacakan {#translation-speech}

Kategori **Ucapan** memiliki setelan berikut:

- **Gunakan suara untuk bahasa target** (aktif secara default): hasil terjemahan ditandai dengan bahasanya, sehingga SandFly mengganti suara seperti pada teks lain dalam bahasa tersebut sesuai setelan bahasa di **Ucapan**. Lihat [](#speech).
- **Ucapkan bahasa asli** (nonaktif secara default): SandFly menyebutkan bahasa teks asli sebelum terjemahannya, misalnya "Dari Jerman:".
- **Salin terjemahan ke papan klip** (nonaktif secara default): setiap hasil terjemahan disalin ke papan klip.

### Pesan error terjemahan {#translation-errors}

Jika terjemahan gagal, SandFly menjelaskan alasannya, misalnya:

- Kunci API atau alamat LibreTranslate belum diisi: "Masukkan kunci API DeepL di setelan Terjemahan."
- Layanan tidak menerima kunci API, atau batas penggunaannya telah tercapai.
- Layanan tidak dapat dihubungi.
- Layanan tidak mendukung bahasa tersebut.
- "Bahasa tidak terdeteksi".
- Bahasa untuk terjemahan di perangkat masih diunduh, atau tidak dapat diunduh.

Untuk kegagalan lainnya, SandFly memberi tahu bahwa layanan tidak dapat menerjemahkan teks, disertai pesan dari layanan tersebut.
