package com.aibuddy.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aibuddy.app.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ai_buddy_prefs")

class UserPreferencesRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private object Keys {
        val USER_PROFILE_JSON = stringPreferencesKey("user_profile_json")
        val CLAIMED_MISSIONS_DAY = stringPreferencesKey("claimed_missions_day")
        val CLAIMED_MISSION_IDS = stringPreferencesKey("claimed_mission_ids")
        val DAILY_LESSONS_COUNT = stringPreferencesKey("daily_lessons_count")
        val DAILY_EXERCISES_PERFECT = stringPreferencesKey("daily_exercises_perfect")
        val DAILY_AI_LAB_USED = stringPreferencesKey("daily_ai_lab_used")
    }

    val userProfileFlow: Flow<UserProfile> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.USER_PROFILE_JSON]
        if (raw.isNullOrBlank()) {
            UserProfile(lastActiveDayKey = todayKey())
        } else {
            runCatching { json.decodeFromString<UserProfile>(raw) }
                .getOrElse { UserProfile(lastActiveDayKey = todayKey()) }
        }
    }

    val dailyCountersFlow: Flow<DailyCounters> = context.dataStore.data.map { prefs ->
        val today = todayKey()
        val storedDay = prefs[Keys.CLAIMED_MISSIONS_DAY] ?: today
        if (storedDay != today) {
            DailyCounters(dayKey = today)
        } else {
            val claimed = prefs[Keys.CLAIMED_MISSION_IDS]
                ?.split(",")
                ?.filter { it.isNotBlank() }
                ?.toSet()
                ?: emptySet()
            DailyCounters(
                dayKey = today,
                lessonsCompletedToday = prefs[Keys.DAILY_LESSONS_COUNT]?.toIntOrNull() ?: 0,
                perfectExercisesToday = prefs[Keys.DAILY_EXERCISES_PERFECT]?.toIntOrNull() ?: 0,
                aiLabPromptsToday = prefs[Keys.DAILY_AI_LAB_USED]?.toIntOrNull() ?: 0,
                claimedMissionIds = claimed
            )
        }
    }

    suspend fun updateProfile(transform: (UserProfile) -> UserProfile) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.USER_PROFILE_JSON]?.let {
                runCatching { json.decodeFromString<UserProfile>(it) }.getOrNull()
            } ?: UserProfile(lastActiveDayKey = todayKey())
            val updated = transform(current)
            prefs[Keys.USER_PROFILE_JSON] = json.encodeToString(updated)
        }
    }

    suspend fun incrementDailyLesson(hadPerfectScore: Boolean) {
        val today = todayKey()
        context.dataStore.edit { prefs ->
            val storedDay = prefs[Keys.CLAIMED_MISSIONS_DAY]
            val prevLessons = if (storedDay == today) prefs[Keys.DAILY_LESSONS_COUNT]?.toIntOrNull() ?: 0 else 0
            val prevPerfect = if (storedDay == today) prefs[Keys.DAILY_EXERCISES_PERFECT]?.toIntOrNull() ?: 0 else 0
            if (storedDay != today) {
                prefs[Keys.CLAIMED_MISSION_IDS] = ""
                prefs[Keys.DAILY_AI_LAB_USED] = "0"
            }
            prefs[Keys.CLAIMED_MISSIONS_DAY] = today
            prefs[Keys.DAILY_LESSONS_COUNT] = (prevLessons + 1).toString()
            if (hadPerfectScore) {
                prefs[Keys.DAILY_EXERCISES_PERFECT] = (prevPerfect + 1).toString()
            }
        }
    }

    suspend fun incrementAiLabUsage() {
        val today = todayKey()
        context.dataStore.edit { prefs ->
            val storedDay = prefs[Keys.CLAIMED_MISSIONS_DAY]
            val prevLab = if (storedDay == today) prefs[Keys.DAILY_AI_LAB_USED]?.toIntOrNull() ?: 0 else 0
            if (storedDay != today) {
                prefs[Keys.CLAIMED_MISSION_IDS] = ""
                prefs[Keys.DAILY_LESSONS_COUNT] = "0"
                prefs[Keys.DAILY_EXERCISES_PERFECT] = "0"
            }
            prefs[Keys.CLAIMED_MISSIONS_DAY] = today
            prefs[Keys.DAILY_AI_LAB_USED] = (prevLab + 1).toString()
        }
    }

    suspend fun markMissionClaimed(missionId: String) {
        val today = todayKey()
        context.dataStore.edit { prefs ->
            val storedDay = prefs[Keys.CLAIMED_MISSIONS_DAY]
            val existing = if (storedDay == today) {
                prefs[Keys.CLAIMED_MISSION_IDS]?.split(",")?.filter { it.isNotBlank() }?.toMutableSet()
                    ?: mutableSetOf()
            } else {
                mutableSetOf()
            }
            existing.add(missionId)
            prefs[Keys.CLAIMED_MISSIONS_DAY] = today
            prefs[Keys.CLAIMED_MISSION_IDS] = existing.joinToString(",")
        }
    }

    suspend fun resetAll() {
        context.dataStore.edit { it.clear() }
    }

    companion object {
        fun todayKey(): String = LocalDate.now().toString()
    }
}

data class DailyCounters(
    val dayKey: String,
    val lessonsCompletedToday: Int = 0,
    val perfectExercisesToday: Int = 0,
    val aiLabPromptsToday: Int = 0,
    val claimedMissionIds: Set<String> = emptySet()
)
