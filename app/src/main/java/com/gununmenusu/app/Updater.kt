package com.gununmenusu.app

import android.app.Activity
import android.app.AlertDialog
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** GitHub'daki en son sürümü kontrol eder. Kişisel veri göndermez, yalnızca herkese açık sürüm bilgisini okur. */
object Updater {
    const val REPO = "emirgurgen45060645-ui/gununmenusu"
    const val API = "https://api.github.com/repos/$REPO/releases/latest"
    const val RELEASE_PAGE = "https://github.com/$REPO/releases/latest"
    const val REPO_URL = "https://github.com/$REPO"
    const val ISSUES_URL = "https://github.com/$REPO/issues"
    const val SITE = "https://emirgurgen45060645-ui.github.io/gununmenusu/"

    private const val JOB_ID = 4711
    private const val DAY_MS = 24L * 60 * 60 * 1000

    class Info(val version: String, val notes: String, val url: String)

    fun currentVersion(ctx: Context): String = try {
        ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName ?: "0"
    } catch (e: Exception) {
        "0"
    }

    private fun nums(s: String): List<Int> =
        s.trim().removePrefix("v").removePrefix("V").split(".").map { part ->
            part.filter { it.isDigit() }.toIntOrNull() ?: 0
        }

    /** [remote] sürümü [local] sürümünden yeni mi? (1.10 > 1.9 olacak şekilde sayısal karşılaştırır) */
    fun isNewer(remote: String, local: String): Boolean {
        val a = nums(remote)
        val b = nums(local)
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }

    /** Ağdan en son sürüm bilgisini okur. Arka plan iş parçacığında çağrılmalıdır. */
    private fun fetch(): Info? {
        var conn: HttpURLConnection? = null
        try {
            conn = URL(API).openConnection() as HttpURLConnection
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            conn.setRequestProperty("Accept", "application/vnd.github+json")
            conn.setRequestProperty("User-Agent", "GununMenusu-Android")
            if (conn.responseCode != 200) return null
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            val o = JSONObject(text)
            return Info(
                o.getString("tag_name").removePrefix("v"),
                o.optString("body", ""),
                o.optString("html_url", RELEASE_PAGE)
            )
        } catch (e: Exception) {
            return null
        } finally {
            conn?.disconnect()
        }
    }

    /** Sürümü sorgular ve sonucu kaydeder. Sorgu başarılıysa true döner. Arka plan iş parçacığında çağrılmalıdır. */
    fun refresh(ctx: Context): Boolean {
        val info = fetch() ?: return false
        Prefs.setLastCheck(ctx, System.currentTimeMillis())
        if (isNewer(info.version, currentVersion(ctx))) {
            Prefs.setUpdate(ctx, info.version, info.notes, info.url)
        } else {
            Prefs.clearUpdate(ctx)
        }
        return true
    }

    /** Yeni sürüm varsa numarasını, yoksa null döner (kayıtlı bilgiye bakar, ağa çıkmaz). */
    fun available(ctx: Context): String? {
        val v = Prefs.updateVersion(ctx)
        return if (v.isNotEmpty() && isNewer(v, currentVersion(ctx))) v else null
    }

    fun downloadUrl(ctx: Context): String = Prefs.updateUrl(ctx).ifEmpty { RELEASE_PAGE }

    /** Arka plandaki kontrolden sonra, aynı sürüm için yalnızca bir kere bildirim gönderir (yenilikler yazılmaz). */
    fun notifyIfNeeded(ctx: Context) {
        val v = available(ctx) ?: return
        if (Prefs.notifiedVersion(ctx) == v) return
        Prefs.setNotifiedVersion(ctx, v)
        val lc = LocaleHelper.wrap(ctx)
        Notifier.show(ctx, 60000, lc.getString(R.string.upd_notif_title), lc.getString(R.string.upd_notif_text, v))
    }

    /** Günde bir kez, yalnızca internet varken ve pil çok düşük değilken çalışan kontrol işi. */
    fun schedule(ctx: Context) {
        val js = ctx.getSystemService(JobScheduler::class.java) ?: return
        if (js.allPendingJobs.any { it.id == JOB_ID }) return
        val job = JobInfo.Builder(JOB_ID, ComponentName(ctx, UpdateJobService::class.java))
            .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
            .setRequiresBatteryNotLow(true)
            .setPeriodic(DAY_MS)
            .setPersisted(true)
            .build()
        js.schedule(job)
    }

    /** GitHub sürüm notundan işaretleri temizler ve kısaltır. */
    fun cleanNotes(raw: String): String {
        val sb = StringBuilder()
        for (line in raw.replace("\r", "").lines()) {
            var l = line.trim()
            if (l.isEmpty()) continue
            l = l.trimStart('#', ' ')
            if (l.startsWith("- ") || l.startsWith("* ")) l = "\u2022 " + l.substring(2)
            l = l.replace("**", "").replace("`", "")
            if (l.isEmpty()) continue
            sb.append(l).append('\n')
        }
        var s = sb.toString().trim()
        if (s.length > 700) s = s.substring(0, 700).trimEnd() + "\u2026"
        return s
    }

    /** "Yeni güncelleme var" penceresi: sürüm numarası ve kısaca yenilikler, İndir düğmesi GitHub sayfasını açar. */
    fun showDialog(act: Activity) {
        val v = Prefs.updateVersion(act)
        val notes = cleanNotes(Prefs.updateNotes(act))
        val url = downloadUrl(act)
        val body = act.getString(
            R.string.upd_msg, v,
            if (notes.isEmpty()) act.getString(R.string.upd_no_notes) else notes
        )
        AlertDialog.Builder(act, dialogTheme())
            .setTitle(R.string.upd_title)
            .setMessage(body)
            .setPositiveButton(R.string.upd_download) { _, _ -> act.openUrl(url) }
            .setNegativeButton(R.string.upd_later, null)
            .show()
    }
}

class UpdateJobService : JobService() {
    override fun onStartJob(params: JobParameters): Boolean {
        Thread {
            try {
                if (Updater.refresh(applicationContext)) Updater.notifyIfNeeded(applicationContext)
            } catch (e: Exception) {
            } finally {
                jobFinished(params, false)
            }
        }.start()
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean = true
}
