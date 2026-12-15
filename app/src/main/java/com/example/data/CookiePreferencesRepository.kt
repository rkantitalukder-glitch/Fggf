package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.cookieEditorDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "cookie_editor_preferences"
)

data class SavedEditorState(
    val cookieInput: String = "",
    val newFirstNameInput: String = "",
    val newUsernameInput: String = "",
    val currentFirstName: String = "",
    val currentUsername: String = "",
    val profilePicUrl: String = "",
    val hasProfilePhoto: Boolean = false,
    val isCookieLoaded: Boolean = false
)

interface CookiePreferencesStore {
    val savedStateFlow: Flow<SavedEditorState>
    suspend fun saveCookieInput(cookie: String)
    suspend fun saveNewFirstNameInput(firstName: String)
    suspend fun saveNewUsernameInput(username: String)
    suspend fun saveLoadedAccountInfo(
        firstName: String,
        username: String,
        profilePicUrl: String,
        hasProfilePhoto: Boolean,
        isLoaded: Boolean
    )

    suspend fun clearProfilePhoto()
    suspend fun clearCookieSession()
}

class CookiePreferencesRepository(
    private val context: Context
) : CookiePreferencesStore {

    private object Keys {
        val COOKIE_INPUT = stringPreferencesKey("cookie_input")
        val NEW_FIRST_NAME = stringPreferencesKey("new_first_name")
        val NEW_USERNAME = stringPreferencesKey("new_username")
        val CURRENT_FIRST_NAME = stringPreferencesKey("current_first_name")
        val CURRENT_USERNAME = stringPreferencesKey("current_username")
        val PROFILE_PIC_URL = stringPreferencesKey("profile_pic_url")
        val HAS_PROFILE_PHOTO = booleanPreferencesKey("has_profile_photo")
        val IS_COOKIE_LOADED = booleanPreferencesKey("is_cookie_loaded")
    }

    override val savedStateFlow: Flow<SavedEditorState> =
        context.cookieEditorDataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { prefs ->
                SavedEditorState(
                    cookieInput = prefs[Keys.COOKIE_INPUT].orEmpty(),
                    newFirstNameInput = prefs[Keys.NEW_FIRST_NAME].orEmpty(),
                    newUsernameInput = prefs[Keys.NEW_USERNAME].orEmpty(),
                    currentFirstName = prefs[Keys.CURRENT_FIRST_NAME].orEmpty(),
                    currentUsername = prefs[Keys.CURRENT_USERNAME].orEmpty(),
                    profilePicUrl = prefs[Keys.PROFILE_PIC_URL].orEmpty(),
                    hasProfilePhoto = prefs[Keys.HAS_PROFILE_PHOTO] ?: false,
                    isCookieLoaded = prefs[Keys.IS_COOKIE_LOADED] ?: false
                )
            }

    override suspend fun saveCookieInput(cookie: String) {
        context.cookieEditorDataStore.edit { prefs ->
            prefs[Keys.COOKIE_INPUT] = cookie
        }
    }

    override suspend fun saveNewFirstNameInput(firstName: String) {
        context.cookieEditorDataStore.edit { prefs ->
            prefs[Keys.NEW_FIRST_NAME] = firstName
        }
    }

    override suspend fun saveNewUsernameInput(username: String) {
        context.cookieEditorDataStore.edit { prefs ->
            prefs[Keys.NEW_USERNAME] = username
        }
    }

    override suspend fun saveLoadedAccountInfo(
        firstName: String,
        username: String,
        profilePicUrl: String,
        hasProfilePhoto: Boolean,
        isLoaded: Boolean
    ) {
        context.cookieEditorDataStore.edit { prefs ->
            prefs[Keys.CURRENT_FIRST_NAME] = firstName
            prefs[Keys.CURRENT_USERNAME] = username
            prefs[Keys.PROFILE_PIC_URL] = profilePicUrl
            prefs[Keys.HAS_PROFILE_PHOTO] = hasProfilePhoto
            prefs[Keys.IS_COOKIE_LOADED] = isLoaded
        }
    }

    override suspend fun clearProfilePhoto() {
        context.cookieEditorDataStore.edit { prefs ->
            prefs[Keys.PROFILE_PIC_URL] = ""
            prefs[Keys.HAS_PROFILE_PHOTO] = false
        }
    }

    override suspend fun clearCookieSession() {
        context.cookieEditorDataStore.edit { prefs ->
            prefs[Keys.COOKIE_INPUT] = ""
            prefs[Keys.CURRENT_FIRST_NAME] = ""
            prefs[Keys.CURRENT_USERNAME] = ""
            prefs[Keys.PROFILE_PIC_URL] = ""
            prefs[Keys.HAS_PROFILE_PHOTO] = false
            prefs[Keys.IS_COOKIE_LOADED] = false
        }
    }
}
