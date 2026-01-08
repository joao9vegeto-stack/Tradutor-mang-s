package com.example.tradutormanga

import org.junit.Test
import org.junit.Assert.*

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }
    
    @Test
    fun urlValidation_isCorrect() {
        val validUrl = "https://example.com/manga"
        val invalidUrl = "not-a-url"
        
        assertTrue(validUrl.matches(Regex("^https?://.*")))
        assertFalse(invalidUrl.matches(Regex("^https?://.*")))
    }
}
