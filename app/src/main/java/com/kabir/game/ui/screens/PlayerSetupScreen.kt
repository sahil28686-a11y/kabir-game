package com.kabir.game.ui.screens

import android.Manifest
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.kabir.game.model.Player
import com.kabir.game.ui.components.CircularPhoto
import com.kabir.game.ui.theme.CoralRed
import com.kabir.game.ui.theme.SkyBlue
import com.kabir.game.ui.theme.YellowPrimary
import com.kabir.game.util.PhotoUtil
import com.kabir.game.viewmodel.GameSessionViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerSetupScreen(
    session: GameSessionViewModel,
    onStart: () -> Unit,
    onBack: () -> Unit,
) {
    var p1Name by rememberSaveable { mutableStateOf("") }
    var p2Name by rememberSaveable { mutableStateOf("") }
    var p1Photo by remember { mutableStateOf<Bitmap?>(null) }
    var p2Photo by remember { mutableStateOf<Bitmap?>(null) }

    Scaffold(
        containerColor = YellowPrimary,
        topBar = {
            TopAppBar(
                title = { Text("Who's Playing?", color = Color.Black) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = YellowPrimary)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PlayerCard(
                label = "Player 1",
                cardColor = CoralRed,
                name = p1Name,
                onNameChange = { p1Name = it.take(15) },
                photo = p1Photo,
                onPhotoPicked = { p1Photo = it },
            )
            PlayerCard(
                label = "Player 2",
                cardColor = SkyBlue,
                name = p2Name,
                onNameChange = { p2Name = it.take(15) },
                photo = p2Photo,
                onPhotoPicked = { p2Photo = it },
            )

            Spacer(Modifier.weight(1f))

            val ready = p1Name.isNotBlank() && p2Name.isNotBlank() && p1Photo != null && p2Photo != null
            Button(
                onClick = {
                    session.setPlayer1(Player(p1Name.trim(), p1Photo!!))
                    session.setPlayer2(Player(p2Name.trim(), p2Photo!!))
                    onStart()
                },
                enabled = ready,
                modifier = Modifier.fillMaxWidth().height(64.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
            ) {
                Text("Start Game", style = MaterialTheme.typography.titleLarge, color = Color.White)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayerCard(
    label: String,
    cardColor: Color,
    name: String,
    onNameChange: (String) -> Unit,
    photo: Bitmap?,
    onPhotoPicked: (Bitmap) -> Unit,
) {
    val context = LocalContext.current
    var showSheet by remember { mutableStateOf(false) }

    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bmp = PhotoUtil.loadAndPrepare(context, uri)
            if (bmp != null) onPhotoPicked(bmp)
            else Toast.makeText(context, "Couldn't load photo", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            val bmp = PhotoUtil.loadAndPrepare(context, uri)
            if (bmp != null) onPhotoPicked(bmp)
            else Toast.makeText(context, "Couldn't load photo", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = createCameraUri(context)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            Toast.makeText(context, "Camera permission denied. Try Gallery instead.", Toast.LENGTH_SHORT).show()
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(label, style = MaterialTheme.typography.labelLarge, color = cardColor)
                Spacer(Modifier.height(8.dp))
                CircularPhoto(
                    bitmap = photo,
                    size = 72.dp,
                    borderColor = cardColor,
                )
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { showSheet = true }) {
                    Text("Add Photo", color = cardColor)
                }
            }
            Spacer(Modifier.width(16.dp))
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text("Name") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
    }

    if (showSheet) {
        ModalBottomSheet(onDismissRequest = { showSheet = false }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        showSheet = false
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Filled.PhotoCamera, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Take Photo")
                }
                Button(
                    onClick = {
                        showSheet = false
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Choose from Gallery")
                }
            }
        }
    }
}

private fun createCameraUri(context: Context): Uri {
    val dir = File(context.cacheDir, "photos").apply { mkdirs() }
    val file = File(dir, "photo_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}
