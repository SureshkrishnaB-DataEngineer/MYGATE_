package com.demo.mygate.repositories

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.demo.mygate.models.DemoAppState
import com.demo.mygate.models.defaultDemoState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException

private val Context.demoDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "mygate_demo_prefs",
)

class DemoRepository(private val context: Context) {

    private val stateKey = stringPreferencesKey("demo_state_json")

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val demoStateFlow: Flow<DemoAppState> = context.demoDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val raw = prefs[stateKey]
            if (raw.isNullOrBlank()) {
                defaultDemoState()
            } else {
                runCatching { json.decodeFromString<DemoAppState>(raw) }
                    .getOrElse { defaultDemoState() }
            }
        }

    suspend fun saveState(state: DemoAppState) {
        val encoded = json.encodeToString(state)
        context.demoDataStore.edit { prefs ->
            prefs[stateKey] = encoded
        }
    }

    suspend fun resetToDefaults() {
        clearSavedImages()
        saveState(defaultDemoState())
    }

    suspend fun copyImageToInternalStorage(sourceUri: Uri, filePrefix: String): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val imageDir = File(context.filesDir, "demo_images").apply {
                    if (!exists()) mkdirs()
                }
                val destination = File(imageDir, "${filePrefix}_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    destination.outputStream().use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext null
                Uri.fromFile(destination).toString()
            }.getOrNull()
        }

    suspend fun clearSavedImages() = withContext(Dispatchers.IO) {
        runCatching {
            val imageDir = File(context.filesDir, "demo_images")
            if (imageDir.exists()) {
                imageDir.deleteRecursively()
            }
        }
    }
}