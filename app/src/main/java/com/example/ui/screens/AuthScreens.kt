package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AuthUiState
import com.example.util.ValidationUtils

@Composable
fun LoginScreen(
    uiState: AuthUiState,
    currentBaseUrl: String,
    onBack: () -> Unit,
    onLogin: (email: String, password: String) -> Unit,
    onNavigateToRegister: () -> Unit,
    onUpdateServerUrl: (String) -> Unit,
    onClearError: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var submitted by remember { mutableStateOf(false) }

    var showServerConfig by remember { mutableStateOf(false) }
    var serverUrlInput by remember(currentBaseUrl) { mutableStateOf(currentBaseUrl) }
    var serverUrlSubmitted by remember { mutableStateOf(false) }

    val emailError = if (submitted || email.isNotEmpty()) ValidationUtils.validateEmail(email) else null
    val passwordError = if (submitted) ValidationUtils.validateLoginPassword(password) else null
    val serverUrlError = if (serverUrlSubmitted) ValidationUtils.validateServerUrl(serverUrlInput) else null

    CoffeeAtmosphereBackground(scrimAlpha = 0.88f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassCircleIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    onClick = onBack,
                    modifier = Modifier.testTag("login_back_button")
                )
                Surface(
                    onClick = { showServerConfig = !showServerConfig },
                    shape = RoundedCornerShape(50),
                    color = MochaGlass,
                    border = BorderStroke(1.dp, GlassBorder),
                    modifier = Modifier.testTag("toggle_server_config_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Dns,
                            contentDescription = "Server URL",
                            tint = CremaGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Server API",
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmFoam
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            AnimatedVisibility(visible = showServerConfig) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                        .padding(bottom = 16.dp),
                    cornerRadius = 22.dp
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Alamat Backend Express.js",
                            style = MaterialTheme.typography.titleMedium,
                            color = OatCream
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Gunakan http://10.0.2.2:3000/ untuk Emulator atau IP LAN komputer Anda.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedLatte
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        GlassTextField(
                            value = serverUrlInput,
                            onValueChange = {
                                serverUrlInput = it
                                serverUrlSubmitted = false
                            },
                            label = "Base URL",
                            placeholder = "http://10.0.2.2:3000/",
                            leadingIcon = Icons.Outlined.Link,
                            isError = serverUrlError != null,
                            supportingText = serverUrlError,
                            testTag = "server_url_input"
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                serverUrlSubmitted = true
                                if (ValidationUtils.validateServerUrl(serverUrlInput) == null) {
                                    onUpdateServerUrl(serverUrlInput)
                                    showServerConfig = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CaramelGold,
                                contentColor = androidx.compose.ui.graphics.Color.White
                            ),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .align(Alignment.End)
                                .heightIn(min = 48.dp)
                                .testTag("save_server_url_button")
                        ) {
                            Text("Simpan URL", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            AnimatedEntrance(delayMillis = 60) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp),
                    cornerRadius = 28.dp
                ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Text(
                        text = "Masuk ke BrewRatio",
                        style = MaterialTheme.typography.displayMedium,
                        color = OatCream
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Sinkronkan katalog biji kopi, metode V60, dan logbook seduh Anda.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedLatte
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    if (uiState.errorMessage != null) {
                        Surface(
                            color = TerracottaError.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, TerracottaError.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 14.dp)
                                .clickable { onClearError() }
                        ) {
                            Text(
                                text = uiState.errorMessage,
                                color = OatCream,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (uiState.successMessage != null) {
                        Surface(
                            color = SageSynced.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, SageSynced.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 14.dp)
                        ) {
                            Text(
                                text = uiState.successMessage,
                                color = OatCream,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    GlassTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = "Email",
                        placeholder = "brewer@coffee.id",
                        leadingIcon = Icons.Outlined.Email,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        isError = emailError != null,
                        supportingText = emailError,
                        testTag = "login_email_input"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    GlassTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = "Kata Sandi",
                        leadingIcon = Icons.Outlined.Lock,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        isError = passwordError != null,
                        supportingText = passwordError,
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = "Tampilkan kata sandi",
                                    tint = MutedLatte
                                )
                            }
                        },
                        testTag = "login_password_input"
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    CremaGradientButton(
                        text = "Masuk",
                        onClick = {
                            submitted = true
                            if (ValidationUtils.validateEmail(email) == null &&
                                ValidationUtils.validateLoginPassword(password) == null
                            ) {
                                onLogin(email, password)
                            }
                        },
                        isLoading = uiState.isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_submit_button")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Belum punya akun? ",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedLatte
                        )
                        Text(
                            text = "Daftar",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = CremaGold,
                            modifier = Modifier
                                .clickable { onNavigateToRegister() }
                                .padding(8.dp)
                                .testTag("go_to_register_link")
                        )
                    }
                }
            }
            }
        }
    }
}

@Composable
fun RegisterScreen(
    uiState: AuthUiState,
    onBack: () -> Unit,
    onRegister: (
        name: String,
        email: String,
        password: String,
        bio: String,
        favoriteRoast: String,
        phoneNumber: String
    ) -> Unit,
    onClearError: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var favoriteRoast by remember { mutableStateOf("Medium") }
    var phoneNumber by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }
    var submitted by remember { mutableStateOf(false) }

    val roastOptions = listOf("Light", "Medium-Light", "Medium", "Medium-Dark", "Dark")

    val nameError = if (submitted) ValidationUtils.validateRequiredName(name, "Nama lengkap") else null
    val emailError = if (submitted || email.isNotEmpty()) ValidationUtils.validateEmail(email) else null
    val passwordError = if (submitted || password.isNotEmpty()) ValidationUtils.validateRegisterPassword(password) else null
    val confirmError = if (submitted || confirmPassword.isNotEmpty()) {
        ValidationUtils.validateConfirmPassword(password, confirmPassword)
    } else null
    val phoneError = if (submitted || phoneNumber.isNotEmpty()) ValidationUtils.validateOptionalPhone(phoneNumber) else null

    CoffeeAtmosphereBackground(scrimAlpha = 0.88f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassCircleIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    onClick = onBack,
                    modifier = Modifier.testTag("register_back_button")
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                cornerRadius = 28.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Text(
                        text = "Daftar Akun Baru",
                        style = MaterialTheme.typography.displayMedium,
                        color = OatCream
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Otomatis mendapatkan 3 metode seduh V60 bawaan siap pakai.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedLatte
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    if (uiState.errorMessage != null) {
                        Surface(
                            color = TerracottaError.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, TerracottaError.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 14.dp)
                                .clickable { onClearError() }
                        ) {
                            Text(
                                text = uiState.errorMessage,
                                color = OatCream,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    GlassTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = "Nama Lengkap *",
                        leadingIcon = Icons.Outlined.Person,
                        isError = nameError != null,
                        supportingText = nameError,
                        testTag = "register_name_input"
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    GlassTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = "Email *",
                        placeholder = "nama@email.com",
                        leadingIcon = Icons.Outlined.Email,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        isError = emailError != null,
                        supportingText = emailError,
                        testTag = "register_email_input"
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    GlassTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = "Kata Sandi *",
                        placeholder = "Min. 6 karakter (huruf & angka)",
                        leadingIcon = Icons.Outlined.Lock,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        isError = passwordError != null,
                        supportingText = passwordError ?: "Minimal 6 karakter dengan kombinasi huruf & angka",
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = "Tampilkan kata sandi",
                                    tint = MutedLatte
                                )
                            }
                        },
                        testTag = "register_password_input"
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    GlassTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = "Konfirmasi Kata Sandi *",
                        leadingIcon = Icons.Outlined.LockReset,
                        visualTransformation = if (showConfirmPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        isError = confirmError != null,
                        supportingText = confirmError,
                        trailingIcon = {
                            IconButton(onClick = { showConfirmPassword = !showConfirmPassword }) {
                                Icon(
                                    imageVector = if (showConfirmPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = "Tampilkan konfirmasi kata sandi",
                                    tint = MutedLatte
                                )
                            }
                        },
                        testTag = "register_confirm_password_input"
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Profil Sangrai Favorit (Opsional)",
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmFoam
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        roastOptions.forEach { roast ->
                            val selected = favoriteRoast == roast
                            FilterChip(
                                selected = selected,
                                onClick = { favoriteRoast = if (selected) "" else roast },
                                label = { Text(roast) },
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

                    Spacer(modifier = Modifier.height(10.dp))
                    GlassTextField(
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it },
                        label = "Nomor Telepon (Opsional)",
                        placeholder = "081234567890",
                        leadingIcon = Icons.Outlined.Phone,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        isError = phoneError != null,
                        supportingText = phoneError,
                        testTag = "register_phone_input"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    GlassTextField(
                        value = bio,
                        onValueChange = { bio = it },
                        label = "Bio Singkat (Opsional)",
                        placeholder = "Penggemar V60 Light Roast...",
                        leadingIcon = Icons.Outlined.EditNote,
                        singleLine = false,
                        minLines = 2,
                        maxLines = 3,
                        testTag = "register_bio_input"
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    CremaGradientButton(
                        text = "Daftar Sekarang",
                        onClick = {
                            submitted = true
                            val allValid = ValidationUtils.validateRequiredName(name, "Nama lengkap") == null &&
                                ValidationUtils.validateEmail(email) == null &&
                                ValidationUtils.validateRegisterPassword(password) == null &&
                                ValidationUtils.validateConfirmPassword(password, confirmPassword) == null &&
                                ValidationUtils.validateOptionalPhone(phoneNumber) == null
                            if (allValid) {
                                onRegister(name, email, password, bio, favoriteRoast, phoneNumber)
                            }
                        },
                        isLoading = uiState.isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("register_submit_button")
                    )
                }
            }
        }
    }
}
