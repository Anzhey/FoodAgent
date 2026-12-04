package ru.anzhey.foodagent

import android.content.res.AssetManager
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class Message(val text: String, val user: Boolean, val hasRecipe: Boolean = false)

class Chat(data: JSONObject) {
    val title = data.getString("title")
    val recipe = data.getJSONObject("recipe")
    val tip = data.getString("tip")
    val messages = mutableListOf(
        Message(data.getString("question"), true),
        Message(data.getString("answer"), false, true),
        Message(data.getString("followUp"), true)
    )
    var expanded = false
    var draft = ""
    var pending: Runnable? = null
    var time = when (val days = data.getLong("days")) {
        0L -> "Сегодня"
        1L -> "Вчера"
        else -> LocalDate.now().minusDays(days)
            .format(DateTimeFormatter.ofPattern("d MMMM", Locale.forLanguageTag("ru")))
    }

    fun append(message: Message) {
        messages.add(message)
        time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
    }
}

fun loadChats(assets: AssetManager): List<Chat> {
    val data = assets.open("chats.json").bufferedReader().use { it.readText() }
    val items = JSONArray(data)
    return List(items.length()) { Chat(items.getJSONObject(it)) }
}
