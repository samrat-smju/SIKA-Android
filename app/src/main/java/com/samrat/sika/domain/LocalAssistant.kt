package com.samrat.sika.domain

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

sealed interface AssistantAction {
    data object OpenSettings : AssistantAction
    data object OpenWifiSettings : AssistantAction
    data object OpenBluetoothSettings : AssistantAction
    data object OpenCamera : AssistantAction
    data object OpenDialer : AssistantAction
    data class SearchWeb(val query: String) : AssistantAction
}

data class AssistantResponse(val message: String, val action: AssistantAction? = null)

object LocalAssistant {
    fun respond(input: String, now: LocalDateTime = LocalDateTime.now()): AssistantResponse {
        val command = input.trim().lowercase(Locale.ROOT).replace(Regex("\\s+"), " ")
        if (command.isBlank()) return AssistantResponse("Please type or say something so I can help.")

        return when {
            command in setOf("hi", "hello", "hey", "hello sika", "hey sika") ->
                AssistantResponse("Hello! I'm SIKA. You can chat with me, save notes, search the web, or open supported Android settings.")

            command in setOf("help", "what can you do", "show commands") ->
                AssistantResponse("I can tell you the date and time, save local notes, open Android settings, launch the camera or dialer, and start a web search. Cloud AI is not connected in this build.")

            command in setOf("what time is it", "tell me the time", "time") -> {
                val formatted = now.format(DateTimeFormatter.ofPattern("h:mm a", Locale.US))
                AssistantResponse("The current time is $formatted.")
            }

            command in setOf("what is the date", "whats the date", "today date", "date") -> {
                val formatted = now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.US))
                AssistantResponse("Today is $formatted.")
            }

            command in setOf("open settings", "settings") ->
                AssistantResponse("I can open Android Settings. Please confirm.", AssistantAction.OpenSettings)

            command in setOf("open wifi settings", "open wi-fi settings", "wifi settings") ->
                AssistantResponse("I can open Wi-Fi settings. Please confirm.", AssistantAction.OpenWifiSettings)

            command in setOf("open bluetooth settings", "bluetooth settings") ->
                AssistantResponse("I can open Bluetooth settings. Please confirm.", AssistantAction.OpenBluetoothSettings)

            command in setOf("open camera", "launch camera") ->
                AssistantResponse("I can open your camera app. Please confirm.", AssistantAction.OpenCamera)

            command in setOf("open dialer", "open phone dialer") ->
                AssistantResponse("I can open the phone dialer without placing a call. Please confirm.", AssistantAction.OpenDialer)

            command.startsWith("search for ") && command.removePrefix("search for ").isNotBlank() ->
                AssistantResponse("I can search the web for your query. Please confirm.", AssistantAction.SearchWeb(command.removePrefix("search for ").take(200)))

            else -> AssistantResponse(
                "I can help with local assistant commands, notes and supported Android actions. " +
                    "Cloud AI is not configured, so I won't pretend this message was answered by an online model. " +
                    "Try 'help' to see available commands.",
            )
        }
    }
}
