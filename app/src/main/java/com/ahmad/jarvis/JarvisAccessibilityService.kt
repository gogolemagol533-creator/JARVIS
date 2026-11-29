package com.ahmad.jarvis

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.graphics.Path
import android.os.Bundle
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityEvent
import com.ahmad.jarvis.core.accessibility.ScreenElement
import com.ahmad.jarvis.core.accessibility.ScreenElementMatcher
import com.ahmad.jarvis.core.accessibility.ScreenGestureValidator
import com.ahmad.jarvis.core.device.AppMatchResult
import com.ahmad.jarvis.core.device.InstalledAppEntry
import com.ahmad.jarvis.core.device.InstalledAppMatcher

class JarvisAccessibilityService : AccessibilityService() {
    companion object {
        @Volatile var instance: JarvisAccessibilityService? = null
        private const val MAX_NODES = 350
        private const val MAX_OUTPUT = 12000
    }
    override fun onServiceConnected() { instance = this }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
    override fun onDestroy() { if (this === instance) instance = null; super.onDestroy() }

    private fun collectNodes(): List<AccessibilityNodeInfo> {
        val root = rootInActiveWindow ?: return emptyList()
        val out = mutableListOf<AccessibilityNodeInfo>()
        fun walk(node: AccessibilityNodeInfo?, depth: Int) {
            if (node == null || depth > 30 || out.size >= MAX_NODES) return
            out.add(node)
            for (i in 0 until node.childCount) walk(node.getChild(i), depth + 1)
        }
        walk(root, 0)
        return out
    }
    private fun element(node: AccessibilityNodeInfo, index: Int) = ScreenElement(
        index, node.text?.toString()?.trim().orEmpty(),
        node.contentDescription?.toString()?.trim().orEmpty(),
        node.className?.toString().orEmpty(), node.isClickable, node.isEditable, node.isScrollable
    )

    fun inspectScreen(): String {
        val nodes = collectNodes()
        if (nodes.isEmpty()) return "No active window or accessibility content unavailable."
        return nodes.mapIndexedNotNull { i, node ->
            val e = element(node, i)
            if (e.label.isBlank() && !e.clickable && !e.editable && !e.scrollable) null
            else "#${e.index} [${e.className.substringAfterLast('.')}] ${e.label.take(140)} (clickable=${e.clickable}, editable=${e.editable}, scrollable=${e.scrollable})"
        }.joinToString("\n").take(MAX_OUTPUT)
    }

    fun tapByLabel(query: String): String {
        val nodes = collectNodes()
        val elements = nodes.mapIndexed { index, node -> element(node, index) }
        val match = ScreenElementMatcher.resolve(elements, query)
        if (match == null) return if (ScreenElementMatcher.ambiguityCount(elements, query) > 1)
            "Ambiguous label '$query'. Inspect and use a more specific label."
        else "No accessible element matched '$query'."
        var node = nodes.getOrNull(match.index)
        repeat(5) {
            val current = node
            if (current != null && current.isClickable) {
                val success = current.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                return if (success) "Click dispatched to '${match.label}'. Re-inspect to confirm the resulting screen."
                else "Android rejected the click on '${match.label}'."
            }
            node = node?.parent
        }
        return "Matched '${match.label}', but no clickable node or ancestor was found."
    }

    fun typeText(text: String): Boolean {
        val node = rootInActiveWindow?.findFocus(AccessibilityNodeInfo.FOCUS_INPUT) ?: return false
        if (!node.isEditable) return false
        val args = Bundle().apply { putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text) }
        return node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
    }
    fun tap(x: Float, y: Float): Boolean {
        val metrics = resources.displayMetrics
        if (!ScreenGestureValidator.isPointInside(x, y, metrics.widthPixels, metrics.heightPixels)) return false
        val p = Path().apply { moveTo(x, y) }
        val g = GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(p, 0, 100)).build()
        return dispatchGesture(g, null, null)
    }
    fun swipe(x1: Float, y1: Float, x2: Float, y2: Float, duration: Long = 400): Boolean {
        val metrics = resources.displayMetrics
        if (!ScreenGestureValidator.isSwipeInside(x1, y1, x2, y2, metrics.widthPixels, metrics.heightPixels)) return false
        val p = Path().apply { moveTo(x1, y1); lineTo(x2, y2) }
        val g = GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(p, 0, ScreenGestureValidator.safeDuration(duration))).build()
        return dispatchGesture(g, null, null)
    }
    fun back() = performGlobalAction(GLOBAL_ACTION_BACK)
    fun home() = performGlobalAction(GLOBAL_ACTION_HOME)
    fun launchApp(appName: String): String {
        val installed = packageManager.getInstalledApplications(0)
            .mapNotNull { info ->
                val intent = packageManager.getLaunchIntentForPackage(info.packageName) ?: return@mapNotNull null
                InstalledAppEntry(packageManager.getApplicationLabel(info).toString(), info.packageName)
            }
        return when (val match = InstalledAppMatcher.resolve(appName, installed)) {
            is AppMatchResult.Found -> {
                val launch = packageManager.getLaunchIntentForPackage(match.app.packageName)
                    ?: return "App found but no launch intent."
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                try {
                    startActivity(launch)
                    "Launching ${match.app.name}."
                } catch (_: Exception) {
                    "Android could not launch ${match.app.name}."
                }
            }
            is AppMatchResult.Ambiguous -> "Multiple apps match '$appName': ${match.matches.take(8).joinToString { it.name }}. Use a more specific name."
            AppMatchResult.NotFound -> "Couldn't find installed app matching '$appName'."
        }
    }
}
