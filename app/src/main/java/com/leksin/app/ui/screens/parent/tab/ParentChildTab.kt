package com.leksin.app.ui.screens.parent.tab

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.leksin.app.ui.theme.LeksinPrimary
import com.leksin.app.ui.theme.Spacing
import com.leksin.app.ui.viewmodel.parent.ParentUiState

@Composable
fun ParentChildTab(
    state: ParentUiState,
    onCreateChild: (String) -> Unit,
    onUpdateChild: (String, String) -> Unit,
    onDeleteChild: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var newNickname by remember { mutableStateOf("") }
    var editingChildId by remember { mutableStateOf<String?>(null) }
    var editingNickname by remember { mutableStateOf("") }
    var deletingChildId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFDFBEF))
            .verticalScroll(rememberScrollState())
            .padding(Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        Text(
            text = "Daftar Anak",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = LeksinPrimary
        )

        if (state.children.isEmpty()) {
            Text("Belum ada profil anak yang terdaftar.")
        }

        state.children.forEach { child ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.shapes.large
                    )
                    .padding(Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Text(
                    text = child.nickname,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = if (child.id == state.selectedChildId) {
                        "Sedang dipilih"
                    } else {
                        "Profil anak"
                    },
                    style = MaterialTheme.typography.bodySmall
                )

                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    OutlinedButton(
                        onClick = {
                            editingChildId = child.id
                            editingNickname = child.nickname
                        }
                    ) {
                        Text("Ubah")
                    }

                    OutlinedButton(
                        onClick = { deletingChildId = child.id }
                    ) {
                        Text("Hapus")
                    }
                }
            }
        }

        Spacer(Modifier.height(Spacing.sm))

        Text(
            text = "Tambah Anak",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = newNickname,
            onValueChange = { newNickname = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Nama panggilan anak") },
            singleLine = true
        )

        Button(
            onClick = {
                onCreateChild(newNickname)
                newNickname = ""
            },
            enabled = newNickname.isNotBlank() && !state.isSubmitting,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (state.isSubmitting) "Menyimpan..." else "Tambah Anak")
        }

        state.errorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        state.successMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.primary)
        }
    }

    if (editingChildId != null) {
        AlertDialog(
            onDismissRequest = { editingChildId = null },
            title = { Text("Ubah Profil Anak") },
            text = {
                OutlinedTextField(
                    value = editingNickname,
                    onValueChange = { editingNickname = it },
                    label = { Text("Nama panggilan") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    enabled = editingNickname.isNotBlank() && !state.isSubmitting,
                    onClick = {
                        editingChildId?.let {
                            onUpdateChild(it, editingNickname)
                        }
                        editingChildId = null
                    }
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingChildId = null }) {
                    Text("Batal")
                }
            }
        )
    }

    if (deletingChildId != null) {
        AlertDialog(
            onDismissRequest = { deletingChildId = null },
            title = { Text("Hapus Profil Anak?") },
            text = {
                Text(
                    "Profil anak ini akan dihapus. Anak tidak bisa menggunakan profil tersebut untuk masuk lagi."
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !state.isSubmitting,
                    onClick = {
                        deletingChildId?.let(onDeleteChild)
                        deletingChildId = null
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingChildId = null }) {
                    Text("Batal")
                }
            }
        )
    }
}