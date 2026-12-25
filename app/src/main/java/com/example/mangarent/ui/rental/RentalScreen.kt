package com.example.mangarent.ui.rental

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mangarent.model.Rental
import com.example.mangarent.network.ApiConfig
import com.example.mangarent.storage.ReceiptStorage
import com.example.mangarent.ui.components.SimpleSearchBar
import com.example.mangarent.ui.components.formatRupiah
import com.example.mangarent.viewmodel.RentalViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RentalScreen(
    isAdmin: Boolean,
    onBack: () -> Unit,
    onOpenReceipts: () -> Unit = {},
    viewModel: RentalViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var deletingRental by remember { mutableStateOf<Rental?>(null) }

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
                title = { Text(if (isAdmin) "Kelola Transaksi Sewa" else "Riwayat Sewa") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.loadRentals() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                    if (!isAdmin) {
                        TextButton(onClick = onOpenReceipts) {
                            Icon(Icons.Default.Description, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Struk")
                        }
                    }
                }
            )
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
                placeholder = "Cari judul manga, peminjam, atau status...",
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
                            text = if (isAdmin) {
                                "Belum ada transaksi sewa."
                            } else {
                                "Belum ada riwayat sewa. Sewa komik dari Katalog Manga!"
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.items, key = { it.id }) { rental ->
                            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = rental.judulManga ?: "Manga",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "Volume ${rental.nomorVolume ?: "-"}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        AssistChip(
                                            onClick = {},
                                            label = { Text(rental.status) }
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    if (isAdmin && !rental.namaUser.isNullOrBlank()) {
                                        Text(
                                            text = "Peminjam: ${rental.namaUser}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    Text(
                                        text = "Durasi: ${rental.durasiHari} hari • Total: ${formatRupiah(rental.totalHarga)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "Tanggal Sewa: ${rental.tanggalSewa.take(10)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Batas Kembali: ${ReceiptStorage.calculateDueDate(rental.tanggalSewa, rental.durasiHari)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (rental.status == "Dipinjam") {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )

                                    if (isAdmin) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            FilledTonalButton(
                                                onClick = { viewModel.toggleRentalStatus(rental) }
                                            ) {
                                                Text(
                                                    if (rental.status == "Dipinjam") {
                                                        "Tandai Kembali"
                                                    } else {
                                                        "Set Dipinjam"
                                                    }
                                                )
                                            }
                                            IconButton(onClick = { deletingRental = rental }) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = "Hapus Transaksi",
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        FilledTonalButton(
                                            onClick = {
                                                val borrowerName = ApiConfig.tokenManager.getUser()?.nama
                                                    ?: rental.namaUser
                                                    ?: "Member"
                                                val fileName = ReceiptStorage.saveReceipt(
                                                    context = context,
                                                    rental = rental,
                                                    borrowerName = borrowerName
                                                )
                                                coroutineScope.launch {
                                                    snackbarHostState.showSnackbar("Struk disimpan: $fileName")
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Default.Save, contentDescription = null)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Simpan Struk (.txt)")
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

    deletingRental?.let { rental ->
        AlertDialog(
            onDismissRequest = { deletingRental = null },
            title = { Text("Hapus Transaksi") },
            text = { Text("Yakin ingin menghapus transaksi #${rental.id} (${rental.judulManga ?: "Manga"})?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteRental(rental.id)
                        deletingRental = null
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingRental = null }) {
                    Text("Batal")
                }
            }
        )
    }
}
