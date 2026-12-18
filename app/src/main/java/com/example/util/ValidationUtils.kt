package com.example.util

object ValidationUtils {

    private val EMAIL_REGEX = Regex(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    )

    private val PHONE_DIGIT_REGEX = Regex("^[+]?[0-9\\s-]{8,16}$")

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> "Email wajib diisi."
            !EMAIL_REGEX.matches(trimmed) -> "Format email tidak valid (contoh: nama@domain.com)."
            else -> null
        }
    }

    fun validateLoginPassword(password: String): String? {
        return when {
            password.isEmpty() -> "Kata sandi wajib diisi."
            password.length < 6 -> "Kata sandi minimal 6 karakter."
            else -> null
        }
    }

    fun validateRegisterPassword(password: String): String? {
        return when {
            password.isEmpty() -> "Kata sandi wajib diisi."
            password.length < 6 -> "Kata sandi minimal 6 karakter."
            !password.any { it.isLetter() } || !password.any { it.isDigit() } ->
                "Kata sandi harus mengandung kombinasi huruf dan angka."
            else -> null
        }
    }

    fun validateConfirmPassword(password: String, confirmPassword: String): String? {
        return when {
            confirmPassword.isEmpty() -> "Konfirmasi kata sandi wajib diisi."
            password != confirmPassword -> "Konfirmasi kata sandi tidak cocok."
            else -> null
        }
    }

    fun validateRequiredName(name: String, fieldLabel: String = "Nama"): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> "$fieldLabel wajib diisi."
            trimmed.length < 2 -> "$fieldLabel minimal 2 karakter."
            !trimmed.any { it.isLetter() } ->
                "$fieldLabel tidak boleh hanya berupa angka atau simbol."
            trimmed.length > 60 -> "$fieldLabel maksimal 60 karakter."
            else -> null
        }
    }

    fun validateOptionalPhone(phone: String): String? {
        val trimmed = phone.trim()
        if (trimmed.isEmpty()) return null
        val digitsOnly = trimmed.filter { it.isDigit() }
        return if (!PHONE_DIGIT_REGEX.matches(trimmed) || digitsOnly.length !in 8..15) {
            "Nomor telepon harus berupa 8–15 digit angka."
        } else {
            null
        }
    }

    fun validateBrewRatio(ratio: String): String? {
        val trimmed = ratio.trim()
        if (trimmed.isEmpty()) return "Rasio seduh wajib diisi."
        val multiplier = if (trimmed.contains(":")) {
            val parts = trimmed.split(":")
            if (parts.size != 2) return "Gunakan format rasio seperti 1:15."
            val left = parts[0].replace(',', '.').toDoubleOrNull()
            val right = parts[1].replace(',', '.').toDoubleOrNull()
            if (left == null || right == null || left <= 0.0 || right <= 0.0) {
                return "Angka rasio tidak valid (contoh: 1:15)."
            }
            right / left
        } else {
            trimmed.replace(',', '.').toDoubleOrNull()
                ?: return "Gunakan format rasio seperti 1:15."
        }
        return if (multiplier !in 1.0..30.0) {
            "Rasio harus berada di kisaran 1:1 hingga 1:30."
        } else {
            null
        }
    }

    fun validateServerUrl(url: String): String? {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return "Alamat server tidak boleh kosong."
        val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "http://$trimmed"
        }
        val hostPart = withScheme.removePrefix("http://").removePrefix("https://").substringBefore("/")
        return if (hostPart.isBlank() || hostPart.contains(" ")) {
            "Format URL server tidak valid (contoh: http://10.0.2.2:3000/)."
        } else {
            null
        }
    }
}
