package com.example.muslimcilik.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.muslimcilik.data.UserSession
import com.example.muslimcilik.database.AppDatabase
import com.example.muslimcilik.ui.theme.DarkGreenPrimary
import kotlinx.coroutines.launch

@Composable
fun EditPhotoScreen(navController: NavController) {

    val context = LocalContext.current
    val db = remember { AppDatabase.getDatabase(context) }
    val scope = rememberCoroutineScope()

    val currentUser = UserSession.currentUser.value
    var selectedImage by remember { mutableStateOf(currentUser?.photoUri ?: "") }

    if (currentUser == null) {
        Toast.makeText(context, "User tidak ditemukan", Toast.LENGTH_SHORT).show()
        navController.popBackStack()
        return
    }

    val pickImageLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                selectedImage = it.toString()
            }
        }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f)),
        contentAlignment = Alignment.Center
    ) {

        Card(
            modifier = Modifier
                .fillMaxWidth(0.94f),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "Ubah Foto Profil",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.Black
                )

                Spacer(Modifier.height(18.dp))

                Image(
                    painter = rememberAsyncImagePainter(selectedImage),
                    contentDescription = "Foto Profil",
                    modifier = Modifier
                        .size(130.dp)
                        .clip(CircleShape)
                        .clickable { pickImageLauncher.launch("image/*") },
                    contentScale = ContentScale.Crop
                )

                Spacer(Modifier.height(22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = { navController.popBackStack() },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Batal")
                    }

                    Spacer(Modifier.width(12.dp))

                    Button(
                        onClick = {
                            if (selectedImage.isBlank()) {
                                Toast.makeText(context, "Pilih foto terlebih dahulu", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            scope.launch {
                                db.userDao().updatePhoto(currentUser.id, selectedImage)
                                val updated = db.userDao().getUserByEmail(currentUser.email)
                                if (updated != null) UserSession.refreshUser(updated)
                                navController.popBackStack()
                            }
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = DarkGreenPrimary)
                    ) {
                        Text("Simpan", color = Color.White)
                    }
                }
            }
        }
    }
}
