package com.example.muslimcilik.data

val storyList = listOf(
    StoryData(
        id = 0,
        title = "Kisah 99 Nama Hebat Allah",
        description = "Kenalan dengan 99 Nama Allah.",
        content = "Kali ini, kisah Asmaul Husna yang akan kita pelajari adalah tentang Al-Malik (Maha Merajai), dengan cerita nyamuk dan Raja Namrud pada masa Nabi Ibrahim AS.\n" +
                "Dikisahkan, pada masa itu ada seorang raja bernama Namrud yang berkuasa di negeri Babilonia. Kekuatan, kekayaan, dan kemasyhurannya membuat Raja Namrud menjadi lupa diri dan zalim. Bahkan, ia mengaku sebagai Tuhan dan memerintahkan seluruh rakyat untuk menyembahnya.\n" +
                "Tidak hanya itu, Namrud menobatkan dirinya sebagai penguasa alam semesta dan menghukum berat, bahkan membunuh siapa saja yang menentangnya. Rakyat hidup dalam ketakutan dan terpaksa mengakui kekuasaannya.\n" +
                "Namun, Allah Swt tidak membiarkan kesombongan itu berlarut-larut. Allah mengutus Nabi Ibrahim AS untuk menyeru Namrud dan kaumnya agar hanya menyembah Allah yang Maha Esa.\n" +
                "Nabi Ibrahim AS mendatangi Namrud dan berkata dengan penuh keberanian,\n" +
                "“Tuhanku adalah Dia yang menghidupkan dan mematikan.”\n" +
                "Namrud langsung tertawa dan sombong, lalu berkata,\n" +
                "“Aku juga bisa menghidupkan dan mematikan! Lihatlah!”\n" +
                "Ia memanggil dua orang tahanan. Satu orang dibunuhnya dan satu lagi dibiarkannya hidup. Ia menganggap hal itu sama dengan menguasai hidup dan mati.\n" +
                "Namun Nabi Ibrahim AS tidak takut. Ia berkata kembali,\n" +
                "“Sesungguhnya Allah menerbitkan matahari dari timur. Maka terbitkanlah ia dari barat!”\n" +
                "Namrud terdiam. Ia tidak mampu membantah. Semua orang menyaksikan kelemahannya di depan hujjah kebenaran.\n" +
                "Walau kalah dalam debat, kesombongan Namrud belum pudar. Ia tetap menolak beriman dan terus mengaku sebagai penguasa tertinggi. Maka Allah menunjukkan kekuasaan-Nya dengan cara yang sangat sederhana, tetapi mematikan.\n" +
                "Allah mengirimkan seekor nyamuk kecil yang masuk ke dalam hidung Namrud. Nyamuk itu menyiksa kepalanya tanpa henti. Namrud memukul kepalanya sendiri hingga hancur demi meredakan rasa sakit.\n" +
                "Sehebat apa pun kekuasaan Namrud…\n" +
                "ia tidak berdaya menghadapi makhluk kecil ciptaan Allah.\n" +
                "\n" +
                "Akhirnya, Namrud meninggal dalam keadaan hina. Itulah balasan untuk orang yang sombong dan menentang Allah."
    ),
    StoryData(
        id = 1,
        title = "Kisah Qarun Si Kaya",
        description = "Kisah Qarun tenggelam karena sombong.",
        content = "Isi cerita panjang tentang Qarun..."
    ),
    StoryData(
        id = 2,
        title = "Kisah Nabi Luth",
        description = "Kisah kaum Sodom yang menyimpang.",
        content = "Isi cerita panjang Nabi Luth..."
    )
)

val quizList = listOf(
    QuizModel(
        id = 0,
        title = "Kuis 99 Nama Hebat Allah",
        description = "Kenalan dengan sifat-sifat Allah",
        questions = listOf(
            QuizQuestion(
                "Mengapa Raja Namrud dianggap sombong?",
                listOf(
                    "A. Selalu memberi hadiah",
                    "B. Mengaku sebagai Tuhan",
                    "C. Membangun taman",
                    "D. Menolong orang"
                ),
                1
            ),
            QuizQuestion(
                "Apa arti Al-Malik?",
                listOf("A. Maha Pemberi", "B. Maha Merajai", "C. Maha Pengasih", "D. Maha Penyayang"),
                1
            ),
            QuizQuestion(
                "Siapa Nabi yang melawan Namrud?",
                listOf("A. Nabi Musa", "B. Nabi Isa", "C. Nabi Ibrahim", "D. Nabi Nuh"),
                2
            )
        )
    ),
    QuizModel(
        id = 1,
        title = "Kuis Ashabul Kahfi",
        description = "Tidur Panjang",
        questions = listOf(
            QuizQuestion(
                "Berapa lama pemuda Kahfi tidur?",
                listOf("A. 100 Tahun", "B. 309 Tahun", "C. 50 Tahun", "D. 1 Hari"),
                1
            ),
            QuizQuestion(
                "Mereka bersembunyi di mana?",
                listOf("A. Goa", "B. Hutan", "C. Masjid", "D. Rumah"),
                0
            )
        )
    )
)
