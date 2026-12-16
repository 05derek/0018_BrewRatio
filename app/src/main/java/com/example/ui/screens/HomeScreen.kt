package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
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
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.remote.BrewLog
import com.example.data.remote.BrewMethod
import com.example.data.remote.CoffeeBean
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.BrewUiState

private enum class HomeTab(val label: String) {
    ALL("Semua"),
    BEANS("Biji Kopi"),
    METHODS("Metode V60"),
    LOGS("Logbook")
}

@Composable
fun HomeScreen(
    uiState: BrewUiState,
    userName: String?,
    onSearchQuery: (String) -> Unit,
    onOpenCalculator: () -> Unit,
    onOpenBeans: () -> Unit,
    onOpenMethods: () -> Unit,
    onOpenLogs: () -> Unit,
    onOpenLocalFiles: () -> Unit,
    onSelectBeanForCalc: (CoffeeBean) -> Unit,
    onSelectMethodForCalc: (BrewMethod) -> Unit,
    onBeanClick: (CoffeeBean) -> Unit,
    onMethodClick: (BrewMethod) -> Unit,
    onLogClick: (BrewLog) -> Unit,
    modifier: Modifier = Modifier
) {
    var localSearch by remember { mutableStateOf("") }
    var activeTab by remember { mutableStateOf(HomeTab.ALL) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Clean Top Header (matching Image 2 white header + coffee avatar + notification/files icon)
        item {
            AnimatedEntrance(delayMillis = 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = EspressoBrownEnd,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Coffee,
                                    contentDescription = null,
                                    tint = LatteWarm,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Selamat seduh,",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedTaupe
                            )
                            Text(
                                text = userName?.takeIf { it.isNotBlank() } ?: "Barista BrewRatio",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp
                                ),
                                color = CharcoalEspresso,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Box {
                        GlassCircleIconButton(
                            icon = Icons.Outlined.Description,
                            contentDescription = "Berkas Logbook Lokal",
                            onClick = onOpenLocalFiles,
                            containerColor = SandSurface,
                            tint = CharcoalEspresso,
                            modifier = Modifier.testTag("home_local_files_button")
                        )
                        if (uiState.localFiles.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(CaramelGold)
                            )
                        }
                    }
                }
            }
        }

        // 2. Pill Search Bar + Signature Caramel Gold Circular Button (matching Image 2)
        item {
            AnimatedEntrance(delayMillis = 50) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassSearchBar(
                        query = localSearch,
                        onQueryChange = {
                            localSearch = it
                            onSearchQuery(it)
                        },
                        placeholder = "Cari biji kopi atau metode...",
                        modifier = Modifier.weight(1f),
                        testTag = "home_search_input"
                    )
                    Surface(
                        onClick = onOpenCalculator,
                        shape = CircleShape,
                        color = CaramelGold,
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .size(52.dp)
                            .bounceClick()
                            .testTag("home_quick_calc_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Buka Kalkulator Presisi",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Caramel Gold Pill Category Tabs (matching Image 2 "Categories" pill row)
        item {
            AnimatedEntrance(delayMillis = 90) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Kategori",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CharcoalEspresso
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HomeTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            val containerColor by animateColorAsState(
                                targetValue = if (selected) CaramelGold else SandSurface,
                                animationSpec = tween(220),
                                label = "tab_bg"
                            )
                            val textColor by animateColorAsState(
                                targetValue = if (selected) Color.White else CharcoalEspresso,
                                animationSpec = tween(220),
                                label = "tab_fg"
                            )

                            Surface(
                                onClick = { activeTab = tab },
                                shape = RoundedCornerShape(50),
                                color = containerColor,
                                modifier = Modifier
                                    .heightIn(min = 42.dp)
                                    .bounceClick()
                                    .testTag("home_tab_${tab.name.lowercase()}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = textColor,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Signature Roasted Espresso Brown Showcase Cards (matching Image 2)
        item {
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    fadeIn(tween(240)) togetherWith fadeOut(tween(180))
                },
                label = "home_tab_content"
            ) { currentTab ->
                when (currentTab) {
                    HomeTab.ALL, HomeTab.BEANS -> {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (currentTab == HomeTab.ALL) "Koleksi Biji Kopi" else "Semua Biji Kopi",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CharcoalEspresso
                                )
                                Text(
                                    text = "Lihat semua",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = CaramelGoldDeep,
                                    modifier = Modifier
                                        .clickable(onClick = onOpenBeans)
                                        .padding(4.dp)
                                        .testTag("home_view_all_beans")
                                )
                            }

                            if (uiState.beans.isEmpty()) {
                                EmptyMinimalCard(
                                    title = "Belum ada koleksi biji",
                                    subtitle = "Ketuk untuk menambahkan single origin pertama Anda.",
                                    onClick = onOpenBeans
                                )
                            } else {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    items(uiState.beans, key = { it.id }) { bean ->
                                        EspressoShowcaseCard(
                                            imageRes = R.drawable.img_coffee_beans,
                                            badgeText = bean.roastLevel,
                                            title = bean.beanName,
                                            subtitle = bean.origin,
                                            specText = bean.processType,
                                            onCardClick = { onBeanClick(bean) },
                                            onQuickAction = { onSelectBeanForCalc(bean) },
                                            testTag = "home_bean_card_${bean.id}"
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HomeTab.METHODS -> {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Metode Seduh V60",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CharcoalEspresso
                                )
                                Text(
                                    text = "Kelola",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = CaramelGoldDeep,
                                    modifier = Modifier
                                        .clickable(onClick = onOpenMethods)
                                        .padding(4.dp)
                                )
                            }

                            if (uiState.methods.isEmpty()) {
                                EmptyMinimalCard(
                                    title = "Belum ada metode V60",
                                    subtitle = "Hubungkan ke backend atau tambah metode seduh Anda.",
                                    onClick = onOpenMethods
                                )
                            } else {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    items(uiState.methods, key = { it.id }) { method ->
                                        EspressoShowcaseCard(
                                            imageRes = R.drawable.img_gooseneck_kettle,
                                            badgeText = method.defaultRatio,
                                            title = method.methodName,
                                            subtitle = "Grind ${method.grindSize}",
                                            specText = "Manual V60",
                                            onCardClick = { onMethodClick(method) },
                                            onQuickAction = { onSelectMethodForCalc(method) },
                                            testTag = "home_method_card_${method.id}"
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HomeTab.LOGS -> {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Logbook Terbaru",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CharcoalEspresso
                                )
                                Text(
                                    text = "Semua Log",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = CaramelGoldDeep,
                                    modifier = Modifier
                                        .clickable(onClick = onOpenLogs)
                                        .padding(4.dp)
                                )
                            }

                            if (uiState.logs.isEmpty()) {
                                EmptyMinimalCard(
                                    title = "Belum ada catatan seduh",
                                    subtitle = "Mulai hitung rasio di Kalkulator untuk mencatat seduhan.",
                                    onClick = onOpenCalculator
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    uiState.logs.take(3).forEach { log ->
                                        GlassCard(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("home_log_card_${log.id}"),
                                            cornerRadius = 20.dp,
                                            containerColor = Color.White,
                                            onClick = { onLogClick(log) }
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = log.resolvedBeanName(),
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = CharcoalEspresso,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = "${log.coffeeWeightGrams}g • ${log.waterVolumeMl}ml • ${log.waterTempCelsius}°C",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = CaramelGoldDeep
                                                    )
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = CaramelGold
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Star,
                                                            contentDescription = "Rating",
                                                            tint = Color.White,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text(
                                                            text = "${log.rating}/5",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = Color.White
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
        }

        // 5. Roasted Espresso Brown Feature Card with Caramel Gold CTA Pill
        item {
            AnimatedEntrance(delayMillis = 150) {
                Surface(
                    onClick = onOpenCalculator,
                    shape = RoundedCornerShape(26.dp),
                    color = Color.Transparent,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .bounceClick()
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(EspressoBrownStart, EspressoBrownEnd)
                            )
                        )
                        .testTag("home_hero_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1.15f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "PRESISI SEDUH V60",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 1.2.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = LatteWarm
                            )
                            Text(
                                text = "Kalkulator Rasio & Logbook",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 24.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = "Hitung air secara real-time atau ekspor catatan ke .txt.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.86f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = CaramelGold
                            ) {
                                Text(
                                    text = "Seduh Sekarang",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Image(
                            painter = painterResource(id = R.drawable.img_v60_hero),
                            contentDescription = "V60 Pour-Over",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .weight(0.85f)
                                .height(132.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .border(2.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(18.dp))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EspressoShowcaseCard(
    imageRes: Int,
    badgeText: String,
    title: String,
    subtitle: String,
    specText: String,
    onCardClick: () -> Unit,
    onQuickAction: () -> Unit,
    testTag: String
) {
    // Rich Roasted Espresso Brown card with overlapping circular image & white '+' circle (Image 2 signature)
    Box(
        modifier = Modifier
            .width(188.dp)
            .bounceClick()
            .testTag(testTag)
    ) {
        Surface(
            onClick = onCardClick,
            shape = RoundedCornerShape(26.dp),
            color = Color.Transparent,
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 34.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(EspressoBrownStart, EspressoBrownEnd)
                    )
                )
        ) {
            Column(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 74.dp, bottom = 16.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.90f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = specText,
                            style = MaterialTheme.typography.labelSmall,
                            color = LatteWarm,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        onClick = onQuickAction,
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 3.dp,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Gunakan di Kalkulator",
                                tint = CaramelGoldDeep,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Overlapping circular coffee medallion on top center
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(96.dp)
                .shadow(8.dp, CircleShape)
                .clip(CircleShape)
                .border(3.dp, Color.White, CircleShape)
        )
    }
}

@Composable
private fun EmptyMinimalCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        containerColor = SandSurface,
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = CharcoalEspresso
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedTaupe
            )
        }
    }
}
