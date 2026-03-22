package com.biasense.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.biasense.app.MainActivity
import com.biasense.app.R
import dev.oneuiproject.oneui.R as OuiR
import com.biasense.app.data.ProfileStore
import com.biasense.app.system.SystemActions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

class OptimizationService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var loopJob: Job? = null
    private var paused = false
    private var foregroundActive = false
    private lateinit var profileStore: ProfileStore
    private var extraPackages: List<String> = emptyList()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        profileStore = ProfileStore(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PAUSE -> {
                if (!foregroundActive) {
                    stopSelf()
                    return START_NOT_STICKY
                }
                paused = true
                updateNotification()
            }
            ACTION_RESUME -> {
                if (!foregroundActive) {
                    stopSelf()
                    return START_NOT_STICKY
                }
                paused = false
                updateNotification()
            }
            ACTION_STOP -> {
                foregroundActive = false
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            else -> {
                paused = false
                foregroundActive = true
                extraPackages = intent?.getStringArrayListExtra(EXTRA_PACKAGES)?.toList().orEmpty()
                val notification = buildNotification()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(
                        NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                    )
                } else {
                    startForeground(NOTIFICATION_ID, notification)
                }
                startOptimizationLoop()
            }
        }
        return START_STICKY
    }

    private fun startOptimizationLoop() {
        loopJob?.cancel()
        loopJob = scope.launch {
            while (true) {
                if (!paused) {
                    val profile = profileStore.profile.first()
                    val intensity = profile.optimizationIntensity.coerceIn(0.05f, 1f)
                    val delayMs = (3500L / intensity).roundToLong().coerceIn(800L, 8000L)
                    val pkgs = (profile.optimizationPackages + extraPackages).distinct()
                        .filter { it != packageName }
                    for (pkg in pkgs) {
                        SystemActions.killBackgroundProcesses(this@OptimizationService, pkg)
                    }
                    delay(delayMs)
                } else {
                    delay(500L)
                }
            }
        }
    }

    private fun updateNotification() {
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID, buildNotification())
    }

    private fun buildNotification(): Notification {
        val open = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or pendingImmutable()
        )
        val pause = PendingIntent.getService(
            this,
            1,
            Intent(this, OptimizationService::class.java).apply { action = ACTION_PAUSE },
            PendingIntent.FLAG_UPDATE_CURRENT or pendingImmutable()
        )
        val resume = PendingIntent.getService(
            this,
            2,
            Intent(this, OptimizationService::class.java).apply { action = ACTION_RESUME },
            PendingIntent.FLAG_UPDATE_CURRENT or pendingImmutable()
        )
        val stop = PendingIntent.getService(
            this,
            3,
            Intent(this, OptimizationService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_UPDATE_CURRENT or pendingImmutable()
        )
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(OuiR.drawable.ic_oui_notification)
            .setContentTitle(getString(R.string.notif_opt_title))
            .setContentText(
                if (paused) getString(R.string.notif_opt_paused)
                else getString(R.string.notif_opt_running)
            )
            .setOngoing(true)
            .setContentIntent(open)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
        if (paused) {
            builder.addAction(0, getString(R.string.notif_resume), resume)
        } else {
            builder.addAction(0, getString(R.string.notif_pause), pause)
        }
        builder.addAction(0, getString(R.string.notif_stop), stop)
        return builder.build()
    }

    override fun onDestroy() {
        foregroundActive = false
        try {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } catch (_: Exception) {
            // ignore
        }
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).cancel(NOTIFICATION_ID)
        loopJob?.cancel()
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "bia_optimization"
        private const val NOTIFICATION_ID = 7101
        const val ACTION_PAUSE = "com.biasense.app.OPT_PAUSE"
        const val ACTION_RESUME = "com.biasense.app.OPT_RESUME"
        const val ACTION_STOP = "com.biasense.app.OPT_STOP"
        const val EXTRA_PACKAGES = "extra_packages"

        fun createNotificationChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(NotificationManager::class.java)
                val ch = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.channel_opt_name),
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = context.getString(R.string.channel_opt_desc)
                    setShowBadge(false)
                }
                nm.createNotificationChannel(ch)
            }
        }

        fun start(context: Context, extraPackages: List<String>) {
            val intent = Intent(context, OptimizationService::class.java).apply {
                putStringArrayListExtra(EXTRA_PACKAGES, ArrayList(extraPackages))
            }
            androidx.core.content.ContextCompat.startForegroundService(context, intent)
        }

        fun sendAction(context: Context, action: String) {
            val i = Intent(context, OptimizationService::class.java).apply { this.action = action }
            context.startService(i)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, OptimizationService::class.java))
        }
    }
}

private fun pendingImmutable(): Int {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        PendingIntent.FLAG_IMMUTABLE
    } else {
        0
    }
}
