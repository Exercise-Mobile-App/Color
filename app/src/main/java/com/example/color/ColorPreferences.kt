package com.example.color

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Khai báo DataStore cho ứng dụng
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "color_settings")

class ColorPreferences(context: Context) {

    private val dataStore = context.dataStore

    // Key để lưu trữ màu sắc (dưới dạng String)
    private val COLOR_KEY = stringPreferencesKey("app_background_color")

    // Lấy màu sắc đã lưu. Trả về màu mặc định là "WHITE" nếu chưa có.
    val savedColor: Flow<String> = dataStore.data
        .map { preferences ->
            preferences[COLOR_KEY] ?: "WHITE" // Mặc định là WHITE
        }

    // Lưu màu sắc mới vào DataStore
    suspend fun saveColor(colorName: String) {
        dataStore.edit { preferences ->
            preferences[COLOR_KEY] = colorName
        }
    }
}