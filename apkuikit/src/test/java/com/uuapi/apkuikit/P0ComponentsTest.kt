package com.uuapi.apkuikit

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class P0ComponentsTest {

    @Test
    fun windowWidthClassMatchesMaterialBreakpoints() {
        assertEquals(WindowWidthClass.COMPACT, WindowWidthClass.fromWidth(0))
        assertEquals(WindowWidthClass.COMPACT, WindowWidthClass.fromWidth(599))
        assertEquals(WindowWidthClass.MEDIUM, WindowWidthClass.fromWidth(600))
        assertEquals(WindowWidthClass.MEDIUM, WindowWidthClass.fromWidth(839))
        assertEquals(WindowWidthClass.EXPANDED, WindowWidthClass.fromWidth(840))
        assertEquals(WindowWidthClass.EXPANDED, WindowWidthClass.fromWidth(1199))
        assertEquals(WindowWidthClass.LARGE, WindowWidthClass.fromWidth(1200))
        assertEquals(WindowWidthClass.LARGE, WindowWidthClass.fromWidth(1599))
        assertEquals(WindowWidthClass.XLARGE, WindowWidthClass.fromWidth(1600))
        assertEquals(WindowWidthClass.XLARGE, WindowWidthClass.fromWidth(2400))
    }

    @Test
    fun windowWidthClassOrdering() {
        assertTrue(WindowWidthClass.XLARGE.isAtLeast(WindowWidthClass.EXPANDED))
        assertTrue(WindowWidthClass.EXPANDED.isAtLeast(WindowWidthClass.EXPANDED))
        assertFalse(WindowWidthClass.COMPACT.isAtLeast(WindowWidthClass.MEDIUM))
    }

    @Test
    fun toastStateShowsOneAtATimeAndQueuesTheRest() {
        val state = ToastHostState()
        assertFalse(state.hasPending)
        state.show("第一条")
        assertEquals("第一条", state.current?.message)
        state.show("第二条")
        state.show("第三条")
        assertEquals("第一条", state.current?.message)
        state.dismiss()
        assertEquals("第二条", state.current?.message)
        state.dismiss()
        assertEquals("第三条", state.current?.message)
        state.dismiss()
        assertNull(state.current)
        assertFalse(state.hasPending)
    }

    @Test
    fun toastDismissWithMismatchedIdKeepsCurrent() {
        val state = ToastHostState()
        state.show("正在显示")
        val id = state.current!!.id
        state.show("排队")
        state.dismiss(id + 99)
        assertEquals("正在显示", state.current?.message)
        state.dismiss(id)
        assertEquals("排队", state.current?.message)
    }

    @Test
    fun toastIgnoresBlankMessagesAndClampsDuration() {
        val state = ToastHostState()
        state.show("   ")
        assertNull(state.current)
        state.show("提示", durationMillis = 10L)
        assertEquals(800L, state.current?.durationMillis)
    }

    @Test
    fun toastClearDropsCurrentAndQueue() {
        val state = ToastHostState()
        state.show("一")
        state.show("二")
        state.clear()
        assertNull(state.current)
        assertFalse(state.hasPending)
        state.show("三")
        assertEquals("三", state.current?.message)
    }

    @Test
    fun toastCoalescesConsecutiveDuplicatesWithoutAction() {
        val state = ToastHostState()
        state.show("已复制")
        state.show("已复制")
        state.show("已复制", actionLabel = "撤销")
        assertEquals("已复制", state.current?.message)
        assertNull(state.current?.actionLabel)
        state.dismiss()
        assertEquals("已复制", state.current?.message)
        assertEquals("撤销", state.current?.actionLabel)
        state.dismiss()
        assertNull(state.current)
    }

    @Test
    fun toastQueueIsBounded() {
        val state = ToastHostState()
        repeat(20) { state.show("第 $it 条") }
        var shown = 0
        while (state.current != null) {
            shown++
            state.dismiss()
        }
        // One visible toast plus at most 8 queued.
        assertEquals(9, shown)
    }

    @Test
    fun asyncErrorCarriesRetryableAndCause() {
        val error = ApkUiState.Error("超时", IllegalStateException("timeout"), retryable = false)
        assertFalse(error.retryable)
        assertEquals("timeout", error.cause?.message)
        assertTrue(ApkUiState.Error().retryable)
    }

    @Test
    fun asyncStateCarriesDataAndRefreshingFlag() {
        val loading: ApkUiState<String> = ApkUiState.Loading
        val content: ApkUiState<String> = ApkUiState.Content("ready", refreshing = true)
        assertTrue(loading is ApkUiState.Loading)
        assertTrue(content is ApkUiState.Content)
        assertEquals("ready", (content as ApkUiState.Content).data)
        assertTrue(content.refreshing)
    }
}
