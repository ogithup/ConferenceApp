@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.conferenceapp.u_i

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
//import androidx.compose.material3.ExperimentalMaterial3Api

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.conferenceapp.viewmodel.RegisterViewModel
import kotlinx.coroutines.flow.collectLatest
import java.io.File
import java.util.UUID

@Composable
fun RegisterScreen(
    vm: RegisterViewModel,
    onGoVerify: () -> Unit
) {
    val ctx = LocalContext.current
    val state by vm.state.collectAsState()

    // Mesaj gösterimi (SnackBar)
    val snackHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        vm.state.collectLatest { s ->
            s.message?.let { snackHostState.showSnackbar(it) }
        }
    }

    // Kamera için Uri üretimi
    var pendingPhotoUri by remember { mutableStateOf<Uri?>(null) }

    fun createImageUri(context: Context): Uri {
        val dir = File(context.cacheDir, "images").apply { mkdirs() }
        val file = File(dir, "img_${UUID.randomUUID()}.jpg")
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            vm.updatePhotoUri(pendingPhotoUri?.toString())
        }
    }

    val requestCameraPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = createImageUri(ctx)
            pendingPhotoUri = uri
            takePictureLauncher.launch(uri)
        } else {
            // İzin verilmedi, crash yok.
        }
    }

    fun openConferenceWebsite() {

        val url = "https://www.example.com"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        ctx.startActivity(intent)
    }

    val titles = listOf("Prof", "Dr", "Student")
    var titleExpanded by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Conference Registration", style = MaterialTheme.typography.headlineSmall)

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { openConferenceWebsite() }) { Text("Conference Info") }
                OutlinedButton(onClick = onGoVerify) { Text("Go Verify") }
            }

            OutlinedTextField(
                value = state.userIdText,
                onValueChange = vm::updateUserId,
                label = { Text("User ID (unique int)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.fullName,
                onValueChange = vm::updateFullName,
                label = { Text("Full Name") },
                modifier = Modifier.fillMaxWidth()
            )


            ExposedDropdownMenuBox(
                expanded = titleExpanded,
                onExpandedChange = { titleExpanded = !titleExpanded }
            ) {
                OutlinedTextField(
                    value = state.title,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Title") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = titleExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = titleExpanded,
                    onDismissRequest = { titleExpanded = false }
                ) {
                    titles.forEach { t ->
                        DropdownMenuItem(
                            text = { Text(t) },
                            onClick = {
                                vm.updateTitle(t)
                                titleExpanded = false
                            }
                        )
                    }
                }
            }

            Text("Registration Type")

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                RadioWithLabelFullWidth(
                    selected = state.regType == 1,
                    label = "Type 1 - Full",
                    onClick = { vm.updateRegType(1) }
                )
                RadioWithLabelFullWidth(
                    selected = state.regType == 2,
                    label = "Type 2 - Student",
                    onClick = { vm.updateRegType(2) }
                )
                RadioWithLabelFullWidth(
                    selected = state.regType == 3,
                    label = "Type 3 - None",
                    onClick = { vm.updateRegType(3) }
                )
            }



            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clickable {
                        requestCameraPermission.launch(android.Manifest.permission.CAMERA)
                    }
            ) {
                Box(Modifier.fillMaxSize().padding(12.dp)) {
                    if (state.photoUri == null) {
                        Text("Tap to take a photo 📸")
                    } else {
                        AsyncImage(
                            model = state.photoUri,
                            contentDescription = "Captured photo",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            Button(
                onClick = { vm.register() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Register")
            }
        }
    }
}


@Composable
private fun RadioWithLabelFullWidth(
    selected: Boolean,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 2.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(label)
    }
}

