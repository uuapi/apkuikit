package com.uuapi.apkuikit

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FixesAndAvatarTest {

    @Test
    fun avatarInitialsHandlesCommonNames() {
        assertEquals("AL", avatarInitials("Ada Lovelace"))
        assertEquals("JC", avatarInitials("  john   carter "))
        assertEquals("AB", avatarInitials("AB"))
        assertEquals("A", avatarInitials("Alice"))
        assertEquals("张三", avatarInitials("张三"))
        assertEquals("?", avatarInitials("   "))
    }

    @Test
    fun avatarInitialsKeepALeadingEmojiWhole() {
        // An emoji is two UTF-16 units; taking one char would leave a broken surrogate half.
        assertEquals("\uD83D\uDE00D", avatarInitials("\uD83D\uDE00 Doe"))
        assertEquals("\uD83D\uDE00", avatarInitials("\uD83D\uDE00Smith"))
        assertEquals("\uD83D\uDE00", avatarInitials("\uD83D\uDE00"))
    }

    @Test
    fun contentDefaultsForPagination() {
        val content = ApkUiState.Content(listOf(1, 2))
        assertFalse(content.loadingMore)
        assertFalse(content.endReached)
        val more = ApkUiState.Content(listOf(1), loadingMore = true, endReached = false)
        assertTrue(more.loadingMore)
    }

    @Test
    fun toastDefaultDurationComesFromTokens() {
        val state = ToastHostState()
        state.show("提示")
        assertEquals(ApkUiTokens.Durations.toastDefault, state.current?.durationMillis)
        state.show("短提示", durationMillis = 10L)
        // Duplicate-free queue: current is first toast; second is queued, verify via dismiss.
        state.dismiss()
        assertEquals(ApkUiTokens.Durations.toastMin, state.current?.durationMillis)
    }
}
