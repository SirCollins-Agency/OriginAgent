package io.originlabs.originagent.core

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import io.originlabs.originagent.MainActivity
import io.originlabs.originagent.R
import java.util.concurrent.TimeUnit

/**
 * Background automation execution.
 *
 * Automation is not a screen-only promise. Each enabled automation is handed to
 * WorkManager as unique periodic work, survives process death and device
 * reboot, and writes a real brief into the Library whenever it runs. The work
 * is deterministic and local: a background job never invents an external action
 * and never uploads context. If notifications are not permitted, the run still
 * happens and the result still appears in the Library.
 */

data class AutomationRun(
    val automationId: String,
    val title: String,
    val body: String,
    val at: Long,
)

object AutomationRunner {

    /**
     * Pure composition of one automation run. Kept separate from storage so the
     * exact text can be tested without Android or a database.
     */
    fun compose(
        automation: Automation,
        memories: List<Memory>,
        spaces: List<Space>,
        items: List<LibraryItem>,
        automations: List<Automation>,
        now: Long = System.currentTimeMillis(),
    ): AutomationRun {
        val prompt = automation.prompt.trim().ifBlank { automation.name }
        val digest = BriefComposer.digest(memories, prompt, spaces)
        val brief = BriefComposer.brief(memories, spaces, items, automations, now)
        val body = buildString {
            appendLine("Automation · ${automation.name}")
            appendLine("Cadence · ${automation.cadence.label}")
            appendLine("Run · ${automation.runs + 1}")
            appendLine()
            if (automation.prompt.isNotBlank()) {
                appendLine("Instruction")
                appendLine(automation.prompt.trim())
                appendLine()
            }
            appendLine("Result")
            appendLine(digest)
            appendLine()
            appendLine("Context")
            appendLine(brief)
        }.trim()
        return AutomationRun(
            automationId = automation.id,
            title = "${automation.name} · ${java.time.LocalDate.now()}",
            body = body,
            at = now,
        )
    }

    /**
     * Compose and persist a run as the automation's Library brief. Each
     * automation keeps one up-to-date brief so repeated runs cannot grow the
     * Library without bound; the run count and timestamps remain on the
     * automation itself.
     */
    fun execute(context: Context, automation: Automation, now: Long = System.currentTimeMillis()): AutomationRun {
        val store = OriginStore(context)
        val workspace = WorkspaceRepository(context)
        val autonomy = AutonomyRepository(context)
        val run = compose(
            automation = automation,
            memories = store.loadMemories(),
            spaces = store.loadSpaces(),
            items = workspace.items(),
            automations = autonomy.automations(),
            now = now,
        )
        val existing = workspace.items().firstOrNull { it.source == "automation://${automation.id}" }
        val item = LibraryItem(
            id = existing?.id ?: java.util.UUID.randomUUID().toString(),
            title = run.title,
            body = run.body,
            kind = LibraryKind.BRIEF,
            at = run.at,
            spaceId = existing?.spaceId,
            folderId = existing?.folderId,
            source = "automation://${automation.id}",
            pinned = existing?.pinned ?: false,
        )
        workspace.saveItems(workspace.items().filterNot { it.id == item.id } + item)
        return run
    }
}

object AutomationScheduler {

    const val KEY_AUTOMATION_ID = "automation_id"
    const val KEY_MANUAL = "manual_run"
    private const val PREFIX = "origin-automation-"
    private const val TAG = "origin-automation"

    fun sync(context: Context, automations: List<Automation>) {
        val manager = WorkManager.getInstance(context)
        automations.forEach { automation ->
            val unique = "$PREFIX${automation.id}"
            if (!automation.enabled || automation.cadence == Cadence.ON_OPEN) {
                manager.cancelUniqueWork(unique)
            } else {
                val request = PeriodicWorkRequestBuilder<AutomationWorker>(
                    automation.cadence.intervalMs,
                    TimeUnit.MILLISECONDS,
                )
                    .setInputData(workDataOf(KEY_AUTOMATION_ID to automation.id))
                    .setConstraints(Constraints.NONE)
                    .addTag(TAG)
                    .build()
                manager.enqueueUniquePeriodicWork(
                    unique,
                    ExistingPeriodicWorkPolicy.UPDATE,
                    request,
                )
            }
        }
    }

    fun syncAll(context: Context) = sync(context, AutonomyRepository(context).automations())

    /** Cancel scheduled work for an automation that was deleted. */
    fun cancel(context: Context, automationId: String) {
        WorkManager.getInstance(context).cancelUniqueWork("$PREFIX$automationId")
    }

    fun runNow(context: Context, automationId: String) {
        val request = OneTimeWorkRequestBuilder<AutomationWorker>()
            .setInputData(
                workDataOf(
                    KEY_AUTOMATION_ID to automationId,
                    KEY_MANUAL to true,
                ),
            )
            .addTag(TAG)
            .build()
        WorkManager.getInstance(context).enqueue(request)
    }
}

class AutomationWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val id = inputData.getString(AutomationScheduler.KEY_AUTOMATION_ID) ?: return Result.failure()
        val manual = inputData.getBoolean(AutomationScheduler.KEY_MANUAL, false)
        val repository = AutonomyRepository(applicationContext)
        val automation = repository.automations().firstOrNull { it.id == id }
            ?: return Result.success()
        // A scheduled run respects the pause switch; an explicit Run now does not.
        if (!automation.enabled && !manual) return Result.success()
        return runCatching {
            val run = AutomationRunner.execute(applicationContext, automation)
            repository.saveAutomations(
                repository.automations().map {
                    if (it.id == automation.id) it.afterRun(run.at) else it
                },
            )
            AutomationNotifications.show(applicationContext, run)
            Result.success()
        }.getOrElse { Result.retry() }
    }
}

object AutomationNotifications {

    private const val CHANNEL_ID = "origin_automation"
    private const val NOTIFICATION_ID = 4100

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                "Background automations",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Results from automations that ran on this device."
            },
        )
    }

    fun show(context: Context, run: AutomationRun) {
        ensureChannel(context)
        val open = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_origin)
            .setContentTitle(run.title)
            .setContentText("Saved to the Library. Tap to open Origin.")
            .setStyle(NotificationCompat.BigTextStyle().bigText(run.body.take(600)))
            .setContentIntent(open)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Notification permission may be denied; the Library brief is the record.
        }
    }
}
