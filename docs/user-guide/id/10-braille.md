## Braille {#braille}

SandFly menyediakan tiga fitur braille: keyboard braille di layar untuk mengetik dalam braille enam titik atau delapan titik; perintah braille, yang menjalankan perintah SandFly lewat sel braille yang diketik di layar; dan dukungan penampil braille refreshable yang terhubung melalui Bluetooth atau USB atau disediakan aplikasi lain.

Setelan braille ada di **Braille** pada setelan SandFly. Layar ini berisi:

- **Penampil braille**: lihat [](#braille-displays).
- **Keyboard braille**: lihat [](#braille-keyboard). Jika perangkat tidak dapat melacak lima jari atau lebih secara bersamaan dan tidak ada penampil braille yang terhubung, item ini tidak tersedia, dengan ringkasan "Perangkat Anda tidak mendukung keyboard braille".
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

Geser ke atas dengan tiga jari membuka **Opsi keyboard braille**: **Beralih ke bahasa berikutnya**, **Beralih ke** **Braille** singkat atau tidak singkat, **Perbarui posisi titik**, **Tinjau gerakan**, **Buka tutorial**, dan **Setelan**.

Di kolom tanpa tindakan khusus atau dengan tindakan kirim, seperti kolom pesan di Telegram, WhatsApp, dan Messages, Kirim teks menekan tombol kirim di sebelah kolom. Jika **Biarkan keyboard tetap terbuka setelah mengirim** aktif, keyboard braille tetap terbuka untuk pesan berikutnya. Di kolom lain, atau jika tidak ada tombol kirim, Kirim teks menjalankan tindakan kolom, seperti telusuri atau berikutnya, atau menekan Enter, lalu menyembunyikan keyboard braille agar fokus dapat berpindah.

Jika Anda menggeser ke kontrol lain sebelum keyboard braille terbuka, SandFly mengembalikan fokus ke kolom teks sebelum menjalankan setiap perintah. Dengan begitu, gerakan kursor dan pengeditan tetap berlaku di kolom teks.

#### Mengubah gerakan keyboard braille {#braille-keyboard-gestures}

1. Buka **Braille** > **Keyboard braille** > **Gerakan**.
2. Pilih grup: **Kontrol dasar**, **Pergerakan kursor**, **Pemilihan dan pengeditan teks**, atau **Pemeriksaan tata bahasa**.
3. Pilih tindakan, lalu pilih **Ubah gerakan**, **Reset ke default**, atau **Hapus gerakan**.
4. Untuk **Ubah gerakan**, keyboard braille akan terbuka. Lakukan gerakan baru, lalu ulangi gerakan itu untuk mengonfirmasi. Untuk membatalkan, geser ke bawah dengan dua jari.
5. Sebuah dialog juga menawarkan gerakan yang dicerminkan untuk tindakan tersebut. Pilih **Gunakan gerakan yang dicerminkan** atau **Lewati**.

Jika gerakan baru sudah menjalankan tindakan lain, SandFly mengumumkan nama tindakan tersebut. Ulangi gerakan untuk menggantinya. **Reset semua gerakan** mengembalikan semua tindakan ke gerakan defaultnya.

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

Untuk beralih ke bahasa berikutnya saat mengetik, tahan titik 4, 5, dan 6 lalu geser ke bawah. SandFly memulihkan status braille singkat seperti saat terakhir Anda menggunakan bahasa tersebut, lalu mengumumkan bahasa dan tingkatnya. Ucapan beralih ke profil suara pertama Anda dalam bahasa baru. Jika tidak ada profil seperti itu, ucapan kembali ke **Default SandFly**. Braille Unicode tetap menggunakan suara yang sedang dipakai. Lihat [](#speech).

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
- **Kembali ke keyboard sebelumnya**: saat Anda menyembunyikan keyboard braille dengan **Sembunyikan keyboard**, atau meninggalkan kolom teksnya, SandFly kembali ke keyboard yang Anda pakai sebelumnya. **Beralih ke keyboard berikutnya** juga kembali ke keyboard itu. Kirim teks, mematikan layar, dan memutar layar tidak mengganti keyboard. Buka kembali keyboard braille dengan **Ganti ke keyboard braille**. Setelan ini tidak berlaku saat penampil braille tersambung. Nonaktif secara default.
- **Awali kalimat dengan huruf kapital**: mengetikkan huruf pertama kalimat sebagai huruf kapital, di awal kolom, setelah baris baru, dan setelah titik, tanda tanya, atau tanda seru yang diikuti spasi. Setelan ini tidak mengubah kolom sandi, alamat email, alamat web, atau angka. Nonaktif secara default.

Keyboard braille menggunakan efek getaran yang sama dengan bagian SandFly lainnya. Saat Anda mengirim teks, perangkat bergetar seperti saat menutup atau mengganti keyboard. Menghapus karakter memiliki getaran tersendiri. Saat Anda menghapus di kolom kosong, perangkat bergetar lembut lalu memudar.

Saat keyboard braille ditampilkan, gerakan hanya menjalankan perintah yang tidak membuka jendela, seperti navigasi, kontrol pembacaan, dan **Dikte**. Dengan begitu, tidak ada jendela yang menutupi keyboard. Perintah braille tetap dapat terbuka di atas keyboard. Lihat [](#braille-commands).

### Perintah braille {#braille-commands}

Perintah braille memungkinkan Anda menjalankan perintah SandFly dengan mengetik sel braille di layar, seperti pada keyboard braille. Dari perintah braille Anda juga dapat mencari aplikasi berdasarkan nama, menemukan teks di layar, dan beralih ke keyboard braille. Perintah braille memerlukan Android 11 atau lebih baru, dan tidak tersedia di jam tangan.

#### Menggunakan perintah braille {#braille-commands-use}

Tampilkan perintah braille dengan salah satu cara berikut:

- Jalankan perintah **Perintah braille**, di grup **Braille** pada **Perintah**. Perintah ini tidak memiliki gerakan secara default. Lihat [](#commands).
- Pada keyboard braille, tahan titik 4, 5, dan 6 lalu geser ke kiri.

Bunyi lonceng diputar, lalu SandFly mengumumkan "Perintah braille" beserta nama profil perintah braille yang sedang digunakan. Titik-titik menutupi layar, ditata seperti di keyboard braille. Ketik satu sel untuk menjalankan perintahnya. Untuk sel tanpa perintah, SandFly mengumumkan "Tidak ada perintah untuk" diikuti titik-titiknya.

Perintah braille tetap terbuka setelah setiap perintah, hingga Anda menggeser ke bawah dengan dua jari atau layar mati. Perintah yang membuka menu atau dialog SandFly akan menutup perintah braille. Perintah braille tidak tampil di atas layar kunci.

Tahan titik 4, 5, dan 6 lalu geser ke kiri untuk beralih ke mode berikutnya. Urutannya dari perintah braille ke pencarian aplikasi, lalu ke keyboard braille jika kolom teks sedang diedit. Jika tidak ada kolom teks yang sedang diedit, mode kembali ke perintah braille. Saat Anda membuka kolom teks dari perintah braille, keyboard braille akan terbuka, dan perintah braille tampil kembali saat keyboard braille ditutup.

Sel defaultnya adalah:

| Sel | Perintah |
| --- | --- |
| Titik 4 | **Item berikutnya** |
| Titik 1 | **Item sebelumnya** |
| Titik 5 6 | **Kontrol pembacaan berikutnya** |
| Titik 2 3 | **Kontrol pembacaan sebelumnya** |
| Titik 5 | **Turunkan atau majukan kontrol pembacaan** |
| Titik 2 | **Naikkan atau mundurkan kontrol pembacaan** |
| Titik 3 6 | **Aktifkan** |
| Titik 1 2 | **Kembali** |
| Titik 1 2 5 | **Layar utama** |
| Titik 1 2 4 | **Temukan teks** |
| Titik 1 2 4 6 | **Temukan teks berikutnya** |
| Titik 1 3 4 5 | **Temukan teks sebelumnya** |
| Titik 1 2 3 5 | **Aplikasi terbaru** |
| Titik 1 2 3 4 5 | **Setelan Cepat** |
| Titik 2 3 4 5 | **Fokus pada item pertama di layar** |
| Titik 1 5 | **Fokus pada item terakhir di layar** |
| Titik 1 3 4 | **Buka menu SandFly** |

#### Mencari aplikasi {#braille-commands-apps}

Di pencarian aplikasi, ketik nama aplikasi dalam braille tidak singkat sesuai bahasa keyboard braille. SandFly mengumumkan aplikasi pertama yang namanya, atau salah satu kata dalam namanya, diawali huruf yang Anda ketik, seperti "Kalender, 1 dari 3". Sel yang tidak cocok dengan aplikasi mana pun akan dibuang, dan SandFly mengumumkan "Tidak ada aplikasi".

- Geser ke bawah atau ke atas untuk aplikasi berikutnya atau sebelumnya.
- Geser ke kiri untuk menghapus sel terakhir, dan geser ke kiri dengan dua jari untuk mengosongkan.
- Geser ke atas dengan dua jari untuk membuka aplikasi, atau geser ke atas dengan tiga jari untuk membukanya dalam layar terpisah. Jika Anda membuka pencarian aplikasi dari perintah braille, perintah braille tampil kembali di atas aplikasi.
- Tahan titik 4, 5, dan 6 lalu geser ke bawah untuk beralih ke bahasa keyboard braille berikutnya, seperti di keyboard braille. Sel yang sudah diketik dikosongkan.
- Geser ke bawah dengan dua jari untuk menutup.

Pencarian aplikasi menutup setelah 15 detik tanpa sentuhan. Untuk membuka pencarian aplikasi secara langsung, jalankan **Ketik nama aplikasi dalam braille untuk membukanya**, di grup **Tindakan sistem** pada **Perintah**. Untuk mengetik nama aplikasi di keyboard fisik, lihat [](#keyboards-app-search).

#### Menemukan teks di layar {#braille-commands-find}

**Temukan teks**, **Temukan teks berikutnya**, dan **Temukan teks sebelumnya** berada di grup **Braille** pada **Perintah**, dan memiliki sel braille secara default.

1. Jalankan **Temukan teks**. SandFly mengumumkan "Ketik teks yang dicari".
2. Ketik teks dalam braille tidak singkat. Geser ke kanan untuk spasi, geser ke kiri untuk menghapus, dan geser ke kiri dengan dua jari untuk mengosongkan. Tahan titik 4, 5, dan 6 lalu geser ke bawah untuk beralih ke bahasa keyboard braille berikutnya. Peralihan ini mengosongkan teks yang sudah diketik.
3. Geser ke atas atau ke kanan dengan dua jari. Fokus berpindah ke item berikutnya yang memuat teks tersebut.

Saat mencapai bagian bawah layar, **Temukan teks** melanjutkan pencarian dari atas, dan SandFly mengumumkan "Kembali ke awal". **Temukan teks berikutnya** dan **Temukan teks sebelumnya** kembali mencari teks yang sama setelah atau sebelum item yang difokuskan, tanpa kembali ke awal. Jika belum ada teks yang ditemukan, keduanya memulai seperti **Temukan teks**. Geser ke bawah dengan dua jari untuk keluar tanpa mencari. SandFly menyimpan teks pencarian sampai perintah braille ditutup.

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

#### Menghubungkan penampil braille {#braille-displays-connect}

1. Buka **Braille** > **Penampil braille**.
2. Aktifkan **Gunakan penampil braille**. Jika SandFly memerlukan izin, seperti Perangkat di sekitar, atau Bluetooth nonaktif, spanduk di bagian atas menunjukkan langkah yang perlu dilakukan.
3. Aktifkan Bluetooth pada penampil braille, atau hubungkan dengan kabel USB.
4. Di bawah **Perangkat**, pilih penampil braille, lalu pilih **Hubungkan**. Jika penampil braille tidak tercantum, pilih **Cari perangkat baru**.

Penampil braille di daftar berstatus **Aktif** saat terhubung, **Disimpan, tersedia** atau **Tersedia** saat siap dihubungkan, atau **Disimpan** saat berada di luar jangkauan. Pilih penampil braille tersimpan untuk **Putuskan** atau **Lupakan**. Saat **Hubungkan otomatis** aktif, penampil braille tersimpan terhubung secara otomatis saat berada di dekat perangkat. Setelan ini aktif secara default.

Di Android 15 dan lebih baru, SandFly juga terhubung ke penampil braille yang menggunakan standar braille HID melalui Bluetooth. Daftar menampilkan setiap perangkat Bluetooth yang menyediakan HID, sehingga perangkat HID lain, seperti keyboard, dapat ikut muncul. Saat menghubungkan, SandFly memeriksa apakah perangkat tersebut memang penampil braille.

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
- **Kode braille matematika**: **Nemeth** atau **UEB teknis**, untuk persamaan dan LaTeX di penampil braille. Defaultnya **Nemeth** jika bahasa perangkat Inggris (Amerika Serikat), dan **UEB teknis** untuk bahasa lain. Lihat [](#reading-math). Untuk menjelajahi persamaan dengan tombol penampil braille, lihat [](#reading-math-explore).
- **Tampilkan LaTeX sebagai matematika**: menampilkan LaTeX di item yang bukan kolom teks sebagai braille matematika, yaitu Nemeth di antara indikator pembuka dan penutup Nemeth Code. Aktif secara default; jika nonaktif, LaTeX ditampilkan apa adanya.
- **Perintah penampil braille**: tombol untuk setiap perintah. Lihat [](#braille-displays-keys).
- **Elemen braille**: singkatan yang ditampilkan penampil braille untuk item di layar, seperti "btn" untuk tombol atau "lnk" untuk tautan.
- **Berlatih perintah penampil braille**: saat penampil braille terhubung, tekan sebuah tombol untuk mendengar perintahnya.

Grup **Umum** berisi:

- **Hubungkan otomatis**: lihat [](#braille-displays-connect).
- **Sembunyikan keyboard virtual**: menyembunyikan keyboard di layar lainnya saat penampil braille terhubung. Keyboard braille tetap menampilkan bilahnya, karena ketikan dari penampil braille masuk ke kolom teks melalui keyboard ini. Nonaktif secara default.
- **Tampilkan item berikutnya di penampil multibaris** dan **Area grafis Dot Pad**: lihat [](#braille-displays-multi-line).
- **Gulir otomatis**: memajukan tampilan dengan kecepatan tertentu. Tekan Spasi dengan titik 1, 2, 4, 5, dan 6 untuk mengaktifkan atau menonaktifkannya. Tekan Spasi dengan titik 4 untuk memperpanjang durasi, atau dengan titik 1 untuk memperpendeknya. **Sesuaikan durasi tampilan secara otomatis** mengubah durasi sesuai panjang teks, dan **Durasi tampilan default** mengatur durasinya.
- **Penampil dari aplikasi lain**: lihat [](#braille-displays-other-apps).
- **Aplikasi yang memakai penampil braille**: lihat [](#braille-display-for-apps).
- **Setelan lanjutan**: **Balik tombol geser ke atas dan geser ke bawah**, **Tampilkan output braille di layar**, **Durasi pesan** (**Pendek**, **Sedang**, atau **Panjang**), **Kursor berkedip setiap** (dari **Tidak pernah** hingga 2 detik, dengan default 0,75 detik), **Tampilkan kursor pada item yang tidak dapat diedit** (aktif secara default), **Tampilkan pesan perangkat**, yang menampilkan pesan seperti notifikasi dan panggilan masuk pada penampil braille, dan **Simpan pesan perangkat**, yang menyimpan daftar pesan tersebut. Buka daftar itu dengan Spasi dan titik 1, 3, 4, 5, 7, dan 8.

Perintah **Buka setelan penampil braille**, di grup **Braille** pada **Perintah**, membuka setelan ini. Pintasan keyboard **Beralih antara singkat (tingkat 2) dan tidak singkat (tingkat 1)** dan **Tampilkan atau sembunyikan braille di layar untuk penampil braille yang terhubung** mengubah tingkat braille dan **Tampilkan output braille di layar** dari keyboard fisik. Lihat [](#appendix-keyboard-shortcuts).

#### Memilih tombol untuk perintah {#braille-displays-keys}

1. Hubungkan penampil braille.
2. Buka **Braille** > **Penampil braille** > **Perintah penampil braille**.
3. Pilih grup, lalu pilih perintah.
4. Pilih **Ubah tombol**, lalu tekan tombol baru pada penampil braille: salah satu tombolnya, Spasi dengan titik, atau pada penampil braille EuroBraille, Backspace dengan titik.

Jika tombol tersebut sudah dipakai perintah lain, dialog menawarkan pemindahan tombol ke perintah baru. Setelah dipindahkan, perintah lama tidak lagi memiliki tombol. **Reset** mengembalikan tombol default suatu perintah, dan **Reset semua tombol** melakukannya untuk semua perintah.

**Perintah SandFly** mencantumkan perintah yang dijalankan gerakan, seperti **Buka menu SandFly**, **Notifikasi**, atau **Baca dari atas**, menurut grup, sehingga Anda dapat menetapkan tombol penampil braille untuk masing-masing perintah. **Makro** dan **Skrip** mencantumkan grupnya terlebih dahulu, seperti setiap folder makro dan setiap aplikasi. Perintah tanpa tombol pada penampil braille yang terhubung tercantum dengan "Tidak ada tombol".

Tombol geser (panning) dan tombol routing tidak dapat diubah, kecuali arah kiri dan kanan joystick kanan pada penampil braille EuroBraille, serta arah kiri dan kanan pad navigasi pada Orbit Reader dan Orbit Writer. Tombol tanpa Spasi tetap mengetikkan titiknya di dalam kolom teks. Enter dan titik 8 saja membuat baris baru di kolom yang memiliki beberapa baris, seperti kolom pesan; di kolom lain, seperti kolom penelusuran, keduanya menekan Enter.

Pada penampil braille EuroBraille, Spasi dengan titik 2, 3, 5, atau 6, serta Backspace dengan titik, tidak menjalankan apa pun sampai Anda menetapkan perintah padanya. Tombol routing kursor memindahkan kursor dan mengaktifkan item. Menekan joystick kanan mengaktifkan item, dan mendorongnya ke kiri atau kanan menggeser tampilan. Mendorong joystick kiri ke kiri atau kanan berpindah per karakter, sedangkan ke atas atau bawah berpindah per kata.

Pada Orbit Reader dan Orbit Writer, bagian tengah pad navigasi mengaktifkan item, kiri dan kanan menggeser tampilan, serta atas dan bawah berpindah per baris. Masing-masing dari kelima tombol ini dapat ditetapkan terpisah dari tombol lain pada perintahnya.

#### Penampil dari aplikasi lain {#braille-displays-other-apps}

Sebuah aplikasi dapat menyediakan penampil braille yang tidak dapat dihubungkan SandFly secara langsung, seperti tombol dan sel bawaan pada pencatat braille (braille notetaker). SandFly menggunakannya seperti penampil braille yang terhubung. Penampil braille yang hanya memiliki tombol tanpa sel juga dapat digunakan.

SandFly hanya menggunakan penampil dari aplikasi setelah Anda mengizinkannya. Saat SandFly menemukan aplikasi semacam itu, muncul dialog "Izinkan" (aplikasi) "menjadi penampil braille untuk SandFly?", disertai peringatan bahwa aplikasi tersebut akan dapat membaca semua yang ditampilkan dalam braille dan mengontrol perangkat. Pilih **Izinkan** atau **Jangan izinkan**. **Braille** > **Penampil braille** > **Penampil dari aplikasi lain** mencantumkan aplikasi-aplikasi ini. Di sana Anda dapat mengizinkan atau berhenti mengizinkan setiap aplikasi. Saat SandFly menggunakan salah satunya, sebuah notifikasi menunjukkan aplikasi yang sedang dipakai.

Penampil braille yang terhubung melalui Bluetooth atau USB selalu diutamakan. SandFly menggunakan penampil dari aplikasi hanya saat tidak ada penampil braille lain yang terhubung.

Untuk developer, API-nya dijelaskan di [](#api-braille-display).

#### Aplikasi yang memakai penampil braille {#braille-display-for-apps}

Aplikasi yang memiliki BRLTTY bawaan dapat memakai penampil braille yang terhubung. Contohnya LinDeck, yang meneruskan penampil ke pembaca layar desktop Linux di dalam LinDeck. Selama aplikasi memegang penampil, SandFly tidak memakainya. Aplikasi menerima tombol penampil seperti BRLTTY di komputer, dengan pengaturan tombol dari pembaca layar di aplikasi tersebut.

SandFly meminjamkan penampil ke sebuah aplikasi hanya setelah Anda mengizinkannya. Saat sebuah aplikasi pertama kali meminta, SandFly menampilkan notifikasi "Izinkan" (aplikasi) "memakai penampil braille Anda?". Notifikasi ini membuka peringatan bahwa aplikasi akan menerima setiap tombol yang ditekan di penampil, termasuk apa yang Anda ketik. Pilih **Izinkan** atau **Jangan izinkan**. **Braille** > **Penampil braille** > **Aplikasi yang memakai penampil braille** mencantumkan aplikasi ini. Di sana Anda dapat mengizinkan atau berhenti mengizinkan setiap aplikasi.

SandFly mengambil kembali penampil saat aplikasi mengembalikannya atau berhenti, dan selama perangkat terkunci.

Untuk developer, API-nya dijelaskan di [Using the braille display from another app](https://github.com/aaron-gh/SandFly/blob/master/docs/braille-display-access-api.md).

### Kamus braille dan kamus simbol {#braille-dictionaries}

**Braille** > **Kamus braille** mengubah teks di penampil braille, misalnya mengganti simbol dengan kata, atau menghilangkan teks dari tampilan. Entrinya terpisah dari kamus ucapan, yang mengubah cara teks diucapkan.

1. Pilih **Tambahkan pengganti**.
2. Masukkan **Teks** dan, di **Ucapkan sebagai**, apa yang ditampilkan sebagai gantinya. Kosongkan **Ucapkan sebagai** untuk menghilangkan teks dari tampilan.
3. Untuk menggunakan entri di satu aplikasi saja, pilih **Semua aplikasi** di bawah **Aplikasi**, lalu pilih aplikasinya.
4. Pilih **Hanya kata utuh** atau **Ekspresi reguler** jika perlu. Lihat [](#speech-regular-expressions).
5. Pilih **Oke**.

Entri diterapkan secara berurutan. Seperti di kamus ucapan, layar ini mencantumkan **Semua aplikasi** dan setiap aplikasi yang memiliki entri, beserta jumlah entrinya. Pilih salah satunya untuk membuka entrinya. Teks yang sedang Anda ketik serta layar kamus ucapan, kamus simbol, dan kamus braille ditampilkan apa adanya. **Ekspor ke file** dan **Impor dari file** menyimpan dan membaca daftar.

**Braille** > **Kamus simbol** membuka daftar yang sama dengan **Ucapan** > **Kamus simbol**: simbol atau urutan simbol yang diganti dalam ucapan maupun di penampil braille, seperti tanda titik yang diganti dengan spasi. Sebuah entri cocok dengan teks persisnya di mana saja, termasuk langsung setelah sebuah kata, dan diterapkan setelah kamus braille. Lihat [](#speech).
