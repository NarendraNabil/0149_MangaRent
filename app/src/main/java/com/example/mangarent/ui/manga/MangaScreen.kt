package com.example.mangarent.ui.manga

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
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
import com.example.mangarent.model.Genre
import com.example.mangarent.model.Manga
import com.example.mangarent.ui.components.MangaCoverBox
import com.example.mangarent.ui.components.SimpleSearchBar
import com.example.mangarent.ui.components.formatRupiah
import com.example.mangarent.viewmodel.MangaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MangaScreen(
    isAdmin: Boolean,
    onBack: () -> Unit,
    viewModel: MangaViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showFormDialog by remember { mutableStateOf(false) }
    var editingManga by remember { mutableStateOf<Manga?>(null) }
    var deletingManga by remember { mutableStateOf<Manga?>(null) }
    var detailManga by remember { mutableStateOf<Manga?>(null) }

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
                title = { Text(if (isAdmin) "Kelola Manga" else "Katalog Manga") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.loadInitialData() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        },
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick = {
                        editingManga = null
                        showFormDialog = true
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Manga")
                }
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
                placeholder = "Cari judul, penulis, atau genre...",
                modifier = Modifier.padding(top = 8.dp, bottom = 6.dp)
            )

            // Filter cepat berdasarkan genre (sesuai SRS 3.4.2)
            if (uiState.genres.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = uiState.selectedGenreId == null,
                            onClick = { viewModel.onSelectGenre(null) },
                            label = { Text("Semua") }
                        )
                    }
                    items(uiState.genres, key = { it.id }) { genre ->
                        FilterChip(
                            selected = uiState.selectedGenreId == genre.id,
                            onClick = { viewModel.onSelectGenre(genre.id) },
                            label = { Text(genre.namaGenre) }
                        )
                    }
                }
            }

            when {
                uiState.isLoading && uiState.items.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                uiState.items.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Belum ada data manga.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(top = 4.dp, bottom = 84.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.items, key = { it.id }) { manga ->
                            ElevatedCard(
                                onClick = {
                                    if (!isAdmin) {
                                        detailManga = manga
                                        viewModel.loadVolumesForManga(manga.id)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MangaCoverBox(
                                        imageUrl = manga.urlSampul,
                                        contentDescription = manga.judul,
                                        modifier = Modifier.size(width = 63.dp, height = 112.dp)
                                    )

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = manga.judul,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = manga.penulis,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "${formatRupiah(manga.hargaSewa)} / hari",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (!manga.namaGenre.isNullOrBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            AssistChip(
                                                onClick = {},
                                                label = { Text(manga.namaGenre) }
                                            )
                                        }
                                    }

                                    if (isAdmin) {
                                        Column {
                                            IconButton(
                                                onClick = {
                                                    editingManga = manga
                                                    showFormDialog = true
                                                }
                                            ) {
                                                Icon(Icons.Default.Edit, contentDescription = "Edit Manga")
                                            }
                                            IconButton(onClick = { deletingManga = manga }) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = "Hapus Manga",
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
        }
    }

    // Dialog Tambah/Edit Manga (Khusus Admin)
    if (showFormDialog && isAdmin) {
        MangaFormDialog(
            manga = editingManga,
            genres = uiState.genres,
            onDismiss = { showFormDialog = false },
            onSave = { genreId, judul, penulis, deskripsi, hargaText, urlSampul ->
                val target = editingManga
                if (target == null) {
                    viewModel.createManga(genreId, judul, penulis, deskripsi, hargaText, urlSampul)
                } else {
                    viewModel.updateManga(target.id, genreId, judul, penulis, deskripsi, hargaText, urlSampul)
                }
                showFormDialog = false
            }
        )
    }

    // Dialog Konfirmasi Hapus (Khusus Admin)
    deletingManga?.let { manga ->
        AlertDialog(
            onDismissRequest = { deletingManga = null },
            title = { Text("Hapus Manga") },
            text = { Text("Yakin ingin menghapus manga \"${manga.judul}\"? Semua volume terkait juga akan terhapus.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteManga(manga.id)
                        deletingManga = null
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingManga = null }) {
                    Text("Batal")
                }
            }
        )
    }

    // Dialog Detail Manga, Sewa Volume, & Wishlist (Khusus Member)
    detailManga?.let { manga ->
        MemberMangaDetailDialog(
            manga = manga,
            volumes = uiState.selectedMangaVolumes,
            isLoadingVolumes = uiState.isLoadingVolumes,
            onDismiss = { detailManga = null },
            onRentClick = { volumeId, durasiHari ->
                viewModel.rentVolume(manga.id, volumeId, durasiHari)
                detailManga = null
            },
            onWishlistClick = {
                viewModel.addToWishlist(manga.id)
                detailManga = null
            }
        )
    }
}

@Composable
private fun MemberMangaDetailDialog(
    manga: Manga,
    volumes: List<com.example.mangarent.model.Volume>,
    isLoadingVolumes: Boolean,
    onDismiss: () -> Unit,
    onRentClick: (volumeId: Int, durasiHari: Int) -> Unit,
    onWishlistClick: () -> Unit
) {
    var selectedVolumeId by remember(manga.id, volumes) {
        mutableIntStateOf(volumes.firstOrNull { it.stok > 0 }?.id ?: 0)
    }
    var durasiHari by remember(manga.id) { mutableIntStateOf(3) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(manga.judul) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Penulis: ${manga.penulis}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Genre: ${manga.namaGenre ?: "-"} | ${formatRupiah(manga.hargaSewa)} / hari",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                if (!manga.deskripsi.isNullOrBlank()) {
                    Text(
                        text = manga.deskripsi,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                Text(
                    text = "Pilih Volume untuk Disewa",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )

                when {
                    isLoadingVolumes -> {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    }

                    volumes.isEmpty() -> {
                        Text(
                            text = "Belum ada volume tersedia untuk manga ini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    else -> {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(volumes, key = { it.id }) { vol ->
                                FilterChip(
                                    selected = selectedVolumeId == vol.id,
                                    enabled = vol.stok > 0,
                                    onClick = { selectedVolumeId = vol.id },
                                    label = { Text("Vol. ${vol.nomorVolume} (Stok: ${vol.stok})") }
                                )
                            }
                        }

                        if (volumes.all { it.stok == 0 }) {
                            Text(
                                text = "Semua volume sedang habis stoknya.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        // Stepper Durasi Sewa
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Durasi Sewa:",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { if (durasiHari > 1) durasiHari-- },
                                    enabled = durasiHari > 1
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Kurangi hari")
                                }
                                Text(
                                    text = "$durasiHari hari",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = { durasiHari++ }) {
                                    Icon(Icons.Default.Add, contentDescription = "Tambah hari")
                                }
                            }
                        }

                        Text(
                            text = "Total Biaya: ${formatRupiah(manga.hargaSewa * durasiHari)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Button(
                            onClick = { onRentClick(selectedVolumeId, durasiHari) },
                            enabled = selectedVolumeId > 0,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Sewa Sekarang")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                FilledTonalButton(
                    onClick = onWishlistClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.FavoriteBorder, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Simpan ke Wishlist")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}

@Composable
private fun MangaFormDialog(
    manga: Manga?,
    genres: List<Genre>,
    onDismiss: () -> Unit,
    onSave: (Int, String, String, String, String, String) -> Unit
) {
    var selectedGenreId by remember(manga, genres) {
        mutableIntStateOf(manga?.genreId ?: genres.firstOrNull()?.id ?: 0)
    }
    var judul by remember(manga) { mutableStateOf(manga?.judul ?: "") }
    var penulis by remember(manga) { mutableStateOf(manga?.penulis ?: "") }
    var hargaText by remember(manga) {
        mutableStateOf(if (manga != null) manga.hargaSewa.toLong().toString() else "5000")
    }
    var urlSampul by remember(manga) { mutableStateOf(manga?.urlSampul ?: "") }
    var deskripsi by remember(manga) { mutableStateOf(manga?.deskripsi ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (manga == null) "Tambah Manga" else "Edit Manga") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(text = "Pilih Genre", style = MaterialTheme.typography.labelLarge)
                if (genres.isEmpty()) {
                    Text(
                        text = "Tambahkan genre terlebih dahulu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(genres, key = { it.id }) { genre ->
                            FilterChip(
                                selected = selectedGenreId == genre.id,
                                onClick = { selectedGenreId = genre.id },
                                label = { Text(genre.namaGenre) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = judul,
                    onValueChange = { judul = it },
                    label = { Text("Judul Manga") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = penulis,
                    onValueChange = { penulis = it },
                    label = { Text("Penulis") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = hargaText,
                    onValueChange = { hargaText = it },
                    label = { Text("Harga Sewa / Hari (Rp)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = urlSampul,
                    onValueChange = { urlSampul = it },
                    label = { Text("URL Cover (Opsional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = deskripsi,
                    onValueChange = { deskripsi = it },
                    label = { Text("Deskripsi (Opsional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(selectedGenreId, judul, penulis, deskripsi, hargaText, urlSampul)
                }
            ) {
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
