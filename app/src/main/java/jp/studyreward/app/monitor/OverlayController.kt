package jp.studyreward.app.monitor

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import jp.studyreward.app.MainActivity

/** 制限時間切れ時に全画面で表示するロックオーバーレイ */
object OverlayController {

    private var overlayView: View? = null

    fun isShowing(): Boolean = overlayView != null

    fun show(context: Context) {
        val appContext = context.applicationContext
        if (overlayView != null) return
        if (!Permissions.hasOverlay(appContext)) return

        val wm = appContext.getSystemService(Context.WINDOW_SERVICE) as WindowManager

        val root = LinearLayout(appContext).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
            setBackgroundColor(Color.rgb(38, 50, 90))
        }

        val emoji = TextView(appContext).apply {
            text = "時間切れ！"
            textSize = 34f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }
        val message = TextView(appContext).apply {
            text = "使用可能時間がなくなりました。\nアプリに戻って勉強して\n時間を増やしましょう！"
            textSize = 18f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 48)
        }
        val button = Button(appContext).apply {
            text = "勉強アプリに戻る"
            textSize = 18f
            setOnClickListener {
                val intent = Intent(appContext, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                }
                appContext.startActivity(intent)
                hide()
            }
        }

        root.addView(emoji)
        root.addView(message)
        root.addView(button)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )

        wm.addView(root, params)
        overlayView = root
    }

    fun hide() {
        val view = overlayView ?: return
        try {
            val wm = view.context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            wm.removeView(view)
        } catch (_: Exception) {
        }
        overlayView = null
    }
}
