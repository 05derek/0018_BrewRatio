package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.BrewMethod
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.BrewUiState
import com.example.util.ValidationUtils
import kotlin.math.roundToInt

@Composable
fun CalculatorScreen(
    uiState: BrewUiState,
    isOfflineGuestMode: Boolean,
    onBack: (() -> Unit)?,
    onWeightChange: (String) -> Unit,
    onStepWeight: (Double) -> Unit,
    onRatioChange: (String) -> Unit,
    onWaterTempChange: (String) -> Unit,
    onSelectBean: (Int?) -> Unit,
    onSelectMethod: (BrewMethod?) -> Unit,
    onRatingChange: (Int) -> Unit,
    onFlavorNotesChange: (String) -> Unit,
    onSaveLog: () -> Unit,
    onExportTxt: () -> Unit,
    onOpenLocalFiles: () -> Unit,
    modifier: Modifier = Modifier
) {
    val calc = uiState.calculator
    val ratioPresets = listOf("1:14", "1:15", "1:16", "1:17", "1:18")

    val animatedWaterMl by animateFloatAsState(
        targetValue = calc.waterVolumeMl.toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "water_ml_anim"
    )
    val waterProgress by animateFloatAsState(
        targetValue = (calc.waterVolumeMl / 500.0).toFloat().coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 420),
        label = "water_bar_anim"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Minimalist Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                GlassCircleIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    onClick = onBack,
                    modifier = Modifier.testTag("calc_back_button")
                )
            } else {
                Column {
                    Text(
                        text = "Kalkulator V60",
                        style = MaterialTheme.typography.headlineLarge,
                        color = CharcoalEspresso
                    )
                    Text(
                        text = if (isOfflineGuestMode) "Mode Luring (Offline)" else "Hitung presisi rasio & catat seduhan",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedTaupe
                    )
                }
            }

            if (onBack != null) {
                Text(
                    text = "Kalkulator V60",
                    style = MaterialTheme.typography.headlineMedium,
                    color = CharcoalEspresso
                )
            }

            GlassCircleIconButton(
                icon = Icons.Outlined.Description,
                contentDescription = "Berkas Lokal .txt",
                onClick = onOpenLocalFiles,
                modifier = Modifier.testTag("calc_local_files_button")
            )
        }

        // Animated Precision Output Banner (Roasted Espresso Brown Gradient Card matching Image 2)
        AnimatedEntrance(delayMillis = 40) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = androidx.compose.ui.graphics.Color.Transparent,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(listOf(EspressoBrownStart, EspressoBrownEnd)))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "TOTAL KEBUTUHAN AIR",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 1.1.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = LatteWarm
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${((animatedWaterMl * 10f).roundToInt() / 10f)} ml",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = androidx.compose.ui.graphics.Color.White,
                                modifier = Modifier.testTag("calc_water_result")
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, LatteWarm.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = "Blooming (2.5x)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = "${calc.bloomWaterMl} ml",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = LatteWarm
                                )
                            }
                        }
                    }

                    // Animated Pour Gauge
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.16f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(waterProgress)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(listOf(LatteWarm, androidx.compose.ui.graphics.Color(0xFFF3C69F)))
                                )
                        )
                    }
                }
            }
        }

        // Dose Card
        AnimatedEntrance(delayMillis = 90) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                containerColor = AlabasterCard
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Dosis Kopi",
                                style = MaterialTheme.typography.titleMedium,
                                color = CharcoalEspresso
                            )
                            Text(
                                text = "Berat bubuk kopi (gram)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedTaupe
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SandSurface
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                IconButton(
                                    onClick = { onStepWeight(-1.0) },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("calc_weight_minus")
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Kurangi", tint = CharcoalEspresso)
                                }
                                Text(
                                    text = "${calc.coffeeWeightGrams.let { if (it % 1.0 == 0.0) it.toInt() else it }}g",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = CharcoalEspresso,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                                IconButton(
                                    onClick = { onStepWeight(1.0) },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("calc_weight_plus")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Tambah", tint = CharcoalEspresso)
                                }
                            }
                        }
                    }

                    GlassTextField(
                        value = calc.coffeeWeightText,
                        onValueChange = onWeightChange,
                        label = "Berat Bubuk Kopi (g)",
                        placeholder = "18",
                        leadingIcon = Icons.Outlined.Scale,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        isError = calc.coffeeWeightGrams <= 0.0,
                        supportingText = if (calc.coffeeWeightGrams <= 0.0) {
                            "Masukkan berat kopi > 0 gram untuk menghitung volume air."
                        } else null,
                        testTag = "calc_weight_input"
                    )
                }
            }
        }

        // Ratio & Brew Method Card
        AnimatedEntrance(delayMillis = 140) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                containerColor = AlabasterCard
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Rasio & Metode Seduh",
                        style = MaterialTheme.typography.titleMedium,
                        color = CharcoalEspresso
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ratioPresets.forEach { preset ->
                            FilterChip(
                                selected = calc.ratioText == preset,
                                onClick = { onRatioChange(preset) },
                                label = { Text(preset, fontFamily = JetBrainsMonoFontFamily) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CaramelGold,
                                    selectedLabelColor = androidx.compose.ui.graphics.Color.White,
                                    containerColor = SandSurface,
                                    labelColor = CharcoalEspresso
                                ),
                                border = null,
                                modifier = Modifier.testTag("ratio_chip_${preset.replace(":", "_")}")
                            )
                        }
                    }

                    val ratioErr = ValidationUtils.validateBrewRatio(calc.ratioText)
                    GlassTextField(
                        value = calc.ratioText,
                        onValueChange = onRatioChange,
                        label = "Rasio Kustom (misal 1:15)",
                        leadingIcon = Icons.Outlined.WaterDrop,
                        isError = ratioErr != null,
                        supportingText = ratioErr,
                        testTag = "calc_ratio_input"
                    )

                    if (!isOfflineGuestMode && uiState.methods.isNotEmpty()) {
                        Text(
                            text = "Metode V60 Tersimpan",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedTaupe
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uiState.methods.forEach { method ->
                                val selected = calc.selectedMethodId == method.id
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectMethod(if (selected) null else method) },
                                    label = { Text("${method.methodName} (${method.defaultRatio})") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CaramelGold,
                                        selectedLabelColor = androidx.compose.ui.graphics.Color.White,
                                        containerColor = SandSurface,
                                        labelColor = CharcoalEspresso
                                    ),
                                    border = null
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bean, Temp, Rating & Notes Card
        AnimatedEntrance(delayMillis = 190) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                containerColor = AlabasterCard
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (!isOfflineGuestMode && uiState.beans.isNotEmpty()) {
                        Text(
                            text = "Pilih Biji Kopi",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedTaupe
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uiState.beans.forEach { bean ->
                                val selected = calc.selectedBeanId == bean.id
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectBean(if (selected) null else bean.id) },
                                    label = { Text(bean.beanName) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CaramelGold,
                                        selectedLabelColor = androidx.compose.ui.graphics.Color.White,
                                        containerColor = SandSurface,
                                        labelColor = CharcoalEspresso
                                    ),
                                    border = null
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassTextField(
                            value = calc.waterTempText,
                            onValueChange = onWaterTempChange,
                            label = "Suhu Air (°C)",
                            leadingIcon = Icons.Outlined.Thermostat,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            isError = calc.waterTempCelsius == null,
                            supportingText = if (calc.waterTempCelsius == null) "Rentang: 60–100 °C" else null,
                            modifier = Modifier.weight(1f),
                            testTag = "calc_temp_input"
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Rating (${calc.rating}/5)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedTaupe
                            )
                            Row {
                                (1..5).forEach { star ->
                                    val selected = star <= calc.rating
                                    val starScale by animateFloatAsState(
                                        targetValue = if (selected) 1.12f else 0.95f,
                                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                        label = "star_scale_$star"
                                    )
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "Rating $star",
                                        tint = if (selected) AmberRating else TaupeBorder,
                                        modifier = Modifier
                                            .size(30.dp)
                                            .scale(starScale)
                                            .clickable { onRatingChange(star) }
                                            .padding(3.dp)
                                            .testTag("calc_star_$star")
                                    )
                                }
                            }
                        }
                    }

                    GlassTextField(
                        value = calc.flavorNotes,
                        onValueChange = onFlavorNotesChange,
                        label = "Catatan Rasa (Flavor Notes)",
                        placeholder = "Jasmine, sweet peach, clean body...",
                        leadingIcon = Icons.Outlined.EditNote,
                        singleLine = false,
                        minLines = 2,
                        maxLines = 3,
                        testTag = "calc_flavor_notes_input"
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    if (!isOfflineGuestMode) {
                        CremaGradientButton(
                            text = "Simpan Log Seduh",
                            onClick = onSaveLog,
                            enabled = calc.canSaveLog,
                            isLoading = uiState.isLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("calc_save_log_button")
                        )
                    }

                    OutlinedButton(
                        onClick = onExportTxt,
                        enabled = calc.coffeeWeightGrams > 0.0,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, TaupeBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SandSurface,
                            contentColor = CharcoalEspresso
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("calc_export_txt_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SaveAlt,
                            contentDescription = null,
                            tint = CaramelGoldDeep,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Ekspor Ringkasan ke .txt (Lokal)",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}
