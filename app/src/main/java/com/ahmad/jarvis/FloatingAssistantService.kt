package com.ahmad.jarvis

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.os.Build
import android.os.IBinder
import android.content.Context
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.ahmad.jarvis.core.overlay.FloatingOrbPosition

/** User-started floating launcher and microphone foreground-service host. */
class FloatingAssistantService : Service() {
    private lateinit var windowManager: WindowManager
    private var orbView: FrameLayout? = null
    private var panelView: LinearLayout? = null
    private var expanded = false
    private var microphoneActive = false
    private lateinit var orbParams: WindowManager.LayoutParams
    private lateinit var panelParams: WindowManager.LayoutParams

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification(false))
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        if (Settings.canDrawOverlays(this)) attachOverlay()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> { removeOverlay(); stopSelf(); return START_NOT_STICKY }
            ACTION_OPEN -> { openMainActivity(); return START_NOT_STICKY }
            ACTION_VOICE_ACTIVE -> {
                microphoneActive = true
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(NOTIFICATION_ID, buildNotification(true), android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE)
                } else {
                    startForeground(NOTIFICATION_ID, buildNotification(true))
                }
                return START_STICKY
            }
            ACTION_VOICE_STOP -> {
                microphoneActive = false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(NOTIFICATION_ID, buildNotification(false), 0)
                } else {
                    startForeground(NOTIFICATION_ID, buildNotification(false))
                }
                return START_STICKY
            }
        }
        return START_STICKY
    }

    private fun attachOverlay() {
        if (orbView != null) return
        val root = FrameLayout(this).apply {
            background = circle(Color.rgb(17, 33, 42), Color.rgb(82, 178, 191), dp(2))
            elevation = dp(8).toFloat()
        }
        val label = TextView(this).apply {
            text = "J"
            textSize = 23f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            gravity = Gravity.CENTER
        }
        root.addView(label, FrameLayout.LayoutParams(-1, -1))
        orbParams = WindowManager.LayoutParams(
            dp(58), dp(58), WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.END
            x = floatingPrefs().getInt(KEY_ORB_X, dp(18)); y = floatingPrefs().getInt(KEY_ORB_Y, dp(110))
        }
        clampOrbPosition()
        root.setOnClickListener { togglePanel() }
        installDrag(root)
        windowManager.addView(root, orbParams)
        orbView = root
        createPanel()
    }

    private fun createPanel() {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = rounded(Color.rgb(15, 23, 31), dp(20), Color.rgb(48, 69, 82))
            elevation = dp(12).toFloat()
        }
        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val heading = TextView(this).apply {
            text = "JARVIS  /  FLOATING"
            textSize = 13f
            setTextColor(Color.rgb(210, 230, 235))
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        top.addView(heading, LinearLayout.LayoutParams(0, -2, 1f))
        val close = textButton("×", Color.rgb(155, 175, 188)).apply {
            setOnClickListener { togglePanel(false) }
        }
        top.addView(close, LinearLayout.LayoutParams(dp(40), dp(38)))
        panel.addView(top)
        val sub = TextView(this).apply {
            text = "Floating shortcut • background microphone is off"
            textSize = 11f
            setTextColor(Color.rgb(138, 158, 173))
            setPadding(0, dp(4), 0, dp(10))
        }
        panel.addView(sub)
        val launch = textButton("OPEN JARVIS", Color.rgb(78, 177, 190)).apply {
            setTextColor(Color.rgb(9, 20, 25))
            setOnClickListener { openMainActivity() }
        }
        panel.addView(launch, LinearLayout.LayoutParams(-1, dp(46)))
        val dock = textButton("DOCK TO NEAREST EDGE", Color.rgb(32, 46, 57)).apply {
            setTextColor(Color.rgb(205, 220, 228))
            setOnClickListener { dockOrbToNearestEdge(); togglePanel(false) }
        }
        panel.addView(dock, LinearLayout.LayoutParams(-1, dp(40)).apply { topMargin = dp(8) })
        val hide = textButton("HIDE FLOATING BUBBLE", Color.rgb(40, 54, 65)).apply {
            setTextColor(Color.rgb(220, 230, 235))
            setOnClickListener { togglePanel(false); stopSelf() }
        }
        val hideParams = LinearLayout.LayoutParams(-1, dp(42)).apply { topMargin = dp(8) }
        panel.addView(hide, hideParams)
        val panelWidth = minOf(dp(270), (resources.displayMetrics.widthPixels - dp(24)).coerceAtLeast(dp(220)))
        panelParams = WindowManager.LayoutParams(
            panelWidth, -2, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.END
            x = dp(12); y = dp(178)
        }
        panelView = panel
    }

    private fun togglePanel(show: Boolean = !expanded) {
        val orb = orbView ?: return
        val panel = panelView ?: return
        expanded = show
        if (show) {
            orb.visibility = View.VISIBLE
            if (panel.parent == null) windowManager.addView(panel, panelParams)
        } else if (panel.parent != null) windowManager.removeView(panel)
    }

    private fun installDrag(view: View) {
        var downX = 0f; var downY = 0f; var startX = 0; var startY = 0
        var moved = false
        view.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX; downY = event.rawY
                    startX = orbParams.x; startY = orbParams.y
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - downX).toInt()
                    val dy = (event.rawY - downY).toInt()
                    if (kotlin.math.abs(dx) > dp(5) || kotlin.math.abs(dy) > dp(5)) moved = true
                    if (moved) {
                        orbParams.x = startX - dx
                        orbParams.y = startY - dy
                        clampOrbPosition()
                        try { windowManager.updateViewLayout(v, orbParams) } catch (_: Exception) {}
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (moved) saveOrbPosition() else togglePanel()
                    true
                }
                else -> true
            }
        }
    }

    /** Keep the overlay reachable after drags and display-size changes. */
    private fun clampOrbPosition() {
        val metrics = resources.displayMetrics
        orbParams.x = FloatingOrbPosition.clampX(orbParams.x, metrics.widthPixels, orbParams.width)
        orbParams.y = FloatingOrbPosition.clampY(orbParams.y, metrics.heightPixels, orbParams.height)
    }

    private fun dockOrbToNearestEdge() {
        val metrics = resources.displayMetrics
        orbParams.x = FloatingOrbPosition.nearestEdgeX(orbParams.x, metrics.widthPixels, orbParams.width)
        clampOrbPosition()
        saveOrbPosition()
        try { orbView?.let { windowManager.updateViewLayout(it, orbParams) } } catch (_: Exception) {}
    }

    private fun floatingPrefs() = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun saveOrbPosition() {
        floatingPrefs().edit().putInt(KEY_ORB_X, orbParams.x).putInt(KEY_ORB_Y, orbParams.y).apply()
    }

    private fun openMainActivity() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        startActivity(intent)
    }

    private fun removeOverlay() {
        panelView?.let { if (it.parent != null) try { windowManager.removeView(it) } catch (_: Exception) {} }
        orbView?.let { if (it.parent != null) try { windowManager.removeView(it) } catch (_: Exception) {} }
        panelView = null
        orbView = null
    }

    private fun textButton(label: String, backgroundColor: Int): Button = Button(this).apply {
        text = label
        isAllCaps = false
        textSize = 12f
        setTextColor(Color.WHITE)
        setBackground(rounded(backgroundColor, dp(12), null))
        minimumHeight = dp(38)
        stateListAnimator = null
    }

    private fun circle(fill: Int, stroke: Int, strokeWidth: Int) = rounded(fill, 999, stroke).apply {
        shape = android.graphics.drawable.GradientDrawable.OVAL
        setStroke(strokeWidth, stroke)
    }

    private fun rounded(fill: Int, radius: Int, stroke: Int?) = android.graphics.drawable.GradientDrawable().apply {
        setColor(fill)
        cornerRadius = radius.toFloat()
        stroke?.let { setStroke(dp(1), it) }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "JARVIS floating assistant", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(microphoneActive: Boolean): Notification {
        val openIntent = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val stopIntent = PendingIntent.getBroadcast(this, 2, Intent(ACTION_STOP_VOICE_REQUEST).setPackage(packageName), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) Notification.Builder(this, CHANNEL_ID) else Notification.Builder(this)
        return builder.setContentTitle("JARVIS assistant")
            .setContentText(if (microphoneActive) "Voice listening is active. Tap Stop to end." else "Floating shortcut is active. Voice listening is off.")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentIntent(openIntent)
            .setOngoing(true)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop voice", stopIntent)
            .build()
    }

    override fun onDestroy() {
        removeOverlay()
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_STOP = "com.ahmad.jarvis.FLOAT_STOP"
        const val ACTION_OPEN = "com.ahmad.jarvis.FLOAT_OPEN"
        const val ACTION_STOP_VOICE_REQUEST = "com.ahmad.jarvis.VOICE_STOP_REQUEST"
        private const val CHANNEL_ID = "jarvis_floating"
        private const val PREFS_NAME = "jarvis_floating_position"
        private const val KEY_ORB_X = "orb_x"
        private const val KEY_ORB_Y = "orb_y"
        private const val NOTIFICATION_ID = 8201
    }
}
