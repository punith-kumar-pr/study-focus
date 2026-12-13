package com.example.studyfocus.platform.usage

interface DistractionManager {
    fun startMonitoring(sessionId: Long)
    fun stopMonitoring()
}
