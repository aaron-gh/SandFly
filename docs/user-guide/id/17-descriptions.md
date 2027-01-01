## Deskripsi gambar dan layar {#descriptions}

SandFly dapat mendeskripsikan gambar yang difokuskan, seluruh layar, dan apa yang terlihat oleh kamera belakang. SandFly juga dapat menjawab pertanyaan tentang ketiganya. Deskripsi berasal dari salah satu sumber berikut:

- Layanan AI, seperti Gemini, Claude, atau OpenAI, dengan kunci API milik Anda. Lihat [](#descriptions-ai-services).
- SandFly Pro, tanpa kunci API. Lihat [](#pro).
- Model yang berjalan di ponsel, tanpa mengirim data apa pun melalui jaringan. Lihat [](#descriptions-on-device).

Teks dalam gambar dikenali langsung di ponsel dan tidak memerlukan sumber mana pun di atas.

Setelan deskripsi berada di dua layar. **Deskripsi gambar dan layar** mengaktifkan deskripsi dan membuka Pengenalan langsung. **Layanan AI** memilih layanan pembuat deskripsi. Deskripsi memerlukan ponsel atau tablet, dan tidak tersedia di jam tangan dan TV.

### Menyiapkan deskripsi gambar dan layar {#descriptions-set-up}

1. Siapkan layanan AI, SandFly Pro, atau AI di perangkat. Lihat [](#descriptions-set-up-service), [](#pro), atau [](#descriptions-on-device-download).
2. Buka **Deskripsi gambar dan layar** lalu aktifkan **Deskripsi gambar mendetail**.
3. Baca dialog tentang data yang dikirim dan tujuannya, lalu pilih **Aktifkan**.

Jika Anda menjalankan **Deskripsikan gambar** saat **Deskripsi gambar mendetail** nonaktif, SandFly menampilkan dialog **Dapatkan deskripsi gambar mendetail?**. **Aktifkan** mengaktifkan setelan tersebut lalu mendeskripsikan gambar. **Lain kali** membiarkan setelan tetap nonaktif, dan SandFly hanya membacakan teks dalam gambar.

Saat pertama kali Anda menjalankan **Deskripsikan layar**, SandFly menampilkan dialog **Deskripsi layar** yang menjelaskan bahwa screenshot akan dikirim. Pilih **Aktifkan** untuk mendeskripsikan layar.

### Setelan deskripsi gambar dan layar {#descriptions-settings}

**Deskripsi gambar dan layar** memiliki setelan berikut:

- **Deskripsi gambar mendetail** (nonaktif secara default): **Deskripsikan gambar** mengirim gambar yang difokuskan ke layanan AI untuk deskripsi atau ke model di perangkat, lalu menerima deskripsi lengkap.
- **Layanan AI untuk deskripsi**: layanan AI dan model yang mendeskripsikan gambar dan layar, menjawab pertanyaan tentang keduanya, dan mendeskripsikan tampilan kamera di Pengenalan langsung. Lihat [](#descriptions-service-per-use).
- **Simpan deskripsi** (aktif secara default): SandFly menyimpan deskripsi yang didapat **Deskripsikan gambar** dan **Deskripsikan layar** di ponsel, dan memakai kembali deskripsi tersimpan untuk gambar atau layar yang sama tanpa mengirim permintaan. Lihat [](#descriptions-describe-image).
- **Hapus deskripsi tersimpan**: menghapus semua deskripsi tersimpan.
- **Deskripsi otomatis untuk teks dalam gambar**: SandFly membacakan teks dalam gambar saat fokus berpindah ke gambar. Pilih **Semua gambar**, **Hanya gambar tidak berlabel** (default), atau **Jangan deskripsikan gambar**. Teks dikenali di ponsel.
- **Aksara pengenalan teks**: aksara yang dibaca oleh pengenalan teks di ponsel untuk bahasa tanpa model pengenalan teks: **Otomatis** (default), **Latin**, **Dewanagari**, **Tionghoa**, **Jepang**, atau **Korea**. Lihat [](#descriptions-text-models).
- **Model pengenalan teks**: mengunduh dan menghapus model pengenalan teks untuk bahasa yang ditulis dalam aksara Sirilik, Arab, Ibrani, Yunani, Thai, dan aksara lainnya. Lihat [](#descriptions-text-models). Tidak tersedia di jam tangan.
- **Pengenalan langsung**: membuka layar Pengenalan langsung. Lihat [](#descriptions-live-recognition). Hanya tersedia di perangkat dengan kamera.
- **Ambil foto dan deskripsikan** > **Panduan posisi kamera** (nonaktif secara default) dan **Nyalakan senter saat gelap** (nonaktif secara default): lihat [](#descriptions-take-picture-framing). Hanya tersedia di perangkat dengan kamera.

### Model pengenalan teks {#descriptions-text-models}

Pengenalan teks di ponsel membaca huruf Latin, Tionghoa, Jepang, Korea, dan Dewanagari. Aksara Tionghoa, Jepang, Korea, atau Dewanagari dibaca saat bahasa ucapan atau salah satu bahasa ponsel memakai aksara tersebut. Jika semua bahasa ini berhuruf Latin, aksara dipilih dari bahasa pertama yang memakai salah satu dari empat aksara ini, di **Ucapan** > **Suara menurut bahasa** atau di keyboard yang diaktifkan, seperti bahasa Nepali untuk Dewanagari. Huruf Latin selalu dibaca bersama setiap aksara ini. Untuk membaca salah satu aksara ini apa pun bahasanya, pilih aksaranya di **Deskripsi gambar dan layar** > **Aksara pengenalan teks**. **Otomatis** (default) memilih aksara berdasarkan bahasa. Untuk aksara lain, pengenalan teks memakai model bahasa yang perlu Anda unduh lebih dulu. Model tersedia untuk:

- Sirilik: Rusia, Ukraina, Belarus, Bulgaria, Serbia, Makedonia, Kazakh, Kirgiz, Tajik, Mongolia, Tatar, serta Uzbek dan Azerbaijan dalam aksara Sirilik. Bahasa lain beraksara Sirilik memakai model Rusia.
- Aksara Arab: Arab, Persia, Urdu, Pashto, Sindhi, dan Uighur.
- Aksara Ibrani: Ibrani dan Yiddish.
- Aksara Asia Selatan dan Asia Tenggara: Bangla, Assam, Punjabi, Gujarati, Oriya, Tamil, Telugu, Kannada, Malayalam, Sinhala, Thai, Lao, Khmer, Burma, Tibet, Dzongkha, dan Dhivehi.
- Aksara lainnya: Yunani, Armenia, Georgia, Amhara, Tigrinya, Suryani, Cherokee, dan Inuktitut.

SandFly menggunakan model bahasa ucapan, atau model bahasa ponsel pertama, yang ditulis dalam salah satu aksara ini, juga saat **Aksara pengenalan teks** diatur ke sebuah aksara. Tanpa model, SandFly hanya membaca huruf Latin atau aksara yang dipilih di **Aksara pengenalan teks**, dan mengucapkan satu kali bahwa model belum diunduh.

1. Buka **Deskripsi gambar dan layar** > **Model pengenalan teks**.
2. Pilih bahasa. Ukuran modelnya ditampilkan di bawah nama bahasa. Pada unduhan pertama, model huruf Latin ikut diunduh, sehingga teks dalam kedua aksara dapat dibaca. Saat memakai data seluler, dialog konfirmasi berisi ukuran unduhan terbuka lebih dulu.

Untuk menghentikan unduhan, pilih bahasa yang sama. Untuk menghapus model, pilih bahasa yang sudah diunduh, lalu **Hapus**. Model huruf Latin dihapus bersama bahasa terakhir.

Model berasal dari proyek Tesseract OCR dan dibaca oleh Tesseract di ponsel. Pengenalan dengan model ini lebih lambat daripada pengenalan aksara lain.

### Mendeskripsikan gambar {#descriptions-describe-image}

1. Pindahkan fokus ke gambar.
2. Jalankan **Deskripsikan gambar**. Perintah ini ada di menu SandFly, dan Anda dapat menetapkannya ke gerakan atau tombol. Lihat [](#descriptions-commands).

SandFly membuka jendela **Deskripsi gambar** berisi deskripsi dan teks yang ditemukan dalam gambar. Di jendela ini, Anda dapat menyalin deskripsi, memberi peringkat, dan mengajukan pertanyaan tentang gambar. Lihat [](#descriptions-questions).

Jika deskripsi mendetail tidak dapat dibuat, SandFly membacakan teks dalam gambar dan menyebutkan alasannya, misalnya "Tidak bisa mendapatkan deskripsi gambar yang lebih mendetail" beserta alasannya, atau "Hubungkan ke internet untuk mendapatkan deskripsi gambar yang lebih mendetail."

Agar deskripsi dibacakan lantang tanpa membuka jendela, jalankan **Ucapkan deskripsi gambar** sebagai gantinya.

Dengan layanan AI atau SandFly Pro, **Deskripsikan gambar**, **Ucapkan deskripsi gambar**, **Deskripsikan layar**, dan **Ucapkan deskripsi layar** membacakan deskripsi kalimat demi kalimat selagi deskripsi diterima. Jendela terbuka saat teks pertama tiba dan terisi seiring datangnya sisa deskripsi; teks dan ikon yang dikenali di ponsel ditambahkan di akhir. Geseran atau perintah yang menghentikan ucapan akan menghentikan sisa kalimat, tetapi jendela tetap menerima seluruh deskripsi, dan seluruh deskripsi tetap disimpan. Jawaban atas pertanyaan, Pengenalan langsung, dan AI di perangkat memberikan seluruh jawaban sekaligus.

Saat **Simpan deskripsi** aktif, SandFly menyimpan setiap deskripsi di ponsel. Saat Anda menjalankan **Deskripsikan gambar**, **Ucapkan deskripsi gambar**, **Deskripsikan layar**, atau **Ucapkan deskripsi layar** kembali pada gambar atau layar yang persis sama, SandFly langsung menampilkan atau mengucapkan deskripsi tersimpan, tanpa mengirim permintaan ke layanan AI, SandFly Pro, atau model di perangkat. Gambar dianggap sama hanya jika setiap pikselnya sama. Jadi, gambar yang sama dengan ukuran tampilan berbeda, atau layar yang berubah di luar bilah status dan bilah navigasi, mendapatkan deskripsi baru. Deskripsi tersimpan hanya diberikan selama **Bahasa jawaban AI** sama dengan saat deskripsi dibuat.

Untuk mengganti deskripsi tersimpan dengan deskripsi baru, jalankan ulang perintah yang sama dalam 2 menit. Deskripsi baru menggantikan deskripsi tersimpan. SandFly menyimpan hingga 2.000 deskripsi. Saat jumlahnya melebihi batas, SandFly menghapus deskripsi yang paling jarang digunakan lebih dulu. Pertanyaan tentang gambar atau layar selalu dikirim.

### Mendeskripsikan layar {#descriptions-describe-screen}

Jalankan **Deskripsikan layar**. SandFly mengambil screenshot, mengirimkannya bersama item di layar, lalu membuka jendela **Deskripsi layar** berisi deskripsi layar. Di jendela ini, Anda dapat mengajukan pertanyaan tentang layar. Lihat [](#descriptions-questions).

Agar deskripsi dibacakan lantang tanpa membuka jendela, jalankan **Ucapkan deskripsi layar** sebagai gantinya.

**Deskripsikan layar** hanya tersedia jika bahasa ponsel Anda didukung. Screenshot jendela aman, seperti di beberapa aplikasi perbankan, tidak dapat diambil.

### Membaca teks dalam gambar atau di layar {#descriptions-read-text}

**Baca teks dalam gambar** membacakan teks dalam item yang difokuskan, dan **Baca teks di layar** membacakan teks di seluruh layar. SandFly mengambil screenshot, mengenali teks di ponsel, lalu membacakannya dari atas ke bawah. Teks dalam aksara Sirilik, Arab, Ibrani, Yunani, Thai, dan aksara lainnya memerlukan model bahasanya. Lihat [](#descriptions-text-models).

Layanan AI untuk deskripsi, SandFly Pro, atau model di perangkat akan mentranskripsikan screenshot sebagai gantinya:

- jika tidak ada teks yang dikenali di ponsel
- lebih dulu, jika bahasa ucapan, bahasa SandFly, atau bahasa ponsel ditulis dalam aksara yang tidak dikenali di ponsel: aksara dengan model yang belum diunduh, seperti aksara Arab sebelum modelnya diunduh, atau aksara tanpa model

SandFly memutar suara progres sampai teks dibacakan. Screenshot hanya dikirim setelah Anda setuju mengirim gambar (untuk **Baca teks dalam gambar**) atau screenshot (untuk **Baca teks di layar**): aktifkan **Deskripsi gambar mendetail**, atau pilih **Aktifkan** di dialog **Deskripsi layar**. Lihat [](#descriptions-set-up). Dengan AI di perangkat, tidak ada yang dikirim. Jika tidak ada teks, atau tidak satu pun dari cara ini dapat mentranskripsikannya, SandFly mengucapkan "Tidak ada teks yang ditemukan".

Kedua perintah memerlukan Android 11 atau lebih baru. Screenshot jendela aman, seperti di beberapa aplikasi perbankan, tidak dapat diambil.

### Membaca subtitel {#descriptions-subtitles}

**Baca subtitel** mengaktifkan atau menonaktifkan pembacaan subtitel. Selama aktif, SandFly mengambil screenshot sekitar sekali per detik, mengenali teks di sepertiga bagian bawah layar di ponsel, lalu membacakan baris yang tidak ada di screenshot sebelumnya. Teks yang sama seperti sebelumnya, atau yang hanya berbeda beberapa huruf, tidak dibacakan ulang. Baris tanpa huruf, seperti waktu video, tidak dibacakan.

**Baca subtitel pada item yang difokuskan** berfungsi serupa pada item yang difokuskan, seperti pemutar video yang tidak memenuhi layar. Pindahkan fokus ke item lebih dulu.

SandFly mengucapkan "Pembacaan subtitel aktif" dan "Pembacaan subtitel nonaktif". Pembacaan subtitel berhenti saat Anda kembali menjalankan salah satu dari kedua perintah ini, saat aplikasi lain tampil di depan, atau saat layar mati. Jika **Terjemahan otomatis** aktif, subtitel diterjemahkan. Lihat [](#translation-automatic).

Teks dikenali seperti pada **Baca teks di layar**, tanpa layanan AI. Kedua perintah memerlukan Android 11 atau lebih baru. Aplikasi yang memblokir screenshot, seperti beberapa aplikasi streaming video, tidak menampilkan teks. Di Android 14 dan lebih baru, SandFly mengucapkan "Aplikasi ini memblokir screenshot, sehingga subtitelnya tidak dapat dibaca" saat pembacaan subtitel dimulai di aplikasi seperti itu atau saat salah satu layarnya tampil di depan.

### Mengajukan pertanyaan tentang gambar atau layar {#descriptions-questions}

Pertanyaan dikirim ke layanan AI atau model di perangkat yang membuat deskripsi.

Di jendela **Deskripsi gambar** atau **Deskripsi layar**:

- **Tanyakan dengan suara** merekam pertanyaan menggunakan pengenal ucapan yang dipilih di **Mengetik** > **Dikte**, mengirimkannya, lalu membacakan jawabannya. **Berhenti mendengarkan** mengakhiri rekaman. Lihat [](#typing).
- **Ketikkan pertanyaan** membuka kolom teks. Ketik pertanyaan lalu pilih **Tanya**.

Setiap jawaban tetap berada di jendela, sehingga Anda dapat mengajukan pertanyaan lanjutan tentang gambar atau layar yang sama.

Untuk bertanya tanpa membuka deskripsi terlebih dahulu, jalankan **Tanyakan tentang gambar** atau **Tanyakan tentang layar**:

1. Untuk **Tanyakan tentang gambar**, pindahkan fokus ke gambar.
2. Jalankan perintahnya. SandFly mengambil screenshot gambar atau layar lalu mulai merekam.
3. Ucapkan pertanyaan Anda. Rekaman berhenti setelah jeda bicara, atau saat Anda kembali menjalankan perintah tersebut.

SandFly mengirim pertanyaan dan membacakan jawabannya. Jika rekaman tidak dapat dimulai, kolom teks terbuka sebagai gantinya. Ketik pertanyaan lalu pilih **Tanya**. Selama Anda belum menyetujui pengiriman screenshot ke layanan AI, kedua perintah ini menjalankan **Deskripsikan gambar** atau **Deskripsikan layar** sebagai gantinya untuk menampilkan dialog persetujuan.

### Perintah untuk deskripsi {#descriptions-commands}

Perintah berikut berada dalam kategori **Deskripsi gambar dan layar** di **Perintah**, tempat Anda dapat menetapkannya ke gerakan dan tombol serta menambahkannya ke menu SandFly. Lihat [](#commands).

- **Ambil foto dan deskripsikan**: mengambil foto dengan kamera belakang dan mendeskripsikannya. Lihat [](#descriptions-take-picture).
- **Deskripsikan gambar**, **Ucapkan deskripsi gambar**, dan **Tanyakan tentang gambar**: mendeskripsikan gambar yang difokuskan dalam jendela, mendeskripsikannya secara lisan, atau menjawab pertanyaan lisan tentang gambar itu.
- **Deskripsikan layar**, **Ucapkan deskripsi layar**, dan **Tanyakan tentang layar**: sama seperti di atas, untuk seluruh layar.
- **Baca teks dalam gambar** dan **Baca teks di layar**: membacakan teks dalam item yang difokuskan atau di seluruh layar. Lihat [](#descriptions-read-text).
- **Baca subtitel** dan **Baca subtitel pada item yang difokuskan**: mengaktifkan atau menonaktifkan pembacaan subtitel. Lihat [](#descriptions-subtitles).
- **Bagikan gambar item yang difokuskan** dan **Bagikan screenshot**: mengambil screenshot item yang difokuskan atau seluruh layar, lalu membuka sheet berbagi Android agar screenshot dapat dikirim ke aplikasi lain. Memerlukan Android 11 atau lebih baru. Jendela aman tampil hitam di screenshot.
- **Simpan screenshot item yang difokuskan**: menyimpan screenshot item yang difokuskan sebagai gambar PNG di Pictures/Screenshots, tempat galeri menampilkannya bersama screenshot lain. SandFly mengucapkan "Screenshot disimpan", atau "Screenshot gagal". Memerlukan Android 11 atau lebih baru. Di Android 14 dan yang lebih baru, SandFly mengucapkan "Aplikasi ini memblokir screenshot" alih-alih menyimpan gambar jendela aman; sebelum Android 14, jendela aman tampil hitam di gambar.
- **Laporkan respons AI**: membuka laporan masalah berisi teks terakhir yang diberikan model AI, seperti deskripsi atau jawaban. Lihat [](#help).

Dengan SandFly Pro, kategori ini juga memuat perintah SandFly Pro: perintah pengenalan layar, **Jelajahi layar**, **Jelajahi gambar**, **Ketik tugas agen AI**, **Buat skrip dengan SandFly Pro**, dan perintah kontrol jarak jauh. **Mulai atau hentikan tugas agen AI** ada di kategori **SandFly**. Lihat [](#pro).

Kategori **Pengenalan langsung** memiliki perintah untuk setiap mode Pengenalan langsung, seperti **Pengenalan langsung: Pemandangan**, serta **Hentikan Pengenalan langsung**. Lihat [](#descriptions-live-recognition).

Untuk gerakan dan pintasan keyboard default, lihat [](#appendix-gestures) dan [](#appendix-keyboard-shortcuts).

#### Kontrol pembacaan Tindakan AI {#descriptions-ai-actions}

Kontrol pembacaan **Tindakan AI** menjalankan **Deskripsikan layar**, **Ucapkan deskripsi layar**, **Tanyakan tentang layar**, **Deskripsikan gambar**, **Ucapkan deskripsi gambar**, **Tanyakan tentang gambar**, **Baca teks dalam gambar**, **Baca teks di layar**, **Bagikan gambar item yang difokuskan**, dan **Bagikan screenshot**. Dengan SandFly Pro, kontrol ini juga menjalankan **Jelajahi layar**, **Jelajahi gambar**, **Mulai atau hentikan tugas agen AI**, dan **Ketik tugas agen AI**. Kontrol ini memerlukan Android 11 atau lebih baru.

1. Pilih kontrol pembacaan **Tindakan AI**.
2. Geser ke atas atau ke bawah untuk memilih tindakan.
3. Ketuk dua kali untuk menjalankannya.

Selama fokus belum berpindah, ketuk dua kali menjalankan tindakan yang terakhir diumumkan kontrol pembacaan. **Tindakan AI yang disertakan**, di **Kontrol pembacaan**, menentukan tindakan yang ditawarkan kontrol pembacaan. Secara default, semua tindakan disertakan. Tindakan yang tidak tersedia tidak ditampilkan. Untuk kontrol pembacaan, lihat [](#commands).

### Mengambil foto dan mendeskripsikannya {#descriptions-take-picture}

**Ambil foto dan deskripsikan** membuka layar yang mengambil satu foto dengan kamera belakang, lalu mendeskripsikannya seperti **Deskripsikan gambar**, lengkap dengan jendela yang sama untuk mengajukan pertanyaan. Fitur ini hanya tersedia di perangkat dengan kamera.

1. Jalankan **Ambil foto dan deskripsikan**. SandFly mengucapkan "Tahan ponsel agar tetap stabil" lalu mengambil foto.
2. Baca deskripsi, dan ajukan pertanyaan tentang foto bila perlu.
3. Untuk mengambil foto lain, pilih **Ambil foto lain**.

SandFly meminta izin kamera pada penggunaan pertama.

#### Panduan posisi kamera {#descriptions-take-picture-framing}

Jika **Panduan posisi kamera** aktif, di **Deskripsi gambar dan layar** > **Ambil foto dan deskripsikan**, SandFly mencari teks di tampilan kamera sebelum mengambil foto dan memberi tahu cara menggerakkan ponsel:

1. Jalankan **Ambil foto dan deskripsikan**. SandFly mengucapkan "Arahkan kamera ke teks".
2. Ikuti petunjuknya: "Geser ke kiri", "Geser ke kanan", "Geser ke atas", "Geser ke bawah", "Dekatkan", "Jauhkan", atau "Tahan posisi". Atas dan bawah mengarah ke bagian atas dan bawah layar. Petunjuk diucapkan saat berubah, paling sering setiap 1,5 detik.
3. Saat teks sudah berada dalam bingkai dan ponsel diam selama sekitar satu detik, SandFly memutar bunyi dan mengambil foto.

**Ambil foto** mengambil foto kapan saja. Jika tidak ada teks yang ditemukan dalam 5 detik, SandFly mengucapkan "Tidak ada teks yang ditemukan" sekali; setelah itu foto hanya diambil dengan **Ambil foto**, atau setelah teks ditemukan dan berada dalam bingkai.

Kotak centang **Panduan posisi kamera**, di bawah tombol di layar Ambil foto dan deskripsikan, mengaktifkan atau menonaktifkan setelan ini. Jika kotak centang diubah sebelum foto diambil, kamera dimulai ulang dengan atau tanpa panduan, dan SandFly mengucapkan "Arahkan kamera ke teks" atau "Tahan ponsel agar tetap stabil".

Panduan ini memakai teks yang ditemukan pengenalan teks di ponsel, beberapa bingkai setiap detik; tidak ada yang dikirim sebelum foto dideskripsikan. Panduan ini tidak dapat melihat tepi halaman, atau teks yang seluruhnya berada di luar tampilan. Jika pengenalan teks tidak tersedia, SandFly mengucapkan "Tahan ponsel agar tetap stabil" dan mengambil foto seperti tanpa panduan.

**Nyalakan senter saat gelap** bekerja jika **Panduan posisi kamera** aktif: saat sensor cahaya membaca kurang dari 10 lux, SandFly menyalakan senter. Senter mati saat foto diambil atau layar ditinggalkan.

### Layanan AI {#descriptions-ai-services}

**Layanan AI**, di setelan utama SandFly, menentukan layanan yang mendeskripsikan gambar dan layar serta menjawab pertanyaan tentang keduanya. Layanan yang sama digunakan oleh Pengenalan langsung, terjemahan dengan **Sama dengan Layanan AI**, dan fitur lain yang menggunakan AI. Deskripsi dan terjemahan masing-masing dapat memakai layanan lain; lihat [](#descriptions-service-per-use).

Layar ini memiliki item berikut:

- **Layanan AI**: layanan yang sedang digunakan. Daftar ini hanya menampilkan layanan yang sudah disiapkan, serta **Tidak ada**.
- Item setelan untuk setiap layanan: **Setelan SandFly Pro**, **Setelan Gemini**, **Setelan Claude**, **Setelan OpenAI (ChatGPT)**, **Setelan Mistral**, **Setelan Groq**, **Setelan OpenRouter**, **Setelan Ollama Cloud**, **Setelan Qwen**, **Setelan Zhipu GLM**, **Setelan Baichuan**, **Setelan DeepSeek**, **Setelan Kimi**, **Setelan Hunyuan**, **Setelan SiliconFlow**, dan **Setelan Layanan lainnya**. Item untuk layanan yang sedang dipakai bertuliskan **Sedang digunakan**, sedangkan item untuk layanan yang belum disiapkan bertuliskan **Belum disiapkan**. **Setelan SandFly Pro** tersedia pada build dengan SandFly Pro dan membuka layar SandFly Pro. Lihat [](#pro).
- **Bahasa jawaban AI**: bahasa deskripsi, jawaban pertanyaan, hasil Pengenalan langsung, balasan perintah suara, dan pesan agen SandFly Pro. **Bahasa perangkat** (default); **Bahasa pertanyaan atau teks**, yaitu bahasa pertanyaan, atau untuk deskripsi tanpa pertanyaan, bahasa teks di layar atau di gambar, dan bahasa perangkat jika tidak ada teks; atau sebuah bahasa dari daftar. Model di perangkat yang tidak mendukung bahasa yang dipilih menjawab dalam bahasa Inggris, lalu diterjemahkan di ponsel. Terjemahan memiliki setelan bahasa target terpisah; lihat [](#translation).
- **AI di perangkat**: lihat [](#descriptions-on-device).
- **Biarkan model pengenalan tetap dimuat** dan **Server unduhan model**: lihat [](#descriptions-model-settings).

#### Menyiapkan layanan {#descriptions-set-up-service}

1. Buka **Layanan AI** lalu buka setelan layanan tertentu, misalnya **Setelan Claude**.
2. Untuk **Layanan lainnya**, pilih **Alamat** lalu masukkan alamat layanan yang memiliki API obrolan kompatibel OpenAI dan menerima input gambar. Alamat harus diawali dengan `https://`.
3. Pilih item kunci API, seperti **Kunci API Claude**. Jika layanan menyediakannya, pilih **Dapatkan kunci** untuk membuat kunci di situs web layanan. Setiap item kunci API menerima beberapa kunci, satu per kotak. **Tempel kunci** menambahkan kunci di papan klip, satu per baris, masing-masing di kotaknya sendiri. Saat sebuah kunci mencapai batas penggunaannya, SandFly memakai kunci berikutnya; kunci yang batas hariannya tercapai dipakai lagi setelah tengah malam waktu Pasifik. Batas berlaku untuk setiap proyek layanan, sehingga kunci dari proyek yang sama berbagi satu batas. Ketentuan beberapa layanan tidak mengizinkan penggunaan lebih banyak kunci atau akun untuk melewati batasnya. Pilih **Simpan**.
4. Pilih item model, seperti **Model Claude**. SandFly mengambil daftar model untuk kunci Anda. Pilih salah satu model, atau pilih **Masukkan nama model** lalu ketik namanya. Jika daftar tidak dapat diambil, SandFly menjelaskan alasannya dan membuka kolom untuk nama model.

Kolom **Telusuri model** di atas daftar, di sini dan di **Setelan Gemini**, hanya menampilkan model yang nama atau ID-nya memuat setiap kata yang Anda ketik, dan SandFly mengucapkan jumlah model yang ditemukan. **Otomatis**, **Tidak ada**, dan **Masukkan nama model** hanya tercantum selama kolom kosong.

Daftar ini hanya menampilkan model yang menjawab permintaan chat. Jika layanan menyebutkan model mana yang menerima gambar, daftar juga dibatasi pada model tersebut. Model untuk ucapan, transkripsi, pembuatan gambar, embedding, dan moderasi tidak dicantumkan. Model yang sedang digunakan selalu dicantumkan. Untuk memakai model yang tidak tercantum, pilih **Masukkan nama model**.

Suatu layanan dianggap sudah disiapkan setelah memiliki alamat, kunci API, dan model. SandFly langsung memakai layanan yang baru disiapkan jika belum ada layanan lain yang digunakan. Untuk menghapus kunci, kosongkan kotaknya lalu pilih **Simpan**. Jika layanan yang sedang digunakan kehilangan kunci atau modelnya, SandFly beralih ke layanan berikutnya yang sudah disiapkan. Jika tidak ada, SandFly beralih ke **Tidak ada**.

Kunci API hanya tersimpan di ponsel. Setelan yang diekspor tidak menyertakannya. Lihat [](#profiles).

#### Memilih layanan AI {#descriptions-choose-service}

1. Buka **Layanan AI** > **Layanan AI**.
2. Pilih layanan, atau pilih **Tidak ada** untuk menonaktifkan deskripsi AI.

Jika belum ada layanan yang disiapkan, SandFly mengucapkan "Tidak ada layanan AI yang disiapkan. Atur satu dalam setelannya di bawah."

Kontrol pembacaan **Layanan AI**, yang nonaktif secara default, mengubah setelan yang sama. Geser ke atas atau ke bawah untuk beralih di antara layanan yang sudah disiapkan. SandFly mengucapkan nama layanan. **Tidak ada** dan SandFly Pro tanpa lisensi tidak termasuk dalam pilihan ini. Jika layanan yang disiapkan kurang dari dua, SandFly mengucapkan "Hanya satu layanan AI yang disiapkan" atau "Tidak ada layanan AI yang disiapkan", dan setelan tidak berubah. Tambahkan kontrol ini di **Kontrol pembacaan**. Lihat [](#commands). Perintah **Layanan AI: nilai berikutnya** dan **Layanan AI: nilai sebelumnya**, di **Nilai setelan**, melakukan hal yang sama tanpa memilih kontrol pembacaan.

#### Layanan AI untuk deskripsi dan terjemahan {#descriptions-service-per-use}

Deskripsi dan terjemahan masing-masing dapat memakai layanan selain layanan di **Layanan AI** > **Layanan AI**, seperti Gemini untuk deskripsi dan DeepSeek untuk terjemahan:

1. Buka **Deskripsi gambar dan layar** > **Layanan AI untuk deskripsi**. Untuk terjemahan, pilih layanan di **Terjemahan** > **Layanan terjemahan**; lihat [](#translation-service).
2. Pilih **Sama dengan Layanan AI** (default), atau layanan yang sudah disiapkan.
3. Untuk sebuah layanan, pilih modelnya: **Model di setelan** _layanan_, model dari daftar layanan itu, atau **Masukkan nama model**. SandFly Pro tidak memiliki pilihan model.

Jika layanan yang dipilih tidak lagi disiapkan, setelan ini menampilkan "belum disiapkan", dan SandFly memakai layanan di **Layanan AI**. Selama **Gunakan AI di perangkat** aktif, model di perangkat digunakan untuk deskripsi, dan untuk terjemahan dengan **Sama dengan Layanan AI**. Fitur lain, seperti perintah suara dengan AI, memakai layanan di **Layanan AI**. Kontrol pembacaan **Layanan AI** hanya mengubah layanan di **Layanan AI**.

#### Setelan Gemini {#descriptions-gemini}

**Setelan Gemini** memiliki tiga item:

- **Kunci API Gemini**: kunci dari Google AI Studio. **Dapatkan kunci** membuka halaman untuk membuatnya.
- **Model Gemini**: **Otomatis** (default) menggunakan Gemini Flash, lalu **Model cadangan Gemini** saat Flash sibuk. Anda dapat memilih model lain dari daftar yang diberikan Google untuk kunci Anda. SandFly akan beralih ke **Model cadangan Gemini** saat model pilihan Anda sibuk atau terlalu lama menjawab. Daftar ini hanya menampilkan model Gemini yang dapat mendeskripsikan gambar, serta model yang sedang digunakan.
- **Model cadangan Gemini**: **Otomatis** (default) menggunakan Gemini Flash-Lite saat **Model Gemini** sibuk, mencapai batas penggunaan, atau terlalu lama menjawab. Pilih **Tidak ada** untuk berhenti setelah **Model Gemini**, atau pilih model lain dari daftar yang diberikan Google untuk kunci Anda.

Pada paket gratis Gemini API, Google dapat menyimpan data yang diterima dan menggunakannya untuk meningkatkan produknya.

#### Data yang dikirim {#descriptions-privacy}

Gambar, screenshot, dan pertanyaan yang Anda kirim akan diteruskan ke layanan yang sedang digunakan. Sebelum gambar pertama dikirim ke suatu layanan, SandFly menampilkan dialog berisi alamat layanan, seperti api.anthropic.com. Yang berlaku adalah persyaratan dan kebijakan privasi layanan tersebut. Saat **Gunakan AI di perangkat** aktif, tidak ada data yang dikirim.

### AI di perangkat {#descriptions-on-device}

AI di perangkat mendeskripsikan gambar dan layar menggunakan model visi di ponsel. Fitur ini tidak memerlukan kunci API dan tidak mengirim apa pun melalui jaringan setelah model diunduh. Prosesnya lebih lambat daripada layanan AI dan menggunakan lebih banyak baterai. Fitur ini memerlukan ponsel dengan prosesor ARM 64-bit dan memori yang cukup untuk modelnya, serta tidak tersedia di jam tangan.

Saat **Gunakan AI di perangkat** aktif, **Deskripsikan gambar**, **Deskripsikan layar**, pertanyaan, Pengenalan langsung, dan terjemahan dengan **Sama dengan Layanan AI** menggunakan model di ponsel alih-alih layanan AI. **Deskripsi gambar mendetail** juga harus aktif. Terjemahan dapat memakai model lain yang sudah diunduh, juga saat **Gunakan AI di perangkat** nonaktif; lihat [](#translation-on-device-model).

#### Mengunduh model {#descriptions-on-device-download}

1. Buka **Layanan AI** > **AI di perangkat**.
2. Pilih **Model**, lalu pilih salah satu model. Daftar menampilkan ukuran setiap model, memori yang dibutuhkan, dan catatan singkat. Daftar juga menandai model yang **diunduh** atau **eksperimental**. Daftar ini hanya menampilkan model yang muat di memori ponsel dan model yang sudah diunduh.
3. Pilih **Unduh model**, yang menampilkan ukuran unduhan. Jika Anda memakai data seluler, SandFly bertanya terlebih dahulu.
4. Setelah unduhan selesai, aktifkan **Gunakan AI di perangkat**.

**Gemma 4 E2B** adalah model yang disarankan, dan menjadi default di ponsel dengan memori yang cukup. Di ponsel lain, model default adalah model terbesar yang muat. Model eksperimental mungkin tidak bekerja dengan baik.

Model yang hanya menerjemahkan, seperti **Hy-MT3 1.8B**, tidak ada dalam daftar ini. Pilih model terjemahan di **Terjemahan** > **Layanan terjemahan**. Lihat [](#translation-on-device-model).

**LFM3-VL 2B** menggantikan **LFM2.5-VL 1.6B** dan **LFM2.5-VL 3B**, yang tidak lagi ada di daftar. Jika salah satunya adalah model yang dipilih, **Model** menampilkan **LFM3-VL 2B**, dan model LFM2.5-VL yang sudah diunduh tetap mendeskripsikan gambar sampai **LFM3-VL 2B** diunduh. Setelah itu, SandFly menghapus model LFM2.5-VL. **LFM3-VL 2B** memerlukan memori sekitar 6 GB. Di ponsel dengan memori lebih kecil, **LFM2.5-VL 1.6B** yang sudah diunduh tetap digunakan sampai Anda menghapusnya di **Kelola model**. Tanpa model itu, model default adalah model terbesar yang muat, seperti **Qwen2-VL 2B** di ponsel dengan memori 4 GB dan **LLaVA-OneVision 0.5B** di ponsel dengan memori 3 GB.

**LFM2.5-VL 450M** (0,4 GB) tetap ada di daftar sebagai model yang lebih kecil di samping **LFM3-VL 2B**. Mengunduh **LFM3-VL 2B** tidak menghapusnya.

Beberapa model hanya mendukung bahasa tertentu. Misalnya, model **SmolVLM2** hanya mendukung bahasa Inggris, dan **LFM3-VL 2B** tidak mendukung bahasa Belanda. Jika model tidak mendukung bahasa ponsel dan bahasa ponsel sudah diunduh di **Terjemahan** > **Bahasa di perangkat**, SandFly menerjemahkan pertanyaan ke bahasa Inggris di ponsel dan menerjemahkan jawabannya kembali ke bahasa ponsel, untuk **Deskripsikan gambar**, **Deskripsikan layar**, pertanyaan, dan Pengenalan langsung. Tanpa bahasa yang sudah diunduh, pertanyaan dan jawaban dikirim ke model tanpa diterjemahkan. Lihat [](#translation-on-device).

Selama model diunduh, item unduhan menampilkan progres dan sisa waktu. SandFly mengumumkan setiap kali unduhan mencapai seperempat bagian, lalu mengucapkan "Model diunduh" di akhir. Sebuah notifikasi juga menampilkan progres unduhan. Ketuk item untuk menghentikan unduhan. Saat dimulai kembali, unduhan berlanjut dari titik terakhir. SandFly memeriksa file yang diunduh dan menghapusnya jika tidak cocok dengan model.

Untuk menggunakan file model yang Anda unduh di luar SandFly, pilih **Gunakan file model dari penyimpanan** lalu pilih file `.litertlm` Gemma 4. SandFly mengucapkan "Model diinstal" atau memberi tahu bahwa file yang dipilih bukan model yang didukung.

#### Setelan AI di perangkat {#descriptions-on-device-settings}

- **Gunakan AI di perangkat** (nonaktif secara default): membuat deskripsi dengan model di ponsel. Tersedia setelah model diunduh.
- **Model**: model yang digunakan.
- **Unduh model**: mengunduh model yang dipilih. Ditampilkan sampai model selesai diunduh.
- **Kelola model**: menampilkan daftar model yang sudah diunduh dan unduhan yang belum selesai, beserta penyimpanan yang terpakai. Pilih salah satu lalu pilih **Hapus** untuk mengosongkan penyimpanannya.
- **Gunakan file model dari penyimpanan**: menginstal file model dari penyimpanan.
- **Batas waktu jawaban**: berapa lama SandFly menunggu jawaban, dari 1 hingga 10 menit. Nilai default adalah 3 menit. **Deskripsikan layar** memerlukan waktu lebih lama daripada **Deskripsikan gambar**.
- **Deskripsi layar yang lebih singkat** (nonaktif secara default): **Deskripsikan layar** meminta lebih sedikit detail agar jawaban lebih cepat datang.
- **Prosesor**: **CPU**, **GPU**, atau **NPU**. Hanya ditampilkan di ponsel yang dapat menjalankan model di GPU atau NPU. Dengan **NPU**, SandFly menggunakan model khusus untuk NPU tersebut, dan **Model** tidak dapat diubah.

Saat model dimuat dan bekerja, SandFly memutar suara secara berulang. Anda dapat menonaktifkan suara ini di **Suara dan getaran** > **Suara dan getaran satu per satu**. Lihat [](#sound).

#### Memori {#descriptions-on-device-memory}

Model dimuat pada permintaan pertama dan berjalan dalam proses terpisah. Sebelum memuat model, SandFly memeriksa apakah ponsel memiliki memori kosong yang cukup. Jika tidak cukup, SandFly mengucapkan "Memori kosong tidak cukup" beserta nama model. Jika Android menghentikan model karena kekurangan memori, SandFly memberi tahu Anda. Untuk mengatasinya, tutup beberapa aplikasi atau pilih model yang lebih kecil.

**Abaikan batas memori AI di perangkat**, di **Setelan developer**, menampilkan semua model, memungkinkan Anda memilih model apa pun yang sudah diunduh, dan memuatnya tanpa memeriksa memori kosong.

### Setelan model {#descriptions-model-settings}

Dua setelan berikut terdapat di **Layanan AI** dan di **Mengetik** > **Dikte**, dan berlaku untuk model AI di perangkat maupun model pengenalan ucapan untuk dikte:

- **Biarkan model pengenalan tetap dimuat**: mengatur berapa lama model tetap berada di memori setelah digunakan: **Keluarkan dari memori setelah digunakan** (default), **5 menit**, **15 menit**, **30 menit**, atau **Sampai SandFly berhenti**. Model AI di perangkat selalu tetap dimuat setidaknya 2 menit setelah sebuah permintaan. Dengan **Sampai SandFly berhenti**, model AI di perangkat dimuat saat SandFly mulai berjalan.
- **Server unduhan model**: **Hugging Face** (default) atau **hf-mirror.com**, untuk wilayah yang tidak dapat mengakses Hugging Face.

### Pengenalan langsung {#descriptions-live-recognition}

Layar **Pengenalan langsung** mendeskripsikan apa yang dilihat kamera belakang. Buka layar ini dari **Deskripsi gambar dan layar** > **Pengenalan langsung**, atau melalui kontrol pembacaan atau perintah **Pengenalan langsung**. Fitur ini tidak tersedia di perangkat tanpa kamera, di jam tangan, atau di TV.

Setiap mode diaktifkan dan dinonaktifkan secara terpisah dengan kotak centang di layar:

- **Pemandangan**: mendeskripsikan apa yang dilihat kamera.
- **Teks**: membacakan teks dalam tampilan kamera. Teks dikenali di ponsel.
- **Tunjuk dan Baca**: membacakan teks di ujung jari Anda dalam tampilan kamera. Pilih **Baca di atas ujung jari** (default) atau **Baca di bawah ujung jari**.
- **Deteksi orang**: mendeskripsikan orang dalam tampilan kamera.
- **Deteksi pintu**: mendeskripsikan pintu dalam tampilan kamera.
- **Tanyakan**: menjawab pertanyaan atau permintaan tentang setiap tampilan kamera baru, seperti "Apakah lampunya menyala?" atau "Beri tahu saya saat Anda melihat rambu halte bus". Lihat [](#descriptions-live-recognition-ask).
- **Deteksi warna**: menyebutkan warna di bagian tengah tampilan kamera, seperti "Biru tua", "Abu-abu muda", atau "Merah dan putih", atau mengucapkan "Warna campuran" jika tidak ada warna yang cukup menutupi bagian tengah. Warna diucapkan saat berubah dan sudah bertahan sekitar setengah detik. Tingkat terang dan gelap warna bergantung pada cahaya dan eksposur otomatis kamera. Warna dikenali di ponsel.
- **Tingkat cahaya**: membacakan tingkat cahaya dari sensor cahaya: **Gelap**, **Cahaya redup**, **Cahaya normal**, **Cahaya terang**, atau **Cahaya sangat terang**. Mode ini tidak menggunakan kamera.
- **Nada tingkat cahaya**: memutar nada terus-menerus yang makin tinggi seiring kecerahan tampilan kamera belakang, dari 200 Hz dalam gelap hingga 1600 Hz di bawah sinar matahari. Nada diputar pada volume suara SandFly, dan berhenti saat mode dinonaktifkan atau layar ditinggalkan.

Baris status menampilkan **Kamera aktif** atau **Kamera nonaktif**. SandFly meminta izin kamera saat pertama kali suatu mode membutuhkannya.

Di perangkat dengan lampu kilat kamera, dua kotak centang muncul setelah daftar mode. Lihat [](#descriptions-live-recognition-torch).

Deskripsi bisa saja salah. Jangan mengandalkan deskripsi untuk bergerak dengan aman. Orang dan pintu dideskripsikan hanya dari gambar, tanpa informasi jarak.

#### Menggunakan Pengenalan langsung {#descriptions-live-recognition-use}

1. Pilih kontrol pembacaan **Pengenalan langsung**. Kontrol ini memerlukan Android 11 atau lebih baru.
2. Geser ke atas atau ke bawah untuk memilih mode. SandFly menyebutkan nama dan status mode.
3. Ketuk dua kali untuk mengaktifkan atau menonaktifkan mode. Layar Pengenalan langsung terbuka jika belum terbuka.

Saat layar terbuka:

- Ketuk dengan dua jari: menghentikan ucapan dan membacakan hasil berikutnya.
- Gosok dengan dua jari: menonaktifkan semua mode dan menutup layar.

Hasil dibacakan dengan suara SandFly, termasuk saat audio lain sedang diputar. Mikrofon hanya digunakan oleh **Diktekan pertanyaan**. Meninggalkan layar, mengunci ponsel, menjeda SandFly, atau menonaktifkan semua mode akan mematikan kamera.

#### Senter {#descriptions-live-recognition-torch}

Layar Pengenalan langsung memiliki dua kotak centang untuk senter kamera belakang. Kotak centang ini hanya ada di perangkat dengan lampu kilat kamera.

- **Senter**: menyalakan atau mematikan senter selama kamera aktif. Kotak ini tidak dapat dicentang saat kamera nonaktif. Senter tetap seperti yang disetel sampai kamera nonaktif, atau sampai **Tingkat cahaya** atau **Nada tingkat cahaya** diaktifkan.
- **Nyalakan senter saat gelap** (nonaktif secara default): selama kamera aktif, SandFly menyalakan senter saat sensor cahaya membaca kurang dari 10 lux, dan mematikannya saat pembacaan mencapai 50 lux. SandFly mengucapkan "Senter, aktif" atau "Senter, nonaktif" saat melakukannya. Memilih **Senter** secara manual menghentikan penyalaan otomatis ini sampai kamera nonaktif. Senter tidak menyala otomatis selama **Tingkat cahaya** atau **Nada tingkat cahaya** aktif, karena cahaya senter mengubah apa yang diukur keduanya, dan mengaktifkan salah satunya akan mematikan senter.

Senter mati bersama kamera: saat layar ditinggalkan, ponsel dikunci, SandFly dijeda atau berhenti, atau setiap mode yang memakai kamera dinonaktifkan.

#### Tanyakan {#descriptions-live-recognition-ask}

Selama **Tanyakan** aktif, layar Pengenalan langsung menampilkan kolom **Pertanyaan** di bawahnya, dengan dua tombol:

- **Tetapkan pertanyaan**: menjadikan teks di kolom sebagai pertanyaan. **Selesai** di keyboard melakukan hal yang sama.
- **Diktekan pertanyaan**: merekam pertanyaan dengan dikte SandFly, yang berhenti setelah jeda bicara, lalu menetapkannya. **Hentikan dikte** menghentikan perekaman. SandFly meminta izin mikrofon pada penggunaan pertama.

Pertanyaan dikirim bersama setiap gambar kamera, dengan kecepatan yang sama seperti **Pemandangan**, dan jawabannya dibacakan. Jawaban yang sama tidak dibacakan ulang dalam 30 detik, dan tidak ada yang dibacakan jika tampilan kamera tidak menjawab pertanyaan. Hasil tidak dibacakan selama pertanyaan direkam. Pertanyaan baru langsung berlaku, dan tetap berlaku sampai diubah, juga setelah layar ditutup. Mengosongkan kolom lalu memilih **Tetapkan pertanyaan** akan menghapus pertanyaan.

Saat **Tanyakan** diaktifkan, SandFly mengucapkan pertanyaan yang ditetapkan, atau **Belum ada pertanyaan**. Tanpa pertanyaan, **Tanyakan** tidak mengirim apa pun.

#### Apa yang mendeskripsikan tampilan kamera {#descriptions-live-recognition-ai}

**Pemandangan**, **Tunjuk dan Baca**, **Deteksi orang**, **Deteksi pintu**, dan **Tanyakan** menggunakan sumber yang sama dengan **Deskripsikan gambar**:

- Jika **Gunakan AI di perangkat** aktif, SandFly memakai model di ponsel. Tidak ada data yang keluar dari ponsel.
- Jika tidak, SandFly memakai layanan AI yang sedang digunakan, seperti SandFly Pro atau Claude. Layanan ini menerima gambar kamera setiap beberapa detik.
- Jika Gemini menjadi layanan AI, SandFly memakai Gemini Live API, yang menerima gambar kamera setiap beberapa detik. SandFly membacakan teks jawabannya.

Sebelum gambar kamera pertama dikirim ke suatu layanan, SandFly menampilkan dialog **Kirim gambar kamera ke Gemini?**, atau untuk layanan lain **Kirim gambar kamera ke** diikuti alamat layanan, seperti api.anthropic.com. Pilih **Kirim gambar**. Jika kunci API ditolak, batas penggunaan habis, atau terjadi kegagalan berulang, mode yang menggunakan AI dinonaktifkan, dan SandFly memberi tahu Anda.

### Pesan error {#descriptions-errors}

Jika deskripsi atau jawaban gagal, SandFly memberi tahu penyebabnya, misalnya:

- Layanan tidak menerima kunci API. Periksa kunci di **Layanan AI**.
- Batas penggunaan layanan atau kunci API telah tercapai.
- Layanan sedang sibuk, atau membutuhkan waktu terlalu lama untuk menjawab.
- Tidak ada koneksi internet.
- "Tidak ada layanan AI yang digunakan. Siapkan satu atau pilih salah satu di Setelan layanan AI."

Untuk error lainnya, SandFly membacakan kode error dan kalimat pertama dari pesan layanan, dalam bahasa Inggris.
