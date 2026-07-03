package com.andronil.newsdev.domain.util

import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.PrintStream
import org.junit.Assert.assertTrue

class AnalyticsTrackerTest {

    private val tracker = TimberAnalyticsTracker()

    @Test
    fun `logError prints expected message`() {
        val outContent = ByteArrayOutputStream()
        System.setOut(PrintStream(outContent))
        
        val exception = RuntimeException("Test Exception")
        tracker.logError(exception, "Error Message")
        
        assertTrue(outContent.toString().contains("Logging Error: Error Message"))
        assertTrue(outContent.toString().contains("Test Exception"))
        
        System.setOut(System.`out`)
    }

    @Test
    fun `logEvent prints expected message`() {
        val outContent = ByteArrayOutputStream()
        System.setOut(PrintStream(outContent))
        
        tracker.logEvent("test_event", mapOf("param1" to "value1"))
        
        assertTrue(outContent.toString().contains("Logging Event: test_event"))
        assertTrue(outContent.toString().contains("{param1=value1}"))
        
        System.setOut(System.`out`)
    }
}
