package com.alfred.mynote.model

data class Note(
    val id: Long,                 // Identitas unik — kunci untuk fitur edit
    val content: String,          // Isi catatan yang ditulis pengguna
    val colorHex: String = "0xFFFFF9C4", // Warna note (default: Kuning Sticky Note)
    val updatedAt: Long = System.currentTimeMillis() // Kapan terakhir diubah
)