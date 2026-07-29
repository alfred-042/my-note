package com.alfred.mynote.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alfred.mynote.navigation.Screen
import com.alfred.mynote.viewmodel.NoteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: NoteViewModel,
    noteId: Long,
    onNavigateBack: () -> Unit,
) {
    var content by remember { mutableStateOf("") }
    var selectedColorHex by remember { mutableStateOf("0xFFFFF9C4") } // Default Yellow

    val noteColors = listOf(
        "0xFFFFF9C4", // Yellow
        "0xFFFFCCBC", // Orange
        "0xFFC8E6C9", // Green
        "0xFFB3E5FC", // Blue
        "0xFFF8BBD0", // Pink
        "0xFFE1BEE7"  // Purple
    )

    LaunchedEffect(noteId) {
        if (noteId != Screen.Editor.NO_ID) {
            viewModel.getNoteById(noteId)?.let { existingNote ->
                content = existingNote.content
                selectedColorHex = existingNote.colorHex
            }
        }
    }

    val backgroundColor = Color(android.graphics.Color.parseColor(selectedColorHex.replace("0x", "#")))

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (noteId == Screen.Editor.NO_ID) "Catatan Baru" else "Edit Catatan")
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    if (noteId != Screen.Editor.NO_ID) {
                        IconButton(onClick = {
                            viewModel.deleteNote(noteId)
                            onNavigateBack()
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.saveNote(
                        id = if (noteId == Screen.Editor.NO_ID) null else noteId,
                        content = content,
                        colorHex = selectedColorHex
                    )
                    onNavigateBack()
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Filled.Check, contentDescription = "Simpan")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(backgroundColor)
        ) {
            // Color Selector Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                noteColors.forEach { colorHex ->
                    val color = Color(android.graphics.Color.parseColor(colorHex.replace("0x", "#")))
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (selectedColorHex == colorHex) 2.dp else 0.dp,
                                color = if (selectedColorHex == colorHex) Color.Black else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { selectedColorHex = colorHex }
                    )
                }
            }

            TextField(
                value = content,
                onValueChange = { content = it },
                modifier = Modifier
                    .fillMaxSize()
                    .fillMaxWidth(),
                placeholder = { Text("Mulai menulis di sini...", color = Color.Gray) },
                textStyle = TextStyle(fontSize = 18.sp, color = Color.Black),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = Color.Black
                )
            )
        }
    }
}
