package com.example.nophish

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class ChromeUrlAccessibilityService : AccessibilityService() {
    private var lastNotifiedUrl = ""

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.packageName?.toString() != CHROME_PACKAGE_NAME) return

        val url = rootInActiveWindow?.findChromeUrl().orEmpty()
        val alert = findPhishingAlert(url) ?: return
        val normalizedUrl = normalizeDetectedUrl(url)

        if (normalizedUrl != lastNotifiedUrl) {
            lastNotifiedUrl = normalizedUrl
            showPhishingNotification(alert)
        }
    }

    override fun onInterrupt() = Unit

    private fun AccessibilityNodeInfo.findChromeUrl(): String? {
        findAccessibilityNodeInfosByViewId(CHROME_URL_BAR_ID)
            .firstOrNull()
            ?.text
            ?.toString()
            ?.takeIf { it.looksLikeUrl() }
            ?.let { return it }

        return findFirstUrlText()
    }

    private fun AccessibilityNodeInfo.findFirstUrlText(): String? {
        text?.toString()?.takeIf { it.looksLikeUrl() }?.let { return it }

        for (index in 0 until childCount) {
            val child = getChild(index) ?: continue
            child.findFirstUrlText()?.let { return it }
        }

        return null
    }

    private fun String.looksLikeUrl(): Boolean {
        val value = trim().lowercase()
        return value.startsWith("http://") ||
            value.startsWith("https://") ||
            value.contains(".")
    }

    private companion object {
        const val CHROME_PACKAGE_NAME = "com.android.chrome"
        const val CHROME_URL_BAR_ID = "com.android.chrome:id/url_bar"
    }
}
