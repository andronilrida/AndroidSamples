package com.andronil.newsdev.domain.util

interface AnalyticsTracker {
    fun logError(throwable: Throwable, message: String? = null)
    fun logEvent(name: String, params: Map<String, Any>? = null)
}

class TimberAnalyticsTracker : AnalyticsTracker {
    override fun logError(throwable: Throwable, message: String?) {
        // Here you would integrate with Firebase Crashlytics or similar
        // For now, we'll just use a placeholder
        println("Logging Error: $message, ${throwable.localizedMessage}")
    }

    override fun logEvent(name: String, params: Map<String, Any>?) {
        // Here you would integrate with Firebase Analytics or similar
        println("Logging Event: $name, $params")
    }
}
