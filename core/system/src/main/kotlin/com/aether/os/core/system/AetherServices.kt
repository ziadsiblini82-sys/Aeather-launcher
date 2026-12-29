package com.aether.os.core.system

import android.content.ComponentCallbacks2
import android.content.res.Configuration
import android.view.Choreographer
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.aether.os.core.model.AetherError
import com.aether.os.core.model.AetherErrorRecord
import com.aether.os.core.model.GlassRenderMode
import com.aether.os.core.model.PerformanceSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class AetherErrorHandler(
    private val maxRecords: Int = 25
) {
    private val _records = MutableStateFlow<List<AetherErrorRecord>>(emptyList())
    val records: StateFlow<List<AetherErrorRecord>> = _records.asStateFlow()

    fun report(error: AetherError, source: String) {
        val record = AetherErrorRecord(
            id = UUID.randomUUID().toString(),
            timestampMs = System.currentTimeMillis(),
            code = error.code,
            message = error.userMessage,
            source = source,
            recoverable = error.recoverable
        )
        _records.value = (listOf(record) + _records.value).take(maxRecords)
    }

    fun reportThrowable(throwable: Throwable, source: String) {
        report(
            AetherError.Unexpected(
                userMessage = throwable.message ?: "Unexpected runtime issue handled safely.",
                causeMessage = throwable::class.simpleName
            ),
            source = source
        )
    }

    fun clear() {
        _records.value = emptyList()
    }
}

class AetherLifecycleObserver(
    private val onForegroundChanged: (Boolean) -> Unit,
    private val onMemoryPressure: (Int) -> Unit
) : DefaultLifecycleObserver, ComponentCallbacks2 {

    private val _isInForeground = MutableStateFlow(true)
    val isInForeground: StateFlow<Boolean> = _isInForeground.asStateFlow()

    override fun onStart(owner: LifecycleOwner) {
        _isInForeground.value = true
        onForegroundChanged(true)
    }

    override fun onStop(owner: LifecycleOwner) {
        _isInForeground.value = false
        onForegroundChanged(false)
    }

    override fun onTrimMemory(level: Int) {
        onMemoryPressure(level)
    }

    override fun onConfigurationChanged(newConfig: Configuration) = Unit

    @Deprecated("Deprecated in Android API")
    override fun onLowMemory() {
        onMemoryPressure(ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL)
    }
}

class AetherPerformanceMonitor {
    private val frameTimesMs = ArrayDeque<Float>()
    private var lastFrameNanos: Long = 0L
    private var running: Boolean = false

    private val _snapshot = MutableStateFlow(
        PerformanceSnapshot(
            avgFrameTimeMs = 0f,
            jankFramePercent = 0f,
            sampledFrames = 0,
            usedMemoryMb = currentUsedMemoryMb(),
            maxMemoryMb = currentMaxMemoryMb(),
            recommendedGlassMode = GlassRenderMode.AUTO
        )
    )
    val snapshot: StateFlow<PerformanceSnapshot> = _snapshot.asStateFlow()

    private val callback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!running) return
            if (lastFrameNanos != 0L) {
                val deltaMs = (frameTimeNanos - lastFrameNanos) / 1_000_000f
                if (deltaMs in 1f..250f) {
                    recordFrame(deltaMs)
                }
            }
            lastFrameNanos = frameTimeNanos
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    fun start() {
        if (running) return
        running = true
        lastFrameNanos = 0L
        Choreographer.getInstance().postFrameCallback(callback)
    }

    fun stop() {
        if (!running) return
        running = false
        Choreographer.getInstance().removeFrameCallback(callback)
    }

    private fun recordFrame(deltaMs: Float) {
        frameTimesMs.addLast(deltaMs)
        if (frameTimesMs.size > 120) frameTimesMs.removeFirst()
        if (frameTimesMs.size % 15 == 0) {
            val avg = frameTimesMs.average().toFloat()
            val jankCount = frameTimesMs.count { it > 16.67f }
            val jankPercent = (jankCount.toFloat() / frameTimesMs.size) * 100f
            val recommended = when {
                jankPercent > 35f -> GlassRenderMode.SOLID_ACCESSIBLE
                jankPercent > 18f -> GlassRenderMode.FROSTED_FALLBACK
                else -> GlassRenderMode.AUTO
            }
            _snapshot.value = PerformanceSnapshot(
                avgFrameTimeMs = avg,
                jankFramePercent = jankPercent,
                sampledFrames = frameTimesMs.size,
                usedMemoryMb = currentUsedMemoryMb(),
                maxMemoryMb = currentMaxMemoryMb(),
                recommendedGlassMode = recommended
            )
        }
    }

    private fun currentUsedMemoryMb(): Long {
        val rt = Runtime.getRuntime()
        return (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L)
    }

    private fun currentMaxMemoryMb(): Long =
        Runtime.getRuntime().maxMemory() / (1024L * 1024L)
}
