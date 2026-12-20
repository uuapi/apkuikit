package com.uuapi.uikit

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetsAndAdaptiveTest {

    @Test
    fun windowWidthClassGridTokens() {
        assertEquals(4, WindowWidthClass.COMPACT.gridColumns)
        assertEquals(8, WindowWidthClass.MEDIUM.gridColumns)
        assertEquals(12, WindowWidthClass.EXPANDED.gridColumns)
        assertEquals(12, WindowWidthClass.LARGE.gridColumns)
        assertEquals(12, WindowWidthClass.XLARGE.gridColumns)

        assertEquals(16, WindowWidthClass.COMPACT.horizontalMarginDp)
        assertEquals(24, WindowWidthClass.MEDIUM.horizontalMarginDp)
        assertEquals(32, WindowWidthClass.LARGE.horizontalMarginDp)
        assertEquals(40, WindowWidthClass.XLARGE.horizontalMarginDp)
    }

    @Test
    fun windowWidthClassPaneCount() {
        assertEquals(1, WindowWidthClass.COMPACT.paneCount)
        assertEquals(1, WindowWidthClass.MEDIUM.paneCount)
        assertEquals(2, WindowWidthClass.EXPANDED.paneCount)
        assertEquals(2, WindowWidthClass.XLARGE.paneCount)
    }

    @Test
    fun uiStateMapTransformsContentAndKeepsRefreshing() {
        val source: UiState<Int> = UiState.Content(21, refreshing = true)
        val mapped = source.map { it * 2 }
        assertTrue(mapped is UiState.Content)
        assertEquals(42, (mapped as UiState.Content).data)
        assertTrue(mapped.refreshing)
    }

    @Test
    fun uiStateMapKeepsPaginationFlags() {
        // A mapped state drives UiLoadMoreFooter: losing these would turn "no more items" back
        // into an enabled "load more".
        val source: UiState<Int> = UiState.Content(3, refreshing = true, loadingMore = true, endReached = true)
        val mapped = source.map { it + 1 } as UiState.Content
        assertEquals(4, mapped.data)
        assertTrue(mapped.refreshing)
        assertTrue(mapped.loadingMore)
        assertTrue(mapped.endReached)
        val idle = UiState.Content(1, loadingMore = false, endReached = false).map { it } as UiState.Content
        assertFalse(idle.loadingMore)
        assertFalse(idle.endReached)
    }

    @Test
    fun uiStateMapLeavesNonContentStatesUntouched() {
        assertTrue(UiState.Loading.map { it } is UiState.Loading)
        assertTrue(UiState.Empty.map { it } is UiState.Empty)
        assertTrue(UiState.Offline.map { it } is UiState.Offline)
        val error = UiState.Error("boom", retryable = false)
        val mapped = error.map { "x" }
        assertTrue(mapped is UiState.Error)
        assertEquals("boom", (mapped as UiState.Error).message)
        assertFalse(mapped.retryable)
    }

    @Test
    fun uiStateAccessors() {
        val content: UiState<String> = UiState.Content("设备 A")
        assertEquals("设备 A", content.dataOrNull)
        assertFalse(content.isLoading)
        assertFalse(content.isRefreshing)
        assertTrue(UiState.Loading.isLoading)
        assertTrue(UiState.Content("x", refreshing = true).isRefreshing)
        assertNull(UiState.Error().dataOrNull)
        assertNull(UiState.Loading.dataOrNull)
    }

    @Test
    fun nullableToUiState() {
        val value: String? = null
        assertTrue(value.toUiState() is UiState.Empty)
        val present: String? = "hello"
        val state = present.toUiState()
        assertTrue(state is UiState.Content)
        assertEquals("hello", (state as UiState.Content).data)
    }

    @Test
    fun toastConvenienceMethodsSetTone() {
        val state = ToastHostState()
        state.success("保存成功")
        assertEquals(ToastTone.SUCCESS, state.current?.tone)
        state.dismiss()
        state.error("保存失败")
        assertEquals(ToastTone.ERROR, state.current?.tone)
        state.dismiss()
        state.warning("网络较弱")
        assertEquals(ToastTone.WARNING, state.current?.tone)
        state.dismiss()
        state.info("正在同步")
        assertEquals(ToastTone.INFO, state.current?.tone)
    }
}
