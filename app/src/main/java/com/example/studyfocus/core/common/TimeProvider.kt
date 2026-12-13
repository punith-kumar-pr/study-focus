package com.example.studyfocus.core.common

import android.os.SystemClock
import javax.inject.Inject
import javax.inject.Singleton

interface TimeProvider {
    fun elapsedRealtime(): Long
    fun currentTimeMillis(): Long
}

@Singleton
class DefaultTimeProvider @Inject constructor() : TimeProvider {
    override fun elapsedRealtime(): Long = SystemClock.elapsedRealtime()
    override fun currentTimeMillis(): Long = System.currentTimeMillis()
}
