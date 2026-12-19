package com.uuapi.uikit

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
    fun contentDefaultsForPagination() {
        val content = UiState.Content(listOf(1, 2))
        assertFalse(content.loadingMore)
        assertFalse(content.endReached)
        val more = UiState.Content(listOf(1), loadingMore = true, endReached = false)
        assertTrue(more.loadingMore)
    }

    @Test
    fun toastDefaultDurationComesFromTokens() {
        val state = ToastHostState()
        state.show("提示")
        assertEquals(UiTokens.Durations.toastDefault, state.current?.durationMillis)
        state.show("短提示", durationMillis = 10L)
        // Duplicate-free queue: current is first toast; second is queued, verify via dismiss.
        state.dismiss()
        assertEquals(UiTokens.Durations.toastMin, state.current?.durationMillis)
    }
}
