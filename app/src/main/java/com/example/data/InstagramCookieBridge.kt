package com.example.data

import android.content.Context
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

sealed class BridgeResult<out T> {
    data class Success<T>(val data: T) : BridgeResult<T>()
    data class Error(
        val message: String,
        val isExpiredOrInvalid: Boolean = false
    ) : BridgeResult<Nothing>()
}

data class AccountInfo(
    val firstName: String,
    val username: String,
    val email: String = "",
    val phoneNumber: String = "",
    val profilePicUrl: String = "",
    val hasProfilePhoto: Boolean = false
)

data class ProfileChangeResult(
    val oldFirstName: String,
    val newFirstName: String,
    val oldUsername: String,
    val newUsername: String
)

interface InstagramCookieBridge {
    suspend fun loadCookieInfo(rawCookie: String): BridgeResult<AccountInfo>
    suspend fun confirmProfileChanges(
        rawCookie: String,
        newFirstName: String,
        newUsername: String
    ): BridgeResult<ProfileChangeResult>

    suspend fun removeProfilePhoto(rawCookie: String): BridgeResult<Unit>
    suspend fun liveCheck(rawCookie: String): BridgeResult<AccountInfo>
}

class ChaquopyInstagramBridge(
    context: Context
) : InstagramCookieBridge {

    private val appContext = context.applicationContext
    private val initLock = Any()

    private fun getPythonModule() = synchronized(initLock) {
        if (!Python.isStarted()) {
            Python.start(AndroidPlatform(appContext))
        }
        Python.getInstance().getModule("ig_editor")
    }

    override suspend fun loadCookieInfo(rawCookie: String): BridgeResult<AccountInfo> =
        withContext(Dispatchers.IO) {
            try {
                val rawJson = getPythonModule()
                    .callAttr("load_cookie_info", rawCookie)
                    .toString()
                parseAccountInfoResponse(rawJson)
            } catch (t: Throwable) {
                BridgeResult.Error(
                    message = t.localizedMessage ?: "Cookie Invalid or Expired",
                    isExpiredOrInvalid = false
                )
            }
        }

    override suspend fun confirmProfileChanges(
        rawCookie: String,
        newFirstName: String,
        newUsername: String
    ): BridgeResult<ProfileChangeResult> = withContext(Dispatchers.IO) {
        try {
            val rawJson = getPythonModule()
                .callAttr("confirm_profile_changes", rawCookie, newFirstName, newUsername)
                .toString()
            parseChangeResultResponse(rawJson)
        } catch (t: Throwable) {
            BridgeResult.Error(
                message = t.localizedMessage ?: "Failed to update profile",
                isExpiredOrInvalid = false
            )
        }
    }

    override suspend fun removeProfilePhoto(rawCookie: String): BridgeResult<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val rawJson = getPythonModule()
                    .callAttr("remove_profile_photo", rawCookie)
                    .toString()
                parseSimpleStatusResponse(rawJson)
            } catch (t: Throwable) {
                BridgeResult.Error(
                    message = t.localizedMessage ?: "Failed to remove profile photo",
                    isExpiredOrInvalid = false
                )
            }
        }

    override suspend fun liveCheck(rawCookie: String): BridgeResult<AccountInfo> =
        withContext(Dispatchers.IO) {
            try {
                val rawJson = getPythonModule()
                    .callAttr("live_check", rawCookie)
                    .toString()
                parseAccountInfoResponse(rawJson)
            } catch (t: Throwable) {
                BridgeResult.Error(
                    message = t.localizedMessage ?: "Live check failed",
                    isExpiredOrInvalid = false
                )
            }
        }

    internal fun parseAccountInfoResponse(rawJson: String): BridgeResult<AccountInfo> {
        val json = JSONObject(rawJson)
        if (!json.optBoolean("status", false)) {
            val errorCode = json.optString("error_code", "")
            val isExpired = errorCode == "INVALID_COOKIE" || errorCode == "EXPIRED_COOKIE"
            val message = if (isExpired) {
                "Cookie Invalid or Expired"
            } else {
                json.optString("message", "Cookie Invalid or Expired")
            }
            return BridgeResult.Error(message = message, isExpiredOrInvalid = isExpired)
        }
        val picUrl = json.optString("profile_pic_url", "")
        val hasPhoto = json.optBoolean("has_profile_photo", picUrl.isNotBlank()) && picUrl.isNotBlank()
        return BridgeResult.Success(
            AccountInfo(
                firstName = json.optString("first_name", ""),
                username = json.optString("username", ""),
                email = json.optString("email", ""),
                phoneNumber = json.optString("phone_number", ""),
                profilePicUrl = picUrl,
                hasProfilePhoto = hasPhoto
            )
        )
    }

    internal fun parseChangeResultResponse(rawJson: String): BridgeResult<ProfileChangeResult> {
        val json = JSONObject(rawJson)
        if (!json.optBoolean("status", false)) {
            val errorCode = json.optString("error_code", "")
            val isExpired = errorCode == "INVALID_COOKIE" || errorCode == "EXPIRED_COOKIE"
            val message = if (isExpired) {
                "Cookie Invalid or Expired"
            } else {
                json.optString("message", "Update failed")
            }
            return BridgeResult.Error(message = message, isExpiredOrInvalid = isExpired)
        }
        return BridgeResult.Success(
            ProfileChangeResult(
                oldFirstName = json.optString("old_first_name", ""),
                newFirstName = json.optString("new_first_name", ""),
                oldUsername = json.optString("old_username", ""),
                newUsername = json.optString("new_username", "")
            )
        )
    }

    internal fun parseSimpleStatusResponse(rawJson: String): BridgeResult<Unit> {
        val json = JSONObject(rawJson)
        if (!json.optBoolean("status", false)) {
            val errorCode = json.optString("error_code", "")
            val isExpired = errorCode == "INVALID_COOKIE" || errorCode == "EXPIRED_COOKIE"
            val message = if (isExpired) {
                "Cookie Invalid or Expired"
            } else {
                json.optString("message", "Action failed")
            }
            return BridgeResult.Error(message = message, isExpiredOrInvalid = isExpired)
        }
        return BridgeResult.Success(Unit)
    }
}
