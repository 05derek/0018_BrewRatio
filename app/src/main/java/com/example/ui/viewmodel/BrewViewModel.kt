package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.LocalLogFile
import com.example.data.remote.BrewLog
import com.example.data.remote.BrewMethod
import com.example.data.remote.CoffeeBean
import com.example.data.repository.CoffeeRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

data class CalculatorState(
    val coffeeWeightText: String = "18",
    val ratioText: String = "1:15",
    val waterTempText: String = "93",
    val selectedBeanId: Int? = null,
    val selectedMethodId: Int? = null,
    val rating: Int = 5,
    val flavorNotes: String = ""
) {
    val coffeeWeightGrams: Double
        get() = coffeeWeightText.replace(',', '.').toDoubleOrNull()?.takeIf { it > 0.0 } ?: 0.0

    val ratioMultiplier: Double
        get() {
            val cleaned = ratioText.trim()
            return if (cleaned.contains(":")) {
                val parts = cleaned.split(":")
                val left = parts.getOrNull(0)?.replace(',', '.')?.toDoubleOrNull() ?: 1.0
                val right = parts.getOrNull(1)?.replace(',', '.')?.toDoubleOrNull() ?: 0.0
                if (left > 0 && right > 0) right / left else 0.0
            } else {
                cleaned.replace(',', '.').toDoubleOrNull()?.takeIf { it > 0.0 } ?: 0.0
            }
        }

    val waterVolumeMl: Double
        get() {
            val weight = coffeeWeightGrams
            val mult = ratioMultiplier
            if (weight <= 0.0 || mult <= 0.0) return 0.0
            return ((weight * mult) * 10.0).roundToInt() / 10.0
        }

    val bloomWaterMl: Double
        get() = if (coffeeWeightGrams > 0.0) ((coffeeWeightGrams * 2.5) * 10.0).roundToInt() / 10.0 else 0.0

    val waterTempCelsius: Double?
        get() = waterTempText.replace(',', '.').toDoubleOrNull()?.takeIf { it in 60.0..100.0 }

    val canSaveLog: Boolean
        get() = coffeeWeightGrams > 0.0 && waterVolumeMl > 0.0 && waterTempCelsius != null
}

data class BrewUiState(
    val isLoading: Boolean = false,
    val beans: List<CoffeeBean> = emptyList(),
    val methods: List<BrewMethod> = emptyList(),
    val logs: List<BrewLog> = emptyList(),
    val localFiles: List<LocalLogFile> = emptyList(),
    val beanSearchQuery: String = "",
    val methodSearchQuery: String = "",
    val logSearchQuery: String = "",
    val fileSearchQuery: String = "",
    val calculator: CalculatorState = CalculatorState(),
    val message: String? = null,
    val error: String? = null
)

class BrewViewModel(private val repository: CoffeeRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(BrewUiState())
    val uiState: StateFlow<BrewUiState> = _uiState.asStateFlow()

    init {
        refreshLocalFiles()
    }

    fun clearFeedback() {
        _uiState.update { it.copy(message = null, error = null) }
    }

    fun loadAllDashboardData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val beansRes = repository.getBeans(_uiState.value.beanSearchQuery)
            val methodsRes = repository.getMethods(_uiState.value.methodSearchQuery)
            val logsRes = repository.getBrewLogs(_uiState.value.logSearchQuery)
            val files = repository.listLocalFiles(_uiState.value.fileSearchQuery)

            val firstError = beansRes.exceptionOrNull()?.message
                ?: methodsRes.exceptionOrNull()?.message
                ?: logsRes.exceptionOrNull()?.message

            _uiState.update { state ->
                val loadedBeans = beansRes.getOrElse { state.beans }
                val loadedMethods = methodsRes.getOrElse { state.methods }
                val defaultMethod = loadedMethods.firstOrNull()
                state.copy(
                    isLoading = false,
                    beans = loadedBeans,
                    methods = loadedMethods,
                    logs = logsRes.getOrElse { state.logs },
                    localFiles = files,
                    calculator = state.calculator.copy(
                        selectedBeanId = state.calculator.selectedBeanId ?: loadedBeans.firstOrNull()?.id,
                        selectedMethodId = state.calculator.selectedMethodId ?: defaultMethod?.id,
                        ratioText = if (state.calculator.selectedMethodId == null && defaultMethod != null) {
                            defaultMethod.defaultRatio
                        } else {
                            state.calculator.ratioText
                        }
                    ),
                    error = firstError
                )
            }
        }
    }

    // --- Beans CRUDS ---
    fun searchBeans(query: String) {
        _uiState.update { it.copy(beanSearchQuery = query) }
        viewModelScope.launch {
            repository.getBeans(query)
                .onSuccess { list -> _uiState.update { it.copy(beans = list, error = null) } }
                .onFailure { err -> _uiState.update { it.copy(error = err.message) } }
        }
    }

    fun saveBean(
        editingId: Int?,
        beanName: String,
        origin: String,
        roastLevel: String,
        processType: String,
        onDone: () -> Unit
    ) {
        if (beanName.isBlank() || origin.isBlank() || roastLevel.isBlank() || processType.isBlank()) {
            _uiState.update { it.copy(error = "Semua atribut biji kopi wajib diisi.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = if (editingId == null) {
                repository.createBean(beanName, origin, roastLevel, processType)
            } else {
                repository.updateBean(editingId, beanName, origin, roastLevel, processType)
            }
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        message = if (editingId == null) "Biji kopi berhasil ditambahkan." else "Biji kopi diperbarui."
                    )
                }
                searchBeans(_uiState.value.beanSearchQuery)
                onDone()
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, error = err.message) }
            }
        }
    }

    fun deleteBean(id: Int, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.deleteBean(id)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            beans = it.beans.filterNot { b -> b.id == id },
                            message = "Biji kopi dihapus dari katalog."
                        )
                    }
                    onDone()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, error = err.message) }
                }
        }
    }

    // --- BrewMethods CRUDS ---
    fun searchMethods(query: String) {
        _uiState.update { it.copy(methodSearchQuery = query) }
        viewModelScope.launch {
            repository.getMethods(query)
                .onSuccess { list -> _uiState.update { it.copy(methods = list, error = null) } }
                .onFailure { err -> _uiState.update { it.copy(error = err.message) } }
        }
    }

    fun saveMethod(
        editingId: Int?,
        methodName: String,
        defaultRatio: String,
        grindSize: String,
        instructions: String,
        onDone: () -> Unit
    ) {
        if (methodName.isBlank() || defaultRatio.isBlank() || grindSize.isBlank() || instructions.isBlank()) {
            _uiState.update { it.copy(error = "Semua informasi metode seduh wajib diisi.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = if (editingId == null) {
                repository.createMethod(methodName, defaultRatio, grindSize, instructions)
            } else {
                repository.updateMethod(editingId, methodName, defaultRatio, grindSize, instructions)
            }
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        message = if (editingId == null) "Metode V60 ditambahkan." else "Metode V60 diperbarui."
                    )
                }
                searchMethods(_uiState.value.methodSearchQuery)
                onDone()
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, error = err.message) }
            }
        }
    }

    fun deleteMethod(id: Int, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.deleteMethod(id)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            methods = it.methods.filterNot { m -> m.id == id },
                            message = "Metode seduh dihapus."
                        )
                    }
                    onDone()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, error = err.message) }
                }
        }
    }

    // --- Real-time Precision Calculator (Offline Ready, < 100ms) ---
    fun updateCoffeeWeight(text: String) {
        _uiState.update { it.copy(calculator = it.calculator.copy(coffeeWeightText = text)) }
    }

    fun stepCoffeeWeight(deltaGrams: Double) {
        val current = _uiState.value.calculator.coffeeWeightGrams
        val next = (current + deltaGrams).coerceIn(1.0, 200.0)
        val formatted = if (next % 1.0 == 0.0) next.toInt().toString() else String.format(Locale.US, "%.1f", next)
        updateCoffeeWeight(formatted)
    }

    fun updateRatio(ratio: String) {
        _uiState.update { it.copy(calculator = it.calculator.copy(ratioText = ratio)) }
    }

    fun updateWaterTemp(temp: String) {
        _uiState.update { it.copy(calculator = it.calculator.copy(waterTempText = temp)) }
    }

    fun selectBeanForCalc(beanId: Int?) {
        _uiState.update { it.copy(calculator = it.calculator.copy(selectedBeanId = beanId)) }
    }

    fun selectMethodForCalc(method: BrewMethod?) {
        _uiState.update {
            it.copy(
                calculator = it.calculator.copy(
                    selectedMethodId = method?.id,
                    ratioText = method?.defaultRatio ?: it.calculator.ratioText
                )
            )
        }
    }

    fun updateCalcRating(rating: Int) {
        _uiState.update { it.copy(calculator = it.calculator.copy(rating = rating.coerceIn(1, 5))) }
    }

    fun updateCalcFlavorNotes(notes: String) {
        _uiState.update { it.copy(calculator = it.calculator.copy(flavorNotes = notes)) }
    }

    // --- BrewLogs CRUDS ---
    fun searchLogs(query: String) {
        _uiState.update { it.copy(logSearchQuery = query) }
        viewModelScope.launch {
            repository.getBrewLogs(query)
                .onSuccess { list -> _uiState.update { it.copy(logs = list, error = null) } }
                .onFailure { err -> _uiState.update { it.copy(error = err.message) } }
        }
    }

    fun saveBrewLogFromCalculator(onSaved: () -> Unit = {}) {
        val calc = _uiState.value.calculator
        if (calc.coffeeWeightGrams <= 0.0 || calc.waterVolumeMl <= 0.0) {
            _uiState.update { it.copy(error = "Berat bubuk kopi dan rasio harus lebih dari 0.") }
            return
        }
        val temp = calc.waterTempCelsius
        if (temp == null) {
            _uiState.update { it.copy(error = "Suhu air harus berada di rentang 60°C - 100°C.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.createBrewLog(
                coffeeBeanId = calc.selectedBeanId,
                brewMethodId = calc.selectedMethodId,
                coffeeWeightGrams = calc.coffeeWeightGrams,
                waterVolumeMl = calc.waterVolumeMl,
                waterTempCelsius = temp,
                rating = calc.rating,
                flavorNotes = calc.flavorNotes
            ).onSuccess {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        calculator = it.calculator.copy(flavorNotes = ""),
                        message = "Log penyeduhan tersimpan ke Logbook!"
                    )
                }
                searchLogs(_uiState.value.logSearchQuery)
                onSaved()
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, error = err.message) }
            }
        }
    }

    fun updateBrewLog(id: Int, rating: Int, flavorNotes: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.updateBrewLog(id, rating.coerceIn(1, 5), flavorNotes)
                .onSuccess {
                    _uiState.update {
                        it.copy(isLoading = false, message = "Evaluasi rasa logbook diperbarui.")
                    }
                    searchLogs(_uiState.value.logSearchQuery)
                    onDone()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, error = err.message) }
                }
        }
    }

    fun deleteBrewLog(id: Int, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.deleteBrewLog(id)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            logs = it.logs.filterNot { l -> l.id == id },
                            message = "Entri logbook dihapus."
                        )
                    }
                    onDone()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, error = err.message) }
                }
        }
    }

    // --- Local File Storage (.txt) CRUDS (REQ-23..27) ---
    fun refreshLocalFiles(query: String = _uiState.value.fileSearchQuery) {
        _uiState.update { it.copy(fileSearchQuery = query) }
        viewModelScope.launch {
            val files = repository.listLocalFiles(query)
            _uiState.update { it.copy(localFiles = files) }
        }
    }

    fun exportAllLogsToTxt() {
        val logs = _uiState.value.logs
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val displayDate = SimpleDateFormat("dd MMM yyyy HH:mm", Locale.forLanguageTag("id-ID")).format(Date())
        val content = buildString {
            appendLine("=== BREWRATIO V60 LOGBOOK EXPORT ===")
            appendLine("Diekspor pada: $displayDate")
            appendLine("Total Catatan: ${logs.size}")
            appendLine("====================================")
            appendLine()
            if (logs.isEmpty()) {
                val calc = _uiState.value.calculator
                appendLine("[Ringkasan Kalkulator Terakhir]")
                appendLine("Berat Kopi : ${calc.coffeeWeightGrams} g")
                appendLine("Rasio      : ${calc.ratioText}")
                appendLine("Volume Air : ${calc.waterVolumeMl} ml (Blooming ${calc.bloomWaterMl} ml)")
                appendLine("Suhu Air   : ${calc.waterTempText}°C")
                appendLine("Catatan    : ${calc.flavorNotes.ifBlank { "-" }}")
            } else {
                logs.forEachIndexed { idx, log ->
                    appendLine("#${idx + 1} - ${log.resolvedBeanName()} (${log.resolvedMethodName()})")
                    appendLine("Tanggal    : ${log.brewedAt ?: log.createdAt ?: "-"}")
                    appendLine("Dosis/Air  : ${log.coffeeWeightGrams} g -> ${log.waterVolumeMl} ml @ ${log.waterTempCelsius}°C")
                    appendLine("Rating     : ${"★".repeat(log.rating.coerceIn(1, 5))} (${log.rating}/5)")
                    appendLine("Flavor     : ${log.flavorNotes.ifBlank { "-" }}")
                    appendLine("------------------------------------")
                }
            }
        }
        viewModelScope.launch {
            repository.exportLocalTextFile("brewratio_logbook_$stamp.txt", content)
                .onSuccess { file ->
                    refreshLocalFiles()
                    _uiState.update { it.copy(message = "Berhasil ekspor ke ${file.fileName}") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(error = err.message ?: "Gagal mengekspor berkas teks.") }
                }
        }
    }

    fun exportCalculatorToTxt() {
        val calc = _uiState.value.calculator
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val beanName = _uiState.value.beans.find { it.id == calc.selectedBeanId }?.beanName ?: "Manual Brew V60"
        val methodName = _uiState.value.methods.find { it.id == calc.selectedMethodId }?.methodName ?: "V60 Pour-Over"
        val content = buildString {
            appendLine("=== CATATAN SEDUH BREWRATIO ===")
            appendLine("Biji Kopi  : $beanName")
            appendLine("Metode     : $methodName")
            appendLine("Berat Kopi : ${calc.coffeeWeightGrams} g")
            appendLine("Rasio      : ${calc.ratioText}")
            appendLine("Blooming   : ${calc.bloomWaterMl} ml")
            appendLine("Total Air  : ${calc.waterVolumeMl} ml")
            appendLine("Suhu Air   : ${calc.waterTempText}°C")
            appendLine("Rating     : ${calc.rating}/5")
            appendLine("Flavor     : ${calc.flavorNotes.ifBlank { "-" }}")
        }
        viewModelScope.launch {
            repository.exportLocalTextFile("seduh_${stamp}.txt", content)
                .onSuccess { file ->
                    refreshLocalFiles()
                    _uiState.update { it.copy(message = "Tersimpan lokal: ${file.fileName}") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(error = err.message) }
                }
        }
    }

    fun updateLocalFileContent(fileName: String, newContent: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.updateLocalTextFile(fileName, newContent)
                .onSuccess {
                    refreshLocalFiles()
                    _uiState.update { it.copy(message = "Berkas $fileName berhasil diperbarui.") }
                    onDone()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(error = err.message) }
                }
        }
    }

    fun deleteLocalFile(fileName: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteLocalTextFile(fileName)
                .onSuccess {
                    refreshLocalFiles()
                    _uiState.update { it.copy(message = "Berkas $fileName dihapus.") }
                    onDone()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(error = err.message) }
                }
        }
    }

    class Factory(private val repository: CoffeeRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BrewViewModel(repository) as T
        }
    }
}
