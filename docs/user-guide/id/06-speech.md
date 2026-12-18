## Ucapan {#speech}

Layar **Ucapan** di setelan SandFly mengatur mesin ucapan, suara, kecepatan, tinggi nada, dan volume, profil suara, bahasa, pengucapan, serta hal yang menghentikan ucapan. Layar ini memiliki grup **Suara**, **Bahasa**, **Pengucapan**, **Menghentikan ucapan**, dan **Aplikasi lain**.

Tempat diputarnya ucapan, volume pemutarannya, pengecilan volume audio, dan **Audio latensi rendah** berada di layar **Output audio**. Lihat [](#sound). Apa yang diucapkan SandFly tentang setiap item, seperti petunjuk penggunaan, tanda baca, dan emoji, berada di layar **Panjang respons**. Lihat [](#verbosity).

### Memilih mesin ucapan {#speech-engine}

SandFly menggunakan setelan mesin ucapannya sendiri, terpisah dari mesin default Android.

1. Buka **Ucapan** > **Mesin text-to-speech**.
2. Pilih mesin yang terinstal, atau **Default sistem** untuk menggunakan mesin yang disetel di Android.

**Bahasa** dan **Suara**, di bawah **Mesin text-to-speech**, menyetel bahasa dan suara **Default SandFly**:

- **Bahasa**: **Default**, atau salah satu bahasa dari mesin tersebut.
- **Suara**: **Default**, atau salah satu suara dari mesin dalam bahasa yang dipilih. Memilih suara saat **Bahasa** disetel ke **Default** juga menyetel **Bahasa** ke bahasa suara tersebut.

Kedua daftar menampilkan "Memuat" selama SandFly memulai mesin untuk mencantumkan bahasa dan suaranya. Memilih mesin lain menyetel keduanya ke **Default**. Jika keduanya disetel ke **Default**, SandFly berbicara dalam bahasa yang disetel untuk mesin di Android, atau jika tidak ada, dalam bahasa sistem. Teks dalam bahasa lain tetap beralih bahasa, dan bahasa yang memiliki suara di **Suara menurut bahasa** menggunakan suara tersebut. Lihat [](#speech-voices-by-language).

**Ucapan** > **Setelan text-to-speech sistem** membuka setelan text-to-speech Android, tempat Anda dapat menginstal suara dan menyetel mesin default sistem. Opsi ini tidak ditampilkan di TV.

Kontrol pembacaan **Mesin ucapan** beralih di antara mesin yang terinstal saat Anda menggeser ke atas atau ke bawah. Kontrol ini mengubah mesin **Default SandFly** serta menyetel **Bahasa** dan **Suara** ke **Default**, sehingga tidak tersedia saat profil suara sedang digunakan. Kontrol ini tidak ada di kontrol pembacaan secara default. Untuk menambahkannya, buka **Kontrol pembacaan**. Lihat [](#commands).

Beberapa mesin memutar audionya sendiri, seperti mesin yang meneruskan teks ke mesin lain. SandFly mendeteksinya dan memutar ucapannya dengan cara biasa, bukan melalui **Audio latensi rendah**. Auto TTS, Smart TTS, dan Easy Voice selalu berbicara dengan cara biasa.

### Mengubah kecepatan bicara, tinggi nada, dan volume {#speech-rate}

Penggeser di grup **Suara** mengatur ucapan **Default SandFly**. Penggeser ini hanya tersedia saat SandFly aktif.

- **Kecepatan bicara**: dari 10% hingga 600%. Nilai default adalah 100%.
- **Tinggi nada ucapan**: dari 20% hingga 200%. Nilai default adalah 100%.
- **Volume ucapan**: dari 1 hingga 100. Nilai default adalah 100.

**Besar perubahan kecepatan bicara**, di bawah **Kecepatan bicara**, mengatur seberapa besar kecepatan berubah setiap kali Anda mengubahnya dengan penggeser **Kecepatan bicara** di layar ini dan di profil suara, kontrol pembacaan **Kecepatan bicara**, serta perintah kecepatan bicara. **10% dari kecepatan**, yang merupakan default, mengubah kecepatan yang sedang digunakan sebesar sepersepuluhnya. **1%**, **2%**, **5%**, **10%**, dan **20%** berpindah ke kelipatan berikutnya dari langkah tersebut, misalnya dari 133% ke 135% dengan **5%**.

**Penguat kecepatan bicara**, di bawah **Besar perubahan kecepatan bicara**, membuat ucapan 1,25 hingga 6 kali lebih cepat dari kecepatan bicara, dengan tinggi nada yang sama. Nilai default adalah **Nonaktif**. Dengan **Output audio** > **Audio latensi rendah** aktif, SandFly mempercepat audio mesin saat memutarnya, paling cepat 6 kali kecepatan mesin. Ucapan yang diputar dengan cara biasa, seperti selama panggilan, saat mikrofon sedang digunakan, atau saat **Audio latensi rendah** nonaktif, dikirim ke mesin dengan kecepatan bicara dikali penguat, hingga kecepatan tertinggi mesin: 400% untuk mesin ucapan Google dan 600% untuk mesin lainnya.

Pada Android 11 dan versi lebih baru, saat mesin **Default SandFly** adalah mesin ucapan Google, **Pertahankan model suara Google yang lebih baru** meminta Google menyintesis ucapan dengan kecepatan hingga dua kali kecepatan normal dan dengan tinggi nada normal. SandFly menerapkan kecepatan dan tinggi nada yang dipilih saat pemutaran. Tombol beralih ini nonaktif secara default, sehingga Google menerima kecepatan dan tinggi nada yang dipilih secara langsung. Jika tombol beralih ini aktif, SandFly memutar ucapan Google meskipun **Audio latensi rendah** nonaktif.

**Reset setelan ucapan**, di bawah **Volume ucapan**, mengatur kecepatan bicara, tinggi nada, dan volume ke 100%, menonaktifkan **Penguat kecepatan bicara**, dan mengatur suara yang digunakan ke **Default SandFly**, setelah konfirmasi. Ini tidak mengubah profil suara, suara menurut bahasa, atau mesin, bahasa, dan suara ucapan.

Saat profil suara sedang digunakan, item **Profil suara** menampilkan "Digunakan:" diikuti nama profil, dan penggeser ini tidak mengubah suara profil tersebut. Dalam keadaan ini, mengubah kecepatan atau tinggi nada melalui perintah atau kontrol pembacaan akan mengubah profil yang sedang digunakan. Lihat [](#speech-voice-profiles).

Anda juga dapat mengubah ucapan tanpa membuka setelan:

- Kontrol pembacaan **Kecepatan bicara**, yang ada di kontrol pembacaan secara default: geser ke atas atau ke bawah untuk mengubah kecepatan.
- Perintah **Tambah kecepatan bicara**, **Kurangi kecepatan bicara**, **Naikkan tinggi nada ucapan**, dan **Turunkan tinggi nada ucapan**, untuk gerakan, pintasan keyboard, dan menu.
- Perintah **Naikkan volume ucapan**, **Turunkan volume ucapan**, dan **Setel ulang kecepatan bicara dan tinggi nada**, di grup perintah **Ucapan**, yang memiliki pintasan keyboard default. Lihat [](#appendix-keyboard-shortcuts).

Untuk memilih apakah ucapan diputar dengan volume aksesibilitas, media, dering, atau panggilan, lihat [](#sound-speech-volume). Untuk mengubah volume ucapan dengan tombol volume, lihat [](#buttons-speech-volume).

### Ucapan sebelum pembukaan kunci pertama {#speech-before-first-unlock}

Setelah perangkat dinyalakan, hingga Anda membuka kuncinya untuk pertama kali, Android hanya menjalankan mesin ucapan yang mendukung direct boot, seperti mesin bawaan perangkat. Jika **Mesin text-to-speech** bukan salah satunya, SandFly menggunakan mesin terinstal lainnya hingga pembukaan kunci pertama.

**Ucapan** > **Sebelum pembukaan kunci pertama** menyetel ucapan yang digunakan hingga pembukaan kunci pertama:

- **Mesin text-to-speech**: salah satu mesin yang dapat berjalan sebelum pembukaan kunci pertama.
- **Kecepatan bicara**: dari 10% hingga 600%.
- **Tinggi nada ucapan**: dari 20% hingga 200%.
- **Volume ucapan**: dari 1% hingga 100%.

Setiap setelan diawali dengan **Sama seperti** dan nama setelan di layar **Ucapan**, seperti **Sama seperti Kecepatan bicara**. Itu adalah nilai default, dan menggunakan setelan di layar **Ucapan** atau setelan profil suara yang sedang digunakan. Pilihan lainnya berlaku menggantikan setelan profil suara yang sedang digunakan. Efek ucapan sama seperti setelah pembukaan kunci pertama.

Saat Anda membuka kunci perangkat, SandFly beralih ke mesin, kecepatan, tinggi nada, dan volume yang biasa. Perintah dan kontrol pembacaan kecepatan bicara dan tinggi nada mengubah setelan yang biasa, bukan setelan ini.

### Mengulangi frasa terakhir lebih lambat {#speech-repeat-slower}

Perintah **Ulangi frasa yang terakhir diucapkan lebih lambat**, di grup perintah **Membaca**, mengucapkan kembali frasa terakhir satu kali lebih lambat dengan suara yang sama. Kecepatan bicara tidak berubah, sehingga item berikutnya tetap diucapkan dengan kecepatan biasa.

**Ucapan** > **Ulangi lebih lambat sebesar** menentukan seberapa banyak lebih lambat: 5%, 10%, 15%, 20%, 25%, 30%, 40%, atau 50%. Nilai default adalah 15%.

Untuk menggunakan perintah ini, tetapkan ke gerakan atau pintasan keyboard, atau tambahkan ke menu. Lihat [](#commands).

### Kecepatan bicara saat mengeja {#speech-spelling-rate}

**Ucapan** > **Kecepatan bicara saat mengeja**, di grup **Suara**, menyetel kecepatan **Eja frasa yang terakhir diucapkan** dan **Eja kolom sandi**, sebagai persentase dari kecepatan bicara: 25%, 50%, 60%, 70%, 80%, 90%, 100%, 125%, 150%, atau 200%. Nilai default adalah 100%. Membaca per karakter tidak berubah.

### Profil suara {#speech-voice-profiles}

Profil suara adalah sekumpulan setelan ucapan yang dapat langsung Anda aktifkan sekaligus: mesin ucapan, bahasa, suara, volume, kecepatan, tinggi nada, efek ucapan, dan **Kirim teks panjang per kalimat**. Misalnya, satu profil dapat menggunakan mesin lain untuk membaca teks panjang sementara **Default SandFly** tetap cepat.

**Default SandFly** selalu ada dalam daftar. Profil ini menggunakan setelan di layar **Ucapan**. Saat profil suara digunakan, semua ucapan menggunakan mesin dan suara profil tersebut, sehingga SandFly tidak mengganti bahasa atau dialek, kecuali untuk bahasa yang memiliki suaranya sendiri di **Suara menurut bahasa**. Lihat [](#speech-voices-by-language).

Profil suara juga digunakan untuk emoji, angka, dan bahasa: lihat [](#speech-emoji), [](#speech-numbers), dan [](#speech-voices-by-language).

#### Menambahkan profil suara {#speech-add-voice-profile}

1. Buka **Ucapan** > **Profil suara**.
2. Pilih **Tambahkan profil suara**.
3. Masukkan nama, atau biarkan kosong untuk menggunakan nama yang disarankan, seperti "Profil suara 1". Pilih **Oke**.

SandFly membuka setelan profil baru tersebut. Profil baru dimulai dengan volume ucapan, kecepatan, tinggi nada, efek ucapan, dan **Kirim teks panjang per kalimat** milik **Default SandFly**, serta dengan bahasa dan suaranya jika profil menggunakan mesin yang sama.

#### Setelan profil suara {#speech-voice-profile-settings}

Untuk mengubah profil, buka **Ucapan** > **Profil suara** dan pilih profilnya.

- **Nama**: mengganti nama profil.
- **Mesin text-to-speech**: mesin untuk profil tersebut. Mesin yang tidak lagi terinstal akan ditampilkan dengan keterangan "tidak terinstal".
- **Bahasa** dan **Suara**: sama seperti di layar **Ucapan**, khusus untuk profil ini.
- **Volume ucapan**, **Kecepatan bicara**, **Penguat kecepatan bicara**, dan **Tinggi nada ucapan**: sama seperti di layar **Ucapan**, khusus untuk profil ini.
- **Putar sampel**: mengucapkan kalimat contoh dengan mesin, suara, volume, kecepatan, tinggi nada, dan efek ucapan yang diatur di sini, dalam bahasa profil jika SandFly memiliki kalimat tersebut dalam bahasa itu. "Sampel tidak diputar" berarti mesin tidak dapat dimulai atau mengembalikan error.
- **Efek ucapan**: efek ucapan untuk profil ini. Lihat [](#voice-effects). Tidak tersedia di jam tangan.
- **Kirim teks panjang per kalimat**: sama seperti di layar **Ucapan**, khusus untuk profil ini. Lihat [](#speech-pronunciation).
- **Pertahankan model suara Google yang lebih baru**: sama seperti di layar **Ucapan**, khusus untuk profil ini. Ditampilkan saat mesin profil adalah mesin ucapan Google, pada Android 11 dan versi lebih baru. Nonaktif secara default.
- **Biarkan mesin ucapan tetap berjalan**: menjaga mesin profil ini tetap berjalan saat mesin lain digunakan dan layar menyala, sehingga saat beralih ke profil ini tidak perlu menunggu mesin dimulai. Setiap mesin yang dibiarkan berjalan menggunakan prosesnya sendiri. Nonaktif secara default.
- **Pindahkan ke atas** dan **Pindahkan ke bawah**: hanya di jam tangan. Di ponsel, Anda memindahkan profil langsung di daftarnya.
- **Hapus profil suara**: menghapus profil setelah Anda mengonfirmasi.

#### Beralih profil suara {#speech-switch-voice-profile}

- **Ucapan** > **Profil suara** > **Profil suara yang digunakan**: pilih **Default SandFly** atau sebuah profil.
- Kontrol pembacaan **Profil suara**: geser ke atas atau ke bawah untuk berpindah antara **Default SandFly** dan profil lainnya, sesuai urutan di layar **Profil suara**. Kontrol ini tidak ada di kontrol pembacaan secara default. Untuk menambahkannya, buka **Kontrol pembacaan**.
- Perintah **Pilih profil suara**, **Profil suara berikutnya**, dan **Profil suara sebelumnya**, di grup perintah **Ucapan**.
- Setelah Anda memiliki profil, grup perintah **Profil suara** memiliki perintah **Gunakan profil suara** untuk **Default SandFly** dan untuk setiap profil, yang dapat digunakan pada gerakan, pintasan keyboard, dan menu.

Anda juga dapat menambahkan item **Profil suara** ke menu SandFly. Lihat [](#commands).

#### Mengurutkan, mengganti nama, dan menghapus profil suara {#speech-manage-voice-profiles}

Di layar **Profil suara**:

- Untuk memindahkan profil, sentuh lama profil lalu seret ke atas atau ke bawah, atau gunakan tindakan **Pindahkan ke atas** dan **Pindahkan ke bawah**. SandFly mengumumkan di atas atau di bawah profil mana posisi barunya.
- Untuk mengganti nama atau menghapus profil, gunakan tindakan **Ganti nama** dan **Hapus**, atau sentuh lama profil untuk membuka menu yang berisi tindakan tersebut.

**Biarkan mesin ucapan profil suara sebelumnya tetap berjalan**, di layar **Profil suara**, menjaga mesin dari profil yang digunakan sebelum profil saat ini tetap berjalan saat layar menyala, sehingga beralih kembali tidak perlu menunggu mesin dimulai. Setelan ini nonaktif secara default.

### Suara dan kecepatan emoji {#speech-emoji}

Dua setelan di grup **Suara** mengubah cara emoji terdengar:

- **Suara emoji**: **Sama dengan ucapan** (default), atau profil suara tertentu untuk mengucapkan emoji.
- **Kecepatan bicara emoji**: kecepatan pengucapan emoji sebagai persentase dari kecepatan bicara, dari 50% hingga 300%. Nilai default adalah 100%.

Keduanya berlaku baik saat mesin ucapan membaca emoji secara langsung maupun saat SandFly menggantinya dengan namanya. Apakah emoji dibaca dan bagaimana caranya diatur di **Panjang respons** > **Emoji**. Lihat [](#verbosity-emoji).

### Suara angka {#speech-numbers}

**Ucapan** > **Suara angka** menetapkan profil suara untuk angka yang ditulis dengan digit Barat, seperti "2", "2:30", "1,000.5", "10-20", atau "2 PM", di dalam teks yang diucapkan dengan suara lain, seperti teks bahasa Bengali atau Hindi yang memiliki suaranya sendiri di **Suara menurut bahasa**. **Sama dengan ucapan**, default, mengucapkan angka dengan suara teks di sekitarnya.

Jika profil suara dipilih, setiap angka dalam teks yang diucapkan dengan suara lain diucapkan sebagai ujaran terpisah dengan suara profil tersebut. Angka dalam teks yang diucapkan dengan suara profil tersebut tetap berada di dalam teks. Sebuah angka mencakup tanda baca di antara digitnya (`:` `.` `,` `-` `/`), tanda `+` sebelumnya, tanda `%` sesudahnya, serta AM atau PM sesudahnya. Digit yang merupakan bagian dari sebuah kata, seperti "mp3", bukan angka. Lihat [](#speech-voices-by-language).

### Suara respons perintah dan pengeditan teks {#speech-command-feedback}

**Ucapan** > **Suara untuk respons perintah dan pengeditan teks** menyetel suara yang mengucapkan hasil sebuah perintah atau pengeditan teks. Ini mencakup jawaban perintah, seperti waktu dan tanggal, tingkat baterai, status dan judul jendela, serta hasil salin, potong, dan tempel. Ini tidak mencakup perintah suara, pertanyaan dan jawaban AI, atau ucapan makro. **Suara SandFly**, default, mengucapkannya seperti biasa. Profil suara mengucapkannya dengan suara profil itu. Lihat [](#speech-voice-profiles).

Ucapan yang nonaktif atau dibisukan, filter ucapan dan penulisan ulang oleh skrip, kamus pengucapan, serta riwayat ucapan berlaku seperti pada ucapan lainnya, sehingga **Ulangi frasa yang terakhir diucapkan** juga mengulangi teks ini. Sentuhan, gerakan, atau tombol yang menghentikan ucapan SandFly juga menghentikan suara ini, dan hanya apa yang diucapkannya. Selama profil itu membacakan notifikasi, suara SandFly sendiri yang mengucapkan teksnya, agar notifikasi tidak terpotong. Perintah yang menyalin, menempel, atau memilih teks tidak menghentikan notifikasi yang sedang dibacakan profil suara, tidak seperti gerakan dan pintasan lainnya, sehingga notifikasi terus dibacakan.

**Bacakan respons perintah bersamaan dengan ucapan SandFly** tersedia saat profil suara dipilih. Jika nonaktif, respons menunggu di antrean ucapan SandFly. Jika aktif, respons langsung diucapkan, bersamaan dengan apa yang sedang diucapkan SandFly. Nonaktif secara default.

**Antrekan respons perintah** menentukan apa yang terjadi jika Anda menjalankan perintah saat jawaban perintah sebelumnya masih diucapkan, seperti waktu dan tanggal, lalu tingkat baterai. Jika aktif, yang merupakan default, jawaban baru menunggu jawaban sebelumnya. Jika nonaktif, jawaban baru menggantikan jawaban sebelumnya, sehingga Anda langsung mendengar jawaban terbaru. Hanya jawaban perintah yang digantikan: ucapan dan notifikasi di sekitarnya tetap berlanjut. Setelan ini berlaku untuk suara SandFly dan profil suara, juga saat **Bacakan respons perintah bersamaan dengan ucapan SandFly** aktif, ketika jawaban baru menghentikan jawaban sebelumnya di profil itu tanpa memotong ucapan SandFly. Ini termasuk jawaban baru yang diucapkan dengan suara SandFly, seperti saat profil membacakan notifikasi. Notifikasi memiliki setelannya sendiri, **Notifikasi** > **Saat notifikasi lain dibaca**.

Jika mesin profil suara tidak mulai dalam 2 detik, suara SandFly sendiri yang mengucapkan teksnya. Jika **Bacakan respons perintah bersamaan dengan ucapan SandFly** aktif, teksnya dilewati.

### Suara pop-up {#speech-popups}

**Ucapan** > **Suara untuk pop-up** menyetel suara yang mengucapkan pop-up, pesan singkat yang ditampilkan Android dan aplikasi di atas layar selama beberapa detik, seperti "Tekan kembali sekali lagi untuk keluar". **Suara SandFly**, default, mengucapkannya seperti biasa. Profil suara mengucapkannya dengan suara profil itu. Lihat [](#speech-voice-profiles).

Setelan ini bekerja seperti **Suara untuk respons perintah dan pengeditan teks**: ucapan yang nonaktif atau dibisukan, filter ucapan, kamus, dan riwayat ucapan berlaku, sentuhan atau gerakan yang menghentikan ucapan SandFly juga menghentikan suara ini, dan notifikasi yang dibacakan dengan profil yang sama tetap berlanjut.

**Bacakan pop-up bersamaan dengan ucapan SandFly** tersedia saat profil suara dipilih. Jika nonaktif, pop-up menunggu di antrean ucapan SandFly, setelah apa yang sedang diucapkan SandFly dan apa yang mengantre sebelumnya, dan apa yang datang setelahnya menunggu pop-up selesai. Jika aktif, pop-up tetap menunggu gilirannya di antrean, tetapi suaranya mengucapkannya bersamaan dengan apa yang datang setelahnya, yang tidak menunggunya. Nonaktif secara default.

**Antrekan pop-up** menentukan apa yang terjadi jika pop-up muncul saat pop-up lain sedang diucapkan. Jika aktif, yang merupakan default, pop-up baru menunggu pop-up sebelumnya. Jika nonaktif, pop-up baru menggantikan pop-up sebelumnya. Jika **Bacakan pop-up bersamaan dengan ucapan SandFly** aktif, suara itu berhenti mengucapkan pop-up lama, juga saat suara SandFly yang mengucapkan pop-up baru. Hanya pop-up yang digantikan.

### Suara gema keyboard {#speech-keyboard-echo}

**Ucapan** > **Suara untuk gema keyboard** menyetel suara yang mengucapkan apa yang Anda ketik dan hapus dengan keyboard di layar, keyboard fisik, keyboard braille, dan keyboard tulisan tangan, serta dengan penampil braille. **Suara SandFly**, default, mengucapkannya seperti biasa. Profil suara mengucapkannya dengan suara profil itu. Lihat [](#speech-voice-profiles). Apa yang diucapkan saat Anda mengetik diatur di **Mengetik** > **Gema keyboard**. Lihat [](#typing-keyboard-echo).

Tombol berikutnya menyela suara ini. Selama profil itu membacakan notifikasi, suara SandFly sendiri yang mengucapkan teksnya.

### Efek ucapan {#voice-effects}

**Ucapan** > **Efek ucapan** menyetel equalizer 11 pita dan efek kompresi untuk **Default SandFly**. **Efek ucapan** di layar profil suara menyetelnya untuk profil tersebut. Profil baru dimulai dengan efek ucapan milik **Default SandFly**, termasuk efek terpisah untuk setiap output dan perangkat Bluetooth. Efek ucapan tidak tersedia di jam tangan.

Layar **Efek ucapan** berisi:

- **Gunakan efek ucapan**: mengaktifkan atau menonaktifkan equalizer dan efek tanpa mengubahnya. Aktif secara default.
- **Output**: **Semua output**, **Speaker ponsel**, **Headphone berkabel**, **Bluetooth**, lalu setiap perangkat Bluetooth menurut namanya: perangkat yang sedang terhubung dan perangkat yang efeknya disimpan. Setelan di bawahnya adalah setelan untuk output atau perangkat yang dipilih. Output dan perangkat tempat ucapan sedang diputar ditandai "sedang digunakan". Layar dibuka dengan perangkat atau output yang sedang digunakan jika memiliki efek terpisah, dan jika tidak, dengan **Semua output**.
- **Efek terpisah untuk output ini**: ditampilkan untuk setiap pilihan kecuali **Semua output**. Jika aktif, output atau perangkat menggunakan preset, efek, dan pita sendiri, yang awalnya sama dengan yang digunakan sebelumnya. Jika nonaktif, output menggunakan setelan **Semua output**, dan perangkat Bluetooth menggunakan setelan **Bluetooth**. Setelannya sendiri tetap disimpan. Nonaktif secara default.
- **Preset**: **Datar**, **Kejernihan**, **Penguat bass**, **Kurangi bass**, **Penguat treble**, **Kurangi treble**, **Hangat**, **Kurangi kekasaran**, **Kurangi desis**, **Speaker kecil**, atau **Bass dalam**, diikuti preset tersimpan Anda. Preset menyetel pita dan efek. Pita dimulai dalam posisi datar dan efek dalam keadaan nonaktif. Mengubah satu pita atau satu efek akan menyetel **Preset** ke **Kustom**.
- **Simpan sebagai preset**: menyimpan pita dan efek sebagai preset dengan nama tertentu. Preset tersimpan ditampilkan untuk **Default SandFly** dan untuk setiap profil suara. Anda dapat menyimpan hingga 50 preset.
- **Preset tersimpan**: mengganti nama atau menghapus preset tersimpan. Menghapus preset tidak mengubah efek ucapan yang disetel ke preset tersebut.
- **Kompresi bass**, **Kompresi vokal**, dan **Kompresi treble**: **Nonaktif**, **Rendah**, **Sedang**, atau **Tinggi**. Masing-masing mengompresi ucapan dalam rentangnya, di bawah 200 Hz, 200 Hz hingga 4 kHz, atau di atas 4 kHz, dan menaikkan levelnya, sehingga bagian yang pelan dalam rentang tersebut menjadi lebih keras. **Bass dalam** menggunakan **Kompresi bass** pada **Sedang**.
- **Equalizer**: penggeser untuk setiap pita: 64 Hz, 125 Hz, 250 Hz, 500 Hz, 1 kHz, 2 kHz, 3 kHz, 4 kHz, 6 kHz, 8 kHz, dan 16 kHz, masing-masing dari -12 dB hingga +12 dB.

Saat sebuah pita dinaikkan atau suatu efek aktif, pembatas mencegah suara pecah (clipping).

**Speaker ponsel** mencakup speaker telinga. **Headphone berkabel** mencakup headphone dan headset USB. **Bluetooth** mencakup speaker Bluetooth dan alat bantu dengar. Perangkat Bluetooth dibedakan menurut namanya, sehingga dua perangkat dengan nama yang sama berbagi efek yang sama, dan perangkat yang diganti namanya dimulai tanpa efeknya sendiri. Perangkat dicantumkan selama terhubung, dan tetap dicantumkan setelah **Efek terpisah untuk output ini** pernah diaktifkan untuknya. Efek disimpan untuk paling banyak 50 perangkat per suara. Jika lebih dari itu, perangkat yang efeknya paling lama tidak diubah akan dihapus, dimulai dari perangkat tanpa efek terpisah. Output lain, seperti HDMI dan transmisi, menggunakan efek **Semua output**. SandFly memeriksa output saat sebuah output disambungkan atau dilepas, dan paling sering setiap 2 detik saat ucapan dimulai. Setelah perubahan di pengalih output Android, ucapan pertama mungkin masih memakai efek output sebelumnya.

Efek ucapan berlaku pada ucapan yang diputar SandFly melalui **Output audio** > **Audio latensi rendah**. Jika **Audio latensi rendah** nonaktif, efek ucapan berlaku sebagai efek audio di Android 9 dan lebih baru pada perangkat yang mendukungnya. Jika tidak, item **Efek ucapan** akan menampilkan "Memerlukan Output audio > Audio latensi rendah". Mesin yang meneruskan teks ke mesin lain hanya menerapkan efek ini jika juga meneruskan sesi audionya. Lihat [](#sound).

Kontrol pembacaan: **Efek ucapan** mengaktifkan atau menonaktifkan efek ucapan dari suara yang sedang digunakan, dan setiap pita equalizer memiliki kontrol pembacaannya sendiri, seperti **Equalizer 1 kHz**. Geser ke atas atau ke bawah untuk mengubah pita sebesar 1 dB. Kontrol pembacaan pita mengubah pita perangkat Bluetooth atau output yang sedang digunakan jika memiliki efek terpisah, dan jika tidak, pita **Semua output**. Kontrol ini tidak ada di kontrol pembacaan secara default. Untuk menambahkannya, buka **Kontrol pembacaan**. Perintah **Gunakan efek ucapan**, di grup perintah **Ucapan**, mengaktifkan atau menonaktifkan efek ucapan.

### Bahasa {#speech-languages}

Saat aplikasi menandai teks dengan bahasa lain, SandFly mengganti suara ke bahasa tersebut. Grup **Bahasa** mengatur caranya:

- **Ganti bahasa secara otomatis**: beralih ke suara bahasa lain untuk teks dalam bahasa tersebut. Aktif secara default.
- **Ganti dialek secara otomatis**: beralih ke ragam regional lain dari bahasa suara tersebut, seperti bahasa Inggris Britania untuk teks yang ditandai sebagai bahasa Inggris Britania saat suara menggunakan bahasa Inggris AS. Aktif secara default.
- **Suara menurut bahasa**: bahasa-bahasa yang Anda baca, masing-masing dengan suara tertentu. Lihat [](#speech-voices-by-language).
- **Kenali bahasa dari kata**: membedakan bahasa yang ditulis dalam aksara yang sama berdasarkan kata-katanya, untuk teks yang tidak ditandai aplikasi. Nonaktif secara default.

Jika pergantian dinonaktifkan, SandFly membaca teks dengan suara yang sedang digunakan tanpa jeda di sekitarnya.

SandFly mencari suara mesin untuk setiap bahasa di latar belakang, dan menyimpan hasilnya untuk saat SandFly dimulai berikutnya, sampai mesin ucapan diperbarui. Saat mesin dimulai, SandFly mencari suara untuk bahasa di **Suara menurut bahasa**, bahasa perangkat, dan bahasa keyboard yang diaktifkan, serta memeriksa ulang suara yang tersimpan. Untuk bahasa lain, suaranya dicari saat teks dalam bahasa tersebut dibaca pertama kali. Sampai suara ditemukan, yang dapat memakan waktu beberapa detik, dan untuk bahasa yang tidak memiliki suara di mesin, teks dibaca dengan suara yang sedang digunakan.

Dengan **Ganti bahasa secara otomatis** aktif, SandFly juga mendeteksi bahasa teks yang tidak ditandai aplikasi berdasarkan aksaranya, seperti huruf Arab atau Yunani dalam teks bahasa Inggris, serta berdasarkan huruf yang hanya digunakan oleh salah satu bahasa Anda. Di aplikasi yang disetel ke bahasa aplikasinya sendiri, teks yang tidak ditandai aplikasi dibaca dalam bahasa aplikasi tersebut, kecuali jika bahasa lain terdeteksi di dalamnya. Jika aplikasi menandai teks sebagai bahasa yang tidak ditulis dengan aksara teks tersebut, seperti teks Sirilik yang ditandai sebagai bahasa Inggris, SandFly mendeteksi bahasanya seperti pada teks tanpa tanda. Teks dalam aksara yang tidak digunakan oleh bahasa Anda mana pun dibaca dalam bahasa yang hurufnya digunakan, seperti bahasa Ukraina untuk aksara Sirilik dengan є, ї, atau ґ, dan jika tidak, dalam bahasa yang paling sering ditulis dengan aksara tersebut, seperti bahasa Rusia untuk aksara Sirilik. **Kenali bahasa dari kata** menggunakan pengenalan bahasa di perangkat untuk potongan teks yang berisi sedikitnya 12 huruf. Jika kata-kata dalam potongan seperti itu tidak dikenali sebagai salah satu bahasa Anda, potongan tersebut dibaca dalam salah satu bahasa Anda yang huruf khasnya digunakan di dalamnya, jika hanya ada satu bahasa seperti itu.

Perintah **Ganti bahasa secara otomatis** dan **Kenali bahasa dari kata**, di grup perintah **Ucapan**, mengaktifkan atau menonaktifkan setelan ini.

#### Suara menurut bahasa {#speech-voices-by-language}

**Ucapan** > **Suara menurut bahasa** mencantumkan bahasa yang Anda tambahkan. Setiap bahasa diucapkan dengan **Default SandFly**, menggunakan suara dari mesin untuk bahasa tersebut, atau dengan profil suara tertentu. Gunakan profil suara jika mesin default memiliki suara untuk bahasa itu yang tidak ingin Anda pakai.

Untuk menambahkan bahasa:

1. Buka **Ucapan** > **Suara menurut bahasa**.
2. Pilih **Tambahkan bahasa**. SandFly mencantumkan bahasa dari semua mesin yang terinstal.
3. Pilih bahasanya. SandFly menambahkannya dengan **Default SandFly**.
4. Untuk menggunakan profil suara, pilih bahasa tersebut dalam daftar, lalu pilih profilnya.

Untuk menghapus bahasa, pilih bahasa tersebut lalu pilih **Hapus bahasa**.

Jika dua atau lebih bahasa yang tercantum, atau satu bahasa yang tercantum dan bahasa suara utama, menggunakan aksara yang sama, seperti bahasa Inggris dan bahasa Prancis dalam aksara Latin, layar ini menampilkan daftar untuk aksara tersebut, seperti **Aksara Latin**. Daftar ini menentukan bahasa untuk teks dalam aksara tersebut jika tidak ada hal lain yang mengenalinya.

#### Mengubah bahasa lisan {#speech-spoken-language}

Kontrol pembacaan **Bahasa lisan** dan perintah **Ubah bahasa lisan** mengubah bahasa ucapan default SandFly. Saat profil suara sedang digunakan, profil tersebut yang menentukan bahasa, dan kontrol pembacaan ini tidak memiliki nilai. Bahasa yang diinstal di mesin saat SandFly berjalan baru ditawarkan pada penggunaan kedua kontrol pembacaan atau perintah tersebut, satu menit atau lebih setelah bahasa itu diinstal. Kontrol pembacaan ini tidak ada di kontrol pembacaan secara default.

### Pengucapan {#speech-pronunciation}

Grup **Pengucapan** berisi:

- **Gunakan perubahan tinggi nada**: mengucapkan teks yang dihapus dengan nada lebih rendah, bukan mengucapkan "dihapus" setelahnya. Aktif secara default.
- **Ucapkan huruf secara fonetik saat meninjau**: untuk huruf yang Anda telusuri atau pilih per karakter, dan teks yang dieja.
- **Ucapkan huruf secara fonetik saat mengetik**: untuk tombol keyboard dan huruf yang Anda ketik atau hapus.
- **Kirim teks panjang per kalimat**: untuk mesin ucapan yang lambat berhenti, seperti Gryphon, agar geseran langsung menghentikan pembacaan teks panjang. Banyak mesin memberi jeda lebih lama di antara kalimat yang dikirim terpisah, jadi biarkan nonaktif jika mesin Anda berhenti dengan cepat. Nonaktif secara default.
- **Baca pemisah baris sebagai spasi**: membaca teks tanpa jeda pada pergantian baris. Nonaktif secara default.
- **Gunakan kamus ucapan**, **Kamus ucapan**, dan **Kamus simbol**: lihat [](#speech-dictionary).

Kedua setelan huruf fonetik masing-masing memiliki empat pilihan:

- **Nonaktif**: hanya mengucapkan hurufnya.
- **Setelah huruf, dengan jeda, seperti "h, hotel"**: default. Saat Anda berpindah per karakter, katanya diucapkan setelah jeda singkat. Jika Anda berpindah lagi sebelum jeda selesai, kata itu dilewati.
- **Setelah huruf, tanpa jeda, seperti "h hotel"**.
- **Sebagai pengganti huruf, seperti "hotel"**.

Kata fonetik menggunakan bahasa yang dipilih dengan pengalih bahasa, atau bahasa sistem jika tidak ada. Huruf yang tidak memiliki kata fonetik dalam bahasa tersebut mendapatkan kata fonetik dalam bahasa tempat huruf itu diucapkan, seperti bahasa Jepang untuk kana. Tidak semua bahasa memiliki kata fonetik.

### Kamus ucapan {#speech-dictionary}

**Ucapan** > **Kamus ucapan** mengubah cara teks diucapkan pada semua ucapan, seperti suatu kata diucapkan sebagai kata lain, atau suatu simbol diucapkan sebagai spasi. Entri diterapkan secara berurutan, masing-masing terhadap teks hasil entri sebelumnya. Entri juga berlaku di layar setelan SandFly, kecuali di layar kamus ucapan, kamus simbol, dan kamus braille beserta dialognya, yang tetap dibaca sebagaimana tertulis.

Untuk menambahkan entri:

1. Buka **Ucapan** > **Kamus ucapan**.
2. Pilih **Tambahkan pengganti**.
3. Di **Teks**, masukkan teks yang ingin dicari. Di **Ucapkan sebagai**, masukkan teks penggantinya. Kosongkan **Ucapkan sebagai** untuk menghilangkan teks tersebut dari ucapan.
4. Untuk menggunakan entri di satu aplikasi saja, pilih **Semua aplikasi** di bawah **Aplikasi**, lalu pilih aplikasinya.
5. Di **Mesin text-to-speech**, pilih **Semua mesin**, atau mesin yang dituju entri tersebut.
6. Pilih **Hanya kata utuh** (aktif secara default) agar hanya cocok dengan kata utuh, dan **Ekspresi reguler** untuk mencocokkan ekspresi reguler. Lihat [](#speech-regular-expressions).
7. Pilih **Oke**.

Layar ini mencantumkan **Semua aplikasi**, lalu setiap aplikasi yang memiliki entri, menurut nama, beserta jumlah entrinya. Pilih salah satunya untuk membuka entri aplikasi itu. **Tambahkan pengganti** di layar tersebut menambahkan entri untuk aplikasi itu, atau untuk **Semua aplikasi**.

Pilih sebuah entri untuk **Edit**, **Pilih aplikasi**, dan **Hapus**. **Pilih aplikasi** membatasi entri hanya untuk satu aplikasi, atau **Semua aplikasi**. Entri untuk satu aplikasi berlaku saat jendela aplikasi tersebut adalah jendela terakhir yang ditampilkan. Entri diterapkan sesuai urutan penambahannya, apa pun aplikasinya.

Entri untuk satu mesin text-to-speech hanya berlaku untuk teks yang diucapkan oleh mesin tersebut: sebagai mesin SandFly, sebagai mesin pengganti yang digunakan SandFly saat sebuah mesin gagal, atau sebagai mesin profil suara yang mengucapkannya, seperti profil yang dipilih di **Suara untuk respons perintah dan pengeditan teks**, **Suara emoji**, atau **Suara menurut bahasa**. Untuk mesin tersebut, entri ini menggantikan entri untuk **Semua mesin** yang mencari teks yang sama. Entri untuk satu mesin diterapkan setelah entri untuk semua mesin.

**Impor dari file** dan **Ekspor ke file** memuat dan menyimpan entri sebagai file, beserta aplikasi dan mesin text-to-speech setiap entri. Lihat [](#api-item-files).

Untuk mengucapkan teks tanpa entri kamus, misalnya untuk mendengar cara mesin ucapan melafalkan sebuah kata, nonaktifkan **Ucapan** > **Gunakan kamus ucapan**. Entri tetap disimpan. Perintah **Aktifkan atau nonaktifkan kamus ucapan**, di kategori **Ucapan**, mengaktifkan atau menonaktifkan setelan ini dan mengucapkan "Kamus ucapan aktif" atau "Kamus ucapan nonaktif". Kamus simbol tetap berlaku selama kamus ucapan nonaktif.

Kamus braille, untuk penampil braille, ada di setelan braille. Lihat [](#braille).

#### Ekspresi reguler {#speech-regular-expressions}

Dengan **Ekspresi reguler** aktif, teks yang dicari di kamus ucapan dan kamus braille adalah ekspresi reguler, begitu juga teks item pada langkah dan pengujian makro yang mengaktifkan **Ekspresi reguler**. SandFly menggunakan ekspresi reguler Java, seperti aplikasi Android lainnya.

| Ekspresi | Cocok dengan |
| --- | --- |
| `.` | Satu karakter apa saja. |
| `*` | Karakter atau grup sebelumnya, berapa kali pun atau tidak sama sekali. |
| `+` | Karakter atau grup sebelumnya, satu kali atau lebih. |
| `?` | Karakter atau grup sebelumnya, satu kali atau tidak sama sekali. |
| `{2,4}` | Karakter atau grup sebelumnya, 2 hingga 4 kali. |
| `[abc]` | Salah satu karakter di dalam kurung siku. `[a-z]` adalah rentang. |
| `[^abc]` | Satu karakter yang tidak ada di dalam kurung siku. |
| `\d` | Satu angka. |
| `\s` | Spasi, tab, atau pemisah baris. |
| `\w` | Huruf, angka, atau garis bawah, dalam bahasa apa pun. |
| `\b` | Awal atau akhir kata. |
| `^` dan `$` | Awal dan akhir teks. |
| `(` dan `)` | Grup: `(ha)+` cocok dengan "ha", "haha", dan "hahaha". |

Garis vertikal cocok dengan apa yang ada di salah satu sisinya: `kucing|anjing` cocok dengan "kucing" atau "anjing", dan `(Kirim|OK)` dengan salah satu kata tersebut di dalam ekspresi yang lebih panjang. Untuk mencocokkan salah satu karakter `.*+?^$|()[]{}\` itu sendiri, beri garis miring terbalik di depannya: `\.` cocok dengan titik dan `\?` dengan tanda tanya.

Di kamus ucapan dan kamus braille, ekspresi reguler hanya mencocokkan huruf sesuai huruf besar/kecil yang Anda ketik. Untuk mengabaikan huruf besar/kecil, awali dengan `(?i)`: `(?i)wifi` cocok dengan "wifi", "WiFi", dan "WIFI", juga dalam alfabet lain. Entri tanpa **Ekspresi reguler** selalu mengabaikan huruf besar/kecil. Makro selalu mengabaikan huruf besar/kecil.

**Hanya kata utuh** tidak berlaku untuk ekspresi reguler. Sebagai gantinya, letakkan `\b` di awal dan akhir: `\bjam\b` cocok dengan "jam", tetapi tidak dengan "jamur".

Di **Ucapkan sebagai**, `$1` adalah teks yang dicocokkan oleh grup pertama, `$2` oleh grup kedua, dan `$0` seluruh teks yang cocok. Untuk mengucapkan tanda dolar, ketik `\$`. Untuk garis miring terbalik, ketik `\\`. Entri yang penggantinya menyebut grup yang tidak ada dalam ekspresinya tidak mengubah apa pun.

Contoh untuk kamus ucapan:

- `(?i)\bwi-?fi\b`, diucapkan sebagai `Wi-Fi`: "wifi", "WiFi", dan "wi-fi" semuanya diucapkan dengan cara yang sama.
- `(\d+)%`, diucapkan sebagai `$1 persen`: "50%" diucapkan "50 persen".
- `(\d+):(\d\d)`, diucapkan sebagai `$1 jam $2`: "10:30" diucapkan "10 jam 30".
- `!{2,}`, diucapkan sebagai `!`: "!!!" diucapkan sebagai satu tanda seru.
- `\b\d{6,}\b`, diucapkan sebagai `nomor`: angka dengan 6 digit atau lebih diucapkan "nomor".

Dalam makro, **Ketuk item** dengan teks item `^(Kirim|Simpan)$` dan **Ekspresi reguler** aktif akan mengetuk item yang seluruh teksnya adalah "Kirim" atau "Simpan", dengan huruf besar/kecil apa pun.

Entri kamus mengubah setiap kecocokan di dalam teks. Teks yang lebih panjang dari 5.000 karakter, seperti seluruh halaman yang dibaca sekaligus, tidak ditelusuri dengan ekspresi reguler. Makro menelusuri 1.000 karakter pertama dari setiap teks. SandFly menolak ekspresi yang mengulang grup yang di dalamnya terdapat pengulangan atau garis vertikal, seperti `(a+)+`, di entri kamus, file yang diimpor, dan makro.

#### Kamus simbol {#speech-symbol-dictionary}

**Ucapan** > **Kamus simbol** mengganti simbol dan rangkaian simbol dalam ucapan serta di penampil braille. Entri mencocokkan teks persisnya di mana saja, termasuk tanda titik langsung setelah kata, dan tidak memiliki opsi kata utuh atau ekspresi reguler. Entri diterapkan secara berurutan, setelah kamus ucapan atau kamus braille. Anda dapat menambahkan hingga 500 entri.

Pilih **Tambahkan pengganti**, masukkan **Simbol** dan teks pada **Ganti dengan**, pilih **Aplikasi** jika entri hanya untuk satu aplikasi, lalu pilih **Oke**. Entri dicantumkan menurut aplikasi dan memiliki opsi **Edit**, **Pilih aplikasi**, **Hapus**, **Impor dari file**, dan **Ekspor ke file** yang sama dengan kamus ucapan.

Dalam ucapan, entri untuk tanda baca yang tidak dibacakan oleh mesin ucapan, seperti titik atau koma, tidak berlaku jika **Panjang respons** > **Ucapkan tanda baca dan simbol** mengecualikan tanda baca tersebut. Jika disetel ke **Tidak ada**, tidak ada entri untuk satu simbol tunggal yang berlaku dalam teks, kecuali jika **Ucapkan simbol yang mengubah makna** mempertahankan simbol tersebut. Lihat [](#verbosity-text).

### Menjeda dan melanjutkan ucapan {#speech-pause}

Perintah **Jeda atau lanjutkan ucapan** menjeda ucapan dan melanjutkannya kembali. Secara default, perintah ini menggunakan ketukan dua jari. Lihat [](#appendix-gestures).

Saat ucapan dilanjutkan:

- Dengan **Output audio** > **Audio latensi rendah** aktif, ucapan berhenti di tengah kata dan berlanjut dari titik yang sama. SandFly menyimpan hingga 10 detik ucapan yang dijeda.
- Jika **Audio latensi rendah** nonaktif, pada mesin yang melaporkan posisi kata, ucapan berlanjut dari kata tempat ucapan berhenti.
- Pada mesin yang tidak melaporkan posisi kata, seperti RHVoice dan Gryphon, SandFly memperkirakan sejauh mana mesin telah membaca berdasarkan kecepatan bicara item sebelumnya, lalu melanjutkan dari awal kalimat atau frasa tersebut. Ucapan bisa mengulang beberapa kata, tetapi tidak ada yang terlewat.

SandFly tidak memutar ulang suara dan getaran item saat ucapan dilanjutkan.

Perintah **Aktifkan atau nonaktifkan ucapan** menonaktifkan dan mengaktifkan semua ucapan.

Pada keyboard fisik, menekan Ctrl saja akan menjeda ucapan. Aplikasi tidak menerima Ctrl yang ditekan sendiri, kecuali aplikasi di **Pintasan keyboard** > **Ctrl di aplikasi**. Lihat [](#keyboards-ctrl-in-apps).

### Menghentikan ucapan {#speech-stop}

Grup **Menghentikan ucapan** mengatur hal yang menghentikan ucapan:

- **Hentikan ucapan saat menyentuh layar**: aktif secara default. Jika nonaktif, gerakan yang menjalankan perintah akan menghentikan ucapan, kecuali perintah yang menyesuaikan ucapan atau audio. Ketuk dua kali menghentikan ucapan saat ketukan kedua menyentuh layar. Lihat [](#touch-speech).
- **Hentikan ucapan saat mengetik**: kapan karakter yang diketik pada keyboard fisik menghentikan ucapan. **Selalu** (default), **Di kolom teks**, atau **Pada gema keyboard**, yaitu hanya saat gema keyboard mengucapkan karakter tersebut atau kata yang diakhirinya. Tidak tersedia di jam tangan.
- **Hentikan ucapan saat menekan Enter**: menekan Enter pada keyboard fisik menghentikan ucapan. Aktif secara default. Tidak tersedia di jam tangan.
- **Tutupi sensor jarak untuk menghentikan ucapan**: menutupi sensor jarak akan menghentikan ucapan. Nonaktif secara default. Tidak ditampilkan di TV atau perangkat tanpa sensor jarak.
- **Senyap saat merekam**: saat sebuah aplikasi merekam tanpa headphone terhubung, SandFly hanya berbicara dalam 2 detik setelah sentuhan, gerakan, penekanan tombol, atau input braille, dan diam untuk ucapan lain seperti notifikasi agar tidak ikut terekam. Nonaktif secara default.

Pada keyboard fisik, setiap tombol kecuali tombol pengubah, tombol pengunci (lock), dan tombol volume akan menghentikan ucapan, demikian juga semua pintasan dengan Ctrl, Alt, atau Meta. Karakter yang diketik dan tombol Enter mengikuti setelan di atas. Spasi di luar kolom teks selalu menghentikan ucapan.

Saat aplikasi lain merekam dari mikrofon dan selama panggilan berlangsung, SandFly tetap mengucapkan apa yang Anda minta dengan gerakan atau tombol, seperti waktu, tingkat baterai, atau judul jendela.

Tanpa headphone, SandFly berhenti berbicara saat sebuah aplikasi telah merekam input suara, seperti dikte atau asisten suara, selama setengah detik.

Tanpa headphone, saat sebuah aplikasi mulai merekam ketika Anda menahan tombol dengan ketuk dua kali lalu tahan, seperti tombol pesan suara di WhatsApp, SandFly berhenti berbicara dan tidak mengucapkan apa pun lagi sampai Anda menyentuh layar, membuat gerakan, atau menekan tombol lagi, apa pun setelan **Senyap saat merekam**. Mengangkat jari dari tombol, yang mengunci perekaman di WhatsApp, tidak dihitung.

Layar tidak mati karena waktu tunggu selama SandFly berbicara, dan waktu tunggu layar dimulai lagi saat ucapan selesai. Di layar kunci, hanya ucapan item yang difokuskan dan deskripsi gambar yang membuat layar tetap menyala, sedangkan pembacaan notifikasi tidak pernah. Mematikan layar, dengan tombol daya atau karena waktu tunggu habis, akan menghentikan ucapan.

### Histori ucapan {#speech-history}

Perintah **Histori ucapan**, di grup perintah **Membaca**, membuka daftar 100 teks terakhir yang diucapkan SandFly, dimulai dari yang terbaru.

- Pilih sebuah teks untuk **Salin**, dan untuk **Tampilkan semua** jika teks dipendekkan dalam daftar.
- **Hapus histori**, di bagian akhir daftar, menghapus semua teks, setelah Anda mengonfirmasi jika teksnya lebih dari satu.

Histori hanya disimpan di memori, tidak pernah disimpan ke penyimpanan atau dicatat dalam log, dan dihapus saat SandFly dinonaktifkan. Histori tidak menyertakan ucapan saat kolom sandi sedang difokuskan atau ucapan saat daftar histori sedang terbuka. Setiap teks disimpan hingga 2.000 karakter.

Untuk menggunakan perintah ini, tetapkan ke gerakan atau pintasan keyboard, atau tambahkan ke menu. Lihat [](#commands).

### Mengizinkan aplikasi lain berbicara {#speech-other-apps}

Aplikasi dan skrip dapat mengirim teks ke SandFly untuk diucapkan menggunakan suara dan setelan SandFly Anda. **Ucapan** > **Izinkan aplikasi lain berbicara** mengatur aplikasi mana saja yang diizinkan:

- **Izinkan aplikasi lain berbicara**: mengaktifkan atau menonaktifkan ucapan dari aplikasi lain. Nonaktif secara default.
- **Putar suara sebelum aplikasi lain berbicara**: memutar suara sebelum setiap teks dari aplikasi lain agar tidak tertukar dengan ucapan SandFly. Nonaktif secara default.
- **Aplikasi**: setiap aplikasi yang pernah terhubung, dengan kotak centang untuk mengizinkannya. Aplikasi yang dapat berbicara saat perangkat terkunci juga memiliki kotak centang dengan namanya diikuti "saat perangkat terkunci". "Belum ada aplikasi yang meminta izin untuk berbicara." berarti daftar masih kosong.

Saat aplikasi pertama kali mencoba berbicara, SandFly menampilkan notifikasi "Izinkan [nama aplikasi] berbicara melalui SandFly?", dengan pilihan **Izinkan** dan **Jangan izinkan**. Tidak ada teks dari aplikasi yang diucapkan hingga Anda mengizinkannya. Tidak ada teks dari aplikasi lain yang diucapkan saat SandFly nonaktif atau dijeda, dan aplikasi lain tidak dapat menghentikan atau mengganti ucapan SandFly.

Keyboard yang sedang digunakan dapat berbicara tanpa harus ada di daftar ini, dan dapat menonaktifkan gema keyboard SandFly untuk pengetikannya sendiri.

Untuk developer, lihat [](#api-speech).

### Perintah ucapan dan kontrol pembacaan {#speech-commands}

Grup perintah **Ucapan**, antara lain, berisi: **Jeda atau lanjutkan ucapan**, **Aktifkan atau nonaktifkan ucapan**, **Tambah kecepatan bicara**, **Kurangi kecepatan bicara**, **Naikkan tinggi nada ucapan**, **Turunkan tinggi nada ucapan**, **Ubah bahasa lisan**, **Ganti bahasa secara otomatis**, **Kenali bahasa dari kata**, **Aktifkan atau nonaktifkan kamus ucapan**, **Ucapan di speaker telinga**, **Pilih profil suara**, **Profil suara berikutnya**, **Profil suara sebelumnya**, **Gunakan efek ucapan**, **Pengecilan volume audio**, **Respons getar**, **Naikkan volume ucapan**, **Turunkan volume ucapan**, **Setel ulang kecepatan bicara dan tinggi nada**, **Aktifkan atau nonaktifkan respons suara (earcon)**, dan **Buka setelan text-to-speech**.

Grup **Membaca** berisi **Ulangi frasa yang terakhir diucapkan**, **Ulangi frasa yang terakhir diucapkan lebih lambat**, **Eja frasa yang terakhir diucapkan**, dan **Histori ucapan**.

Kontrol pembacaan ucapan mencakup **Kecepatan bicara**, **Penguat kecepatan bicara**, **Bahasa lisan**, **Mesin ucapan**, **Profil suara**, **Efek ucapan**, dan pita-pita equalizer. Hanya **Kecepatan bicara** yang ada di kontrol pembacaan secara default. Kontrol pembacaan **Saluran audio SandFly** dan **Perangkat output audio** dijelaskan di [](#sound-reading-controls). Grup **Ucapan** di **Kontrol pembacaan** juga berisi **Ucapkan tanda baca dan simbol**, **Emoji**, dan **Ucapkan pemformatan teks** (lihat [](#verbosity-text)), **Terjemahan otomatis** (lihat [](#translation)), serta **Ucapkan hanya fokus yang dipindahkan pengguna** (lihat [](#verbosity-own-speech)).

Untuk menetapkan perintah ke gerakan dan pintasan keyboard, serta menambahkan kontrol pembacaan, lihat [](#commands).
