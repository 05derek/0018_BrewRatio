package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.SessionSnapshot
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AuthUiState
import com.example.util.ValidationUtils

@Composable
fun ProfileScreen(
    authState: AuthUiState,
    session: SessionSnapshot,
    onRefreshProfile: () -> Unit,
    onUpdateProfile: (name: String, bio: String, favoriteRoast: String, phoneNumber: String) -> Unit,
    onUpdateServerUrl: (String) -> Unit,
    onOpenLocalFiles: () -> Unit,
    onOpenMethods: () -> Unit,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = authState.profile
    var name by remember(profile?.name, session.userName) {
        mutableStateOf(profile?.name ?: session.userName.orEmpty())
    }
    var bio by remember(profile?.bio) {
        mutableStateOf(profile?.bio.orEmpty())
    }
    var favoriteRoast by remember(profile?.favoriteRoast) {
        mutableStateOf(profile?.favoriteRoast.orEmpty())
    }
    var phoneNumber by remember(profile?.phoneNumber) {
        mutableStateOf(profile?.phoneNumber.orEmpty())
    }
    var serverUrl by remember(session.baseUrl) {
        mutableStateOf(session.baseUrl)
    }
    var profileSubmitted by remember { mutableStateOf(false) }
    var serverSubmitted by remember { mutableStateOf(false) }
    var showDeleteAccountConfirm by remember { mutableStateOf(false) }

    val nameError = if (profileSubmitted) ValidationUtils.validateRequiredName(name, "Nama lengkap") else null
    val phoneError = if (profileSubmitted || phoneNumber.isNotEmpty()) ValidationUtils.validateOptionalPhone(phoneNumber) else null
    val serverUrlError = if (serverSubmitted) ValidationUtils.validateServerUrl(serverUrl) else null

    val roastOptions = listOf("Light", "Medium-Light", "Medium", "Medium-Dark", "Dark")

    LaunchedEffect(Unit) {
        onRefreshProfile()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Profil Barista",
                style = MaterialTheme.typography.headlineLarge,
                color = OatCream
            )
            GlassCircleIconButton(
                icon = Icons.Outlined.Sync,
                contentDescription = "Muat ulang profil",
                onClick = onRefreshProfile,
                modifier = Modifier.testTag("profile_refresh_button")
            )
        }

        // User Identity & Role Card in Roasted Espresso Brown Gradient
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color.Transparent,
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(
                    Brush.linearGradient(
                        listOf(EspressoBrownStart, EspressoBrownEnd)
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = CaramelGold.copy(alpha = 0.25f),
                    border = BorderStroke(1.5.dp, LatteWarm),
                    modifier = Modifier.size(58.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            tint = androidx.compose.ui.graphics.Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile?.name?.ifBlank { session.userName } ?: session.userName ?: "Pengguna",
                        style = MaterialTheme.typography.titleLarge,
                        color = androidx.compose.ui.graphics.Color.White
                    )
                    Text(
                        text = profile?.email?.ifBlank { session.userEmail } ?: session.userEmail ?: "-",
                        style = MaterialTheme.typography.bodyMedium,
                        color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = CaramelGold,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = profile?.role ?: session.userRole,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = androidx.compose.ui.graphics.Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        // Quick Shortcuts to Methods & Local Files
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GlassCard(
                modifier = Modifier.weight(1f),
                cornerRadius = 20.dp,
                onClick = onOpenMethods
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.CoffeeMaker, contentDescription = null, tint = CremaGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Metode V60", style = MaterialTheme.typography.labelLarge, color = OatCream)
                }
            }
            GlassCard(
                modifier = Modifier.weight(1f),
                cornerRadius = 20.dp,
                onClick = onOpenLocalFiles
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Description, contentDescription = null, tint = CremaGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Berkas .txt", style = MaterialTheme.typography.labelLarge, color = OatCream)
                }
            }
        }

        // Edit Profile Card (REQ-4, supports clearing optional fields)
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 26.dp
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Ubah Informasi Profil",
                    style = MaterialTheme.typography.titleLarge,
                    color = OatCream
                )
                Text(
                    text = "Kosongkan kolom opsional jika ingin menghapus datanya.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedLatte
                )

                GlassTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Nama Lengkap *",
                    leadingIcon = Icons.Outlined.Person,
                    isError = nameError != null,
                    supportingText = nameError,
                    testTag = "profile_name_input"
                )

                Text(
                    text = "Tingkat Sangrai Favorit (Opsional)",
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmFoam
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    roastOptions.forEach { option ->
                        val selected = favoriteRoast == option
                        FilterChip(
                            selected = selected,
                            onClick = { favoriteRoast = if (selected) "" else option },
                            label = { Text(option) },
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

                GlassTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = "Nomor Telepon (Opsional)",
                    leadingIcon = Icons.Outlined.Phone,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    isError = phoneError != null,
                    supportingText = phoneError,
                    testTag = "profile_phone_input"
                )

                GlassTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = "Bio (Opsional)",
                    leadingIcon = Icons.Outlined.EditNote,
                    singleLine = false,
                    minLines = 2,
                    maxLines = 4,
                    testTag = "profile_bio_input"
                )

                CremaGradientButton(
                    text = "Simpan Profil",
                    onClick = {
                        profileSubmitted = true
                        if (ValidationUtils.validateRequiredName(name, "Nama lengkap") == null &&
                            ValidationUtils.validateOptionalPhone(phoneNumber) == null
                        ) {
                            onUpdateProfile(name, bio, favoriteRoast, phoneNumber)
                        }
                    },
                    isLoading = authState.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_save_button")
                )
            }
        }

        // Backend Server Settings
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Koneksi Backend Express.js",
                    style = MaterialTheme.typography.titleMedium,
                    color = OatCream
                )
                GlassTextField(
                    value = serverUrl,
                    onValueChange = {
                        serverUrl = it
                        serverSubmitted = false
                    },
                    label = "Server Base URL",
                    leadingIcon = Icons.Outlined.Dns,
                    isError = serverUrlError != null,
                    supportingText = serverUrlError,
                    testTag = "profile_server_url_input"
                )
                OutlinedButton(
                    onClick = {
                        serverSubmitted = true
                        if (ValidationUtils.validateServerUrl(serverUrl) == null) {
                            onUpdateServerUrl(serverUrl)
                        }
                    },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, CremaGold.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmFoam),
                    modifier = Modifier
                        .align(Alignment.End)
                        .heightIn(min = 48.dp)
                        .testTag("profile_save_url_button")
                ) {
                    Text("Perbarui Server URL")
                }
            }
        }

        // Logout & Delete Account (REQ-5 + Safety Requirement 5.2)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onLogout,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, WarmFoam.copy(alpha = 0.4f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = OatCream),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
                    .testTag("profile_logout_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Keluar", fontWeight = FontWeight.SemiBold)
            }

            Button(
                onClick = { showDeleteAccountConfirm = true },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TerracottaError.copy(alpha = 0.12f),
                    contentColor = TerracottaError
                ),
                border = BorderStroke(1.dp, TerracottaError.copy(alpha = 0.5f)),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
                    .testTag("profile_delete_account_button")
            ) {
                Icon(Icons.Outlined.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Hapus Akun", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showDeleteAccountConfirm) {
        GlassConfirmDialog(
            title = "Hapus Akun Permanen?",
            message = "Tindakan ini akan menghapus akun Anda beserta seluruh katalog biji kopi, metode seduh, dan riwayat logbook dari PostgreSQL secara permanen.",
            confirmText = "Ya, Hapus Akun",
            onConfirm = {
                showDeleteAccountConfirm = false
                onDeleteAccount()
            },
            onDismiss = { showDeleteAccountConfirm = false }
        )
    }
}
