package net.astrorbits.differangle.client.media

import net.astrorbits.differangle.media.MediaRequest
import java.util.concurrent.CopyOnWriteArrayList

/**
 * 客户端播放进度的外部调整。
 *
 * 调整和定位信号都在客户端线程上调用。没有登记时，进度保持 Differangle 自己算出的毫秒，也不会额外定位。
 * 每个播放会话各自记住每个定位信号上次的 token。token 没变时不再问要不要定位。
 */
object DifferangleClientPlayback {
    private val adjusters = CopyOnWriteArrayList<PositionAdjuster>()
    private val signals = CopyOnWriteArrayList<SeekSignal>()

    /**
     * 登记一个进度调整。后登记的调整看到的是前一个调整的结果。
     *
     * @param adjuster 把 Differangle 算出的毫秒改成实际使用的毫秒。
     */
    fun registerPositionAdjuster(adjuster: PositionAdjuster) {
        adjusters.add(adjuster)
    }

    /**
     * 登记一个定位信号。同一实例可以登记多次，每次各自记 token。
     *
     * @param signal 用 token 表示“该不该再定位一次”，token 变化时才看 [SeekSignal.seek]。
     */
    fun registerSeekSignal(signal: SeekSignal) {
        signals.add(signal)
    }

    internal fun signalCount(): Int = signals.size

    internal fun adjustMillis(request: MediaRequest, proposedMillis: Long): Long {
        var millis = proposedMillis
        for (adjuster in adjusters) millis = adjuster.adjustMillis(request, millis)
        return millis
    }

    internal fun pollSeek(request: MediaRequest, seen: IntArray): Boolean {
        var seek = false
        for (index in signals.indices) {
            if (index >= seen.size) break
            val signal = signals[index]
            val token = signal.token(request)
            if (seen[index] == token) continue
            seen[index] = token
            if (signal.seek(request)) seek = true
        }
        return seek
    }

    fun interface PositionAdjuster {
        /**
         * @param request 这块屏幕当前的播放请求。
         * @param proposedMillis 前一个调整的结果。第一个调整收到 Differangle 算出的目标进度，毫秒，不小于 0。后面的调整不保证不小于 0。
         * @return 这次实际使用的进度，毫秒。画面和这条媒体自带的声音共用这个数。
         */
        fun adjustMillis(request: MediaRequest, proposedMillis: Long): Long
    }

    interface SeekSignal {
        /**
         * 会话上次看到的值变了，才会再调用 [seek]。
         *
         * @param request 这块屏幕当前的播放请求。
         * @return 当前定位代次。同一代次里重复调用应返回同一个值。
         */
        fun token(request: MediaRequest): Int

        /**
         * @param request 这块屏幕当前的播放请求。
         * @return token 刚变化时是否定位到调整后的进度。
         */
        fun seek(request: MediaRequest): Boolean
    }
}
