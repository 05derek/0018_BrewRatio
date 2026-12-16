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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.remote.CoffeeBean
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.BrewUiState
import com.example.util.ValidationUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BeansScreen(
    uiState: BrewUiState,
    onSearch: (String) -> Unit,
    onSaveBean: (id: Int?, name: String, origin: String, roast: String, process: String, onDone: () -> Unit) -> Unit,
    onDeleteBean: (Int) -> Unit,
    onBeanClick: (CoffeeBean) -> Unit,
    modifier: Modifier = Modifier
) {
    var roastFilter by remember { mutableStateOf("Semua") }
    var showFormSheet by remember { mutableStateOf(false) }
    var editingBean by remember { mutableStateOf<CoffeeBean?>(null) }
    var deletingBean by remember { mutableStateOf<CoffeeBean?>(null) }

    val roastFilters = listOf("Semua", "Light", "Medium-Light", "Medium", "Medium-Dark", "Dark")

    val filteredBeans = remember(uiState.beans, roastFilter) {
        if (roastFilter == "Semua") uiState.beans
        else uiState.beans.filter { it.roastLevel.equals(roastFilter, ignoreCase = true) }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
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
                        Column {
                            Text(
                                text = "Katalog Biji Kopi",
                                style = MaterialTheme.typography.headlineLarge,
                                color = OatCream
                            )
                            Text(
                                text = "${uiState.beans.size} koleksi single origin & blend",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedLatte
                            )
                        }
                        GlassCircleIconButton(
                            icon = Icons.Outlined.Add,
                            contentDescription = "Tambah Biji Kopi",
                            onClick = {
                                editingBean = null
                                showFormSheet = true
                            },
                            tint = CharcoalEspresso,
                            modifier = Modifier.testTag("add_bean_button")
                        )
                    }
                }
            }

            item {
                GlassSearchBar(
                    query = uiState.beanSearchQuery,
                    onQueryChange = onSearch,
                    placeholder = "Cari nama biji atau daerah asal (origin)...",
                    testTag = "beans_search_input"
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    roastFilters.forEach { level ->
                        val selected = roastFilter == level
                        FilterChip(
                            selected = selected,
                            onClick = { roastFilter = level },
                            label = { Text(level) },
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
            }

            if (filteredBeans.isEmpty()) {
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
                                imageVector = Icons.Outlined.Grain,
                                contentDescription = null,
                                tint = CremaGold,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Belum ada data biji kopi",
                                style = MaterialTheme.typography.titleLarge,
                                color = OatCream
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Tambahkan biji kopi Anda dengan tombol + di kanan atas.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedLatte
                            )
                        }
                    }
                }
            } else {
                items(filteredBeans, key = { it.id }) { bean ->
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bean_item_${bean.id}"),
                        cornerRadius = 22.dp,
                        onClick = { onBeanClick(bean) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_coffee_beans),
                                contentDescription = bean.beanName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = bean.beanName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = OatCream,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = bean.origin,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CremaGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        color = CremaGold.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = bean.roastLevel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarmFoam,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Surface(
                                        color = EspressoSurface,
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(1.dp, GlassBorder)
                                    ) {
                                        Text(
                                            text = bean.processType,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MutedLatte,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            IconButton(
                                onClick = {
                                    editingBean = bean
                                    showFormSheet = true
                                },
                                modifier = Modifier.testTag("edit_bean_${bean.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Ubah Biji",
                                    tint = WarmFoam
                                )
                            }
                            IconButton(
                                onClick = { deletingBean = bean },
                                modifier = Modifier.testTag("delete_bean_${bean.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Hapus Biji",
                                    tint = TerracottaError
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFormSheet) {
        BeanFormSheet(
            initial = editingBean,
            isLoading = uiState.isLoading,
            onDismiss = { showFormSheet = false },
            onSave = { name, origin, roast, process ->
                onSaveBean(editingBean?.id, name, origin, roast, process) {
                    showFormSheet = false
                }
            }
        )
    }

    deletingBean?.let { bean ->
        GlassConfirmDialog(
            title = "Hapus Biji Kopi?",
            message = "Anda yakin ingin menghapus \"${bean.beanName}\" dari katalog? Riwayat seduhan lama tetap aman tersimpan.",
            confirmText = "Hapus",
            onConfirm = {
                onDeleteBean(bean.id)
                deletingBean = null
            },
            onDismiss = { deletingBean = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BeanDetailScreen(
    bean: CoffeeBean,
    onBack: () -> Unit,
    onUpdateBean: (id: Int, name: String, origin: String, roast: String, process: String, onDone: () -> Unit) -> Unit,
    onDeleteBean: (Int, () -> Unit) -> Unit,
    onBrewWithBean: (CoffeeBean) -> Unit
) {
    var showEditSheet by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamCanvas)
    ) {
        // Roasted Espresso Brown Top Arch Header (matching Image 2 right screen)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.32f)
                .clip(RoundedCornerShape(bottomStart = 42.dp, bottomEnd = 42.dp))
                .background(Brush.verticalGradient(listOf(EspressoBrownStart, EspressoBrownEnd)))
        )

        // Floating White Outlined Action Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                modifier = Modifier
                    .size(46.dp)
                    .bounceClick()
                    .testTag("bean_detail_back")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    onClick = { showEditSheet = true },
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .size(46.dp)
                        .bounceClick()
                        .testTag("bean_detail_edit")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit Biji Kopi", tint = Color.White)
                    }
                }
                Surface(
                    onClick = { showDeleteConfirm = true },
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .size(46.dp)
                        .bounceClick()
                        .testTag("bean_detail_delete")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Hapus Biji Kopi", tint = Color(0xFFFFB4A9))
                    }
                }
            }
        }

        // Overlapping Circular Coffee Medallion + Detail Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(top = 96.dp, start = 24.dp, end = 24.dp, bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_coffee_beans),
                contentDescription = bean.beanName,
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
                        text = bean.roastLevel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = bean.beanName,
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                    color = CharcoalEspresso
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Single Origin • ${bean.origin}",
                    style = MaterialTheme.typography.titleMedium,
                    color = CaramelGoldDeep
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Biji kopi pilihan dengan karakter sangrai ${bean.roastLevel.lowercase()} dan proses pascapanen ${bean.processType.lowercase()}. Siap diseduh menggunakan metode V60 untuk mengekstrak kejernihan rasa optimal.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MutedTaupe
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpecGridTile(Icons.Outlined.Public, "Origin", bean.origin, Modifier.weight(1f))
                    SpecGridTile(Icons.Outlined.Whatshot, "Roast", bean.roastLevel, Modifier.weight(1f))
                    SpecGridTile(Icons.Outlined.Science, "Proses", bean.processType, Modifier.weight(1f))
                    SpecGridTile(Icons.Outlined.CoffeeMaker, "Metode", "V60", Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            CremaGradientButton(
                text = "Seduh Biji Ini",
                onClick = { onBrewWithBean(bean) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("brew_with_bean_button")
            )
        }
    }

    if (showEditSheet) {
        BeanFormSheet(
            initial = bean,
            isLoading = false,
            onDismiss = { showEditSheet = false },
            onSave = { name, origin, roast, process ->
                onUpdateBean(bean.id, name, origin, roast, process) {
                    showEditSheet = false
                }
            }
        )
    }

    if (showDeleteConfirm) {
        GlassConfirmDialog(
            title = "Hapus Biji Kopi?",
            message = "Hapus \"${bean.beanName}\" dari katalog Anda?",
            confirmText = "Hapus",
            onConfirm = {
                showDeleteConfirm = false
                onDeleteBean(bean.id, onBack)
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}

@Composable
fun SpecGridTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = EspressoSurface.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, GlassBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = CremaGold,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MutedLatte,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = OatCream,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BeanFormSheet(
    initial: CoffeeBean?,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, origin: String, roast: String, process: String) -> Unit
) {
    var name by remember { mutableStateOf(initial?.beanName.orEmpty()) }
    var origin by remember { mutableStateOf(initial?.origin.orEmpty()) }
    var roast by remember { mutableStateOf(initial?.roastLevel ?: "Medium") }
    var process by remember { mutableStateOf(initial?.processType ?: "Washed") }
    var submitted by remember { mutableStateOf(false) }

    val nameError = if (submitted) ValidationUtils.validateRequiredName(name, "Nama biji kopi") else null
    val originError = if (submitted) ValidationUtils.validateRequiredName(origin, "Daerah asal (origin)") else null
    val processError = if (submitted) ValidationUtils.validateRequiredName(process, "Proses pascapanen") else null

    val roastChoices = listOf("Light", "Medium-Light", "Medium", "Medium-Dark", "Dark")
    val processChoices = listOf("Washed", "Natural", "Honey", "Anaerobic")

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
                text = if (initial == null) "Tambah Biji Kopi" else "Ubah Detail Biji Kopi",
                style = MaterialTheme.typography.headlineMedium,
                color = OatCream
            )

            GlassTextField(
                value = name,
                onValueChange = { name = it },
                label = "Nama Biji Kopi *",
                placeholder = "Contoh: Ethiopia Guji Hambela",
                leadingIcon = Icons.Outlined.Grain,
                isError = nameError != null,
                supportingText = nameError,
                testTag = "bean_form_name"
            )

            GlassTextField(
                value = origin,
                onValueChange = { origin = it },
                label = "Daerah Asal (Origin) *",
                placeholder = "Contoh: Guji, Ethiopia / Aceh Gayo",
                leadingIcon = Icons.Outlined.Public,
                isError = originError != null,
                supportingText = originError,
                testTag = "bean_form_origin"
            )

            Text(
                text = "Tingkat Sangrai (Roast Level)",
                style = MaterialTheme.typography.labelMedium,
                color = WarmFoam
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                roastChoices.forEach { item ->
                    FilterChip(
                        selected = roast == item,
                        onClick = { roast = item },
                        label = { Text(item) },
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

            Text(
                text = "Proses Pascapanen",
                style = MaterialTheme.typography.labelMedium,
                color = WarmFoam
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                processChoices.forEach { item ->
                    FilterChip(
                        selected = process == item,
                        onClick = { process = item },
                        label = { Text(item) },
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
                value = process,
                onValueChange = { process = it },
                label = "Atau tulis proses kustom *",
                leadingIcon = Icons.Outlined.Science,
                isError = processError != null,
                supportingText = processError,
                testTag = "bean_form_process"
            )

            Spacer(modifier = Modifier.height(6.dp))

            CremaGradientButton(
                text = if (initial == null) "Simpan Biji Kopi" else "Perbarui Biji",
                onClick = {
                    submitted = true
                    if (ValidationUtils.validateRequiredName(name, "Nama biji kopi") == null &&
                        ValidationUtils.validateRequiredName(origin, "Daerah asal (origin)") == null &&
                        ValidationUtils.validateRequiredName(process, "Proses pascapanen") == null
                    ) {
                        onSave(name, origin, roast, process)
                    }
                },
                isLoading = isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bean_form_submit")
            )
        }
    }
}
