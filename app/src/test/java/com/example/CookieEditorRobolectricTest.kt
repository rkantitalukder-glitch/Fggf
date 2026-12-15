package com.example

import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AccountInfo
import com.example.data.BridgeResult
import com.example.data.CookiePreferencesStore
import com.example.data.InstagramCookieBridge
import com.example.data.ProfileChangeResult
import com.example.data.SavedEditorState
import com.example.ui.CookieEditorScreen
import com.example.ui.CookieEditorViewModel
import com.example.ui.theme.CookieEditorProTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class FakePreferencesStore : CookiePreferencesStore {
    private val state = MutableStateFlow(SavedEditorState())
    override val savedStateFlow: Flow<SavedEditorState> = state

    override suspend fun saveCookieInput(cookie: String) {
        state.value = state.value.copy(cookieInput = cookie)
    }

    override suspend fun saveNewFirstNameInput(firstName: String) {
        state.value = state.value.copy(newFirstNameInput = firstName)
    }

    override suspend fun saveNewUsernameInput(username: String) {
        state.value = state.value.copy(newUsernameInput = username)
    }

    override suspend fun saveLoadedAccountInfo(
        firstName: String,
        username: String,
        profilePicUrl: String,
        hasProfilePhoto: Boolean,
        isLoaded: Boolean
    ) {
        state.value = state.value.copy(
            currentFirstName = firstName,
            currentUsername = username,
            profilePicUrl = profilePicUrl,
            hasProfilePhoto = hasProfilePhoto,
            isCookieLoaded = isLoaded
        )
    }

    override suspend fun clearProfilePhoto() {
        state.value = state.value.copy(
            profilePicUrl = "",
            hasProfilePhoto = false
        )
    }

    override suspend fun clearCookieSession() {
        state.value = state.value.copy(
            cookieInput = "",
            currentFirstName = "",
            currentUsername = "",
            profilePicUrl = "",
            hasProfilePhoto = false,
            isCookieLoaded = false
        )
    }
}

private class FakeInstagramBridge : InstagramCookieBridge {
    var shouldFailCookie = false
    var loadCalls = 0
    var confirmCalls = 0
    var removePhotoCalls = 0
    var liveCheckCalls = 0

    private var currentFirstName = "John"
    private var currentUsername = "john_doe"
    private var currentPhotoUrl = "https://cdn.example.com/avatar.jpg"
    private var hasPhoto = true

    override suspend fun loadCookieInfo(rawCookie: String): BridgeResult<AccountInfo> {
        loadCalls++
        if (shouldFailCookie) {
            return BridgeResult.Error("Cookie Invalid or Expired", isExpiredOrInvalid = true)
        }
        return BridgeResult.Success(
            AccountInfo(
                firstName = currentFirstName,
                username = currentUsername,
                profilePicUrl = currentPhotoUrl,
                hasProfilePhoto = hasPhoto
            )
        )
    }

    override suspend fun confirmProfileChanges(
        rawCookie: String,
        newFirstName: String,
        newUsername: String
    ): BridgeResult<ProfileChangeResult> {
        confirmCalls++
        if (shouldFailCookie) {
            return BridgeResult.Error("Cookie Invalid or Expired", isExpiredOrInvalid = true)
        }
        val oldFn = currentFirstName
        val oldUn = currentUsername
        val targetFn = newFirstName.ifBlank { oldFn }
        val targetUn = newUsername.ifBlank { oldUn }
        currentFirstName = targetFn
        currentUsername = targetUn
        return BridgeResult.Success(
            ProfileChangeResult(
                oldFirstName = oldFn,
                newFirstName = targetFn,
                oldUsername = oldUn,
                newUsername = targetUn
            )
        )
    }

    override suspend fun removeProfilePhoto(rawCookie: String): BridgeResult<Unit> {
        removePhotoCalls++
        if (shouldFailCookie) {
            return BridgeResult.Error("Cookie Invalid or Expired", isExpiredOrInvalid = true)
        }
        currentPhotoUrl = ""
        hasPhoto = false
        return BridgeResult.Success(Unit)
    }

    override suspend fun liveCheck(rawCookie: String): BridgeResult<AccountInfo> {
        liveCheckCalls++
        if (shouldFailCookie) {
            return BridgeResult.Error("Cookie Invalid or Expired", isExpiredOrInvalid = true)
        }
        return BridgeResult.Success(
            AccountInfo(
                firstName = currentFirstName,
                username = currentUsername,
                profilePicUrl = currentPhotoUrl,
                hasProfilePhoto = hasPhoto
            )
        )
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w390dp-h844dp-xhdpi")
class CookieEditorRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun setContentWith(
        bridge: FakeInstagramBridge,
        store: FakePreferencesStore = FakePreferencesStore()
    ): CookieEditorViewModel {
        val viewModel = CookieEditorViewModel(
            bridge = bridge,
            preferencesStore = store,
            timeProvider = { "12:34:56" }
        )
        composeTestRule.setContent {
            CookieEditorProTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                CookieEditorScreen(
                    uiState = uiState,
                    onCookieChanged = viewModel::onCookieInputChanged,
                    onLoadCookieClick = viewModel::loadCookie,
                    onClearCookieClick = viewModel::clearCookie,
                    onRemovePhotoClick = viewModel::removeProfilePhoto,
                    onFirstNameChanged = viewModel::onNewFirstNameChanged,
                    onUsernameChanged = viewModel::onNewUsernameChanged,
                    onConfirmChangesClick = viewModel::confirmChanges,
                    onLiveCheckClick = viewModel::liveCheck,
                    onDismissError = viewModel::dismissError
                )
            }
        }
        return viewModel
    }

    @Test
    fun singleScreenZeroScrollFlow_profilePhotoRemoveAndNameChange_workWithoutAutoPush() {
        val bridge = FakeInstagramBridge()
        setContentWith(bridge)
        composeTestRule.waitForIdle()

        // Current Info Card and action buttons are visible immediately without scrolling
        composeTestRule.onNodeWithTag("current_info_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("confirm_changes_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_check_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("current_first_name_text").assertTextContains("Not loaded yet")

        // Paste cookie and verify no auto-push or auto-load occurs
        composeTestRule.onNodeWithTag("cookie_input")
            .performTextInput("sessionid=123456789%3Aabc%3A21; csrftoken=xyz;")
        composeTestRule.waitForIdle()
        assertEquals(0, bridge.loadCalls)
        assertEquals(0, bridge.confirmCalls)

        // Click Load Cookie -> displays old First Name, Username, Profile Photo, and Remove Photo button
        composeTestRule.onNodeWithTag("load_cookie_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(1, bridge.loadCalls)
        assertEquals(0, bridge.confirmCalls)
        composeTestRule.onNodeWithTag("current_first_name_text").assertTextContains("John")
        composeTestRule.onNodeWithTag("current_username_text").assertTextContains("@john_doe")
        composeTestRule.onNodeWithTag("profile_photo_image").assertIsDisplayed()
        composeTestRule.onNodeWithTag("remove_photo_button").assertIsDisplayed()

        // Click Remove Photo -> removes profile photo and hides Remove Photo button
        composeTestRule.onNodeWithTag("remove_photo_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(1, bridge.removePhotoCalls)
        composeTestRule.onNodeWithTag("profile_photo_placeholder").assertIsDisplayed()
        composeTestRule.onNodeWithText("Photo Removed").assertIsDisplayed()

        // Enter new First Name and Username -> still no auto-push
        composeTestRule.onNodeWithTag("new_first_name_input").performTextInput("Johnathan")
        composeTestRule.onNodeWithTag("new_username_input").performTextInput("johnathan_doe")
        composeTestRule.waitForIdle()
        assertEquals(0, bridge.confirmCalls)

        // Click Confirm Changes -> displays Old -> New comparison + Success badge
        composeTestRule.onNodeWithTag("confirm_changes_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(1, bridge.confirmCalls)

        composeTestRule.onNodeWithTag("result_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("success_badge").assertTextContains("Success")
        composeTestRule.onNodeWithTag("result_first_name_diff").assertTextContains("John")
        composeTestRule.onNodeWithTag("result_first_name_diff").assertTextContains("Johnathan")
        composeTestRule.onNodeWithTag("result_username_diff").assertTextContains("@john_doe")
        composeTestRule.onNodeWithTag("result_username_diff").assertTextContains("@johnathan_doe")

        // Click Live Check -> verifies updated live account values without scrolling
        composeTestRule.onNodeWithTag("live_check_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(1, bridge.liveCheckCalls)
        composeTestRule.onNodeWithTag("live_check_result").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_check_first_name").assertTextContains("Johnathan")
        composeTestRule.onNodeWithTag("live_check_username").assertTextContains("@johnathan_doe")
    }

    @Test
    fun expiredOrInvalidCookie_showsCookieInvalidOrExpiredError() {
        val bridge = FakeInstagramBridge().apply { shouldFailCookie = true }
        setContentWith(bridge)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("cookie_input")
            .performTextInput("sessionid=bad_cookie")
        composeTestRule.onNodeWithTag("load_cookie_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("error_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("error_banner").assertTextContains("Cookie Invalid or Expired")
        composeTestRule.onNodeWithTag("header_status_pill").assertTextContains("EXPIRED")
    }
}
