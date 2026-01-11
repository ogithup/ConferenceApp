package com.example.conferenceapp.u_i

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.conferenceapp.viewmodel.VerifyColor
import com.example.conferenceapp.viewmodel.VerifyViewModel

@Composable
fun VerifyScreen(
    vm: VerifyViewModel,
    onGoRegister: () -> Unit
) {
    val state by vm.state.collectAsState()

    val bg = when (state.bgColor) {
        VerifyColor.Red -> Color(0xFFFFCDD2)
        VerifyColor.Green -> Color(0xFFC8E6C9)
        VerifyColor.Blue -> Color(0xFFBBDEFB)
        VerifyColor.Orange -> Color(0xFFFFE0B2)
        VerifyColor.Neutral -> Color.Transparent
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Participant Verification", style = MaterialTheme.typography.headlineSmall)

        OutlinedButton(onClick = onGoRegister) { Text("Back") }

        OutlinedTextField(
            value = state.searchIdText,
            onValueChange = vm::updateSearchId,
            label = { Text("Enter User ID") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { vm.verify() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Verify")
        }

        state.message?.let { Text(it) }

        val p = state.found
        if (p != null) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (p.photoUri != null) {
                        AsyncImage(
                            model = p.photoUri,
                            contentDescription = "User photo",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                        )
                    }
                    Text("Name: ${p.fullName}")
                    Text("Title: ${p.title}")
                }
            }
        }
    }
}
