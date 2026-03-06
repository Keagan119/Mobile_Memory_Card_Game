package com.example.memory_card_game

import android.content.Context
import android.content.SharedPreferences

class GamePreferences(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun getBestScore(): Int {
        return prefs.getInt(BEST_SCORE_KEY, -1)
    }

    fun saveBestScore(score: Int) {
        val currentBest = getBestScore()
        if (currentBest == -1 || score < currentBest) {
            prefs.edit().putInt(BEST_SCORE_KEY, score).apply()
        }
    }

    companion object {
        private const val PREFS_NAME = "memory_game_prefs"
        private const val BEST_SCORE_KEY = "best_score"
    }
}