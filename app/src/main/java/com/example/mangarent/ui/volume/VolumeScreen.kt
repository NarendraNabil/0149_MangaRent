package com.example.mangarent.ui.volume

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mangarent.model.Manga
import com.example.mangarent.model.Volume
import com.example.mangarent.ui.components.SimpleSearchBar
import com.example.mangarent.viewmodel.VolumeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VolumeScreen(
    onBack: () -> Unit,
    viewModel: VolumeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showFormDialog by remember { mutableStateOf(false) }
    var editingVolume by remember { mutableStateOf<Volume?>(null) }
    var deletingVolume by remember { mutableStateOf<Volume?>(null) }

    LaunchedEffect(uiState.infoMessage, uiState.errorMessage) {
        val msg = uiState.infoMessage ?: uiState.errorMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kelola Volume & Stok") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingVolume = null
                    showFormDialog = true
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Volume")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            SimpleSearchBar(
                query = uiState.searchQuery,
                onQueryChange = { viewModel.onSearchChange(it) },
                placeholder = "Cari judul manga atau nomor volume...",
                modifier = Modifier.padding(vertical = 8.dp)
            )

            when {
                uiState.isLoading && uiState.items.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                uiState.items.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Belum ada data volume.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(top = 4.dp, bottom = 84.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.items, key = { it.id }) { volume ->
                            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = volume.judulManga ?: "Manga #${volume.mangaId}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Volume ${volume.nomorVolume}  •  Stok: ${volume.stok}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            editingVolume = volume
                                            showFormDialog = true
                                        }
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit Volume")
                                    }
                                    IconButton(onClick = { deletingVolume = volume }) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Hapus Volume",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        VolumeFormDialog(
            volume = editingVolume,
            mangas = uiState.mangas,
            onDismiss = { showFormDialog = false },
            onSave = { mangaId, nomorVolumeText, stokText ->
                val target = editingVolume
                if (target == null) {
                    viewModel.createVolume(mangaId, nomorVolumeText, stokText)
                } else {
                    viewModel.updateVolume(target.id, mangaId, nomorVolumeText, stokText)
                }
                showFormDialog = false
            }
        )
    }

    deletingVolume?.let { volume ->
        AlertDialog(
            onDismissRequest = { deletingVolume = null },
            title = { Text("Hapus Volume") },
            text = {
                Text("Yakin ingin menghapus ${volume.judulManga ?: "Manga"} Volume ${volume.nomorVolume}?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteVolume(volume.id)
                        deletingVolume = null
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingVolume = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun VolumeFormDialog(
    volume: Volume?,
    mangas: List<Manga>,
    onDismiss: () -> Unit,
    onSave: (Int, String, String) -> Unit
) {
    var selectedMangaId by remember(volume, mangas) {
        mutableIntStateOf(volume?.mangaId ?: mangas.firstOrNull()?.id ?: 0)
    }
    var nomorVolumeText by remember(volume) {
        mutableStateOf(volume?.nomorVolume?.toString() ?: "1")
    }
    var stokText by remember(volume) {
        mutableStateOf(volume?.stok?.toString() ?: "1")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (volume == null) "Tambah Volume" else "Edit Volume") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Pilih Manga", style = MaterialTheme.typography.labelLarge)
                if (mangas.isEmpty()) {
                    Text(
                        text = "Tambahkan manga terlebih dahulu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(mangas, key = { it.id }) { manga ->
                            FilterChip(
                                selected = selectedMangaId == manga.id,
                                onClick = { selectedMangaId = manga.id },
                                label = { Text(manga.judul) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = nomorVolumeText,
                    onValueChange = { nomorVolumeText = it },
                    label = { Text("Nomor Volume") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = stokText,
                    onValueChange = { stokText = it },
                    label = { Text("Jumlah Stok") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(selectedMangaId, nomorVolumeText, stokText) }) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
