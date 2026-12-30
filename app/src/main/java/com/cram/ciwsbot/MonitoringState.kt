package com.cram.ciwsbot

data class MonitoringState(
    val isActive: Boolean = false,
    val framesProcessed: Long = 0,
    val lastFrameWidth: Int = 0,
    val lastFrameHeight: Int = 0,
    val averageBrightness: Float = 0f,
    val message: String = "SYSTEM STANDBY",
    val motionDetected: Boolean = false
)

object MonitoringStateHolder {

    @Volatile
    private var currentState = MonitoringState()

    @Synchronized
    fun getState(): MonitoringState = currentState

    @Synchronized
    fun start() {
        currentState = currentState.copy(
            isActive = true,
            message = "MONITORING ACTIVE",
            motionDetected = false
        )
    }

    @Synchronized
    fun stop() {
        currentState = currentState.copy(
            isActive = false,
            message = "SYSTEM STANDBY",
            motionDetected = false
        )
    }

    @Synchronized
    fun updateFrame(result: FrameAnalysisResult) {
        currentState = currentState.copy(
            framesProcessed = currentState.framesProcessed + 1,
            lastFrameWidth = result.width,
            lastFrameHeight = result.height,
            averageBrightness = result.averageBrightness,
            motionDetected = result.motionDetected,
            message = when {
                !result.frameValid -> "FRAME ERROR"
                result.motionDetected -> "MOTION DETECTED"
                else -> "SCANNING"
            }
        )
    }
}

