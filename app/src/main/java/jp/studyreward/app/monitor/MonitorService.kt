package jp.studyreward.app.monitor

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import jp.studyreward.app.MainActivity
import jp.studyreward.app.R
import jp.studyreward.app.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * フォアグラウンドアプリを監視し、制限対象アプリの使用時間を
 * 「残りスマホ使用可能時間」から1秒ごとに消費する。
 * 残り0秒で全画面ロックオーバーレイを表示する。
 */
class MonitorService : Service() {

    private val scope = CoroutineScope(Dispatchers.Default + Job())
    private lateinit var settings: SettingsRepository
    private var monitorJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        settings = SettingsRepository(applicationContext)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, buildNotification())
        startMonitoring()
        return START_STICKY
    }

    private fun startMonitoring() {
        monitorJob?.cancel()
        monitorJob = scope.launch {
            while (isActive) {
                tick()
                delay(1000L)
            }
        }
    }

    private suspend fun tick() {
        if (!settings.monitorEnabled.first()) {
            if (OverlayController.isShowing()) OverlayController.hide()
            return
        }
        val blocked = settings.blockedApps.first()
        if (blocked.isEmpty()) {
            if (OverlayController.isShowing()) OverlayController.hide()
            return
        }

        val foreground = currentForegroundPackage()
        val isBlockedApp = foreground != null &&
            foreground != packageName &&
            blocked.contains(foreground)

        if (isBlockedApp) {
            val (remaining, dailyCapped) = settings.consumeBlockedAppSecond()
            if (dailyCapped || remaining <= 0) {
                OverlayController.show(applicationContext)
            }
        } else {
            // 制限対象アプリ以外（自アプリ含む）が前面ならオーバーレイを閉じる
            if (OverlayController.isShowing() && foreground == packageName) {
                OverlayController.hide()
            } else if (OverlayController.isShowing() && foreground != null && !blocked.contains(foreground)) {
                OverlayController.hide()
            }
        }
    }

    private fun currentForegroundPackage(): String? {
        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val end = System.currentTimeMillis()
        val events = usm.queryEvents(end - 5000, end)
        val event = UsageEvents.Event()
        var lastPackage: String? = null
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND ||
                event.eventType == UsageEvents.Event.ACTIVITY_RESUMED
            ) {
                lastPackage = event.packageName
            }
        }
        return lastPackage
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "スマホ使用時間モニター", NotificationManager.IMPORTANCE_LOW
            ).apply { description = "制限アプリの使用時間を監視しています" }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pending = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("StudyReward")
            .setContentText("制限アプリの使用時間を監視中")
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentIntent(pending)
            .setOngoing(true)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        monitorJob?.cancel()
        OverlayController.hide()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "monitor_channel"
        const val NOTIFICATION_ID = 1

        fun start(context: Context) {
            val intent = Intent(context, MonitorService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, MonitorService::class.java))
        }
    }
}
