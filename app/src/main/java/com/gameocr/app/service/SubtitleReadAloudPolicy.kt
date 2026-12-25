package com.gameocr.app.service

/**
 * ［新規］字幕読み上げ待ち行列の判定ロジック（純粋関数）。
 * CaptureService から切り離してユニットテストできる形にした。
 */
internal object SubtitleReadAloudPolicy {
    /** ［新規］待ち行列の上限。到達時は最古の待ち字幕から捨てる（読み上げ中は捨てない）。 */
    const val MAX_QUEUE_SIZE = 100

    /** ［新規］字幕とみなす下部帯の開始位置（画面高さに対する割合）。既存ROIの下部優先と同じ0.55。 */
    const val LOWER_BAND_TOP_FRACTION = 0.55f

    /**
     * ［新規］読み上げ開始時点の残り待ち件数で速度を決める。
     * 残り2件以上で上限、1件で中間、0件で通常。キューが減るにつれて段階的に戻る。
     */
    fun speedFor(normalSpeed: Float, maxSpeed: Float, remainingQueueSize: Int): Float {
        val max = maxSpeed.coerceAtLeast(normalSpeed)
        return when {
            remainingQueueSize >= 2 -> max
            remainingQueueSize == 1 -> (normalSpeed + max) / 2f
            else -> normalSpeed
        }
    }

    /** ［新規］連続同一の二重読みだけを抑制する。 */
    fun shouldEnqueue(
        text: String,
        currentText: String?,
        lastQueuedText: String?,
        lastCompletedText: String?,
    ): Boolean {
        if (text.isBlank()) return false
        return text != currentText && text != lastQueuedText && text != lastCompletedText
    }

    /**
     * ［新規］安定テキストの観測で「読み終わった字幕」の抑制を解く。
     * 字幕が消えた（null/空）か別の字幕を観測したらリセットし、間を置いた再出現は読み直す。
     */
    fun lastCompletedAfterObservation(lastCompletedText: String?, observedText: String?): String? {
        if (lastCompletedText == null) return null
        val observed = observedText?.trim()
        return if (observed.isNullOrEmpty() || observed != lastCompletedText) null else lastCompletedText
    }

    /** ［新規］上限を超えたら最古の待ち字幕から捨て、捨てた件数を返す。 */
    fun <T> trimQueueToCap(queue: ArrayDeque<T>, cap: Int = MAX_QUEUE_SIZE): Int {
        var dropped = 0
        while (queue.size > cap) {
            queue.removeFirst()
            dropped++
        }
        return dropped
    }

    /** ［新規］ブロック中心が画面下部帯にあるか。 */
    fun isInLowerBand(centerY: Float, screenHeight: Int): Boolean {
        if (screenHeight <= 0) return false
        return centerY >= screenHeight * LOWER_BAND_TOP_FRACTION
    }
}
