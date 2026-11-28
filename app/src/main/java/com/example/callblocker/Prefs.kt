package com.example.callblocker

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Prefs {
    private const val MAX_LOG = 100
    private fun sp(c: Context) = c.getSharedPreferences("cfg", Context.MODE_PRIVATE)

    fun enabled(c: Context) = sp(c).getBoolean("enabled", true)
    fun setEnabled(c: Context, v: Boolean) = sp(c).edit().putBoolean("enabled", v).apply()

    fun length(c: Context) = sp(c).getInt("length", 11)
    fun setLength(c: Context, v: Int) = sp(c).edit().putInt("length", v).apply()

    fun normalize(c: Context) = sp(c).getBoolean("normalize", true)
    fun setNormalize(c: Context, v: Boolean) = sp(c).edit().putBoolean("normalize", v).apply()

    fun whitelistText(c: Context) = sp(c).getString("whitelist", "") ?: ""
    fun setWhitelistText(c: Context, v: String) = sp(c).edit().putString("whitelist", v).apply()

    fun whitelist(c: Context): Set<String> =
        whitelistText(c).split(Regex("[,;\\s]+"))
            .map { it.filter(Char::isDigit) }
            .filter { it.isNotEmpty() }
            .toSet()

    fun log(c: Context): List<String> =
        (sp(c).getString("log", "") ?: "").split("\n").filter { it.isNotBlank() }

    fun addLog(c: Context, number: String) {
        val time = SimpleDateFormat("dd/MM HH:mm:ss", Locale.getDefault()).format(Date())
        val list = (listOf("$time  $number") + log(c)).take(MAX_LOG)
        sp(c).edit().putString("log", list.joinToString("\n")).apply()
    }

    fun clearLog(c: Context) = sp(c).edit().remove("log").apply()
}
