package com.gameocr.app.service

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** ［新規］字幕読み上げ待ち行列ポリシーのテスト。 */
class SubtitleReadAloudPolicyTest {
    @Test
    fun speedStepsDownAsQueueDrains() {
        // 残り2件以上で上限2.5、1件で中間2.1、0件で通常1.7へ段階的に戻る
        assertEquals(2.5f, SubtitleReadAloudPolicy.speedFor(1.7f, 2.5f, 5), 0.001f)
        assertEquals(2.5f, SubtitleReadAloudPolicy.speedFor(1.7f, 2.5f, 2), 0.001f)
        assertEquals(2.1f, SubtitleReadAloudPolicy.speedFor(1.7f, 2.5f, 1), 0.001f)
        assertEquals(1.7f, SubtitleReadAloudPolicy.speedFor(1.7f, 2.5f, 0), 0.001f)
        // 上限が通常より小さい設定でも通常速度を下回らない
        assertEquals(1.7f, SubtitleReadAloudPolicy.speedFor(1.7f, 1.0f, 3), 0.001f)
    }

    @Test
    fun fifoOrderIsPreservedAndCapDropsOldestWaiting() {
        val queue = ArrayDeque<String>()
        repeat(SubtitleReadAloudPolicy.MAX_QUEUE_SIZE + 3) { queue.addLast("字幕$it") }
        val dropped = SubtitleReadAloudPolicy.trimQueueToCap(queue)
        assertEquals(3, dropped)
        assertEquals(SubtitleReadAloudPolicy.MAX_QUEUE_SIZE, queue.size)
        // 最古の待ち字幕から捨て、残りは到着順のまま
        assertEquals("字幕3", queue.first())
        assertEquals("字幕${SubtitleReadAloudPolicy.MAX_QUEUE_SIZE + 2}", queue.last())
    }

    @Test
    fun duplicateSuppressionOnlyForConsecutiveSameText() {
        assertFalse(SubtitleReadAloudPolicy.shouldEnqueue("同じ", "同じ", null, null))
        assertFalse(SubtitleReadAloudPolicy.shouldEnqueue("同じ", null, "同じ", null))
        assertFalse(SubtitleReadAloudPolicy.shouldEnqueue("同じ", null, null, "同じ"))
        assertTrue(SubtitleReadAloudPolicy.shouldEnqueue("次", null, null, "同じ"))
        assertFalse(SubtitleReadAloudPolicy.shouldEnqueue("  ", null, null, null))
    }

    @Test
    fun sameSubtitleIsReadAgainAfterDisappearingOrChanging() {
        // 字幕が消えたら抑制解除
        assertNull(SubtitleReadAloudPolicy.lastCompletedAfterObservation("同じ", null))
        assertNull(SubtitleReadAloudPolicy.lastCompletedAfterObservation("同じ", ""))
        // 別の字幕を観測したら抑制解除
        assertNull(SubtitleReadAloudPolicy.lastCompletedAfterObservation("同じ", "別の字幕"))
        // 同じ字幕が表示され続けている間は抑制維持
        assertEquals("同じ", SubtitleReadAloudPolicy.lastCompletedAfterObservation("同じ", "同じ"))
        // 解除後は同じ文でも再びキューへ入る
        val cleared = SubtitleReadAloudPolicy.lastCompletedAfterObservation("同じ", null)
        assertTrue(SubtitleReadAloudPolicy.shouldEnqueue("同じ", null, null, cleared))
    }

    @Test
    fun lowerBandFilter() {
        assertTrue(SubtitleReadAloudPolicy.isInLowerBand(600f, 1000))
        assertTrue(SubtitleReadAloudPolicy.isInLowerBand(550f, 1000))
        assertFalse(SubtitleReadAloudPolicy.isInLowerBand(549f, 1000))
        assertFalse(SubtitleReadAloudPolicy.isInLowerBand(100f, 1000))
        assertFalse(SubtitleReadAloudPolicy.isInLowerBand(600f, 0))
    }
}
