package com.matemaks.app.profile

import android.content.Context

/** Имя и опыт хранятся локально, в настройках приложения. */
class ProfileStore(context: Context) {

    private val prefs = context.getSharedPreferences("matemaks", Context.MODE_PRIVATE)

    fun nickname(): String = prefs.getString("nickname", "") ?: ""

    fun setNickname(value: String) {
        prefs.edit().putString("nickname", value).apply()
    }

    fun xp(): Int = prefs.getInt("xp", 0)

    fun addXp(delta: Int): Int {
        val next = (xp() + delta).coerceAtLeast(0)
        prefs.edit().putInt("xp", next).apply()
        return next
    }

    fun bestScore(): Int = prefs.getInt("best", 0)

    fun saveBest(score: Int) {
        if (score > bestScore()) prefs.edit().putInt("best", score).apply()
    }
}
