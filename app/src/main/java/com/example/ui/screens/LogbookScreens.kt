package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.remote.BrewLog
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.BrewUiState

@Composable
fun LogbookScreen(
    uiState: BrewUiState,
    onSearch: (String) -> Unit,
    onLogClick: (BrewLog) -> Unit,
    onDeleteLog: (Int) -> Unit,
    onExportAllTxt: () -> Unit,
    onOpenLocalFiles: () -> Unit,
    modifier: Modifier = Modifier
) {
    var deletingLog by remember { mutableStateOf<BrewLog?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            AnimatedEntrance(delayMillis = 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Logbook Seduh",
                            style = MaterialTheme.typography.headlineLarge,
                            color = OatCream
                        )
                        Text(
                            text = "${uiState.logs.size} catatan evaluasi rasa",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedLatte
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassCircleIconButton(
                            icon = Icons.Outlined.SaveAlt,
                            contentDescription = "Ekspor Logbook .txt",
                            onClick = onExportAllTxt,
                            tint = CharcoalEspresso,
                            modifier = Modifier.testTag("logbook_export_txt_button")
                        )
                        GlassCircleIconButton(
                            icon = Icons.Outlined.FolderOpen,
                            contentDescription = "Lihat Berkas Lokal",
                            onClick = onOpenLocalFiles,
                            modifier = Modifier.testTag("logbook_open_files_button")
                        )
                    }
                }
            }
        }

        item {
            GlassSearchBar(
                query = uiState.logSearchQuery,
                onQueryChange = onSearch,
                placeholder = "Cari berdasarkan nama biji atau tanggal...",
                testTag = "logbook_search_input"
            )
        }

        if (uiState.logs.isEmpty()) {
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
                            imageVector = Icons.Outlined.MenuBook,
                            contentDescription = null,
                            tint = CremaGold,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Logbook seduh masih kosong",
                            style = MaterialTheme.typography.titleLarge,
                            color = OatCream
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Gunakan Kalkulator Seduh V60 untuk mencatat hasil ekstraksi Anda.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedLatte
                        )
                    }
                }
            }
        } else {
            items(uiState.logs, key = { it.id }) { log ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("log_item_${log.id}"),
                    cornerRadius = 22.dp,
                    onClick = { onLogClick(log) }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_v60_hero),
                                contentDescription = log.resolvedBeanName(),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = log.resolvedBeanName(),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = OatCream,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = log.resolvedMethodName(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CremaGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = (log.brewedAt ?: log.createdAt ?: "-").take(16).replace("T", " "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedLatte
                                )
                            }
                            IconButton(
                                onClick = { deletingLog = log },
                                modifier = Modifier.testTag("delete_log_${log.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Hapus Log",
                                    tint = TerracottaError
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MetricPill("${log.coffeeWeightGrams}g")
                            MetricPill("${log.waterVolumeMl}ml")
                            MetricPill("${log.waterTempCelsius}°C")
                            Spacer(modifier = Modifier.weight(1f))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Rating",
                                    tint = AmberRating,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${log.rating}/5",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = OatCream
                                )
                            }
                        }

                        if (log.flavorNotes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "\"${log.flavorNotes}\"",
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmFoam.copy(alpha = 0.85f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    deletingLog?.let { log ->
        GlassConfirmDialog(
            title = "Hapus Riwayat Seduh?",
            message = "Hapus catatan seduh \"${log.resolvedBeanName()}\" secara permanen?",
            confirmText = "Hapus",
            onConfirm = {
                onDeleteLog(log.id)
                deletingLog = null
            },
            onDismiss = { deletingLog = null }
        )
    }
}

@Composable
private fun MetricPill(text: String) {
    Surface(
        color = EspressoSurface.copy(alpha = 0.85f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = WarmFoam,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun LogDetailScreen(
    log: BrewLog,
    onBack: () -> Unit,
    onUpdateLog: (id: Int, rating: Int, flavorNotes: String, onDone: () -> Unit) -> Unit,
    onDeleteLog: (Int, () -> Unit) -> Unit
) {
    var rating by remember(log.id) { mutableIntStateOf(log.rating.coerceIn(1, 5)) }
    var flavorNotes by remember(log.id) { mutableStateOf(log.flavorNotes) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamCanvas)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.30f)
                .clip(RoundedCornerShape(bottomStart = 42.dp, bottomEnd = 42.dp))
                .background(Brush.verticalGradient(listOf(EspressoBrownStart, EspressoBrownEnd)))
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                onClick = onBack,
                shape = androidx.compose.foundation.shape.CircleShape,
                color = Color.White.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                modifier = Modifier
                    .size(46.dp)
                    .bounceClick()
                    .testTag("log_detail_back")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                }
            }
            Surface(
                onClick = { showDeleteConfirm = true },
                shape = androidx.compose.foundation.shape.CircleShape,
                color = Color.White.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                modifier = Modifier
                    .size(46.dp)
                    .bounceClick()
                    .testTag("log_detail_delete")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Hapus Log", tint = Color(0xFFFFB4A9))
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(top = 88.dp, start = 24.dp, end = 24.dp, bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_v60_hero),
                contentDescription = log.resolvedBeanName(),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(164.dp)
                    .shadow(12.dp, CircleShape)
                    .clip(CircleShape)
                    .border(5.dp, Color.White, CircleShape)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CaramelGold
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$rating / 5",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = log.resolvedBeanName(),
                    style = MaterialTheme.typography.displayMedium,
                    color = CharcoalEspresso
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${log.resolvedMethodName()} • ${(log.brewedAt ?: log.createdAt ?: "-").take(16).replace("T", " ")}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CaramelGoldDeep
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpecGridTile(Icons.Outlined.Scale, "Kopi", "${log.coffeeWeightGrams} g", Modifier.weight(1f))
                    SpecGridTile(Icons.Outlined.WaterDrop, "Air", "${log.waterVolumeMl} ml", Modifier.weight(1f))
                    SpecGridTile(Icons.Outlined.Thermostat, "Suhu", "${log.waterTempCelsius}°C", Modifier.weight(1f))
                    SpecGridTile(Icons.Default.Star, "Skor", "$rating/5", Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Perbarui Evaluasi Rasa",
                    style = MaterialTheme.typography.titleMedium,
                    color = CharcoalEspresso
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (1..5).forEach { star ->
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating $star",
                            tint = if (star <= rating) AmberRating else TaupeBorder,
                            modifier = Modifier
                                .size(34.dp)
                                .clickable { rating = star }
                                .padding(2.dp)
                                .testTag("log_detail_star_$star")
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$rating / 5",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = CharcoalEspresso
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                GlassTextField(
                    value = flavorNotes,
                    onValueChange = { flavorNotes = it },
                    label = "Catatan Rasa (Flavor Notes)",
                    leadingIcon = Icons.Outlined.EditNote,
                    singleLine = false,
                    minLines = 3,
                    maxLines = 5,
                    testTag = "log_detail_notes_input"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            CremaGradientButton(
                text = "Simpan Perubahan Evaluasi",
                onClick = { onUpdateLog(log.id, rating, flavorNotes, onBack) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("log_detail_save_button")
            )
        }
    }

    if (showDeleteConfirm) {
        GlassConfirmDialog(
            title = "Hapus Entri Logbook?",
            message = "Anda yakin ingin menghapus catatan seduh ini?",
            confirmText = "Hapus",
            onConfirm = {
                showDeleteConfirm = false
                onDeleteLog(log.id, onBack)
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}
