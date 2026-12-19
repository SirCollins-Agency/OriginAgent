package com.origin.agent.floating

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.TextView
import kotlin.math.abs

/**
 * Optional system-overlay bubble (Android). Only runs when user explicitly grants overlay permission.
 * Respects user sovereignty: movable, dismissible, no background data collection.
 * Fallback: in-app overlay works without this permission.
 */
class OriginOverlayService : Service() {
    private var wm: WindowManager? = null
    private var bubble: View? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return }
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val size = dp(60)
        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE
        val params = WindowManager.LayoutParams(
            size, size, layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 24; y = 400
        }

        val container = FrameLayout(this).apply {
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(Color.parseColor("#101812"), Color.parseColor("#7FA98B"))).apply {
                shape = GradientDrawable.OVAL
                setStroke(dp(1), Color.parseColor("#66B9F26D"))
            }
            elevation = dp(8).toFloat()
            contentDescription = "Origin bubble"
        }
        val dot = TextView(this).apply {
            text = "◈"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            gravity = Gravity.CENTER
        }
        container.addView(dot, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        container.setOnClickListener {
            val launch = packageManager.getLaunchIntentForPackage(packageName)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            if (launch != null) startActivity(launch)
        }
        var lastX = 0; var lastY = 0; var touchX = 0f; var touchY = 0f; var moved = false
        container.setOnTouchListener { v, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { lastX = params.x; lastY = params.y; touchX = e.rawX; touchY = e.rawY; moved = false; false }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (e.rawX - touchX).toInt(); val dy = (e.rawY - touchY).toInt()
                    if (abs(dx) > 8 || abs(dy) > 8) moved = true
                    params.x = lastX + dx; params.y = lastY + dy
                    wm?.updateViewLayout(v, params); true
                }
                MotionEvent.ACTION_UP -> { if (moved) { snap(params, v); true } else false }
                else -> false
            }
        }
        bubble = container
        wm?.addView(container, params)
    }

    private fun snap(params: WindowManager.LayoutParams, v: View) {
        val dm = resources.displayMetrics
        val mid = dm.widthPixels / 2
        params.x = if (params.x < mid) 16 else dm.widthPixels - v.width - 16
        wm?.updateViewLayout(v, params)
    }

    override fun onDestroy() {
        try { if (bubble != null) wm?.removeView(bubble) } catch (_: Throwable) {}
        bubble = null
        super.onDestroy()
    }

    private fun dp(v: Int): Int = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics).toInt()
}
