package com.example

import com.example.data.BridgeResult
import com.example.data.ChaquopyInstagramBridge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BridgeParserTest {

    @Test
    fun parseAccountInfoResponse_handlesProfilePhotoAndExpiredPayloads() {
        val bridge = ChaquopyInstagramBridge(RuntimeEnvironment.getApplication())

        val okResult = bridge.parseAccountInfoResponse(
            """{"status": true, "first_name": "John", "username": "john_doe", "profile_pic_url": "https://cdn.example.com/avatar.jpg", "has_profile_photo": true}"""
        )
        assertTrue(okResult is BridgeResult.Success)
        val info = (okResult as BridgeResult.Success).data
        assertEquals("John", info.firstName)
        assertEquals("john_doe", info.username)
        assertEquals("https://cdn.example.com/avatar.jpg", info.profilePicUrl)
        assertTrue(info.hasProfilePhoto)

        val noPhotoResult = bridge.parseAccountInfoResponse(
            """{"status": true, "first_name": "John", "username": "john_doe", "profile_pic_url": "", "has_profile_photo": false}"""
        )
        assertTrue(noPhotoResult is BridgeResult.Success)
        assertFalse((noPhotoResult as BridgeResult.Success).data.hasProfilePhoto)

        val expiredResult = bridge.parseAccountInfoResponse(
            """{"status": false, "error_code": "EXPIRED_COOKIE", "message": "login failed"}"""
        )
        assertTrue(expiredResult is BridgeResult.Error)
        val err = expiredResult as BridgeResult.Error
        assertTrue(err.isExpiredOrInvalid)
        assertEquals("Cookie Invalid or Expired", err.message)
    }

    @Test
    fun parseChangeResultResponse_andSimpleStatusResponse_workCorrectly() {
        val bridge = ChaquopyInstagramBridge(RuntimeEnvironment.getApplication())

        val changeResult = bridge.parseChangeResultResponse(
            """{"status": true, "old_first_name": "John", "new_first_name": "Johnathan", "old_username": "john_doe", "new_username": "johnathan_doe"}"""
        )
        assertTrue(changeResult is BridgeResult.Success)
        val data = (changeResult as BridgeResult.Success).data
        assertEquals("John", data.oldFirstName)
        assertEquals("Johnathan", data.newFirstName)
        assertEquals("john_doe", data.oldUsername)
        assertEquals("johnathan_doe", data.newUsername)

        val removeOk = bridge.parseSimpleStatusResponse("""{"status": true, "message": "Profile photo removed"}""")
        assertTrue(removeOk is BridgeResult.Success)
    }
}
