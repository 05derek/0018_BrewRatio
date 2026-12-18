package com.example

import com.example.data.remote.JsonResponseParser
import com.example.ui.viewmodel.CalculatorState
import com.example.util.ValidationUtils
import org.junit.Assert.*
import org.junit.Test

class BrewCalculatorUnitTest {

    @Test
    fun calculator_computesAccurateWaterAndBloomVolume() {
        val state = CalculatorState(
            coffeeWeightText = "18",
            ratioText = "1:15",
            waterTempText = "93"
        )
        assertEquals(18.0, state.coffeeWeightGrams, 0.001)
        assertEquals(15.0, state.ratioMultiplier, 0.001)
        assertEquals(270.0, state.waterVolumeMl, 0.001)
        assertEquals(45.0, state.bloomWaterMl, 0.001)
        assertTrue(state.canSaveLog)
    }

    @Test
    fun calculator_zeroOrInvalidWeightReturnsZeroAndDisablesSave() {
        val zeroState = CalculatorState(coffeeWeightText = "0", ratioText = "1:15")
        assertEquals(0.0, zeroState.waterVolumeMl, 0.001)
        assertFalse(zeroState.canSaveLog)

        val invalidState = CalculatorState(coffeeWeightText = "-5", ratioText = "1:16")
        assertEquals(0.0, invalidState.waterVolumeMl, 0.001)
        assertFalse(invalidState.canSaveLog)

        val nonNumeric = CalculatorState(coffeeWeightText = "abc", ratioText = "1:15")
        assertEquals(0.0, nonNumeric.waterVolumeMl, 0.001)
        assertFalse(nonNumeric.canSaveLog)
    }

    @Test
    fun jsonParser_extractsSnakeAndCamelTokens() {
        val snake = """{"access_token":"abc.123","refresh_token":"ref.456"}"""
        assertEquals("abc.123" to "ref.456", JsonResponseParser.extractTokens(snake))

        val nestedCamel = """{"success":true,"data":{"accessToken":"xyz.789","refreshToken":"ref.999"}}"""
        assertEquals("xyz.789" to "ref.999", JsonResponseParser.extractTokens(nestedCamel))
    }

    @Test
    fun validation_checksEmailPasswordPhoneRatioAndUrl() {
        assertNull(ValidationUtils.validateEmail("derek@brewratio.id"))
        assertNotNull(ValidationUtils.validateEmail("salah-format"))
        assertNotNull(ValidationUtils.validateEmail(""))

        assertNull(ValidationUtils.validateRegisterPassword("kopi123"))
        assertNotNull(ValidationUtils.validateRegisterPassword("12345"))
        assertNotNull(ValidationUtils.validateRegisterPassword("kopisaja"))
        assertNull(ValidationUtils.validateConfirmPassword("kopi123", "kopi123"))
        assertNotNull(ValidationUtils.validateConfirmPassword("kopi123", "beda123"))

        assertNull(ValidationUtils.validateOptionalPhone(""))
        assertNull(ValidationUtils.validateOptionalPhone("081234567890"))
        assertNotNull(ValidationUtils.validateOptionalPhone("123"))

        assertNull(ValidationUtils.validateBrewRatio("1:15"))
        assertNotNull(ValidationUtils.validateBrewRatio("1:0"))
        assertNotNull(ValidationUtils.validateBrewRatio("abc"))

        assertNull(ValidationUtils.validateServerUrl("http://10.0.2.2:3000/"))
        assertNotNull(ValidationUtils.validateServerUrl("   "))
    }

    @Test
    fun validation_nameRejectsNumbersOnlySymbolsAndEmpty() {
        assertNull(ValidationUtils.validateRequiredName("Ethiopia Guji", "Nama biji kopi"))
        assertNull(ValidationUtils.validateRequiredName("Tetsu Kasuya 4:6 Method", "Nama metode"))
        assertNotNull(ValidationUtils.validateRequiredName("", "Nama"))
        assertNotNull(ValidationUtils.validateRequiredName("A", "Nama"))
        assertNotNull(ValidationUtils.validateRequiredName("12345", "Nama"))
        assertNotNull(ValidationUtils.validateRequiredName("###", "Nama"))
        assertNotNull(ValidationUtils.validateRequiredName("   ", "Nama"))
    }
}
