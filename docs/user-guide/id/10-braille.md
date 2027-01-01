## Braille {#braille}

SandFly menyediakan tiga fitur braille: keyboard braille di layar untuk mengetik dalam braille enam titik atau delapan titik; perintah braille, yang menjalankan perintah SandFly lewat sel braille yang diketik di layar; dan dukungan penampil braille refreshable yang terhubung melalui Bluetooth atau USB atau disediakan aplikasi lain.

Setelan braille ada di **Braille** pada setelan SandFly. Layar ini berisi:

- **Penampil braille**: lihat [](#braille-displays).
- **Keyboard braille**: lihat [](#braille-keyboard). Jika perangkat tidak dapat melacak lima jari atau lebih secara bersamaan dan tidak ada penampil braille yang terhubung, item ini tidak tersedia, dengan ringkasan "Perangkat Anda tidak mendukung keyboard braille".
- **Catatan braille**: lihat [](#braille-notes).
- **Perintah braille**: lihat [](#braille-commands).
- **Kamus braille** dan **Kamus simbol**: lihat [](#braille-dictionaries).

Gema keyboard untuk keyboard braille dan penampil braille diatur di **Mengetik** > **Gema keyboard**. Lihat [](#typing).

### Keyboard braille {#braille-keyboard}

Keyboard braille adalah metode input bernama **Keyboard braille SandFly**. Keyboard ini memenuhi layar dengan enam atau delapan titik. Anda mengetik sel braille dengan menyentuh titik-titiknya secara bersamaan. Spasi, hapus, perpindahan kursor, dan tindakan lain dilakukan dengan geseran.

#### Menyiapkan keyboard braille {#braille-keyboard-set-up}

1. Buka **Braille** > **Keyboard braille** > **Siapkan keyboard braille**.
2. Di Android 13 dan lebih baru, pilih **Aktifkan**. Di versi sebelumnya, pilih **Setelan**, lalu aktifkan **Keyboard braille SandFly** di setelan keyboard Android.
3. Buka kolom teks. Di keyboard, pilih tombol untuk mengganti keyboard, biasanya di pojok kanan bawah, lalu pilih **Keyboard braille SandFly**.

Setelah keyboard diaktifkan, item pertama berubah menjadi **Cara menggunakan keyboard braille**. Item ini menjelaskan langkah 3.

Perintah **Ganti ke keyboard braille**, di grup **Braille** pada **Perintah**, beralih ke keyboard braille dari keyboard mana pun. Di Android 13 dan lebih baru, perintah ini terlebih dahulu mengaktifkan keyboard braille jika keyboard braille masih nonaktif. Secara default, perintah ini dijalankan dengan ketuk dua kali lalu tahan menggunakan dua jari. Perintah ini memerlukan Android 11 atau lebih baru. Lihat [](#commands).

Saat keyboard pertama kali dibuka, sebuah tutorial akan dimulai. Untuk membuka keyboard tanpa tutorial, pilih **Lewati tutorial** di halaman pertama.

#### Memegang perangkat {#braille-keyboard-hold}

Ada lima cara mengetik, diatur di **Braille** > **Keyboard braille** > **Tata letak**:

- **Sesuaikan dengan cara Anda memegang perangkat**: SandFly menggunakan mode layar membelakangi saat Anda memegang perangkat dengan layar menghadap menjauh dari Anda, dan mode di atas meja saat perangkat diletakkan rata. Ini adalah default di ponsel.
- **Mode layar membelakangi**: pegang perangkat dengan layar menghadap menjauh dari Anda, lalu ketik dengan jari kedua tangan di tepi belakang.
- **Mode di atas meja**: letakkan perangkat rata di atas meja di depan Anda. Ini adalah default di tablet.
- **Mode reglet dan stilus**: pegang perangkat tegak dengan layar menghadap Anda, atau letakkan rata. Titik-titik berada dalam dua kolom di layar: 4, 5, dan 6 di kiri serta 1, 2, dan 3 di kanan, dari atas ke bawah, seperti sel ditulis dengan reglet dan stilus. Dengan braille delapan titik, titik 8 berada di bawah titik 6 dan titik 7 di bawah titik 3.
- **Mode reglet dan stilus terbalik**: seperti mode reglet dan stilus, dengan 1, 2, dan 3 di kiri serta 4, 5, dan 6 di kanan, seperti sel dibaca.

Dalam kedua mode reglet dan stilus, titik tetap di posisi yang tergambar di layar: titik tidak berputar mengikuti perangkat, kalibrasi dan pelacakan titik tidak memindahkannya, dan geseran mengikuti arah yang terlihat di layar. Sel dibangun satu titik demi satu titik, dan keyboard menggunakan gerakan satu tangan; lihat [](#braille-keyboard-type).

SandFly menjaga titik tetap berada di bawah jari Anda bagaimanapun Anda memegang perangkat, baik putar otomatis aktif maupun nonaktif. Lihat [](#braille-keyboard-orientation).

#### Mengetik braille {#braille-keyboard-type}

Sentuh titik-titik dari sebuah sel secara bersamaan, lalu angkat jari Anda. SandFly mengetikkan karakter tersebut dan membacakannya, sesuai setelan di **Mengetik** > **Gema keyboard** > **Keyboard braille**.

Saat **Braille** > **Keyboard braille** > **Sertakan semua titik yang ditekan** aktif, setiap titik yang Anda sentuh menjadi bagian dari sel, meskipun Anda mengangkatnya sebelum menyentuh titik lainnya. Setelan ini aktif secara default.

Saat **Braille** > **Keyboard braille** > **Pisahkan kombinasi titik yang tumpang tindih** aktif, Anda bisa meletakkan sel berikutnya sebelum semua jari sel sebelumnya terangkat: jari yang turun setelah salah satu jari sel terangkat memulai sel berikutnya, dan sel sebelumnya diketik saat jari terakhirnya terangkat. Saat **Sertakan semua titik yang ditekan** aktif, sel berikutnya hanya dimulai oleh jari yang turun di titik bekas jari sel yang sudah terangkat; jari lain tetap menjadi bagian sel. Dua sel yang semua jarinya berada di layar pada saat yang sama digabung menjadi satu sel. Setelan ini aktif secara default.

Saat **Braille** > **Keyboard braille** > **Bentuk sel satu titik demi satu titik** aktif, sentuhan menambahkan titiknya ke sel alih-alih mengetiknya, dan SandFly mengucapkan titik-titiknya, seperti "titik 1 4". Menyentuh titik itu kembali akan membuangnya dari sel. Geser ke kanan, gerakan spasi default, untuk mengetik sel; tanpa titik, gerakan ini mengetik spasi. Geser ke kiri, gerakan hapus default, untuk mengosongkan sel; SandFly mengucapkan "Tidak ada titik". Gerakan lain mengetik sel terlebih dahulu sebelum menjalankan tindakannya. Setelan ini nonaktif secara default. Dengan mode reglet dan stilus, sel selalu dibangun dengan cara ini.

Dengan mode reglet dan stilus, atau **Bentuk sel satu titik demi satu titik** aktif, keyboard menggunakan **Braille** > **Keyboard braille** > **Gerakan satu tangan** sebagai pengganti gerakan lainnya, karena hanya satu tangan yang berada di layar. Awalnya, gerakan ini sama dengan geseran default satu, dua, dan tiga jari. Geseran empat jari ke atas, bawah, kanan, dan kiri beralih ke tabel braille berikutnya, beralih ke mode braille berikutnya, memulai atau menghentikan dikte, dan menelusuri emoji. Tindakan lain dari gerakan dengan titik yang ditahan, seperti berpindah per kata atau baris, memilih, memotong, menyalin, dan menempel, belum ditetapkan. Anda dapat menetapkannya di layar **Gerakan satu tangan**, yang menerima geseran hingga empat jari.

Keyboard braille memiliki gerakan khusus. Berikut gerakan yang paling umum, dengan setelan default:

| Gerakan | Tindakan |
| --- | --- |
| Geser ke kanan | Tambahkan spasi |
| Geser ke kiri | Hapus |
| Geser ke atas | Pindahkan kursor mundur |
| Geser ke bawah | Pindahkan kursor maju |
| Geser ke kanan dengan dua jari | Tambahkan baris baru |
| Geser ke kiri dengan dua jari | Hapus kata |
| Geser ke atas dengan dua jari | Kirim teks |
| Geser ke bawah dengan dua jari | Sembunyikan keyboard |
| Geser ke atas dengan tiga jari | Bantuan dan opsi lainnya |
| Geser ke bawah dengan tiga jari | Beralih ke keyboard berikutnya |
| Geser ke kanan atau ke kiri dengan tiga jari | Beralih ke perincian berikutnya atau sebelumnya |

Ada juga gerakan yang dimulai dengan menahan titik. Misalnya, tahan titik 4, 5, atau 6 lalu geser ke atas atau ke bawah untuk berpindah per baris, kata, atau karakter, serta memilih teks. Tahan titik 4 lalu geser dengan tiga jari untuk memotong, menyalin, menempel, atau memilih semua. Tahan titik 4 lalu geser ke kanan untuk memulai atau menghentikan dikte. Lihat [](#braille-keyboard-dictate). Tahan titik 4, 5, dan 6 lalu geser untuk menjalankan tindakan berikut:

| Gerakan | Tindakan |
| --- | --- |
| Tahan titik 4, 5, dan 6, geser ke atas | Kunci atau buka kunci orientasi |
| Tahan titik 4, 5, dan 6, geser ke bawah | Beralih ke tabel braille berikutnya |
| Tahan titik 4, 5, dan 6, geser ke kanan | Telusuri emoji |
| Tahan titik 4, 5, dan 6, geser ke kiri | Mode braille berikutnya |

Tahan titik 5 dan 6 lalu geser untuk menelusuri saran isi otomatis dari aplikasi, atau saran kata; lihat [](#braille-keyboard-suggestions).

Setiap gerakan dengan titik yang ditahan juga berfungsi dengan titik padanan dari tangan lainnya, seperti titik 1, 2, dan 3 untuk titik 4, 5, dan 6. Geseran tetap dikenali meskipun menyimpang hingga sekitar 35 derajat dari arah horizontal atau vertikal.

Satu sampai tiga titik dihitung sebagai ditahan jika tetap ditekan, tanpa jari yang ditambahkan atau diangkat, selama waktu yang disetel di **Braille** > **Keyboard braille** > **Penundaan tahan titik**, dari 250 ms hingga 1500 ms. Titik yang ditahan bergetar dan tidak mengetik apa pun. Dengan penundaan yang lebih singkat, gerakan dengan titik yang ditahan dimulai lebih cepat, tetapi titik yang Anda tekan lebih lama dari penundaan itu dianggap ditahan, bukan diketik. Nilai default, **Default sistem**, adalah **Penundaan sentuh lama** di setelan aksesibilitas Android.

Geser ke atas dengan tiga jari membuka **Opsi keyboard braille**: **Beralih ke bahasa berikutnya**, **Beralih ke** **Braille** singkat atau tidak singkat, **Perbarui posisi titik**, **Tinjau gerakan**, **Buka tutorial**, dan **Setelan**.

Di kolom tanpa tindakan khusus atau dengan tindakan kirim, seperti kolom pesan di Telegram, WhatsApp, dan Messages, Kirim teks menekan tombol kirim di sebelah kolom. Jika **Biarkan keyboard tetap terbuka setelah mengirim** aktif, keyboard braille tetap terbuka untuk pesan berikutnya. Di kolom lain, atau jika tidak ada tombol kirim, Kirim teks menjalankan tindakan kolom, seperti telusuri atau berikutnya, atau menekan Enter, lalu menyembunyikan keyboard braille agar fokus dapat berpindah.

Jika Anda menggeser ke kontrol lain sebelum keyboard braille terbuka, SandFly mengembalikan fokus ke kolom teks sebelum menjalankan setiap perintah. Dengan begitu, gerakan kursor dan pengeditan tetap berlaku di kolom teks.

#### Mengubah gerakan keyboard braille {#braille-keyboard-gestures}

1. Buka **Braille** > **Keyboard braille** > **Gerakan**.
2. Pilih grup: **Kontrol dasar**, **Pergerakan kursor**, **Pemilihan dan pengeditan teks**, atau **Pemeriksaan tata bahasa**.
3. Pilih tindakan, lalu pilih **Ubah gerakan**, **Reset ke default**, atau **Hapus gerakan**.
4. Untuk **Ubah gerakan**, keyboard braille akan terbuka. Lakukan gerakan baru, lalu ulangi gerakan itu untuk mengonfirmasi. Untuk membatalkan, geser ke bawah dengan dua jari.
5. Sebuah dialog juga menawarkan gerakan yang dicerminkan untuk tindakan tersebut. Pilih **Gunakan gerakan yang dicerminkan** atau **Lewati**.

Geser dari titik, seperti **Geser ke kanan dari titik 4**, adalah geseran satu jari yang dimulai di tempat ketukan mengetik titik itu. Untuk memberikannya ke sebuah tindakan, pilih tindakan tersebut, lalu **Geser dari titik**, lalu arahnya, seperti **Geser ke kanan**, dan titiknya, seperti **Geser ke kanan dari titik 4**. Jika gerakan itu menjalankan tindakan atau perintah lain, SandFly menanyakan apakah akan menggantinya. Geser dari titik tidak memiliki tindakan sampai Anda memberikannya. Geser dari titik yang memiliki tindakan menjalankan tindakan itu, bukan tindakan geseran biasa; geseran biasa tetap memiliki tindakannya dari titik lain. Ini juga berlaku untuk gerakan satu tangan dan di perintah braille.

Jika gerakan baru sudah menjalankan tindakan lain, SandFly mengumumkan nama tindakan tersebut. Ulangi gerakan untuk menggantinya. **Reset semua gerakan** mengembalikan semua tindakan ke gerakan defaultnya, dan menghapus perintah SandFly dari gerakan.

Setiap geseran satu sampai empat jari, geser dari titik, atau geseran satu sampai tiga jari sambil menahan titik dengan tangan lainnya juga dapat menjalankan perintah SandFly apa pun, di keyboard braille dan di perintah braille. Berikan gerakan ke sebuah perintah di salah satu tempat berikut:

- **Braille** > **Keyboard braille** > **Gerakan** > **Perintah SandFly**: pilih **Tambahkan perintah**, pilih perintahnya, lalu lakukan gerakan dua kali. Pilih perintah di daftar untuk mengubah gerakannya, memberinya geser dari titik, mengubah perintahnya, atau menghapusnya.
- **Perintah** > sebuah perintah > **Gerakan braille**: pilih **Tambahkan gerakan braille** lalu lakukan gerakan di perintah braille, yang terbuka untuk itu. Lihat [](#commands).

Gerakan yang diberi perintah tidak lagi menjalankan tindakan keyboard braille yang dimilikinya. Dengan tata letak slate atau **Susun sel satu titik per satu waktu** aktif, gerakan satu tangan memiliki perintahnya sendiri.

#### Memperbarui posisi titik {#braille-keyboard-dot-positions}

SandFly menempatkan titik di tempat jari Anda mendarat saat Anda memperbarui posisi titik. Posisi disimpan untuk setiap tata letak.

- Tahan enam jari di layar (delapan jari untuk braille delapan titik) selama 2 detik.
- Atau pilih **Perbarui posisi titik** di **Opsi keyboard braille**, lalu ikuti langkah untuk masing-masing tangan.
- Saat **Braille** > **Keyboard braille** > **Perbarui posisi titik dengan satu tangan, lalu tangan lainnya** aktif, tahan tiga jari dari satu tangan di layar setidaknya selama 0,4 detik, lalu letakkan tiga jari tangan lainnya dan diamkan keenamnya selama 0,65 detik. Tangan mana pun bisa diletakkan lebih dulu. Untuk braille delapan titik, gunakan empat jari dari masing-masing tangan. Enam jari yang mendarat bersamaan, atau terangkat lebih cepat, akan mengetikkan sebuah sel. Cara ini hanya berfungsi saat **Sertakan semua titik yang ditekan** nonaktif, padahal setelan itu aktif secara default. Setelan **Perbarui posisi titik dengan satu tangan, lalu tangan lainnya** aktif secara default.

Saat **Braille** > **Keyboard braille** > **Perbarui posisi titik saat mengetik** aktif, setiap sel yang Anda ketik menggeser titik sedikit ke arah tempat jari Anda mendarat. Dengan begitu, titik mengikuti tangan Anda yang bergeser saat mengetik. Posisi disimpan dan digunakan pada waktu berikutnya. Setelan ini aktif secara default.

- Sentuhan hanya menggeser titik jika jelas lebih dekat ke titik yang disentuhnya daripada ke titik lain. Jika jari sudah bergeser begitu jauh hingga mengetik titik yang salah, perbarui posisi titik secara manual.
- Titik tidak bergeser keluar layar, tidak saling mendekat melebihi satu lebar titik, dan tidak berpindah ke urutan yang mengubah nomor titiknya.
- Hanya sel yang diketik yang menggeser titik. Gerakan, penahanan jari, dan tutorial tidak menggeser titik.

#### Titik yang mengikuti cara Anda memegang perangkat {#braille-keyboard-orientation}

Selama layar menyala, SandFly terus mencatat cara terakhir Anda mengangkat perangkat, seperti cara kerja putar otomatis.

- Dalam mode layar membelakangi, titik mengikuti cara Anda memegang perangkat.
- Dalam mode di atas meja, saat Anda meletakkan perangkat rata, titik tetap mengikuti arah perangkat saat terakhir diangkat, bahkan jika perangkat diangkat sebelum keyboard dibuka. Jika Anda memutar perangkat di atas meja, titik ikut berputar.
- Di ponsel, titik berputar saat port pengisian daya berpindah ke sisi lain Anda. Setelah seperempat putaran di antaranya, SandFly mengumumkan "Port pengisian daya mengarah ke Anda" atau "Port pengisian daya menjauh dari Anda".
- Di tablet atau ponsel lipat yang dibuka, titik berputar per seperempat putaran, termasuk posisi terbalik.

SandFly mengumumkan posisi port pengisian daya saat mode berubah dan setelah setiap putaran, seperti "Mode di atas meja, port pengisian daya di kiri".

Untuk mempertahankan arah titik seperti sekarang, tahan titik 4, 5, dan 6 lalu geser ke atas. SandFly mengumumkan "Orientasi dikunci". Ulangi gerakan yang sama untuk membuka kunci. Ada kunci terpisah untuk setiap ukuran layar dan mode, sehingga Anda dapat mengunci ponsel lipat dengan satu arah saat dilipat dan arah lain saat dibuka.

Anda juga dapat menyetel kunci di **Braille** > **Keyboard braille** > **Kunci orientasi dalam mode layar membelakangi** dan **Kunci orientasi dalam mode di atas meja**: **Tidak dikunci**, atau sisi port pengisian daya, seperti **Port pengisian daya di sebelah kiri**. Di ponsel, port dapat berada di kiri atau kanan. Di tablet, port juga dapat mengarah ke bawah atau ke atas dalam mode layar membelakangi, serta mengarah ke Anda atau menjauh dari Anda dalam mode di atas meja. Tablet yang orientasi alaminya lanskap mencantumkan rotasi layar sebagai gantinya, seperti **Rotasi layar 90°**. Setelan ini mengubah kunci untuk ukuran layar yang sedang digunakan, terlipat atau terbuka, dan gerakan tahan titik 4, 5, dan 6 lalu geser ke atas mengubah kunci yang sama.

Saat Anda meletakkan ponsel rata setelah memegangnya, SandFly menganggap ponsel tadi menghadap Anda, kecuali Anda mengetik di atasnya dalam mode layar membelakangi. Tablet atau ponsel lipat terbuka yang dipegang potret dianggap menghadap Anda, sedangkan yang dipegang menyamping dianggap menghadap menjauh, seperti saat mengetik dalam mode layar membelakangi. Jika Anda memegang atau menyandarkan tablet menghadap Anda, nonaktifkan **Braille** > **Keyboard braille** > **Layar tablet yang diangkat membelakangi Anda**. Setelah itu, tablet yang diangkat dalam posisi apa pun menggunakan tata letak di atas meja yang menghadap Anda, dengan ibu jari di tepi bawah. Setelan ini aktif secara default, dan juga tersedia sebagai kontrol pembacaan di grup **Tampilan** pada **Kontrol pembacaan**.

Batasan:

- Ponsel yang dibuka dalam posisi rata dan belum diangkat sejak layar menyala akan mengikuti rotasi layar. Jika putar otomatis nonaktif, SandFly menganggap port pengisian daya berada di kiri. Untuk memperbaikinya, putar ponsel di atas meja atau kunci orientasi.
- Ponsel yang diangkat dengan layar membelakangi Anda lalu diletakkan rata tanpa mengetik dianggap menghadap Anda. Untuk memperbaikinya, kunci orientasi.
- Putaran di atas meja memerlukan sensor vektor rotasi game. Perangkat tanpa sensor ini tetap mengikuti cara perangkat diangkat.
- Karena SandFly mencatat cara perangkat dipegang, akselerometer tetap aktif selama layar menyala.

#### Tepi yang diabaikan {#braille-keyboard-ignored-edges}

Agar tangan yang memegang perangkat tidak ikut mengetik, atur lebar untuk setiap tepi keyboard braille di grup **Tepi yang diabaikan** pada **Braille** > **Keyboard braille**: **Tepi atas**, **Tepi bawah**, **Tepi kiri**, dan **Tepi kanan**, dari **Nonaktif** hingga 3 cm. Jari yang turun dalam jarak ini dari tepi diabaikan sampai diangkat, meskipun bergerak ke tengah. Jari ini tidak mengetik titik, tidak membuat gerakan, dan tidak dihitung sebagai jari untuk gerakan, penahanan, atau pembaruan posisi titik. Jari lainnya mengetik seperti biasa. Keempatnya nonaktif secara default.

Tepi dinamai sesuai cara Anda memegang perangkat, sama seperti arah geseran: tepi atas adalah tepi yang dituju oleh geseran ke atas.

- Dalam mode layar membelakangi, tepi kiri berada di sebelah kiri Anda saat memegang perangkat, yaitu sisi kanan layar jika dilihat dari depan.
- Dalam mode di atas meja, tepi bawah adalah tepi yang paling dekat dengan Anda.
- Dalam mode reglet dan stilus, tepinya adalah tepi layar sebagaimana ditampilkan.
- Saat titik ikut berputar bersama perangkat, tepinya juga ikut berputar.

Jika gabungan lebar tepi menutupi seluruh lebar atau tinggi keyboard, lebar tepi tidak diterapkan.

#### Bahasa braille {#braille-keyboard-languages}

- **Bahasa**: tabel braille yang dapat digunakan keyboard dan penampil braille. Pilih **Tambahkan bahasa** untuk menambahkan tabel baru. Braille Jepang memerlukan kamus sekitar 15 MB. SandFly mengunduh kamus ini saat Anda menambahkan bahasa Jepang. **Rumania** adalah braille 6 titik tidak singkat: titik 46 huruf kapital, titik 56 kata kapital, titik 3456 tanda angka, titik 2356 tanda kurung, dan tanda UEB untuk operator. **Braille Komputer 8 titik Bahasa Rumania** menggunakan satu sel 8 titik per karakter. **Indonesia** mengikuti standar braille Indonesia, dengan Tusing sebagai braille singkat: titik 6 huruf kapital, titik 3456 tanda angka, titik 2 pemisah ribuan, dan titik 46 koma desimal. **Afrikaans** mengikuti Unified Braille Code Afrika Selatan: braille tidak singkat adalah UEB tingkat 1, dan braille singkat memiliki singkatan bahasa Afrikaans. **Georgia** adalah braille 6 titik tidak singkat dengan titik 3456 sebagai tanda angka. **Tambahkan bahasa** > **Braille Unicode**, di akhir daftar, berisi **Braille Unicode** dan **Braille Unicode 8 titik**. Kedua tabel ini mengetikkan setiap sel sebagai karakter braille Unicode, seperti ⠞ untuk titik 2, 3, 4, dan 5. Spasi diketik sebagai sel braille kosong U+2800, dan SandFly mengucapkannya "sel braille kosong". Kedua tabel ini hanya untuk mengetik dan tidak tersedia sebagai pilihan **Bahasa pembacaan pilihan** pada penampil braille.
- **Bahasa pengetikan pilihan**: tabel yang digunakan keyboard saat pertama dibuka.
- **Tingkat braille pilihan**: **Braille singkat** atau **Braille tidak singkat**. Nilai default adalah tidak singkat.

Untuk beralih ke bahasa berikutnya saat mengetik, tahan titik 4, 5, dan 6 lalu geser ke bawah. SandFly memulihkan status braille singkat seperti saat terakhir Anda menggunakan bahasa tersebut, lalu mengumumkan bahasa dan tingkatnya. Ucapan beralih ke profil suara pertama Anda dalam bahasa baru. Jika tidak ada profil seperti itu, ucapan kembali ke **Default SandFly**. Braille Unicode tetap menggunakan suara yang sedang dipakai. Lihat [](#speech). Gema keyboard untuk karakter yang Anda ketik dan hapus dibacakan dengan suara bahasa tabel itu, jika bahasa tersebut ada di **Ucapan** > **Suara menurut bahasa** dan **Ganti bahasa secara otomatis** aktif. Lihat [](#speech-voices-by-language).

**Braille** > **Keyboard braille** > **Bahasa** > **Tabel yang diimpor** mencantumkan tabel braille liblouis yang Anda impor dari file, beserta file yang disertakannya. Setiap tabel menjadi bahasa keyboard braille dan penampil braille.

1. Pilih **Impor dari file**.
2. Pilih tabelnya, yaitu file `.ctb`, `.utb`, atau `.tbl`, bersama file `.cti`, `.uti`, dan `.dis` yang disertakan tabel tersebut, kecuali file bawaan liblouis.

SandFly mengompilasi setiap tabel dengan liblouis sebelum mengimpor filenya, dan tidak mengimpor satu pun jika sebuah tabel menyertakan file yang tidak ada atau tidak dapat dikompilasi. Tabel baru yang diimpor ditambahkan ke **Bahasa**. Untuk menambahkan tabel kembali setelah dihapus, pilih **Tambahkan bahasa** > **Tabel yang diimpor**. File baru menggantikan file impor lama yang bernama sama. Ukuran satu file paling besar 4 MB, dan totalnya paling banyak 30 tabel, 200 file, dan 32 MB. Tabel yang dikompilasi liblouis lebih dari 2 menit tidak diimpor. Setelah SandFly dimulai, tabel besar dapat memerlukan satu menit atau lebih untuk dikompilasi saat pertama kali dipakai keyboard braille atau penampil braille. Untuk menghapus tabel atau file, pilih tabel atau file tersebut, lalu pilih **Hapus**.

Tabel diberi nama sesuai baris `#-display-name:`, atau jika tidak ada, sesuai nama file tanpa ekstensi. Tabel dengan `#+dots: 8` menggunakan keyboard delapan titik, tabel dengan `#+contraction: full` atau `#+contraction: partial` diketik sebagai braille singkat, dan tabel dengan `#+language:` mengubah bahasa suara dan keyboard seperti tabel lainnya. Tabel yang diimpor tidak termasuk dalam cadangan setelan.

#### Karakter braille kustom {#braille-keyboard-custom-characters}

**Braille** > **Keyboard braille** > **Karakter braille kustom** mencantumkan karakter atau teks yang Anda ketik dengan sel braille pilihan Anda. Setiap entri berlaku untuk satu tabel braille. Entri ini lebih diutamakan daripada aturan tabel, baik di keyboard braille maupun di penampil braille, untuk pengetikan dan untuk braille yang ditampilkan.

1. Pilih **Tambahkan karakter**.
2. Masukkan **Karakter atau teks**.
3. Masukkan **Titik** untuk setiap sel, dengan antarsel dipisahkan tanda hubung, seperti `2356` atau `456-2356`.
4. Pilih **Tabel braille**.

Entri baru untuk karakter dan tabel yang sama menggantikan entri sebelumnya. Aturan tabel yang mencakup lebih banyak sel, seperti singkatan, dan aturan untuk karakter di dalam angka, tetap dapat diutamakan. **Ekspor ke file** dan **Impor dari file** menyimpan dan membaca daftar sebagai file item. Lihat [](#api-item-files).

#### Menelusuri emoji {#braille-keyboard-emoji}

1. Tahan titik 4, 5, dan 6 lalu geser ke kanan.
2. Ketik kata-kata dari nama emoji dalam braille tidak singkat sesuai bahasa keyboard. SandFly membacakan setiap karakter, lalu emoji pertama yang namanya memuat semua kata tersebut, beserta jumlah kecocokannya. Karakter yang membuat tidak ada emoji cocok akan dibuang.
3. Geser ke bawah atau ke atas untuk emoji berikutnya atau sebelumnya. Geser ke kanan untuk spasi antarkata, dan ke kiri untuk menghapus.
4. Geser ke kanan dengan dua jari untuk menyisipkan emoji. Pencarian tetap terbuka agar Anda dapat mencari emoji lain.

Gerakan lainnya akan menutup pencarian. Nama yang digunakan adalah nama Unicode CLDR dalam bahasa tabel braille, atau dalam bahasa Inggris jika CLDR tidak memilikinya. Varian warna kulit tidak ditawarkan, dan pencarian menemukan paling banyak 100 emoji.

#### Dikte {#braille-keyboard-dictate}

1. Tahan titik 4 lalu geser ke kanan. Bunyi lonceng diputar, dan perekaman dimulai.
2. Bicaralah.
3. Tahan titik 4 lalu geser ke kanan kembali. Bunyi lonceng kedua diputar, dan SandFly mengetik teksnya di posisi kursor, setelah braille yang sudah diketik.

Keyboard braille tetap terbuka. Dikte memakai setelan di **Mengetik** > **Dikte**; lihat [](#typing-dictate). Untuk mengubah gerakannya, buka **Braille** > **Keyboard braille** > **Gerakan** > **Kontrol dasar** > **Dikte**.

#### Saran isi otomatis {#braille-keyboard-suggestions}

Beberapa aplikasi menampilkan saran untuk teks yang Anda ketik, seperti kontak yang disaring sesuai nama yang diketik di kolom penerima Messages, daftar pilihan sebuah kolom, atau saran isi otomatis dan datalist di halaman web. Karena keyboard braille menutupi saran, keyboard braille menyediakan gerakan berikut:

| Gerakan | Tindakan |
| --- | --- |
| Tahan titik 5 dan 6, geser ke bawah | Saran isi otomatis berikutnya |
| Tahan titik 5 dan 6, geser ke atas | Saran isi otomatis sebelumnya |
| Tahan titik 5 dan 6, geser ke kanan | Pilih saran isi otomatis |

Gerakan berikutnya dan sebelumnya membacakan sarannya. Di saran pertama atau terakhir, SandFly membacakan saran itu kembali. **Pilih saran isi otomatis** mengetikkan braille yang sudah diketik ke kolom, mengetuk saran yang Anda tuju, atau saran pertama, lalu membacakannya. Jika tidak ada saran, SandFly mengucapkan "Tidak ada saran isi otomatis". Menahan titik 2 dan 3 bekerja dengan cara yang sama.

Saat **Braille** > **Keyboard braille** > **Saran kata** aktif, gerakan yang sama menelusuri saran kata jika aplikasi tidak menampilkan saran isi otomatis: koreksi dan kata yang lebih panjang untuk kata yang Anda ketik, seperti "keyboard" untuk "keyb", dari daftar kata Keyboard SandFly. **Pilih saran isi otomatis** mengetikkan braille yang sudah diketik ke kolom, menempatkan saran kata yang Anda tuju, atau saran pertama, sebagai pengganti kata tersebut, diikuti spasi, lalu membacakannya. Jika aplikasi menampilkan saran isi otomatis, gerakan menelusuri saran tersebut. **Saran kata** nonaktif secara default.

Jika **Braille** > **Keyboard braille** > **Prediksi kata berikutnya** juga aktif, setelah sebuah kata dan spasi, atau di awal kalimat, gerakan menelusuri kata yang paling mungkin muncul berikutnya, seperti "kasih" setelah "terima", dan **Pilih saran isi otomatis** mengetikkan kata tersebut dengan spasi setelahnya. Fitur ini memerlukan model konteks bahasa. Model ini disertakan dalam kamus unduhan: setel **Mengetik** > **Ejaan** > **Pemeriksa ejaan** ke **Kamus yang diunduh** lalu pilih **Unduh kamus**. **Prediksi kata berikutnya** nonaktif secara default.

Saran kata menggunakan daftar kata dari bahasa pengetikan braille, atau **Bahasa daftar kata** jika bahasanya sama, seperti Inggris (Inggris Raya) dengan Unified English Braille. Bahasa pengetikan braille tanpa daftar kata tidak memiliki saran kata. Setelan pemeriksa ejaan di **Mengetik** > **Ejaan** berlaku. Saran kata tidak digunakan di kolom sandi, alamat email, alamat web, dan angka, serta di kolom yang ditandai tanpa saran. Lihat [](#keyboards-word-suggestions).

Saat jumlah saran berubah selama Anda mengetik, SandFly mengucapkannya, seperti "3 saran isi otomatis". Untuk menghentikan pengumuman ini, nonaktifkan **Braille** > **Keyboard braille** > **Umumkan saran isi otomatis**. Setelan ini aktif secara default.

SandFly menganggap jendela pop-up di atas aplikasi, seperti daftar pilihan, sebagai saran. Jika tidak ada pop-up, daftar pertama setelah kolom teks di jendela yang sama dianggap sebagai saran. Hanya saran di layar yang dapat dijangkau, tetapi jumlah yang diucapkan dapat mencakup saran di bagian bawah daftar yang belum tampil. Untuk mengubah gerakannya, buka **Braille** > **Keyboard braille** > **Gerakan** > **Kontrol dasar**.

#### Singkatan {#braille-keyboard-abbreviations}

Saat **Braille** > **Keyboard braille** > **Perluas singkatan** aktif, spasi atau baris baru yang diketik setelah sebuah singkatan menggantinya dengan teks yang diwakilinya, dan SandFly mengucapkan teks itu. Singkatan dibandingkan dengan teks hasil terjemahan braille, bukan dengan selnya, sehingga berfungsi di braille tidak singkat maupun singkat dengan tabel braille apa pun. Tanda baca dapat berada di antaranya: almt. yang diikuti spasi mengetikkan teksnya diikuti ". ". **Perluas singkatan** nonaktif secara default.

Untuk membatalkan perluasan, geser ke kiri, gerakan hapus default, tepat setelahnya. Singkatan kembali seperti yang diketik, dengan spasi atau baris barunya, dan SandFly mengucapkan "almt, perluasan dibatalkan". **Kirim teks** membiarkan singkatan di akhir teks seperti yang diketik.

**Braille** > **Keyboard braille** > **Singkatan** membuka daftar singkatan Keyboard SandFly, yang juga ada di **Mengetik** > **Keyboard fisik** > **Singkatan**: singkatan yang Anda tambahkan di sana berfungsi di kedua keyboard. Singkatan diperluas seperti di Keyboard SandFly, termasuk aturan untuk huruf kapital; lihat [](#keyboards-abbreviations). Kontraksi UEB dari Keyboard SandFly tidak digunakan, karena tabel braille memiliki kontraksinya sendiri. Singkatan tidak digunakan di kolom sandi, alamat email, alamat web, dan angka, juga di kolom yang ditandai tanpa saran.

#### Setelan keyboard braille lainnya {#braille-keyboard-settings}

Di **Braille** > **Keyboard braille**:

- **Tukar titik kiri dan kanan**: titik 1, 2, dan 3 bertukar posisi dengan titik 4, 5, dan 6. Nonaktif secara default.
- **Tukar titik atas dan bawah**: titik 1 bertukar posisi dengan titik 3, dan titik 4 dengan titik 6. Nonaktif secara default. Anda dapat mengaktifkan kedua penukaran ini sekaligus.
- **Suara pengetikan**: memutar suara untuk setiap karakter, serta suara tersendiri untuk spasi, hapus, dan baris baru, dengan volume suara SandFly. Tema suara dapat menggantikannya. Nonaktif secara default. Lihat [](#sound).
- **Ucapkan "Mengirim teks"**: mengumumkan "Mengirim teks" saat Anda mengirim teks dengan geser ke atas menggunakan dua jari. Aktif secara default.
- **Biarkan keyboard tetap terbuka setelah mengirim**: keyboard braille tetap terbuka setelah Kirim teks menekan tombol kirim di sebelah kolom. Jika nonaktif, keyboard disembunyikan setiap kali Kirim teks dijalankan. Nonaktif secara default.
- **Umumkan saran isi otomatis**: mengumumkan jumlah saran isi otomatis dari aplikasi saat jumlahnya berubah. Aktif secara default. Lihat [](#braille-keyboard-suggestions).
- **Saran kata**: gerakan saran isi otomatis menelusuri koreksi dan kata yang lebih panjang untuk kata yang diketik jika aplikasi tidak menampilkan saran. Nonaktif secara default. Lihat [](#braille-keyboard-suggestions).
- **Prediksi kata berikutnya**: saat **Saran kata** aktif, gerakan menelusuri kata yang mungkin muncul berikutnya setelah sebuah kata dan spasi. Nonaktif secara default. Lihat [](#braille-keyboard-suggestions).
- **Perluas singkatan**: spasi atau baris baru setelah singkatan dari **Singkatan** menggantinya dengan teks yang diwakilinya. Nonaktif secara default. Lihat [](#braille-keyboard-abbreviations).
- **Singkatan**: singkatan dan teks yang diwakili masing-masing, daftar yang sama seperti di **Mengetik** > **Keyboard fisik**. Lihat [](#braille-keyboard-abbreviations).
- **Kembali ke keyboard sebelumnya**: saat Anda menyembunyikan keyboard braille dengan **Sembunyikan keyboard**, atau meninggalkan kolom teksnya, SandFly kembali ke keyboard yang Anda pakai sebelumnya. **Beralih ke keyboard berikutnya** juga kembali ke keyboard itu. Kirim teks, mematikan layar, dan memutar layar tidak mengganti keyboard. Buka kembali keyboard braille dengan **Ganti ke keyboard braille**. Setelan ini tidak berlaku saat penampil braille tersambung. Nonaktif secara default.
- **Awali kalimat dengan huruf kapital**: mengetikkan huruf pertama kalimat sebagai huruf kapital, di awal kolom, setelah baris baru, dan setelah titik, tanda tanya, atau tanda seru yang diikuti spasi. Setelan ini tidak mengubah kolom sandi, alamat email, alamat web, atau angka. Nonaktif secara default.

Keyboard braille menggunakan efek getaran yang sama dengan bagian SandFly lainnya. Saat Anda mengirim teks, perangkat bergetar seperti saat menutup atau mengganti keyboard. Menghapus karakter memiliki getaran tersendiri. Saat Anda menghapus di kolom kosong, perangkat bergetar lembut lalu memudar.

Saat keyboard braille ditampilkan, gerakan hanya menjalankan perintah yang tidak membuka jendela, seperti navigasi, kontrol pembacaan, dan **Dikte**. Dengan begitu, tidak ada jendela yang menutupi keyboard. Perintah braille tetap dapat terbuka di atas keyboard. Lihat [](#braille-commands).

### Perintah braille {#braille-commands}

Perintah braille memungkinkan Anda menjalankan perintah SandFly dengan mengetik sel braille di layar, seperti pada keyboard braille. Dari perintah braille Anda juga dapat mencari aplikasi berdasarkan nama, menemukan teks di layar, dan mengetik di kolom teks. Perintah braille memerlukan Android 11 atau lebih baru, dan tidak tersedia di jam tangan.

#### Menggunakan perintah braille {#braille-commands-use}

Tampilkan perintah braille dengan salah satu cara berikut:

- Jalankan perintah **Perintah braille**, di grup **Braille** pada **Perintah**. Perintah ini tidak memiliki gerakan secara default. Lihat [](#commands).
- Pada keyboard braille, tahan titik 4, 5, dan 6 lalu geser ke kiri.

Bunyi lonceng diputar, lalu SandFly mengumumkan "Perintah braille" beserta nama profil perintah braille yang sedang digunakan. Titik-titik menutupi layar, ditata seperti di keyboard braille. Ketik satu sel untuk menjalankan perintahnya. Untuk sel tanpa perintah, SandFly mengumumkan "Tidak ada perintah untuk" diikuti titik-titiknya.

Perintah braille tetap terbuka setelah setiap perintah, hingga Anda menggeser ke bawah dengan dua jari atau layar mati. Perintah yang membuka menu atau dialog SandFly akan menutup perintah braille. Perintah braille tidak tampil di atas layar kunci.

Tahan titik 4, 5, dan 6 lalu geser ke kiri untuk beralih ke mode berikutnya: dari perintah braille ke pencarian aplikasi, lalu ke mengetik jika kolom teks sedang diedit. Jika tidak ada kolom teks yang sedang diedit, mode kembali ke perintah braille.

Di Android 13 dan yang lebih baru, titik-titik tetap berada di layar untuk mengetik. Saat kolom teks menerima input, seperti setelah Anda mengaktifkannya dengan titik 3 6, SandFly mengumumkan "Mengetik", dan sel diketik di kolom itu dengan tabel braille dan tingkat braille keyboard braille. Gerakannya sama dengan gerakan keyboard braille, dan gerakan yang diberi perintah SandFly menjalankan perintah itu; lihat [](#braille-keyboard-gestures). Saat kolom tidak lagi menerima input, perintah braille tampil kembali. Keyboard di layar lainnya tetap tersembunyi selama titik-titik ditampilkan, dan keyboard yang sedang digunakan tidak berubah.

Di Android 12 dan versi sebelumnya, mengetik beralih ke keyboard braille, dan perintah braille tampil kembali saat keyboard braille ditutup.

Di perintah braille, geser ke kanan dan ke kiri berpindah ke item berikutnya dan sebelumnya, geser ke atas dan ke bawah berpindah menurut kontrol pembacaan, geser ke kanan dan ke kiri dengan tiga jari memilih kontrol pembacaan, dan geser ke atas dengan tiga jari membuka menu SandFly, mengikuti gerakan keyboard braille untuk spasi, hapus, kursor, granularitas, dan opsi.

Sel default adalah kombinasi Spasi dari penampil braille tanpa Spasi, sehingga sebuah sel menjalankan apa yang dijalankan Spasi dengan titik yang sama di penampil braille. Lihat [](#braille-displays-commands). Sel defaultnya adalah:

| Sel | Perintah |
| --- | --- |
| Titik 1 | **Item sebelumnya** |
| Titik 4 | **Item berikutnya** |
| Titik 1 2 | **Kembali** |
| Titik 1 6 | **Temukan teks sebelumnya** |
| Titik 2 3 | **Kontrol pembacaan sebelumnya** |
| Titik 2 5 | **Temukan teks berikutnya** |
| Titik 2 6 | **Turunkan atau majukan kontrol pembacaan** |
| Titik 3 4 | **Penelusuran layar** |
| Titik 3 5 | **Naikkan atau mundurkan kontrol pembacaan** |
| Titik 3 6 | **Aktifkan** |
| Titik 4 5 | **Tekan Tab** |
| Titik 5 6 | **Kontrol pembacaan berikutnya** |
| Titik 1 2 3 | **Fokus pada item pertama di layar** |
| Titik 1 2 4 | **Temukan teks** |
| Titik 1 2 5 | **Layar utama** |
| Titik 1 3 4 | **Buka menu SandFly** |
| Titik 1 3 5 | **Gulir maju** |
| Titik 1 5 6 | **Putar atau jeda media** |
| Titik 2 3 4 | **Aktifkan atau nonaktifkan ucapan** |
| Titik 2 4 5 | **Tekan Shift+Tab** |
| Titik 2 4 6 | **Gulir mundur** |
| Titik 3 5 6 | **Sentuh lama** |
| Titik 4 5 6 | **Fokus pada item terakhir di layar** |
| Titik 1 2 3 4 | **Semua aplikasi** |
| Titik 1 2 3 5 | **Aplikasi terbaru** |
| Titik 1 2 5 6 | **Jendela sebelumnya** |
| Titik 1 3 4 5 | **Notifikasi** |
| Titik 2 3 4 5 | **Jendela berikutnya** |
| Titik 1 2 3 4 5 | **Setelan Cepat** |

**Temukan teks**, **Temukan teks berikutnya**, **Temukan teks sebelumnya**, dan **Aktifkan** memakai sel yang tidak menjalankan apa pun di penampil braille.

#### Mencari aplikasi {#braille-commands-apps}

Di pencarian aplikasi, ketik nama aplikasi dalam braille tidak singkat sesuai bahasa keyboard braille. SandFly mengumumkan aplikasi pertama yang namanya, atau salah satu kata dalam namanya, diawali huruf yang Anda ketik, seperti "Kalender, 1 dari 3". Sel yang tidak cocok dengan aplikasi mana pun akan dibuang, dan SandFly mengumumkan "Tidak ada aplikasi".

- Geser ke bawah atau ke atas untuk aplikasi berikutnya atau sebelumnya.
- Geser ke kiri untuk menghapus sel terakhir, dan geser ke kiri dengan dua jari untuk mengosongkan.
- Geser ke atas dengan dua jari untuk membuka aplikasi, atau geser ke atas dengan tiga jari untuk membukanya dalam layar terpisah. Jika Anda membuka pencarian aplikasi dari perintah braille, perintah braille tampil kembali di atas aplikasi.
- Geser ke kanan untuk mencantumkan pintasan aplikasi, yang ditampilkan saat Anda menyentuh lama ikonnya di layar utama, seperti pesan baru. SandFly mengumumkan pintasan pertama, seperti "Tulis, 1 dari 3", atau "Tidak ada pintasan". Geser ke bawah atau ke atas untuk pintasan berikutnya atau sebelumnya, geser ke atas dengan dua jari untuk membukanya, dan geser ke kiri untuk kembali ke aplikasi. Mengetik sel juga kembali ke pencarian aplikasi. Pintasan yang ditambahkan aplikasi saat berjalan dicantumkan seperti pada perintah **Pintasan aplikasi**; lihat [](#gestures-app-shortcuts).
- Tahan titik 4, 5, dan 6 lalu geser ke bawah untuk beralih ke bahasa keyboard braille berikutnya, seperti di keyboard braille. Sel yang sudah diketik dikosongkan.
- Geser ke bawah dengan dua jari untuk menutup.

Pencarian aplikasi menutup setelah 15 detik tanpa sentuhan. Untuk membuka pencarian aplikasi secara langsung, jalankan **Ketik nama aplikasi dalam braille untuk membukanya**, di grup **Tindakan sistem** pada **Perintah**. Untuk mengetik nama aplikasi di keyboard fisik, lihat [](#keyboards-app-search).

#### Menemukan teks di layar {#braille-commands-find}

**Temukan teks**, **Temukan teks berikutnya**, dan **Temukan teks sebelumnya** berada di grup **Braille** pada **Perintah**, dan memiliki sel braille secara default.

1. Jalankan **Temukan teks**. SandFly mengumumkan "Ketik teks yang dicari".
2. Ketik teks dalam braille tidak singkat. Geser ke kanan untuk spasi, geser ke kiri untuk menghapus, dan geser ke kiri dengan dua jari untuk mengosongkan. Tahan titik 4, 5, dan 6 lalu geser ke bawah untuk beralih ke bahasa keyboard braille berikutnya. Peralihan ini mengosongkan teks yang sudah diketik.
3. Geser ke atas atau ke kanan dengan dua jari. Fokus berpindah ke item berikutnya yang memuat teks tersebut.

Saat mencapai bagian bawah layar, **Temukan teks** melanjutkan pencarian dari atas, dan SandFly mengumumkan "Kembali ke awal". **Temukan teks berikutnya** dan **Temukan teks sebelumnya** kembali mencari teks yang sama setelah atau sebelum item yang difokuskan, tanpa kembali ke awal. Jika belum ada teks yang ditemukan, keduanya memulai seperti **Temukan teks**. Geser ke bawah dengan dua jari untuk keluar tanpa mencari. SandFly menyimpan teks pencarian sampai perintah braille ditutup.

#### Mengetik perintah {#braille-commands-command-line}

**Ketik perintah dalam braille**, di grup **Tindakan sistem** pada **Perintah**, menjalankan perintah suara yang diketik dalam braille. Perintah ini tidak memiliki gerakan secara default, dan Anda dapat memberinya sel braille. Lihat [](#braille-commands-cells).

1. Jalankan **Ketik perintah dalam braille**. SandFly mengumumkan "Ketik perintah".
2. Ketik perintah dalam braille tidak singkat, seperti "telepon Anna" atau nama makro. Geser ke kanan untuk spasi, geser ke kiri untuk menghapus, dan geser ke kiri dengan dua jari untuk mengosongkan. Tahan titik 4, 5, dan 6 lalu geser ke bawah untuk beralih ke bahasa keyboard braille berikutnya. Peralihan ini mengosongkan teks yang sudah diketik.
3. Geser ke atas atau ke kanan dengan dua jari. Perintah dijalankan sama seperti kata-kata yang sama yang diucapkan sebagai perintah suara. Lihat [](#voice-commands-typed).

Geser ke atas dengan satu jari untuk perintah yang diketik sebelumnya, dan lagi untuk yang lebih lama, lalu geser ke bawah untuk yang lebih baru. SandFly menyimpan 20 perintah terakhir yang diketik dalam braille atau di keyboard hingga SandFly berhenti.

Geser ke bawah dengan dua jari untuk menutup tanpa menjalankan perintah, dan SandFly mengumumkan "Entri perintah ditutup". Jika Anda memulai dari perintah braille, perintah braille tampil kembali, juga setelah perintah dijalankan. Baris perintah menutup setelah 15 detik tanpa sentuhan.

#### Mengubah sel {#braille-commands-cells}

Buka **Braille** > **Perintah braille**. Layar menampilkan setiap sel beserta perintahnya, seperti "Titik 1 2 5: Layar utama".

- Untuk menambahkan sel, pilih **Tambahkan perintah braille**, pilih grup dan perintahnya, lalu ketik selnya. SandFly menampilkan titik-titik tempat Anda mengetik sel itu.
- Untuk mengubah sel, pilih selnya, lalu pilih **Pilih perintah**, **Ubah sel braille**, atau **Hapus**.
- Jika sel sudah dipakai perintah lain, dialog menawarkan pemindahan sel ke perintah baru. Pilih **Ganti**.
- **Reset ke default** muncul setelah Anda mengubah sel, dan mengembalikan semua sel ke nilai default.

Anda juga dapat memberikan sel pada sebuah perintah melalui bagian **Sel braille** di layar perintah tersebut, di **Perintah**. Lihat [](#commands).

#### Perintah braille di aplikasi dan profil {#braille-commands-profiles}

Sebuah sel menjalankan perintah dari profil perintah braille yang sedang digunakan. Jika profil tidak memberinya perintah, sel menjalankan perintah yang diberikan untuk aplikasi yang sedang tampil. Jika perintah untuk aplikasi juga tidak ada, sel menjalankan perintah default.

- **Perintah braille di aplikasi**: pilih **Tambahkan aplikasi**, pilih aplikasinya, lalu tambahkan sel seperti pada setelan default. Di dalam aplikasi, **Tidak ditetapkan** membuat sel tidak menjalankan perintah defaultnya. **Hapus aplikasi** menghapus aplikasi beserta selnya. Jika aplikasi memiliki lebih dari satu sel, Anda diminta mengonfirmasi terlebih dahulu.
- **Profil perintah braille**: pilih **Tambahkan profil perintah braille**, masukkan nama, lalu tambahkan sel. Di dalam profil, pilih **Ganti nama** atau **Hapus profil perintah braille**.
- **Profil perintah braille yang sedang digunakan**: ditampilkan jika ada profil. Pilih **Default** atau salah satu profil.

Perintah **Pilih profil perintah braille**, **Profil perintah braille berikutnya**, dan **Profil perintah braille sebelumnya** berada di grup **Braille** pada **Perintah**, dan setiap profil memiliki perintah **Gunakan profil perintah braille** di grup **Profil perintah braille**. Anda dapat memberikan gerakan, tombol, atau sel braille pada perintah ini. Lihat [](#commands).

### Penampil braille {#braille-displays}

SandFly menampilkan teks di penampil braille refreshable dan menerima perintah serta ketikan dari tombol-tombolnya. SandFly mendukung penampil braille yang terhubung melalui Bluetooth atau USB, serta penampil braille yang disediakan aplikasi lain.

Di Android 13 dan yang lebih baru, apa yang Anda ketik di penampil braille masuk ke kolom teks yang difokuskan dengan keyboard apa pun yang sedang digunakan, dan menghubungkan penampil braille tidak mengganti keyboard. Di Android 12 dan versi sebelumnya, mengetik di penampil braille memerlukan keyboard braille, dan SandFly beralih ke keyboard braille saat penampil braille terhubung.

#### Menghubungkan penampil braille {#braille-displays-connect}

1. Buka **Braille** > **Penampil braille**.
2. Aktifkan **Gunakan penampil braille**. Jika SandFly memerlukan izin, seperti Perangkat di sekitar, atau Bluetooth nonaktif, spanduk di bagian atas menunjukkan langkah yang perlu dilakukan.
3. Aktifkan Bluetooth pada penampil braille, atau hubungkan dengan kabel USB.
4. Di bawah **Perangkat**, pilih penampil braille, lalu pilih **Hubungkan**. Jika penampil braille tidak tercantum, pilih **Cari perangkat baru**.

Penampil braille di daftar berstatus **Aktif** saat terhubung, **Disimpan, tersedia** atau **Tersedia** saat siap dihubungkan, atau **Disimpan** saat berada di luar jangkauan. Pilih penampil braille tersimpan untuk **Putuskan** atau **Lupakan**. Saat **Hubungkan otomatis** aktif, penampil braille tersimpan terhubung secara otomatis saat berada di dekat perangkat. Setelan ini aktif secara default.

Di Android 15 dan lebih baru, SandFly juga terhubung ke penampil braille yang menggunakan standar braille HID, melalui Bluetooth atau USB. Daftar menampilkan setiap perangkat Bluetooth yang menyediakan HID, sehingga perangkat HID lain, seperti keyboard, dapat ikut muncul. Saat menghubungkan, SandFly memeriksa apakah perangkat tersebut memang penampil braille. Perangkat USB yang tidak dikenal SandFly, tetapi mungkin penampil braille HID, terhubung saat dicolokkan selama **Gunakan penampil braille** aktif dan tidak ada penampil braille yang terhubung; Android meminta izin agar SandFly dapat menggunakannya. Keyboard dan mouse tidak dicoba.

Penampil braille EuroBraille didukung, termasuk b.note, b.note 2, b.book, dan b.book 2, beserta keypad dan tombol navigasinya.

#### Penampil braille multibaris {#braille-displays-multi-line}

SandFly menggunakan setiap baris pada penampil braille yang memiliki beberapa baris sel.

- **Canute 360** (USB) dan penampil braille dengan beberapa baris yang menggunakan standar braille HID, seperti Monarch: baris teratas adalah baris braille. Baris-baris di bawahnya menampilkan sisa item, lalu item-item setelahnya di layar, masing-masing dimulai di baris baru. Menggeser tampilan berpindah per halaman. Saat sisa item sudah ditampilkan, menggeser ke bawah berpindah ke item pertama yang tidak ditampilkan sepenuhnya di halaman. Pada Canute, tombol di sebelah kiri sebuah baris berpindah ke item di baris itu, dan tombol baris teratas mengaktifkan item. Back dan Forward menggeser tampilan, Menu mengaktifkan item, Menu dengan Back atau Forward berpindah ke item sebelumnya atau berikutnya, dan Refresh dengan Back atau Forward berpindah ke bagian atas atau bawah halaman. Help membuka bantuan penampil braille, dan Help dengan Back, Menu, atau Forward kembali, membuka Layar utama, atau membuka Menu SandFly. Kursor tidak berkedip pada Canute, karena barisnya diperbarui dengan lambat.
- **Dot Pad** (USB atau Bluetooth): baris teks braille adalah baris braille. **Area grafis Dot Pad** mengatur apa yang ditampilkan area pin di atasnya: **Teks**, yaitu sisa item dan item-item setelahnya dalam 7 baris braille, atau **Gambar item yang difokuskan**, yaitu gambar taktil item yang difokuskan, diambil dari layar. Dot Pad terhubung melalui Bluetooth tanpa perlu disandingkan. Tombol gesernya menggeser tampilan. Dari empat tombol fungsinya, F1 dan F4 berpindah ke item sebelumnya dan berikutnya, F2 dan F3 menggeser tampilan, F1 dengan F4 mengaktifkan item, dan F2 dengan F3 kembali.

**Tampilkan item berikutnya di penampil multibaris** mengatur apakah item-item setelah item yang difokuskan ditampilkan. Jika setelan ini nonaktif, baris lainnya hanya menampilkan sisa item. Aktif secara default.

Batasan: gambar dibuat dari layar hanya berdasarkan kontras, sehingga foto ditampilkan sebagai garis tepi dan bentuk. Dot Pad tanpa baris teks braille menggunakan area pinnya sebagai baris-baris teks. Tombol routing di baris selain baris teratas hanya berfungsi jika penampil braille melaporkannya.

#### Setelan penampil braille {#braille-displays-settings}

Di **Braille** > **Penampil braille**, grup **Bahasa dan perintah** berisi:

- **Bahasa**: tabel braille yang digunakan, dipakai bersama dengan keyboard braille. Lihat [](#braille-keyboard-languages).
- **Bahasa pembacaan pilihan** dan **Bahasa pengetikan pilihan**: tabel untuk teks yang ditampilkan pada penampil braille dan untuk pengetikan di atasnya. Saat Anda mengetik dalam braille Unicode, penampil braille menampilkan teks kolom dalam bahasa pembacaan.
- **Tabel braille sekunder**: tabel kedua, dari **Bahasa**, untuk karakter yang tidak didefinisikan tabel bahasa pembacaan, seperti karakter Tionghoa dalam teks bahasa Inggris. Huruf lain dari aksara yang sama dalam kata yang memuat karakter tersebut, seperti kata Yunani yang beraksen, juga ditampilkan dengan tabel ini. Kolom teks, pengetikan, dan keyboard braille hanya menggunakan bahasa pembacaan dan bahasa pengetikan. **Tidak ada** secara default.
- **Tingkat braille pilihan**: **Braille singkat** atau **Braille tidak singkat**.
- **Tampilkan kata di kursor tanpa singkatan**: di braille singkat, menampilkan kata di kursor kolom teks dalam braille tidak singkat. Nonaktif secara default.
- **Kode braille matematika**: **Nemeth** atau **UEB teknis**, untuk persamaan dan LaTeX di penampil braille. Defaultnya **Nemeth** jika bahasa perangkat Inggris (Amerika Serikat), dan **UEB teknis** untuk bahasa lain. Lihat [](#reading-math). Untuk menjelajahi persamaan dengan tombol penampil braille, lihat [](#reading-math-explore).
- **Tampilkan LaTeX sebagai matematika**: menampilkan LaTeX di item yang bukan kolom teks sebagai braille matematika, yaitu Nemeth di antara indikator pembuka dan penutup Nemeth Code. Aktif secara default; jika nonaktif, LaTeX ditampilkan apa adanya.
- **Tampilkan huruf bergaya sebagai huruf biasa**: menampilkan huruf dan angka yang diberi gaya dengan karakter Unicode, seperti huruf matematika tebal, miring, skrip, atau bergaris ganda (𝐁, 𝑥, ℝ), huruf lebar penuh, huruf dalam lingkaran, dan ligatur seperti ﬁ, sebagai huruf biasa. Tabel braille tidak memiliki sel untuk karakter ini. Aktif secara default. Kolom teks menampilkan teksnya apa adanya.
- **Perintah penampil braille**: tombol untuk setiap perintah. Lihat [](#braille-displays-keys).
- **Elemen braille**: singkatan yang ditampilkan penampil braille untuk item di layar, seperti "btn" untuk tombol atau "lnk" untuk tautan.
- **Berlatih perintah penampil braille**: saat penampil braille terhubung, tekan sebuah tombol untuk mendengar perintahnya.

Grup **Umum** berisi:

- **Hubungkan otomatis**: lihat [](#braille-displays-connect).
- **Sembunyikan keyboard virtual**: menyembunyikan keyboard di layar lainnya saat penampil braille terhubung. Di Android 12 dan versi sebelumnya, keyboard braille tetap menampilkan bilahnya, karena ketikan dari penampil braille masuk ke kolom teks melalui keyboard ini. Nonaktif secara default.
- **Tampilkan ucapan di penampil braille**: penampil braille menampilkan apa yang diucapkan SandFly alih-alih item yang difokuskan, juga saat ucapan dinonaktifkan. Ucapan yang masuk antrean dalam 2 detik ditambahkan ke yang ditampilkan; ucapan lain menggantikannya. Kolom teks tetap menampilkan teksnya saat Anda mengetik di dalamnya. Perintah **Aktifkan atau nonaktifkan tampilkan ucapan di penampil braille**, di grup **Braille** pada **Perintah**, mengaktifkan dan menonaktifkannya. Nonaktif secara default.
- **Braille mengikuti**: apa yang diikuti fokus braille, yaitu item yang ditampilkan penampil braille. Lihat [](#braille-displays-object-navigation).
- **Nonaktifkan ucapan saat penampil braille terhubung**: ucapan SandFly nonaktif saat penampil braille terhubung, dan aktif kembali saat terputus, kecuali Anda mengaktifkan ucapan sementara itu. Nonaktif secara default.
- **Kunci sentuhan saat penampil braille terhubung**: sentuhan terkunci saat penampil braille terhubung dan terbuka saat terputus, di Android 13 dan yang lebih baru; lihat [](#touch-lock). Perintah **Kunci atau buka kunci sentuhan** dan kedua tombol volume membuka kuncinya sampai penampil braille terhubung lagi. Nonaktif secara default.
- **Susun sel satu titik per satu waktu**: setiap penekanan tombol titik menambahkan titiknya ke sel, atau menghapusnya jika ditekan lagi, dan SandFly mengucapkan titiknya, seperti "Titik 1 4". Spasi mengetik sel itu. Titik 7 mengosongkan sel yang sedang dibentuk; tanpa titik, titik 7 menghapus dan titik 8 menekan Enter seperti biasa. Spasi dengan titik menjalankan perintahnya seperti biasa. Nonaktif secara default.
- **Ucapkan karakter di tombol routing**: di kolom teks, tombol routing mengucapkan karakter tempat tombol itu memindahkan kursor. Nonaktif secara default; kolom sandi tidak pernah diucapkan.
- **Ringkasan item**: lihat [](#braille-displays-item-overview).
- **Tampilkan item berikutnya di penampil multibaris** dan **Area grafis Dot Pad**: lihat [](#braille-displays-multi-line).
- **Gulir otomatis**: memajukan tampilan dengan kecepatan tertentu. Tekan Spasi dengan titik 1, 2, 4, 5, dan 6 untuk mengaktifkan atau menonaktifkannya. Tekan Spasi dengan titik 4 untuk memperpanjang durasi, atau dengan titik 1 untuk memperpendeknya. **Sesuaikan durasi tampilan secara otomatis** mengubah durasi sesuai panjang teks, dan **Durasi tampilan default** mengatur durasinya.
- **Penampil dari aplikasi lain**: lihat [](#braille-displays-other-apps).
- **Aplikasi yang memakai penampil braille**: lihat [](#braille-display-for-apps).
- **Setelan lanjutan**: **Balik tombol geser ke atas dan geser ke bawah**, **Tampilkan output braille di layar**, **Durasi pesan** (**Pendek**, **Sedang**, **Panjang**, atau **Hingga ditutup**, yang membiarkan pesan di penampil braille sampai Anda menekan tombol), **Kursor berkedip setiap** (dari **Tidak pernah** hingga 2 detik, dengan default 0,75 detik), **Sel status** (lihat [](#braille-displays-status-cell)), **Pindah baris per kata**, aktif secara default, yang mengakhiri baris sebelum kata yang tidak muat, dan jika nonaktif mengisi penuh penampil braille, dengan sisa kata di baris berikutnya (kolom teks selalu menjaga kata tetap utuh), **Titik kursor** (**Titik 7 dan 8**, **Titik 8**, atau **Semua titik**), **Titik kursor tinjauan**, pilihan yang sama untuk kursor tinjauan saat **Braille mengikuti** disetel ke **Kursor tinjauan** (**Semua titik** secara default), **Tampilkan kursor pada item yang tidak dapat diedit** (aktif secara default), **Tampilkan pesan perangkat**, yang menampilkan pesan seperti notifikasi dan panggilan masuk pada penampil braille, dan **Simpan pesan perangkat**, yang menyimpan daftar pesan tersebut. Buka daftar itu dengan Spasi dan titik 1, 3, 4, 5, dan 6.

Perintah **Buka setelan penampil braille**, di grup **Braille** pada **Perintah**, membuka setelan ini. Pintasan keyboard **Beralih antara singkat (tingkat 2) dan tidak singkat (tingkat 1)** dan **Tampilkan atau sembunyikan braille di layar untuk penampil braille yang terhubung** mengubah tingkat braille dan **Tampilkan output braille di layar** dari keyboard fisik. Lihat [](#appendix-keyboard-shortcuts).

#### Ringkasan item {#braille-displays-item-overview}

**Ringkasan item** menampilkan item yang difokuskan dan item-item setelahnya di baris braille, masing-masing dalam jumlah sel yang Anda pilih, dari **6 sel per item** hingga **20 sel per item**, dengan satu sel kosong di antara item. Menggeser tampilan berpindah ke item sebelumnya atau berikutnya. Tombol routing pada item lain memindahkan fokus ke item itu; jika ditahan, tombol itu menyentuh lama item tersebut. Kolom teks dan pesan ditampilkan seperti biasa. Penampil braille multibaris menampilkan item-item berikutnya di barisnya sebagai gantinya. **Aktifkan atau nonaktifkan ringkasan item**, di grup **Setelan braille** pada perintah penampil braille, mengaktifkannya dengan jumlah sel terakhir; perintah ini tidak memiliki tombol sampai Anda menetapkannya. Nonaktif secara default.

#### Sel status {#braille-displays-status-cell}

**Sel status**, di **Setelan lanjutan**, menampilkan status SandFly dalam satu sel: **Ujung kiri** atau **Ujung kanan** baris braille, yang kemudian memiliki satu sel lebih sedikit untuk teks. Pada penampil braille yang memiliki sel status, SandFly memakai sel status pertama sebagai gantinya. Pada penampil braille multibaris, sel status berada di baris pertama. Titik-titiknya:

| Titik | Arti |
| --- | --- |
| 1 | Ada teks sebelumnya: menggeser mundur menampilkan lebih banyak bagian item |
| 4 | Ada teks berikutnya: menggeser maju menampilkan lebih banyak bagian item |
| 2 | Mode penjelajahan aktif |
| 5 | Braille singkat |
| 7 | Ucapan SandFly nonaktif |
| 8 | Control, Alt, atau Shift aktif untuk tombol berikutnya |

Tombol routing sel status mengucapkan arti titik-titiknya.

**Bagi braille**, di **Setelan lanjutan**, menampilkan teks lain di sebagian penampil braille sementara sisanya menampilkan layar: **Ucapan**, yaitu apa yang diucapkan SandFly, atau **Teks Otomatis**, yaitu bagian akhir teks Teks Otomatis saat berubah. Teks ini menempati separuh kanan baris braille, setelah sel dengan titik 4 5 6 8, atau baris terakhir penampil braille multibaris. Tombol routing di bagian itu menampilkan bagian teks berikutnya, dan setelah akhir teks, awalnya. Nonaktif secara default.

#### Fokus braille dan navigasi objek {#braille-displays-object-navigation}

Perintah navigasi objek berpindah antaritem sesuai susunan yang dibuat aplikasi, termasuk kontainer yang biasanya dilewati fokus SandFly: **Pindah ke objek sebelumnya** (Spasi dengan titik 1 7), **Pindah ke objek berikutnya** (Spasi dengan titik 4 7), **Pindah ke objek yang memuatnya** (Spasi dengan titik 3 7), dan **Pindah ke objek pertama di dalamnya** (Spasi dengan titik 6 7). Kontainer tanpa teks ditampilkan sebagai "Grup" dengan jumlah itemnya.

**Braille mengikuti**, di setelan **Penampil braille**, mengatur apa yang diikuti fokus braille:

- **Fokus SandFly** (default): penampil braille menampilkan fokus SandFly, dan perintah navigasi objek memindahkan fokus SandFly.
- **Kursor tinjauan**: penampil braille menampilkan baris kursor tinjauan, dengan kursor pada karakternya; lihat [](#keyboards-review-cursor). Item atau baris sebelumnya dan berikutnya memindahkannya per baris, Spasi dengan titik 2 dan 5 per kata, Spasi dengan titik 3 dan 6 per karakter, serta Spasi dengan titik 1 2 3 dan 4 5 6 ke bagian atas dan bawah. Tombol routing memindahkannya ke karakter itu, dan titik 8 mengklik di sana. Menggeser melewati akhir baris berlanjut ke baris berikutnya. Saat fokus SandFly berpindah, kursor tinjauan mulai lagi di sana. Kolom teks tetap menampilkan teksnya saat Anda mengetik di dalamnya.
- **Navigasi objek**: perintah navigasi objek memindahkan fokus braille tanpa memindahkan fokus SandFly. Saat fokus SandFly berpindah, fokus braille ikut berpindah ke sana.
- **Tidak ada**: fokus braille hanya berpindah dengan perintah penampil braille. Fokus braille dimulai di posisi fokus SandFly; sentuhan, gerakan, dan perintah ucapan memindahkan fokus SandFly tanpa mengubah tampilan. **Item sebelumnya**, **Item berikutnya**, menggeser melewati sebuah item, dan tombol routing pada item lain memindahkan fokus braille.

Selama fokus braille terpisah dari fokus SandFly, titik 8 mengaktifkan item yang ditampilkan penampil braille, dan **Sentuh lama item saat ini** menyentuh lama item tersebut. **Pindahkan fokus SandFly ke fokus braille** dan **Pindahkan fokus braille ke fokus SandFly**, di grup **Navigasi objek** pada perintah penampil braille, tidak memiliki tombol sampai Anda menetapkannya.

#### Ruang kerja braille {#braille-workspace}

Ruang kerja braille berisi catatan, kalkulator, pesan perangkat, histori ucapan, papan klip, waktu dan baterai, timer dan stopwatch, item di layar, teks Teks Otomatis, dan aplikasi, hanya di penampil braille. Selama ruang kerja terbuka, penampil braille menampilkan ruang kerja dan tombol-tombolnya bekerja di dalamnya; layar, gerakan sentuh, dan ucapan bekerja seperti biasa. Spasi dengan titik 7 dan 8 membuka dan menutupnya, dari mana saja.

Ruang kerja terbuka dengan menu: **Catatan**, **Kalkulator**, **Pesan perangkat**, **Riwayat ucapan**, **Papan klip**, **Waktu dan baterai**, **Timer dan stopwatch**, **Item di layar**, **Teks Otomatis**, **Aplikasi**, dan **Tutup ruang kerja braille**. Di menu dan daftarnya:

- Spasi dengan titik 4 dan Spasi dengan titik 1 berpindah ke item berikutnya dan sebelumnya. Menggeser tampilan berpindah di dalam item yang panjang, seperti pesan, lalu ke item berikutnya atau sebelumnya; Spasi dengan titik 1 2 3 dan Spasi dengan titik 4 5 6 berpindah ke item pertama dan terakhir.
- Sebuah huruf berpindah ke item berikutnya yang diawali huruf itu.
- Titik 8 atau tombol routing memilih item. Spasi dengan titik 1 2 atau titik 7 kembali.
- Pada penampil braille multibaris, baris pertama menampilkan item saat ini dan setiap baris di bawahnya item berikutnya. Tombol routing di sebuah baris memilih item di baris itu.

**Catatan** mencantumkan **Catatan baru** dan catatan braille, yaitu catatan yang sama seperti di **Braille** > **Catatan braille** (lihat [](#braille-notes)). Catatan terbuka untuk diedit:

- Titik mengetik seperti di kolom teks, dalam bahasa pengetikan Anda, singkat atau tidak. Titik 7 menghapus, dan titik 8 memulai baris baru.
- Spasi dengan titik 3 atau titik 6, titik 2 atau titik 5, dan titik 1 3 atau titik 4 6 memindahkan kursor per karakter, kata, atau baris, yang diucapkan. Spasi dengan titik 1 2 3 dan Spasi dengan titik 4 5 6 berpindah ke awal dan akhir. Tombol routing memindahkan kursor.
- Spasi dengan titik 1 2 4 mencari teks: ketik teksnya lalu tekan titik 8. Spasi dengan titik 2 5 dan Spasi dengan titik 1 6 mencarinya lagi setelah dan sebelum kursor.
- Spasi dengan titik 1 4 menyalin catatan, atau teks yang dipilih di dalamnya, dan Spasi dengan titik 1 2 3 6 menempel.
- Spasi dengan titik 1 2 4 5 6 mengaktifkan gulir otomatis, yang menggeser tampilan di sepanjang catatan dan berhenti di akhirnya; tombol apa pun menghentikannya.
- Spasi dengan titik 1 3 5 6 mengurungkan perubahan terakhir, seperti kata terakhir yang diketik atau penghapusan, dan Spasi dengan titik 2 3 4 6 mengulanginya.
- Catatan yang panjang ditampilkan satu halaman setiap kali, sekitar 1.000 karakter, dipotong di akhir baris; SandFly mengucapkan "Halaman 2 dari 12" saat halaman lain ditampilkan. Menggeser melewati akhir atau awal halaman berlanjut ke halaman berikutnya atau sebelumnya, dan Spasi dengan titik 1 3 5 dan Spasi dengan titik 2 4 6 berpindah satu halaman maju dan mundur.
- Spasi dengan titik 1 3 4 membuka menu catatan: **Tambahkan bookmark** (atau **Hapus bookmark** pada baris yang memilikinya), **Bookmark**, yang mencantumkan bookmark menurut halaman dan baris untuk dituju, **Buka halaman**, yang mencantumkan halaman menurut baris pertamanya, dan **Hapus catatan**, yang meminta pilihan **Simpan catatan** atau **Hapus catatan ini**. Bookmark ikut berpindah bersama teks saat Anda mengeditnya.
- Pada penampil braille multibaris, catatan mengisi setiap baris, dan menggeser tampilan berpindah sebanyak baris yang ditampilkan.
- Catatan terbuka di posisi kursornya saat terakhir Anda meninggalkannya, atau di awalnya jika catatan itu panjang dan baru di ruang kerja.
- Spasi dengan titik 1 2 menyimpan catatan dan kembali ke daftar. Catatan yang dibiarkan kosong dihapus.

**Kalkulator** menghitung baris yang Anda ketik saat Anda menekan titik 8, seperti `12*4+3`, lalu menampilkan dan mengucapkan hasilnya setelah tanda sama dengan: `+`, `-`, `*` atau `x`, `/`, `^` untuk pangkat, `%`, `!`, tanda kurung, pecahan, akar kuadrat, π, dan e. Jika **Kode braille matematika** disetel ke **Nemeth**, Anda mengetik perhitungan dalam Nemeth Code, dan baris serta hasilnya ditampilkan dalam Nemeth; tanda perbandingan memerlukan spasi di setiap sisinya. Perhitungan tetap ada sampai ruang kerja ditutup.

**Pesan perangkat** mencantumkan pesan perangkat dari satu jam terakhir, yang terbaru lebih dulu, jika **Simpan pesan perangkat** aktif. Pesan yang masuk saat ruang kerja terbuka ditampilkan di penampil braille jika **Tampilkan pesan perangkat** aktif; tombol apa pun menutupnya.

**Riwayat ucapan** mencantumkan 100 hal terakhir yang diucapkan SandFly, yang terbaru lebih dulu, kecuali kolom sandi. Apa yang diucapkan ruang kerja saat daftar ditampilkan tidak ditambahkan.

**Papan klip** mencantumkan histori papan klip, yang terbaru lebih dulu; memilih sebuah entri menyalinnya lagi, untuk ditempel ke catatan dengan Spasi dengan titik 1 2 3 6.

**Waktu dan baterai** menampilkan waktu, tanggal, dan tingkat baterai.

**Timer dan stopwatch** memiliki **Setel timer**: ketik jumlah menit, seperti 5, 1.5, atau 90/60, lalu tekan titik 8. Selama timer berjalan, daftar menampilkan sisa waktu, yang berkurang setiap detik, **Jeda timer** (atau **Lanjutkan timer**), dan **Batalkan timer**. Saat timer berakhir, SandFly mengucapkan "Timer selesai" dan menampilkannya di penampil braille, juga saat ruang kerja ditutup. **Mulai stopwatch**, **Hentikan stopwatch**, **Lanjutkan stopwatch**, dan **Reset stopwatch** mengukur waktu; daftar menampilkan waktu stopwatch, yang bertambah setiap detik. Keduanya tetap berjalan saat ruang kerja ditutup.

**Item di layar** mencantumkan item di layar sesuai urutan pembacaan, mulai dari item yang difokuskan. Memilih salah satunya menutup ruang kerja dan memindahkan fokus ke item itu.

**Teks Otomatis** menampilkan teks dari Teks Otomatis Android saat berubah: bagian akhir teks yang muat di penampil braille, di setiap baris penampil braille multibaris. Aktifkan Teks Otomatis di setelan Android, atau dengan tombol Teks Otomatis di bawah kontrol volume. Teks ini tidak diucapkan. Spasi dengan titik 1 2 atau titik 7 kembali.

**Sematkan waktu**, di **Waktu dan baterai**, serta **Sematkan timer** dan **Sematkan stopwatch**, di **Timer dan stopwatch**, menempatkan waktu itu di **Ujung kiri** atau **Ujung kanan** baris braille, dengan satu sel kosong di antara waktu itu dan teks, juga saat ruang kerja ditutup, sampai Anda memilih **Lepas sematan** atau SandFly berhenti. Hanya satu waktu yang disematkan pada satu waktu, dan waktu itu diperbarui saat berubah; timer hanya ditampilkan selama disetel. Tombol routing di atas waktu yang disematkan menjeda atau melanjutkan timer atau stopwatch, atau mengucapkan waktu dan tanggal. Pada penampil braille multibaris, waktu ini berada di baris pertama, seperti sel status.

**Aplikasi** mencantumkan aplikasi. Memilih salah satunya menutup ruang kerja dan membuka aplikasi itu di layar.

Ruang kerja mengucapkan setiap item yang ditampilkannya. Menutupnya, atau memutus penampil braille, menyimpan catatan yang sedang diedit.

#### Perintah penampil braille {#braille-displays-commands}

Perintah dijalankan dari Spasi dengan titik, yang dapat mencakup titik 7 dan 8. Perintahnya sama di setiap penampil braille yang memiliki keyboard braille. Titik tanpa Spasi mengetik di kolom teks. Di luar kolom teks:

- Titik 7 menghapus, dan titik 8 menekan Enter atau mengaktifkan item.
- Dalam mode penjelajahan, sebuah huruf berpindah ke elemen berikutnya dari jenisnya, seperti titik 1 2 5 untuk judul berikutnya. Dengan titik 7, huruf itu berpindah ke elemen sebelumnya.

Perintah defaultnya adalah:

| Tombol | Perintah |
| --- | --- |
| Spasi dengan titik 1 | **Item sebelumnya** |
| Spasi dengan titik 2 | **Kata sebelumnya** |
| Spasi dengan titik 3 | **Karakter sebelumnya** |
| Spasi dengan titik 4 | **Item berikutnya** |
| Spasi dengan titik 5 | **Kata berikutnya** |
| Spasi dengan titik 6 | **Karakter berikutnya** |
| Spasi dengan titik 1 2 | **Kembali** |
| Spasi dengan titik 1 3 | **Baris sebelumnya** |
| Spasi dengan titik 1 4 | **Salin teks** |
| Spasi dengan titik 1 5 | **Berhenti membaca** |
| Spasi dengan titik 2 3 | **Kontrol pembacaan sebelumnya** |
| Spasi dengan titik 2 4 | **Beralih ke bahasa pengetikan berikutnya** |
| Spasi dengan titik 2 6 | **Majukan fokus navigasi atau sesuaikan kontrol pembacaan ke atas** |
| Spasi dengan titik 3 4 | **Buka penelusuran layar** |
| Spasi dengan titik 3 5 | **Mundurkan fokus navigasi atau sesuaikan kontrol pembacaan ke bawah** |
| Spasi dengan titik 4 5 | **Tekan Tab** |
| Spasi dengan titik 4 6 | **Baris berikutnya** |
| Spasi dengan titik 5 6 | **Kontrol pembacaan berikutnya** |
| Spasi dengan titik 1 2 3 | **Bagian atas halaman atau awal teks** |
| Spasi dengan titik 1 2 5 | **Buka layar utama** |
| Spasi dengan titik 1 2 6 | **Baris tabel sebelumnya** |
| Spasi dengan titik 1 3 4 | **Buka menu SandFly** |
| Spasi dengan titik 1 3 5 | **Gulir maju** |
| Spasi dengan titik 1 3 6 | **Potong teks** |
| Spasi dengan titik 1 4 5 | **Hapus kata** |
| Spasi dengan titik 1 4 6 | **Beralih ke keyboard berikutnya** |
| Spasi dengan titik 1 5 6 | **Putar atau jeda media** |
| Spasi dengan titik 2 3 4 | **Aktifkan atau nonaktifkan ucapan SandFly** |
| Spasi dengan titik 2 3 5 | **Pilih karakter sebelumnya** |
| Spasi dengan titik 2 3 6 | **Kolom sebelumnya** |
| Spasi dengan titik 2 4 5 | **Tekan Shift+Tab** |
| Spasi dengan titik 2 4 6 | **Gulir mundur** |
| Spasi dengan titik 2 5 6 | **Pilih karakter berikutnya** |
| Spasi dengan titik 3 4 5 | **Baris tabel berikutnya** |
| Spasi dengan titik 3 4 6 | **Kolom berikutnya** |
| Spasi dengan titik 3 5 6 | **Sentuh lama item saat ini** |
| Spasi dengan titik 4 5 6 | **Bagian bawah halaman atau akhir teks** |
| Spasi dengan titik 1 2 3 4 | **Buka semua aplikasi** |
| Spasi dengan titik 1 2 3 5 | **Buka aplikasi terbaru** |
| Spasi dengan titik 1 2 3 6 | **Tempelkan teks** |
| Spasi dengan titik 1 2 4 5 | **Beralih antara singkat dan tidak singkat** |
| Spasi dengan titik 1 2 4 6 | **Buka setelan penampil braille** |
| Spasi dengan titik 1 2 5 6 | **Jendela sebelumnya** |
| Spasi dengan titik 1 3 4 5 | **Buka notifikasi** |
| Spasi dengan titik 1 3 4 6 | **Masuk atau keluar dari mode penjelajahan** |
| Spasi dengan titik 1 3 5 6 | **Beralih ke bahasa pembacaan berikutnya** |
| Spasi dengan titik 1 4 5 6 | **Buka perintah penampil braille** |
| Spasi dengan titik 2 3 4 5 | **Jendela berikutnya** |
| Spasi dengan titik 2 3 4 6 | **Buka setelan SandFly** |
| Spasi dengan titik 2 3 5 6 | **Pilih semua teks** |
| Spasi dengan titik 2 4 5 6 | **Pilih dari posisi kursor ke bagian akhir kolom teks** |
| Spasi dengan titik 3 4 5 6 | **Pilih dari posisi kursor ke bagian awal kolom teks** |
| Spasi dengan titik 1 2 3 4 5 | **Buka Setelan Cepat** |
| Spasi dengan titik 1 2 3 4 6 | **Edit label khusus** |
| Spasi dengan titik 1 2 3 5 6 | **Pilih kata sebelumnya** |
| Spasi dengan titik 1 2 4 5 6 | **Aktifkan atau nonaktifkan gulir otomatis** |
| Spasi dengan titik 1 3 4 5 6 | **Tampilkan pesan perangkat terbaru** |
| Spasi dengan titik 2 3 4 5 6 | **Pilih kata berikutnya** |
| Spasi dengan titik 1 2 3 4 5 6 | **Nonaktifkan penampil braille** |
| Spasi dengan titik 7 8 | **Buka atau tutup ruang kerja braille** |
| Spasi dengan titik 1 7 | **Pindah ke objek sebelumnya** |
| Spasi dengan titik 4 7 | **Pindah ke objek berikutnya** |
| Spasi dengan titik 3 7 | **Pindah ke objek yang memuatnya** |
| Spasi dengan titik 6 7 | **Pindah ke objek pertama di dalamnya** |

Spasi dengan titik 4 5 menekan Tab, dan Spasi dengan titik 2 4 5 menekan Shift+Tab. Lihat [](#commands-keyboard-keys) untuk tombol lainnya, serta untuk Control, Alt, dan Shift. Spasi dengan titik 1 6, 2 5, 3 6, dan 1 2 4 tidak menjalankan apa pun sampai Anda menetapkan perintah padanya.

Di braille singkat, sebuah kata diterjemahkan saat Anda mengetik Spasi. **Terjemahkan braille yang diketik sekarang**, di grup **Pengeditan teks**, menerjemahkan apa yang sudah Anda ketik tanpa mengetik Spasi. Perintah ini tidak memiliki tombol sampai Anda menetapkannya.

**Kunci atau buka kunci tombol penampil braille**, di grup **Kontrol dasar**, mengunci tombol penampil braille sehingga tombol tidak menjalankan apa pun sampai Anda menjalankan perintah itu lagi, misalnya saat Anda membawa penampil braille. Tombol terbuka kembali saat penampil braille terhubung lagi. Perintah ini tidak memiliki tombol sampai Anda menetapkannya.

Untuk mengubah tombol perintah apa pun, lihat [](#braille-displays-keys).

#### Memilih tombol untuk perintah {#braille-displays-keys}

1. Hubungkan penampil braille.
2. Buka **Braille** > **Penampil braille** > **Perintah penampil braille**.
3. Pilih grup, lalu pilih perintah.
4. Pilih **Ubah tombol**, lalu tekan tombol baru pada penampil braille: salah satu tombolnya, Spasi dengan titik, atau pada penampil braille EuroBraille, Backspace dengan titik.

Jika tombol tersebut sudah dipakai perintah lain, dialog menawarkan pemindahan tombol ke perintah baru. Setelah dipindahkan, perintah lama tidak lagi memiliki tombol. Setiap kombinasi Spasi, dan setiap tombol atau set tombol penampil braille, seperti rocker bar atau arah joystick, adalah tombol tersendiri, sehingga memberinya perintah lain tidak mengubah tombol lain dari perintahnya. **Reset** mengembalikan tombol default suatu perintah, dan **Reset semua tombol** melakukannya untuk semua perintah.

**Perintah SandFly** mencantumkan perintah yang dijalankan gerakan, seperti **Buka menu SandFly**, **Notifikasi**, atau **Baca dari atas**, menurut grup, sehingga Anda dapat menetapkan tombol penampil braille untuk masing-masing perintah. **Makro** dan **Skrip** mencantumkan grupnya terlebih dahulu, seperti setiap folder makro dan setiap aplikasi. Perintah tanpa tombol pada penampil braille yang terhubung tercantum dengan "Tidak ada tombol".

Tombol geser (panning) dan tombol routing tidak dapat diubah, kecuali arah kiri dan kanan joystick kanan pada penampil braille EuroBraille, serta arah kiri dan kanan pad navigasi pada Orbit Reader dan Orbit Writer. Tombol tanpa Spasi tetap mengetikkan titiknya di dalam kolom teks. Enter dan titik 8 saja membuat baris baru di kolom yang memiliki beberapa baris, seperti kolom pesan; di kolom lain, seperti kolom penelusuran, keduanya menekan Enter.

Pada penampil braille EuroBraille, Backspace dengan titik tidak menjalankan apa pun sampai Anda menetapkan perintah padanya. Tombol routing kursor memindahkan kursor dan mengaktifkan item. Menekan joystick kanan mengaktifkan item, dan mendorongnya ke kiri atau kanan menggeser tampilan. Mendorong joystick kiri ke kiri atau kanan berpindah per karakter, sedangkan ke atas atau bawah berpindah per kata.

Pada penampil braille Papenmeier BRAILLEX dengan sakelar, seperti model EL dan Elba, yang terhubung melalui USB, sakelar kiri dan kanan mengatur apa yang dilakukan bar saat sebuah sakelar didorong ke belakang atau ke depan. Jika kedua sakelar berada di tengah, atau keduanya didorong menjauh dari tengah, bar tetap menjalankan perintah biasanya.

| Sakelar | Bar atas dan bawah 1 | Bar atas dan bawah 2 | Bar kiri dan kanan 1 | Bar kiri dan kanan 2 |
| --- | --- | --- | --- | --- |
| Sakelar kiri belakang | **Mundurkan fokus navigasi atau sesuaikan kontrol pembacaan ke bawah** dan versi majunya | **Kontrol pembacaan sebelumnya** dan **Kontrol pembacaan berikutnya** | Judul sebelumnya dan berikutnya | Kontrol sebelumnya dan berikutnya |
| Sakelar kiri depan | **Buka penelusuran layar** dan **Tampilkan pesan perangkat terbaru** | **Buka perintah penampil braille** dan **Buka setelan penampil braille** | **Karakter sebelumnya** dan **Karakter berikutnya** | **Kata sebelumnya** dan **Kata berikutnya** |
| Sakelar kanan belakang | **Baris sebelumnya** dan **Baris berikutnya** | **Gulir mundur** dan **Gulir maju** | **Jendela sebelumnya** dan **Jendela berikutnya** | **Bagian atas halaman atau awal teks** dan **Bagian bawah halaman atau akhir teks** |
| Sakelar kanan depan | **Tekan panah atas** dan **Tekan panah bawah** | **Tekan Page Up** dan **Tekan Page Down** | **Tekan panah kiri** dan **Tekan panah kanan** | **Tekan Home** dan **Tekan End** |

Setiap posisi bar dengan sakelar adalah tombol tersendiri di **Perintah penampil braille**, seperti "BarUp1+LeftSwitchRear".

Pada Orbit Reader dan Orbit Writer, bagian tengah pad navigasi mengaktifkan item, kiri dan kanan menggeser tampilan, serta atas dan bawah berpindah per baris. Masing-masing dari kelima tombol ini dapat ditetapkan terpisah dari tombol lain pada perintahnya.

#### Penampil dari aplikasi lain {#braille-displays-other-apps}

Sebuah aplikasi dapat menyediakan penampil braille yang tidak dapat dihubungkan SandFly secara langsung, seperti tombol dan sel bawaan pada pencatat braille (braille notetaker). SandFly menggunakannya seperti penampil braille yang terhubung. Penampil braille yang hanya memiliki tombol tanpa sel juga dapat digunakan.

SandFly hanya menggunakan penampil dari aplikasi setelah Anda mengizinkannya. Saat SandFly menemukan aplikasi semacam itu, muncul dialog "Izinkan" (aplikasi) "menjadi penampil braille untuk SandFly?", disertai peringatan bahwa aplikasi tersebut akan dapat membaca semua yang ditampilkan dalam braille dan mengontrol perangkat. Pilih **Izinkan** atau **Jangan izinkan**. **Braille** > **Penampil braille** > **Penampil dari aplikasi lain** mencantumkan aplikasi-aplikasi ini. Di sana Anda dapat mengizinkan atau berhenti mengizinkan setiap aplikasi. Saat SandFly menggunakan salah satunya, sebuah notifikasi menunjukkan aplikasi yang sedang dipakai.

Penampil braille yang terhubung melalui Bluetooth atau USB selalu diutamakan. SandFly menggunakan penampil dari aplikasi hanya saat tidak ada penampil braille lain yang terhubung.

**Cerminkan penampil yang digunakan**, di bagian atas **Penampil dari aplikasi lain**, menampilkan sel penampil yang sedang digunakan di setiap penampil lain dari aplikasi secara bersamaan, dan tombol-tombolnya juga berfungsi. Setiap penampil menampilkan sel sebanyak yang dimilikinya; penggeseran tampilan mengikuti penampil yang sedang digunakan. Nonaktif secara default. SandFly menghubungkan satu penampil braille melalui Bluetooth atau USB pada satu waktu.

Untuk developer, API-nya dijelaskan di [](#api-braille-display).

#### Aplikasi yang memakai penampil braille {#braille-display-for-apps}

Aplikasi yang memiliki BRLTTY bawaan dapat memakai penampil braille yang terhubung. Contohnya LinDeck, yang meneruskan penampil ke pembaca layar desktop Linux di dalam LinDeck. Selama aplikasi memegang penampil, SandFly tidak memakainya. Aplikasi menerima tombol penampil seperti BRLTTY di komputer, dengan pengaturan tombol dari pembaca layar di aplikasi tersebut.

SandFly meminjamkan penampil ke sebuah aplikasi hanya setelah Anda mengizinkannya. Saat sebuah aplikasi pertama kali meminta, SandFly menampilkan notifikasi "Izinkan" (aplikasi) "memakai penampil braille Anda?". Notifikasi ini membuka peringatan bahwa aplikasi akan menerima setiap tombol yang ditekan di penampil, termasuk apa yang Anda ketik. Pilih **Izinkan** atau **Jangan izinkan**. **Braille** > **Penampil braille** > **Aplikasi yang memakai penampil braille** mencantumkan aplikasi ini. Di sana Anda dapat mengizinkan atau berhenti mengizinkan setiap aplikasi.

SandFly mengambil kembali penampil saat aplikasi mengembalikannya atau berhenti, dan selama perangkat terkunci.

Untuk developer, API-nya dijelaskan di [Using the braille display from another app](https://github.com/aaron-gh/SandFly/blob/master/docs/braille-display-access-api.md).

### Catatan braille {#braille-notes}

Catatan braille adalah catatan teks yang disimpan di SandFly, untuk ditulis dan dibaca dengan penampil braille atau keyboard braille. Buka **Braille** > **Catatan braille** di setelan SandFly, atau jalankan **Buka catatan braille**: perintah SandFly di grup **Braille** pada **Perintah**, dan perintah penampil braille di grup **Kontrol dasar**. Keduanya tidak memiliki gerakan atau tombol sampai Anda menetapkannya.

- **Catatan baru** membuka catatan kosong.
- **Buka file** membuat catatan dari file teks atau file BRF hingga 2 MB. File BRF ditampilkan di penampil braille sebagai selnya, tanpa terjemahan. Baris-barisnya digabungkan jika hanya dipotong agar muat dalam panjang barisnya, sehingga teks mengalir sesuai sel penampil braille Anda; paragraf, baris kosong, dan baris yang menjorok tetap seperti semula, dan pemisah halaman dihapus.
- Setiap catatan dicantumkan menurut baris pertamanya, dengan waktu terakhir diubah.

Catatan adalah kolom teks, yang disimpan saat Anda meninggalkannya. Catatan yang dibiarkan kosong dihapus. Menu **Opsi lainnya** berisi **Bagikan**, yang mengirim teks ke aplikasi lain, **Bagikan sebagai BRF**, yang mengirimnya sebagai file BRF dalam bahasa pembacaan dan tingkat braille penampil braille, dan **Hapus**. **Bagikan sebagai BRF** meminta **Sel per baris** dan **Baris per halaman** (0 untuk tanpa pemisah halaman), 40 dan 25 pertama kali, lalu angka yang terakhir Anda pilih; baris dipotong di antara kata.

### Kamus braille dan kamus simbol {#braille-dictionaries}

**Braille** > **Kamus braille** mengubah teks di penampil braille, misalnya mengganti simbol dengan kata, atau menghilangkan teks dari tampilan. Entrinya terpisah dari kamus ucapan, yang mengubah cara teks diucapkan.

1. Pilih **Tambahkan pengganti**.
2. Masukkan **Teks** dan, di **Ucapkan sebagai**, apa yang ditampilkan sebagai gantinya. Kosongkan **Ucapkan sebagai** untuk menghilangkan teks dari tampilan.
3. Untuk menggunakan entri di satu aplikasi saja, pilih **Semua aplikasi** di bawah **Aplikasi**, lalu pilih aplikasinya.
4. Pilih **Hanya kata utuh** atau **Ekspresi reguler** jika perlu. Lihat [](#speech-regular-expressions).
5. Pilih **Oke**.

Entri diterapkan secara berurutan. Seperti di kamus ucapan, layar ini mencantumkan **Semua aplikasi** dan setiap aplikasi yang memiliki entri, beserta jumlah entrinya. Pilih salah satunya untuk membuka entrinya. Teks yang sedang Anda ketik serta layar kamus ucapan, kamus simbol, dan kamus braille ditampilkan apa adanya. **Ekspor ke file** dan **Impor dari file** menyimpan dan membaca daftar.

**Braille** > **Kamus simbol** membuka daftar yang sama dengan **Ucapan** > **Kamus simbol**: simbol atau urutan simbol yang diganti dalam ucapan maupun di penampil braille, seperti tanda titik yang diganti dengan spasi. Sebuah entri cocok dengan teks persisnya di mana saja, termasuk langsung setelah sebuah kata, dan diterapkan setelah kamus braille. Lihat [](#speech).
