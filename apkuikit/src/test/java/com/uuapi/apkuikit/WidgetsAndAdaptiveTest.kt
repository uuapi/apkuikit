package com.uuapi.apkuikit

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
        val source: ApkUiState<Int> = ApkUiState.Content(21, refreshing = true)
        val mapped = source.map { it * 2 }
        assertTrue(mapped is ApkUiState.Content)
        assertEquals(42, (mapped as ApkUiState.Content).data)
        assertTrue(mapped.refreshing)
    }

    @Test
    fun uiStateMapKeepsPaginationFlags() {
        // A mapped state drives ApkUiLoadMoreFooter: losing these would turn "no more items" back
        // into an enabled "load more".
        val source: ApkUiState<Int> = ApkUiState.Content(3, refreshing = true, loadingMore = true, endReached = true)
        val mapped = source.map { it + 1 } as ApkUiState.Content
        assertEquals(4, mapped.data)
        assertTrue(mapped.refreshing)
        assertTrue(mapped.loadingMore)
        assertTrue(mapped.endReached)
        val idle = ApkUiState.Content(1, loadingMore = false, endReached = false).map { it } as ApkUiState.Content
        assertFalse(idle.loadingMore)
        assertFalse(idle.endReached)
    }

    @Test
    fun uiStateMapLeavesNonContentStatesUntouched() {
        assertTrue(ApkUiState.Loading.map { it } is ApkUiState.Loading)
        assertTrue(ApkUiState.Empty.map { it } is ApkUiState.Empty)
        assertTrue(ApkUiState.Offline.map { it } is ApkUiState.Offline)
        val error = ApkUiState.Error("boom", retryable = false)
        val mapped = error.map { "x" }
        assertTrue(mapped is ApkUiState.Error)
        assertEquals("boom", (mapped as ApkUiState.Error).message)
        assertFalse(mapped.retryable)
    }

    @Test
    fun uiStateAccessors() {
        val content: ApkUiState<String> = ApkUiState.Content("设备 A")
        assertEquals("设备 A", content.dataOrNull)
        assertFalse(content.isLoading)
        assertFalse(content.isRefreshing)
        assertTrue(ApkUiState.Loading.isLoading)
        assertTrue(ApkUiState.Content("x", refreshing = true).isRefreshing)
        assertNull(ApkUiState.Error().dataOrNull)
        assertNull(ApkUiState.Loading.dataOrNull)
    }

    @Test
    fun nullableToApkUiState() {
        val value: String? = null
        assertTrue(value.toApkUiState() is ApkUiState.Empty)
        val present: String? = "hello"
        val state = present.toApkUiState()
        assertTrue(state is ApkUiState.Content)
        assertEquals("hello", (state as ApkUiState.Content).data)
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
