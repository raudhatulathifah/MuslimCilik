package com.example.muslimcilik

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.muslimcilik.ui.theme.MuslimCilikTheme
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// ==========================================
//  1. SETUP WARNA, SESSION & DATA
// ==========================================
val LightGreenBg = Color(0xFFEEFADC)
val DarkGreenPrimary = Color(0xFF254E3E)
val WhiteCard = Color(0xFFFFFFFF)
val TextPrimary = Color(0xFF1A1A1A)
val InputBg = Color(0xFFF0F4FA)
val ScoreGreen = Color(0xFF1B4D3E)
val GoldAccent = Color(0xFFCFA746) // Warna Emas untuk tombol "Kerjakan Lagi"
val GrayButton = Color(0xFFAAAAAA)

// --- SESSION MANAGER ---
// Menyimpan ID kuis juga agar tombol "Kerjakan Lagi" berfungsi
data class QuizResult(val quizId: Int, val quizTitle: String, val score: Int, val date: String)

object UserSession {
    var currentUser by mutableStateOf<User?>(null)
    var isLoggedIn: Boolean = false
    val quizHistory = mutableStateListOf<QuizResult>()

    fun logout() {
        currentUser = null
        isLoggedIn = false
        quizHistory.clear()
    }

    fun addHistory(id: Int, title: String, score: Int) {
        val currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        quizHistory.add(0, QuizResult(id, title, score, currentDate))
    }

    fun refreshUser(updatedUser: User) {
        currentUser = updatedUser
    }
}

// --- DATA MODEL ---
data class StoryData(val id: Int, val title: String, val description: String, val content: String)
val storyList = listOf(
    StoryData(0, "Kisah 99 Nama Hebat Allah", "Kenalan dengan 99 Nama Allah.", "Isi cerita panjang tentang Asmaul Husna..."),
    StoryData(1, "Kisah Qarun Si Kaya", "Kisah Qarun tenggelam karena sombong.", "Isi cerita panjang tentang Qarun..."),
    StoryData(2, "Kisah Nabi Luth", "Kisah kaum Sodom yang menyimpang.", "Isi cerita panjang Nabi Luth...")
)

data class QuizQuestion(val questionText: String, val options: List<String>, val correctAnswerIndex: Int)
data class QuizModel(val id: Int, val title: String, val description: String, val questions: List<QuizQuestion>)
val quizList = listOf(
    QuizModel(0, "Kuis 99 Nama Hebat Allah", "Kenalan dengan sifat-sifat Allah", listOf(
        QuizQuestion("Mengapa Raja Namrud dianggap sombong?", listOf("A. Selalu memberi hadiah", "B. Mengaku sebagai Tuhan", "C. Membangun taman", "D. Menolong orang"), 1),
        QuizQuestion("Apa arti Al-Malik?", listOf("A. Maha Pemberi", "B. Maha Merajai", "C. Maha Pengasih", "D. Maha Penyayang"), 1),
        QuizQuestion("Siapa Nabi yang melawan Namrud?", listOf("A. Nabi Musa", "B. Nabi Isa", "C. Nabi Ibrahim", "D. Nabi Nuh"), 2)
    )),
    QuizModel(1, "Kuis Ashabul Kahfi", "Tidur Panjang", listOf(
        QuizQuestion("Berapa lama pemuda Kahfi tidur?", listOf("A. 100 Tahun", "B. 309 Tahun", "C. 50 Tahun", "D. 1 Hari"), 1),
        QuizQuestion("Mereka bersembunyi di mana?", listOf("A. Goa", "B. Hutan", "C. Masjid", "D. Rumah"), 0)
    ))
)

// ==========================================
//  2. MAIN ACTIVITY & NAVIGASI
// ==========================================
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MuslimCilikTheme { MuslimCilikApp() }
        }
    }
}

sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {
    object Welcome : Screen("welcome", "Welcome")
    object Login : Screen("login", "Login")
    object Register : Screen("register", "Register")
    object Home : Screen("home", "Beranda", Icons.Default.Home)
    object Story : Screen("story", "Cerita", Icons.Default.Book)
    object DetailStory : Screen("detail_story/{storyId}", "Detail Cerita")

    // -- Navigasi Kuis --
    object QuizList : Screen("quiz_list", "Kuis", Icons.Default.Quiz)
    object QuizHistory : Screen("quiz_history", "Riwayat")
    object PlayQuiz : Screen("play_quiz/{quizId}", "Mulai Kuis")
    object ResultQuiz : Screen("result_quiz/{score}", "Hasil Kuis")

    object Profile : Screen("profile", "Profil", Icons.Default.Person)
}

@Composable
fun MuslimCilikApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // UPDATE: Menambahkan QuizHistory agar Bottom Bar tetap muncul di halaman Riwayat
    val showBottomBar = currentRoute in listOf(
        Screen.Home.route,
        Screen.Story.route,
        Screen.QuizList.route,
        Screen.QuizHistory.route, // <-- Ditambahkan di sini
        Screen.Profile.route
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = WhiteCard) {
                    // Menu bawah tetap 4 item utama
                    listOf(Screen.Home, Screen.Story, Screen.QuizList, Screen.Profile).forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon!!, contentDescription = null) },
                            label = { Text(screen.title) },
                            selected = currentRoute == screen.route || (screen == Screen.QuizList && currentRoute == Screen.QuizHistory.route), // Highlight Kuis saat di History
                            onClick = { navController.navigate(screen.route) { popUpTo(Screen.Home.route) { saveState = true }; launchSingleTop = true; restoreState = true } },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = DarkGreenPrimary, indicatorColor = LightGreenBg)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(navController, startDestination = Screen.Welcome.route, modifier = Modifier.padding(innerPadding).background(LightGreenBg).fillMaxSize()) {
            composable(Screen.Welcome.route) { WelcomeScreen(navController) }
            composable(Screen.Login.route) { LoginScreen(navController) }
            composable(Screen.Register.route) { RegisterScreen(navController) }
            composable(Screen.Home.route) { HomeScreen(navController) }
            composable(Screen.Story.route) { StoryScreen(navController) }
            composable(Screen.DetailStory.route, arguments = listOf(navArgument("storyId") { type = NavType.IntType })) { DetailStoryScreen(navController, it.arguments?.getInt("storyId") ?: 0) }

            composable(Screen.QuizList.route) { QuizListScreen(navController) }
            composable(Screen.QuizHistory.route) { QuizHistoryScreen(navController) }

            composable(Screen.PlayQuiz.route, arguments = listOf(navArgument("quizId") { type = NavType.IntType })) { PlayQuizScreen(navController, it.arguments?.getInt("quizId") ?: 0) }
            composable(Screen.ResultQuiz.route, arguments = listOf(navArgument("score") { type = NavType.IntType })) { ResultQuizScreen(navController, it.arguments?.getInt("score") ?: 0) }
            composable(Screen.Profile.route) { ProfileScreen(navController) }
        }
    }
}

// ==========================================
//  3. FITUR KUIS (FULL FLOW)
// ==========================================

// SCREEN 1: DAFTAR KUIS
@Composable
fun QuizListScreen(navController: NavController) {
    val userName = UserSession.currentUser?.username ?: "Sobat Cilik"
    val userEmail = UserSession.currentUser?.email ?: "Belum Login"

    LazyColumn(modifier = Modifier.fillMaxSize().background(LightGreenBg).padding(16.dp)) {
        // Header + Icon Riwayat
        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.AccountCircle, null, modifier = Modifier.size(50.dp), tint = DarkGreenPrimary)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Halo, $userName", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(userEmail, fontSize = 12.sp, color = Color.Gray)
                }
                // Tombol Icon Riwayat (Masuk ke Screen History)
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { navController.navigate(Screen.QuizHistory.route) }) {
                    Icon(Icons.Default.History, "Riwayat", tint = DarkGreenPrimary)
                    Text("Riwayat", fontSize = 10.sp, color = DarkGreenPrimary)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))

            Text("Yuk, Main sambil Belajar Agama Islam!", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = DarkGreenPrimary)
            Text("Asah pengetahuanmu dengan kuis seru!", fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = "", onValueChange = {},
                placeholder = { Text("Cari kuis...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = WhiteCard, unfocusedContainerColor = WhiteCard),
                trailingIcon = { Icon(Icons.Default.Search, null) }
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text("Kuis Tersedia", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DarkGreenPrimary)
            Spacer(modifier = Modifier.height(12.dp))
        }

        // List Kuis
        items(quizList) { quiz ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = WhiteCard),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(60.dp).background(Color(0xFFE0E0E0), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Image, null, tint = Color.Gray)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(quiz.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(quiz.description, fontSize = 10.sp, color = Color.Gray, maxLines = 2)
                    }
                    Button(
                        onClick = { navController.navigate("play_quiz/${quiz.id}") },
                        colors = ButtonDefaults.buttonColors(containerColor = DarkGreenPrimary),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("Kerjakan", fontSize = 12.sp)
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

// SCREEN 2: RIWAYAT KUIS (DENGAN TOMBOL KERJAKAN LAGI)
@Composable
fun QuizHistoryScreen(navController: NavController) {
    LazyColumn(modifier = Modifier.fillMaxSize().background(LightGreenBg).padding(16.dp)) {
        // Header Title
        item {
            Text("Riwayat", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Gray.copy(alpha = 0.8f))
            Spacer(modifier = Modifier.height(16.dp))

            // Kotak Jumlah Kuis
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = ScoreGreen), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(24.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Jumlah Kuis yang\nDiselesaikan", textAlign = TextAlign.Center, color = Color.White, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("${UserSession.quizHistory.size}", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text("Kuis yang Diselesaikan", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DarkGreenPrimary)
            Spacer(modifier = Modifier.height(8.dp))
        }

        // List Riwayat
        if (UserSession.quizHistory.isNotEmpty()) {
            items(UserSession.quizHistory) { history ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), colors = CardDefaults.cardColors(containerColor = WhiteCard), shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(50.dp).background(Color(0xFFE0E0E0), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Default.Image, null, tint = Color.Gray) }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(history.quizTitle, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row {
                                Text("Tanggal : ${history.date}", fontSize = 10.sp, color = Color.Gray)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Nilai : ${history.score}", fontSize = 10.sp, color = DarkGreenPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                        // TOMBOL KERJAKAN LAGI (EMAS)
                        Button(
                            onClick = { navController.navigate("play_quiz/${history.quizId}") }, // Berfungsi navigasi ulang
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier.height(30.dp)
                        ) { Text("Kerjakan Lagi", fontSize = 10.sp) }
                    }
                }
            }
        } else {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                    Text("Belum ada riwayat.", color = Color.Gray)
                }
            }
        }
        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

// SCREEN 3: MENGERJAKAN KUIS
@Composable
fun PlayQuizScreen(navController: NavController, quizId: Int) {
    val quiz = quizList.find { it.id == quizId } ?: quizList[0]
    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    val answers = remember { mutableStateMapOf<Int, Boolean>() }
    val currentQuestion = quiz.questions.getOrNull(currentQuestionIndex)
    val totalQuestions = quiz.questions.size

    if (currentQuestion != null) {
        Column(modifier = Modifier.fillMaxSize().background(LightGreenBg).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Close, "Close", modifier = Modifier.clickable { navController.popBackStack() })
                Spacer(modifier = Modifier.width(16.dp))
                Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(totalQuestions) { index ->
                        Box(modifier = Modifier.weight(1f).height(6.dp).background(if (index <= currentQuestionIndex) DarkGreenPrimary else Color.LightGray, RoundedCornerShape(4.dp)))
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))

            Text("Pertanyaan ${currentQuestionIndex + 1}", fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = currentQuestion.questionText, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)

            Spacer(modifier = Modifier.height(32.dp))
            currentQuestion.options.forEachIndexed { index, optionText ->
                val isSelected = selectedOptionIndex == index
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                        .border(width = 2.dp, color = if (isSelected) DarkGreenPrimary else Color.Gray.copy(alpha = 0.5f), shape = RoundedCornerShape(24.dp))
                        .background(color = if (isSelected) DarkGreenPrimary.copy(alpha = 0.1f) else Color.Transparent, shape = RoundedCornerShape(24.dp))
                        .clickable {
                            selectedOptionIndex = index
                            answers[currentQuestionIndex] = (index == currentQuestion.correctAnswerIndex)
                        }
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(20.dp).border(2.dp, if (isSelected) DarkGreenPrimary else Color.Gray, CircleShape).padding(4.dp)) {
                            if (isSelected) Box(Modifier.fillMaxSize().background(DarkGreenPrimary, CircleShape))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = optionText, fontSize = 16.sp, color = TextPrimary)
                    }
                }
            }
            Spacer(modifier = Modifier.weight(1f))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { if (currentQuestionIndex > 0) { currentQuestionIndex--; selectedOptionIndex = null } }, enabled = currentQuestionIndex > 0) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = if (currentQuestionIndex > 0) DarkGreenPrimary else Color.Gray)
                }
                Box(modifier = Modifier.background(DarkGreenPrimary, RoundedCornerShape(8.dp)).padding(horizontal = 16.dp, vertical = 4.dp)) {
                    Text("${currentQuestionIndex + 1} / $totalQuestions", color = Color.White, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = { if (currentQuestionIndex < totalQuestions - 1) { currentQuestionIndex++; selectedOptionIndex = null } }, enabled = currentQuestionIndex < totalQuestions - 1) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = if (currentQuestionIndex < totalQuestions - 1) DarkGreenPrimary else Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    val correctCount = answers.values.count { it == true }
                    val finalScore = (correctCount.toFloat() / totalQuestions.toFloat() * 100).toInt()
                    UserSession.addHistory(quiz.id, quiz.title, finalScore)
                    navController.navigate("result_quiz/$finalScore")
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DarkGreenPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Kumpulkan", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// SCREEN 4: HASIL KUIS
@Composable
fun ResultQuizScreen(navController: NavController, score: Int) {
    Column(
        modifier = Modifier.fillMaxSize().background(LightGreenBg).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Nilai Kamu", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = ScoreGreen)
        Spacer(modifier = Modifier.height(32.dp))
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(200.dp).background(ScoreGreen, CircleShape)) {
            Text(text = "$score", fontSize = 64.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        }
        Spacer(modifier = Modifier.height(50.dp))
        Button(
            // Arahkan tombol "Selesai" ke halaman Riwayat (agar user bisa melihat hasilnya di list)
            onClick = { navController.navigate(Screen.QuizHistory.route) { popUpTo(Screen.Home.route) { saveState = true } } },
            modifier = Modifier.width(200.dp).height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ScoreGreen),
            shape = RoundedCornerShape(24.dp)
        ) {
            Text("Selesai", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// ==========================================
//  4. FITUR LAIN (HOME, PROFIL, DLL) - TETAP
// ==========================================

@Composable
fun ProfileScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = remember { AppDatabase.getDatabase(context) }
    var showUsernameDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    val user = UserSession.currentUser
    val userName = user?.username ?: "Sobat Cilik"
    val userEmail = user?.email ?: "Belum Login"

    Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(40.dp))
        Icon(Icons.Default.AccountCircle, null, modifier = Modifier.size(100.dp), tint = DarkGreenPrimary)
        Spacer(Modifier.height(16.dp))
        Text(userName, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = DarkGreenPrimary)
        Text(userEmail, fontSize = 14.sp, color = Color.Gray)
        Spacer(Modifier.height(40.dp))
        CustomButton("Ganti Nama Pengguna", { showUsernameDialog = true }, WhiteCard, DarkGreenPrimary)
        Spacer(Modifier.height(16.dp))
        CustomButton("Ganti Kata Sandi", { showPasswordDialog = true }, WhiteCard, DarkGreenPrimary)
        Spacer(Modifier.height(32.dp))
        Button(onClick = { UserSession.logout(); navController.navigate(Screen.Welcome.route) { popUpTo(Screen.Home.route) { inclusive = true } } }, modifier = Modifier.width(150.dp), colors = ButtonDefaults.buttonColors(containerColor = DarkGreenPrimary)) { Text("Keluar") }
    }

    if (showUsernameDialog) {
        Dialog(onDismissRequest = { showUsernameDialog = false }) {
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = WhiteCard)) {
                Column(Modifier.padding(20.dp)) {
                    Text("Ganti Nama Pengguna", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = DarkGreenPrimary)
                    Spacer(Modifier.height(16.dp))
                    var newName by remember { mutableStateOf(userName) }
                    CustomTextField(newName, { newName = it }, "Nama Baru")
                    Spacer(Modifier.height(24.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { showUsernameDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = GrayButton), modifier = Modifier.weight(1f)) { Text("Batal") }
                        Button(onClick = { if (newName.isNotEmpty() && user != null) { scope.launch { db.userDao().updateUsername(user.id, newName); UserSession.refreshUser(user.copy(username = newName)); Toast.makeText(context, "Nama berhasil diganti!", Toast.LENGTH_SHORT).show(); showUsernameDialog = false } } }, colors = ButtonDefaults.buttonColors(containerColor = DarkGreenPrimary), modifier = Modifier.weight(1f)) { Text("Simpan") }
                    }
                }
            }
        }
    }

    if (showPasswordDialog) {
        Dialog(onDismissRequest = { showPasswordDialog = false }) {
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = WhiteCard)) {
                Column(Modifier.padding(20.dp)) {
                    Text("Ganti Kata Sandi", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = DarkGreenPrimary)
                    Spacer(Modifier.height(16.dp))
                    var oldPass by remember { mutableStateOf("") }
                    var newPass by remember { mutableStateOf("") }
                    var confirmPass by remember { mutableStateOf("") }
                    CustomTextField(oldPass, { oldPass = it }, "Kata Sandi Saat Ini", isPassword = true)
                    Spacer(Modifier.height(8.dp))
                    CustomTextField(newPass, { newPass = it }, "Kata Sandi Baru", isPassword = true)
                    Spacer(Modifier.height(8.dp))
                    CustomTextField(confirmPass, { confirmPass = it }, "Konfirmasi Sandi Baru", isPassword = true)
                    Spacer(Modifier.height(24.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { showPasswordDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = GrayButton), modifier = Modifier.weight(1f)) { Text("Batal") }
                        Button(onClick = { if (user != null) { if (oldPass == user.password) { if (newPass.isNotEmpty() && newPass == confirmPass) { scope.launch { db.userDao().updatePassword(user.id, newPass); UserSession.refreshUser(user.copy(password = newPass)); Toast.makeText(context, "Kata sandi berhasil diganti!", Toast.LENGTH_SHORT).show(); showPasswordDialog = false } } else { Toast.makeText(context, "Sandi baru tidak cocok!", Toast.LENGTH_SHORT).show() } } else { Toast.makeText(context, "Sandi lama salah!", Toast.LENGTH_SHORT).show() } } }, colors = ButtonDefaults.buttonColors(containerColor = DarkGreenPrimary), modifier = Modifier.weight(1f)) { Text("Simpan") }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(navController: NavController) {
    val userName = UserSession.currentUser?.username ?: "Sobat Cilik"
    val userEmail = UserSession.currentUser?.email ?: "Belum Login"
    LazyColumn(modifier = Modifier.fillMaxSize().background(LightGreenBg).padding(16.dp)) {
        item {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFF2F8E9))) {
                Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AccountCircle, null, modifier = Modifier.size(56.dp), tint = DarkGreenPrimary)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column { Text("Halo, $userName", fontWeight = FontWeight.Bold, fontSize = 18.sp); Text(userEmail, fontSize = 14.sp, color = Color.Gray) }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
        item {
            Card(modifier = Modifier.fillMaxWidth().height(200.dp), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = WhiteCard)) { Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Icon(Icons.Default.Image, null, modifier = Modifier.size(80.dp), tint = DarkGreenPrimary) } }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) { Box(Modifier.size(8.dp).clip(CircleShape).background(DarkGreenPrimary)); Spacer(Modifier.width(6.dp)); Box(Modifier.size(8.dp).clip(CircleShape).background(Color.LightGray)); Spacer(Modifier.width(6.dp)); Box(Modifier.size(8.dp).clip(CircleShape).background(Color.LightGray)) }
            Spacer(modifier = Modifier.height(24.dp))
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Ayo kenali Islam lewat cerita seru!", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkGreenPrimary); TextButton(onClick = { navController.navigate(Screen.Story.route) }) { Text("Lihat >", fontSize = 11.sp, color = DarkGreenPrimary, fontWeight = FontWeight.Bold) } }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) { repeat(3) { Card(modifier = Modifier.weight(1f).aspectRatio(1f).clickable { navController.navigate(Screen.Story.route) }, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = WhiteCard)) { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Icon(Icons.Default.Image, null, tint = DarkGreenPrimary, modifier = Modifier.size(32.dp)) } } } }
            Spacer(modifier = Modifier.height(24.dp))
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Yuk main tebak-tebakan Islami!", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkGreenPrimary); TextButton(onClick = { navController.navigate(Screen.QuizList.route) }) { Text("Lihat >", fontSize = 11.sp, color = DarkGreenPrimary, fontWeight = FontWeight.Bold) } }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) { repeat(3) { Card(modifier = Modifier.weight(1f).aspectRatio(1f).clickable { navController.navigate(Screen.QuizList.route) }, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = WhiteCard)) { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Icon(Icons.Default.Image, null, tint = DarkGreenPrimary, modifier = Modifier.size(32.dp)) } } } }
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun StoryScreen(navController: NavController) {
    val userName = UserSession.currentUser?.username ?: "Sobat Cilik"
    val userEmail = UserSession.currentUser?.email ?: ""
    LazyColumn(modifier = Modifier.fillMaxSize().background(LightGreenBg).padding(16.dp)) {
        item {
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFF2F8E9)), shape = RoundedCornerShape(24.dp)) { Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.AccountCircle, null, modifier = Modifier.size(60.dp), tint = DarkGreenPrimary); Spacer(modifier = Modifier.width(16.dp)); Column { Text("Halo, $userName", fontWeight = FontWeight.Bold, fontSize = 20.sp); Text(userEmail, fontSize = 14.sp, color = Color.Gray) } } }
            Spacer(modifier = Modifier.height(24.dp))
            Text("Yuk, Ikuti Ceritanya!", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = DarkGreenPrimary)
            Spacer(modifier = Modifier.height(12.dp))
        }
        items(storyList) { story ->
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).clickable { navController.navigate("detail_story/${story.id}") }, colors = CardDefaults.cardColors(containerColor = WhiteCard), shape = RoundedCornerShape(16.dp)) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(80.dp).background(Color(0xFFE0E0E0), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Default.Image, null, tint = Color.Gray) }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) { Text(story.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DarkGreenPrimary); Spacer(modifier = Modifier.height(4.dp)); Button(onClick = { navController.navigate("detail_story/${story.id}") }, colors = ButtonDefaults.buttonColors(containerColor = DarkGreenPrimary), shape = RoundedCornerShape(20.dp), modifier = Modifier.height(32.dp).align(Alignment.End)) { Text("Baca", fontSize = 12.sp) } }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
fun DetailStoryScreen(navController: NavController, storyId: Int) {
    val story = storyList.find { it.id == storyId } ?: storyList[0]
    Column(modifier = Modifier.fillMaxSize().background(LightGreenBg).verticalScroll(rememberScrollState()).padding(24.dp)) {
        IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
        Spacer(modifier = Modifier.height(16.dp))
        Text(story.title, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(24.dp))
        Text(story.content, fontSize = 16.sp, textAlign = TextAlign.Justify)
        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
fun WelcomeScreen(navController: NavController) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("MuslimCilik", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
        Spacer(modifier = Modifier.height(24.dp))
        Image(painter = painterResource(id = R.drawable.muslim_cilik_char), contentDescription = null, modifier = Modifier.size(300.dp), contentScale = ContentScale.Fit)
        Spacer(modifier = Modifier.height(32.dp))
        Text("Petualangan Cerita Islami Dimulai!", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = DarkGreenPrimary, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(48.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Button(onClick = { navController.navigate(Screen.Login.route) }, modifier = Modifier.weight(1f).height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = DarkGreenPrimary), shape = RoundedCornerShape(12.dp)) { Text("Masuk") }
            Spacer(modifier = Modifier.width(16.dp))
            Button(onClick = { navController.navigate(Screen.Register.route) }, modifier = Modifier.weight(1f).height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD0E8B8)), shape = RoundedCornerShape(12.dp)) { Text("Registrasi", color = DarkGreenPrimary) }
        }
    }
}

@Composable
fun LoginScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = remember { AppDatabase.getDatabase(context) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Masuk", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
        Spacer(modifier = Modifier.height(32.dp))
        CustomTextField(email, { email = it }, "Email")
        Spacer(modifier = Modifier.height(16.dp))
        CustomTextField(password, { password = it }, "Kata Sandi", isPassword = true)
        Spacer(modifier = Modifier.height(32.dp))
        CustomButton("Masuk", onClick = {
            scope.launch {
                val user = db.userDao().getUserByEmail(email)
                if (user != null && user.password == password) {
                    UserSession.currentUser = user
                    UserSession.isLoggedIn = true
                    Toast.makeText(context, "Halo ${user.username}!", Toast.LENGTH_SHORT).show()
                    navController.navigate(Screen.Home.route) { popUpTo(Screen.Welcome.route) { inclusive = true } }
                } else {
                    Toast.makeText(context, "Email/Password Salah!", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }
}

@Composable
fun RegisterScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = remember { AppDatabase.getDatabase(context) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Registrasi", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
        Spacer(modifier = Modifier.height(32.dp))
        CustomTextField(name, { name = it }, "Nama Pengguna")
        Spacer(modifier = Modifier.height(16.dp))
        CustomTextField(email, { email = it }, "Email")
        Spacer(modifier = Modifier.height(16.dp))
        CustomTextField(password, { password = it }, "Kata Sandi", isPassword = true)
        Spacer(modifier = Modifier.height(32.dp))
        CustomButton("Registrasi", onClick = {
            if (name.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty()) {
                scope.launch {
                    db.userDao().insertUser(User(username = name, email = email, password = password))
                    Toast.makeText(context, "Berhasil! Silakan Login", Toast.LENGTH_SHORT).show()
                    navController.navigate(Screen.Login.route)
                }
            }
        })
    }
}

@Composable
fun CustomButton(text: String, onClick: () -> Unit, containerColor: Color = DarkGreenPrimary, textColor: Color = Color.White) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = containerColor), shape = RoundedCornerShape(12.dp)) { Text(text, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor) }
}

@Composable
fun CustomTextField(value: String, onValueChange: (String) -> Unit, label: String, isPassword: Boolean = false) {
    OutlinedTextField(value = value, onValueChange = onValueChange, label = { Text(label) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = InputBg, unfocusedContainerColor = InputBg, focusedBorderColor = DarkGreenPrimary, unfocusedBorderColor = Color.Transparent), visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None, singleLine = true)
}