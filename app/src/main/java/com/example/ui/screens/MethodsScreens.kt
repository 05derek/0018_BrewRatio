package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.remote.BrewMethod
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.BrewUiState
import com.example.util.ValidationUtils

@Composable
fun MethodsScreen(
    uiState: BrewUiState,
    onBack: () -> Unit,
    onSearch: (String) -> Unit,
    onSaveMethod: (id: Int?, name: String, ratio: String, grind: String, instructions: String, onDone: () -> Unit) -> Unit,
    onDeleteMethod: (Int) -> Unit,
    onMethodClick: (BrewMethod) -> Unit,
    embeddedInTab: Boolean = false,
    modifier: Modifier = Modifier
) {
    var showFormSheet by remember { mutableStateOf(false) }
    var editingMethod by remember { mutableStateOf<BrewMethod?>(null) }
    var deletingMethod by remember { mutableStateOf<BrewMethod?>(null) }

    val listContent: @Composable () -> Unit = {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .let { if (embeddedInTab) it else it.windowInsetsPadding(WindowInsets.safeDrawing) },
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 14.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                AnimatedEntrance(delayMillis = 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!embeddedInTab) {
                            GlassCircleIconButton(
                                icon = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Kembali",
                                onClick = onBack,
                                modifier = Modifier.testTag("methods_back_button")
                            )
                            Text(
                                text = "Metode Seduh V60",
                                style = MaterialTheme.typography.headlineMedium,
                                color = CharcoalEspresso
                            )
                        } else {
                            Column {
                                Text(
                                    text = "Metode Seduh V60",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = CharcoalEspresso
                                )
                                Text(
                                    text = "${uiState.methods.size} resep penyeduhan manual",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedTaupe
                                )
                            }
                        }
                        GlassCircleIconButton(
                            icon = Icons.Outlined.Add,
                            contentDescription = "Tambah Metode V60",
                            onClick = {
                                editingMethod = null
                                showFormSheet = true
                            },
                            tint = CharcoalEspresso,
                            modifier = Modifier.testTag("add_method_button")
                        )
                    }
                }
            }

            item {
                GlassSearchBar(
                    query = uiState.methodSearchQuery,
                    onQueryChange = onSearch,
                    placeholder = "Cari teknik atau metode V60...",
                    testTag = "methods_search_input"
                )
            }

            if (uiState.methods.isEmpty()) {
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 24.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CoffeeMaker,
                                contentDescription = null,
                                tint = CremaGold,
                                modifier = Modifier.size(42.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Belum ada metode V60",
                                style = MaterialTheme.typography.titleLarge,
                                color = OatCream
                            )
                            Text(
                                text = "Tambahkan resep penyeduhan V60 pribadi Anda.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedLatte
                            )
                        }
                    }
                }
            } else {
                items(uiState.methods, key = { it.id }) { method ->
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("method_item_${method.id}"),
                        cornerRadius = 22.dp,
                        onClick = { onMethodClick(method) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_gooseneck_kettle),
                                contentDescription = method.methodName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(70.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = method.methodName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = OatCream,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        color = CremaGold.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = "Rasio ${method.defaultRatio}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CremaGold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Surface(
                                        color = EspressoSurface,
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(1.dp, GlassBorder)
                                    ) {
                                        Text(
                                            text = method.grindSize,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarmFoam,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = method.instructions,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedLatte,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = {
                                    editingMethod = method
                                    showFormSheet = true
                                },
                                modifier = Modifier.testTag("edit_method_${method.id}")
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Ubah Metode", tint = WarmFoam)
                            }
                            IconButton(
                                onClick = { deletingMethod = method },
                                modifier = Modifier.testTag("delete_method_${method.id}")
                            ) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Hapus Metode", tint = TerracottaError)
                            }
                        }
                    }
                }
            }
        }
    }

    if (embeddedInTab) {
        listContent()
    } else {
        CoffeeAtmosphereBackground(scrimAlpha = 0.90f) {
            listContent()
        }
    }

    if (showFormSheet) {
        MethodFormSheet(
            initial = editingMethod,
            isLoading = uiState.isLoading,
            onDismiss = { showFormSheet = false },
            onSave = { name, ratio, grind, instructions ->
                onSaveMethod(editingMethod?.id, name, ratio, grind, instructions) {
                    showFormSheet = false
                }
            }
        )
    }

    // Safety Requirement 5.2: Explicit confirmation dialog before deleting BrewMethod
    deletingMethod?.let { method ->
        GlassConfirmDialog(
            title = "Hapus Metode Seduh?",
            message = "Anda yakin ingin menghapus metode \"${method.methodName}\"? Riwayat seduhan yang sudah tercatat tidak akan terhapus.",
            confirmText = "Hapus Permanen",
            onConfirm = {
                onDeleteMethod(method.id)
                deletingMethod = null
            },
            onDismiss = { deletingMethod = null }
        )
    }
}

@Composable
fun MethodDetailScreen(
    method: BrewMethod,
    onBack: () -> Unit,
    onUpdateMethod: (id: Int, name: String, ratio: String, grind: String, instructions: String, onDone: () -> Unit) -> Unit,
    onDeleteMethod: (Int, () -> Unit) -> Unit,
    onUseInCalculator: (BrewMethod) -> Unit
) {
    var showEditSheet by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamCanvas)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.32f)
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
                    .testTag("method_detail_back")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    onClick = { showEditSheet = true },
                    shape = androidx.compose.foundation.shape.CircleShape,
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .size(46.dp)
                        .bounceClick()
                        .testTag("method_detail_edit")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit Metode", tint = Color.White)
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
                        .testTag("method_detail_delete")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Hapus Metode", tint = Color(0xFFFFB4A9))
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(top = 96.dp, start = 24.dp, end = 24.dp, bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_gooseneck_kettle),
                contentDescription = method.methodName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(180.dp)
                    .shadow(12.dp, CircleShape)
                    .clip(CircleShape)
                    .border(5.dp, Color.White, CircleShape)
            )

            Spacer(modifier = Modifier.height(18.dp))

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
                    Text(
                        text = "Rasio ${method.defaultRatio}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = method.methodName,
                    style = MaterialTheme.typography.displayMedium,
                    color = CharcoalEspresso
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Teknik Manual Brew V60",
                    style = MaterialTheme.typography.titleMedium,
                    color = CaramelGoldDeep
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpecGridTile(Icons.Outlined.WaterDrop, "Rasio", method.defaultRatio, Modifier.weight(1f))
                    SpecGridTile(Icons.Outlined.Grain, "Gilingan", method.grindSize, Modifier.weight(1f))
                    SpecGridTile(Icons.Outlined.CoffeeMaker, "Alat", "V60", Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Panduan Langkah Penyeduhan",
                    style = MaterialTheme.typography.titleMedium,
                    color = CharcoalEspresso
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = SandSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, TaupeBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = method.instructions,
                        style = MaterialTheme.typography.bodyLarge,
                        color = CharcoalEspresso,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            CremaGradientButton(
                text = "Pakai di Kalkulator",
                onClick = { onUseInCalculator(method) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("use_method_in_calc_button")
            )
        }
    }

    if (showEditSheet) {
        MethodFormSheet(
            initial = method,
            isLoading = false,
            onDismiss = { showEditSheet = false },
            onSave = { name, ratio, grind, instructions ->
                onUpdateMethod(method.id, name, ratio, grind, instructions) {
                    showEditSheet = false
                }
            }
        )
    }

    if (showDeleteConfirm) {
        GlassConfirmDialog(
            title = "Hapus Metode Seduh?",
            message = "Anda yakin ingin menghapus metode \"${method.methodName}\" secara permanen?",
            confirmText = "Hapus Permanen",
            onConfirm = {
                showDeleteConfirm = false
                onDeleteMethod(method.id, onBack)
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MethodFormSheet(
    initial: BrewMethod?,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, ratio: String, grind: String, instructions: String) -> Unit
) {
    var name by remember { mutableStateOf(initial?.methodName.orEmpty()) }
    var ratio by remember { mutableStateOf(initial?.defaultRatio ?: "1:15") }
    var grind by remember { mutableStateOf(initial?.grindSize ?: "Medium-Fine") }
    var instructions by remember { mutableStateOf(initial?.instructions.orEmpty()) }
    var submitted by remember { mutableStateOf(false) }

    val nameError = if (submitted) ValidationUtils.validateRequiredName(name, "Nama metode V60") else null
    val ratioError = if (submitted || ratio.isNotEmpty()) ValidationUtils.validateBrewRatio(ratio) else null
    val instructionsError = if (submitted && instructions.trim().isEmpty()) "Langkah penyeduhan wajib diisi." else null

    val ratioPresets = listOf("1:14", "1:15", "1:16", "1:17")
    val grindPresets = listOf("Fine", "Medium-Fine", "Medium", "Medium-Coarse")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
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
                text = if (initial == null) "Tambah Metode V60" else "Ubah Metode V60",
                style = MaterialTheme.typography.headlineMedium,
                color = OatCream
            )

            GlassTextField(
                value = name,
                onValueChange = { name = it },
                label = "Nama Metode *",
                placeholder = "Contoh: Tetsu Kasuya 4:6 Method",
                leadingIcon = Icons.Outlined.CoffeeMaker,
                isError = nameError != null,
                supportingText = nameError,
                testTag = "method_form_name"
            )

            Text(
                text = "Rasio Bawaan",
                style = MaterialTheme.typography.labelMedium,
                color = WarmFoam
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ratioPresets.forEach { preset ->
                    FilterChip(
                        selected = ratio == preset,
                        onClick = { ratio = preset },
                        label = { Text(preset) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CaramelGold,
                            selectedLabelColor = Color.White,
                            containerColor = SandSurface,
                            labelColor = CharcoalEspresso
                        ),
                        border = null
                    )
                }
            }
            GlassTextField(
                value = ratio,
                onValueChange = { ratio = it },
                label = "Rasio (misal 1:15) *",
                leadingIcon = Icons.Outlined.WaterDrop,
                isError = ratioError != null,
                supportingText = ratioError,
                testTag = "method_form_ratio"
            )

            Text(
                text = "Ukuran Gilingan (Grind Size)",
                style = MaterialTheme.typography.labelMedium,
                color = WarmFoam
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                grindPresets.forEach { g ->
                    FilterChip(
                        selected = grind == g,
                        onClick = { grind = g },
                        label = { Text(g) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CaramelGold,
                            selectedLabelColor = Color.White,
                            containerColor = SandSurface,
                            labelColor = CharcoalEspresso
                        ),
                        border = null
                    )
                }
            }

            GlassTextField(
                value = instructions,
                onValueChange = { instructions = it },
                label = "Langkah Penyeduhan *",
                placeholder = "1. Bilas filter...\n2. Blooming 45ml selama 45 detik...",
                leadingIcon = Icons.Outlined.FormatListNumbered,
                singleLine = false,
                minLines = 3,
                maxLines = 6,
                isError = instructionsError != null,
                supportingText = instructionsError,
                testTag = "method_form_instructions"
            )

            Spacer(modifier = Modifier.height(6.dp))

            CremaGradientButton(
                text = if (initial == null) "Simpan Metode" else "Perbarui Metode",
                onClick = {
                    submitted = true
                    if (ValidationUtils.validateRequiredName(name, "Nama metode V60") == null &&
                        ValidationUtils.validateBrewRatio(ratio) == null &&
                        instructions.trim().isNotEmpty()
                    ) {
                        onSave(name, ratio, grind, instructions)
                    }
                },
                isLoading = isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("method_form_submit")
            )
        }
    }
}
