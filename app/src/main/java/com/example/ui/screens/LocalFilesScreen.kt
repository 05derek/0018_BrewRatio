package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.LocalLogFile
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.BrewUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalFilesScreen(
    uiState: BrewUiState,
    onBack: () -> Unit,
    onSearch: (String) -> Unit,
    onExportNew: () -> Unit,
    onUpdateFile: (fileName: String, newContent: String, onDone: () -> Unit) -> Unit,
    onDeleteFile: (fileName: String) -> Unit
) {
    var selectedFile by remember { mutableStateOf<LocalLogFile?>(null) }
    var deletingFile by remember { mutableStateOf<LocalLogFile?>(null) }

    CoffeeAtmosphereBackground(scrimAlpha = 0.90f) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassCircleIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        onClick = onBack,
                        modifier = Modifier.testTag("files_back_button")
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Berkas Lokal (.txt)",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OatCream
                        )
                        Text(
                            text = "Penyimpanan Internal Offline",
                            style = MaterialTheme.typography.labelSmall,
                            color = CremaGold
                        )
                    }
                    GlassCircleIconButton(
                        icon = Icons.Outlined.NoteAdd,
                        contentDescription = "Ekspor Ringkasan Baru",
                        onClick = onExportNew,
                        tint = CremaGold,
                        modifier = Modifier.testTag("files_export_new_button")
                    )
                }
            }

            item {
                GlassSearchBar(
                    query = uiState.fileSearchQuery,
                    onQueryChange = onSearch,
                    placeholder = "Cari nama berkas atau isi catatan...",
                    testTag = "files_search_input"
                )
            }

            if (uiState.localFiles.isEmpty()) {
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 24.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Description,
                                contentDescription = null,
                                tint = CremaGold,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Belum ada berkas teks tersimpan",
                                style = MaterialTheme.typography.titleLarge,
                                color = OatCream
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Ketuk ikon + di kanan atas untuk mengekspor ringkasan seduh ke memori perangkat.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedLatte
                            )
                        }
                    }
                }
            } else {
                items(uiState.localFiles, key = { it.fileName }) { file ->
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("local_file_${file.fileName}"),
                        cornerRadius = 20.dp,
                        onClick = { selectedFile = file }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Description,
                                contentDescription = null,
                                tint = CremaGold,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = file.fileName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OatCream,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${file.formattedDate} • ${file.sizeBytes} B",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CremaGold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = file.content.lines().take(2).joinToString(" "),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedLatte,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = { deletingFile = file },
                                modifier = Modifier.testTag("delete_file_${file.fileName}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Hapus Berkas",
                                    tint = TerracottaError
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedFile?.let { file ->
        var editedContent by remember(file.fileName) { mutableStateOf(file.content) }
        var editorSubmitted by remember(file.fileName) { mutableStateOf(false) }
        val contentError = if (editorSubmitted && editedContent.isBlank()) "Isi catatan berkas tidak boleh kosong." else null
        ModalBottomSheet(
            onDismissRequest = { selectedFile = null },
            containerColor = EspressoDark,
            contentColor = OatCream
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = file.fileName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = OatCream
                )
                Text(
                    text = "Baca & sunting catatan lokal (tersimpan luring di perangkat)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedLatte
                )
                GlassTextField(
                    value = editedContent,
                    onValueChange = { editedContent = it },
                    label = "Isi Catatan (.txt)",
                    singleLine = false,
                    minLines = 8,
                    maxLines = 16,
                    isError = contentError != null,
                    supportingText = contentError,
                    testTag = "local_file_editor_input"
                )
                CremaGradientButton(
                    text = "Simpan Perubahan Berkas",
                    onClick = {
                        editorSubmitted = true
                        if (editedContent.isNotBlank()) {
                            onUpdateFile(file.fileName, editedContent) {
                                selectedFile = null
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("local_file_save_button")
                )
            }
        }
    }

    deletingFile?.let { file ->
        GlassConfirmDialog(
            title = "Hapus Berkas Lokal?",
            message = "Berkas \"${file.fileName}\" akan dihapus permanen dari penyimpanan perangkat.",
            confirmText = "Hapus",
            onConfirm = {
                onDeleteFile(file.fileName)
                deletingFile = null
            },
            onDismiss = { deletingFile = null }
        )
    }
}
