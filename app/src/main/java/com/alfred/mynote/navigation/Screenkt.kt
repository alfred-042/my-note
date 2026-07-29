package com.alfred.mynote.navigation

sealed class Screen(val route: String) {

    data object Dashboard : Screen("dashboard")
    
    data object About : Screen("about")

    /**
     * Rute editor memakai OPTIONAL ARGUMENT (tanda "?"):
     * - "editor?noteId=-1" → mode CREATE (buat catatan baru)
     * - "editor?noteId=5"  → mode EDIT   (buka catatan id 5)
     *
     * Kita pilih optional argument (bukan path argument "editor/{id}")
     * karena satu layar melayani dua mode — argumen boleh "tidak ada".
     */
    data object Editor : Screen("editor?noteId={noteId}") {
        const val ARG_NOTE_ID = "noteId"
        const val NO_ID = -1L  // Nilai sentinel: menandakan "catatan baru"

        /** Helper membangun rute konkret — mencegah typo di call-site. */
        fun buildRoute(noteId: Long = NO_ID): String = "editor?noteId=$noteId"
    }
}