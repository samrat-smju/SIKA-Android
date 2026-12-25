package com.samrat.sika.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class LocalAssistantTest {
    private val fixedTime = LocalDateTime.of(2026, 12, 25, 9, 30)

    @Test
    fun timeCommandFormatsSuppliedClock() {
        val response = LocalAssistant.respond("what time is it", fixedTime)
        assertEquals("The current time is 9:30 AM.", response.message)
    }

    @Test
    fun wifiSettingsCommandReturnsExplicitAction() {
        val response = LocalAssistant.respond("open Wi-Fi settings", fixedTime)
        assertEquals(AssistantAction.OpenWifiSettings, response.action)
    }

    @Test
    fun searchCommandPreservesBoundedQuery() {
        val response = LocalAssistant.respond("search for Android Compose", fixedTime)
        assertEquals(AssistantAction.SearchWeb("android compose"), response.action)
    }

    @Test
    fun unknownMessageDoesNotProduceDeviceAction() {
        val response = LocalAssistant.respond("delete every file on my phone", fixedTime)
        assertNull(response.action)
        assertTrue(response.message.contains("Cloud AI is not configured"))
    }

    @Test
    fun blankMessageReturnsGuidance() {
        val response = LocalAssistant.respond("   ", fixedTime)
        assertNull(response.action)
        assertTrue(response.message.isNotBlank())
    }
}
