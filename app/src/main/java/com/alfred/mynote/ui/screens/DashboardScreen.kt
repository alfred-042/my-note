package com.alfred.mynote.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alfred.mynote.model.Note
import com.alfred.mynote.ui.theme.MyNoteTheme
import com.alfred.mynote.viewmodel.NoteViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: NoteViewModel,
    onAddNote: () -> Unit,
    onAboutClick: () -> Unit,
    onNoteClick: (Long) -> Unit
) {
    // [MODIFIED BY AI]: Refactored to call DashboardScreenContent for preview support
    val notes by viewModel.notes.collectAsStateWithLifecycle()

    DashboardScreenContent(
        notes = notes,
        onAddNote = onAddNote,
        onAboutClick = onAboutClick,
        onNoteClick = onNoteClick
    )
}

// [ADDED BY AI]: Extracted stateless content for previewing
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreenContent(
    notes: List<Note>,
    onAddNote: () -> Unit,
    onAboutClick: () -> Unit,
    onNoteClick: (Long) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("MyNote 📝", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onAboutClick) {
                        Icon(Icons.Default.Info, contentDescription = "Tentang Aplikasi", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            // FAB dengan LABEL TEKS sesuai spesifikasi: "+ Catatan".
            // ExtendedFloatingActionButton = FAB versi lebar (ikon + teks),
            // lebih ramah pengguna baru dibanding FAB ikon saja.
            ExtendedFloatingActionButton(
                onClick = onAddNote,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Catatan") }
            )
        }
    ) { innerPadding ->
        if (notes.isEmpty()) {
            // EMPTY STATE: jangan biarkan layar kosong melompong —
            // beri tahu pengguna apa yang harus dilakukan.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Belum ada catatan.\nTekan \"+ Catatan\" untuk memulai ✍️",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        } else {
            // LazyColumn = RecyclerView versi Compose.
            // Analogi: sushi conveyor belt — hanya piring (item) yang
            // terlihat di depan mata yang benar-benar "disajikan" (dirender).
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = notes,
                    key = { note -> note.id } // key = "nomor punggung" tiap item;
                                              // membantu Compose melacak item saat
                                              // list berubah → animasi & performa lebih baik
                ) { note ->
                    NoteCard(
                        note = note,
                        onClick = { onNoteClick(note.id) }
                    )
                }
            }
        }
    }
}

/**
 * Komponen kartu catatan — dipisah agar REUSABLE dan mudah di-preview.
 * Analogi: satu keping LEGO yang bisa dipasang di mana saja.
 */
@Composable
private fun NoteCard(
    note: Note,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick, // Card Material 3 sudah mendukung onClick + efek ripple
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(android.graphics.Color.parseColor(note.colorHex.replace("0x", "#")))
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Text(
            text = note.content,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp),
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 3,                       // Cukup cuplikan 3 baris di dashboard
            overflow = TextOverflow.Ellipsis,    // Sisa teks diganti "..."
            color = Color.Black // Pastikan teks terbaca di warna background apapun
        )
        Text(
            text = "Diperbarui: ${formatTanggal(note.updatedAt)}",
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.labelSmall,
            color = Color.DarkGray
        )
    }
}

/** Util kecil untuk memformat timestamp menjadi teks ramah pengguna. */
private fun formatTanggal(millis: Long): String {
    val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    return formatter.format(Date(millis))
}

// [ADDED BY AI]: Preview functions
@Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    val sampleNotes = listOf(
        Note(id = 1L, content = "Belajar Pemrograman Mobile", updatedAt = System.currentTimeMillis()),
        Note(id = 2L, content = "Jangan Lups Belanja Bulanan", updatedAt = System.currentTimeMillis() - 3600000),
        Note(id = 3L, content = "Ide project: Aplikasi pencatat keuangan sederhana.", updatedAt = System.currentTimeMillis() - 86400000)
    )
    MyNoteTheme {
        DashboardScreenContent(
            notes = sampleNotes,
            onAddNote = {},
            onAboutClick = {},
            onNoteClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Empty State")
@Composable
fun DashboardScreenEmptyPreview() {
    MyNoteTheme {
        DashboardScreenContent(
            notes = emptyList(),
            onAddNote = {},
            onAboutClick = {},
            onNoteClick = {}
        )
    }
}
