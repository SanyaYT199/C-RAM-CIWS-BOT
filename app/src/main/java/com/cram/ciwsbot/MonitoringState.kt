
package com.cram.ciwsbot

data class MonitoringState(
    val isActive: Boolean = false,
    val framesProcessed: Long = 0,
    val lastFrameWidth: Int = 0,
    val lastFrameHeight: Int = 0,
    val averageBrightness: Float = 0f,
    val message: String = "SYSTEM STANDBY"
)

object MonitoringStateHolder {

    @Volatile
    private var currentState = MonitoringState()

    fun getState(): MonitoringState {
        return currentState
    }

    fun start() {
        currentState = currentState.copy(
            isActive = true,
            message = "SCREEN MONITORING ACTIVE"
        )
    }

    fun stop() {
        currentState = currentState.copy(
            isActive = false,
            message = "SYSTEM STANDBY"
        )
    }

    fun updateFrame(result: FrameAnalysisResult) {

        currentState = currentState.copy(
            framesProcessed = currentState.framesProcessed + 1,
            lastFrameWidth = result.width,
            lastFrameHeight = result.height,
            averageBrightness = result.averageBrightness,
            message = if (result.frameValid) {
                "FRAME ANALYSIS OK"
            } else {
                "INVALID FRAME"
            }
        )
    }
}
