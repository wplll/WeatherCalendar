package com.example.weathercalendar.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

data class AppSettings(
    val cityName: String = DEFAULT_CITY,
    val latitude: Double = DEFAULT_LAT,
    val longitude: Double = DEFAULT_LON,
    val autoRecord: Boolean = true
) {
    companion object {
        const val DEFAULT_CITY = "Tokyo"
        const val DEFAULT_LAT = 35.6762
        const val DEFAULT_LON = 139.6503
    }
}

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val CITY_NAME = stringPreferencesKey("city_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val AUTO_RECORD = booleanPreferencesKey("auto_record")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            cityName = prefs[Keys.CITY_NAME] ?: AppSettings.DEFAULT_CITY,
            latitude = prefs[Keys.LATITUDE] ?: AppSettings.DEFAULT_LAT,
            longitude = prefs[Keys.LONGITUDE] ?: AppSettings.DEFAULT_LON,
            autoRecord = prefs[Keys.AUTO_RECORD] ?: true
        )
    }

    suspend fun updateCityName(cityName: String) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.CITY_NAME] = cityName
        }
    }

    suspend fun updateLatitude(latitude: Double) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.LATITUDE] = latitude
        }
    }

    suspend fun updateLongitude(longitude: Double) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.LONGITUDE] = longitude
        }
    }

    suspend fun updateAutoRecord(autoRecord: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.AUTO_RECORD] = autoRecord
        }
    }

    suspend fun updateLocation(latitude: Double, longitude: Double, cityName: String) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.LATITUDE] = latitude
            prefs[Keys.LONGITUDE] = longitude
            prefs[Keys.CITY_NAME] = cityName
        }
    }
}
