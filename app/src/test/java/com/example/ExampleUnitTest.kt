package com.example

import com.example.model.NgoniValidation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun usernameValidation_acceptsValidAndRejectsInvalid() {
        assertTrue(NgoniValidation.validUsername("amani.dance"))
        assertTrue(NgoniValidation.validUsername("zawadi_12"))
        assertFalse(NgoniValidation.validUsername("ab"))
        assertFalse(NgoniValidation.validUsername("AmaniDance"))
        assertFalse(NgoniValidation.validUsername("user name"))
    }

    @Test
    fun extractTags_extractsLowercaseUniqueHashtags() {
        val tags = NgoniValidation.extractTags("Ngoma ya Pwani #Ngoma #pwani #ngoma #Dar")
        assertEquals(listOf("ngoma", "pwani", "dar"), tags)
    }
}
