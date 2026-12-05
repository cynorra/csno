package com.cynorra.luxurycasino.core.notify

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.cynorra.luxurycasino.MainActivity
import com.cynorra.luxurycasino.R
import com.cynorra.luxurycasino.core.fortune.FortuneWheelRepository
import com.cynorra.luxurycasino.core.i18n.L10n
import com.cynorra.luxurycasino.core.settings.SettingsRepository
import com.cynorra.luxurycasino.core.streak.DailyStreakRepository
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

/** Günde en fazla bir kez: "Çark hazır" veya "Streak ödülün bekliyor" hatırlatması. */
class ReminderWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        val ctx = applicationContext
        L10n.init(ctx)
        if (!SettingsRepository(ctx).notificationsEnabledFlow.first()) return Result.success()
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return Result.success()

        val prefs = ctx.getSharedPreferences("reminders", Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        if (now - prefs.getLong("last_notified", 0L) < 20 * 60 * 60 * 1000L) return Result.success()

        val wheelReady = now - FortuneWheelRepository(ctx).lastSpinTimestampFlow.first() >= FortuneWheelRepository.COOLDOWN_MILLIS
        val streakReady = DailyStreakRepository(ctx).streakStateFlow.first().canClaimToday

        val (title, body) = when {
            wheelReady -> L10n.str(R.string.notif_wheel_title) to L10n.str(R.string.notif_wheel_body)
            streakReady -> L10n.str(R.string.notif_streak_title) to L10n.str(R.string.notif_streak_body)
            else -> return Result.success()
        }
        show(ctx, title, body)
        prefs.edit().putLong("last_notified", now).apply()
        return Result.success()
    }

    private fun show(ctx: Context, title: String, body: String) {
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL, L10n.str(R.string.notif_channel_name), NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
        val open = PendingIntent.getActivity(
            ctx, 0, Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = NotificationCompat.Builder(ctx, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_casino)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        nm.notify(1001, n)
    }

    companion object {
        private const val CHANNEL = "reminders"
        private const val WORK_NAME = "casino_reminders"

        fun schedule(ctx: Context) {
            val req = PeriodicWorkRequestBuilder<ReminderWorker>(6, TimeUnit.HOURS).build()
            WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, req)
        }

        fun cancel(ctx: Context) {
            WorkManager.getInstance(ctx).cancelUniqueWork(WORK_NAME)
        }
    }
}
