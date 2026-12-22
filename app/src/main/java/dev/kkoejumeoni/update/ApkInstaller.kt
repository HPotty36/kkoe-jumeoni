package dev.kkoejumeoni.update

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.os.Build
import dev.kkoejumeoni.KkoeApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest

/** 받은 APK가 이 앱과 이름이 같고, 같은 키로 서명됐고, 더 새것인지 본다. 시스템도 설치할 때 서명을 다시 검사한다. */
@Suppress("DEPRECATION")
fun verifyUpdate(context: Context, apk: File) {
    val pm = context.packageManager
    val flag = if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES else PackageManager.GET_SIGNATURES
    val update = pm.getPackageArchiveInfo(apk.path, flag) ?: throw MismatchException("APK가 아니다")
    val current = pm.getPackageInfo(context.packageName, flag)
    if (update.packageName != current.packageName) throw MismatchException("다른 앱이다")
    if (code(update) <= code(current)) throw MismatchException("지금보다 새 버전이 아니다")
    val signers = signers(update)
    if (signers.isEmpty() || signers != signers(current)) throw MismatchException("서명한 키가 다르다")
}

@Suppress("DEPRECATION")
private fun code(info: PackageInfo): Long = if (Build.VERSION.SDK_INT >= 28) info.longVersionCode else info.versionCode.toLong()

@Suppress("DEPRECATION")
private fun signers(info: PackageInfo): Set<String> {
    val all = if (Build.VERSION.SDK_INT >= 28) info.signingInfo?.apkContentsSigners else info.signatures
    return all.orEmpty().map { MessageDigest.getInstance("SHA-256").digest(it.toByteArray()).joinToString("") { b -> "%02x".format(b) } }.toSet()
}

/** 시스템 설치 화면에 넘긴다. 설치할지는 그 화면에서 사용자가 정한다. */
suspend fun installApk(context: Context, apk: File) = withContext(Dispatchers.IO) {
    val installer = context.packageManager.packageInstaller
    val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
        setAppPackageName(context.packageName)
        setSize(apk.length())
    }
    val id = installer.createSession(params)
    try {
        installer.openSession(id).use { session ->
            session.openWrite("update.apk", 0, apk.length()).use { out ->
                apk.inputStream().use { it.copyTo(out, 64 * 1024) }
                session.fsync(out)
            }
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0
            session.commit(PendingIntent.getBroadcast(context, id, Intent(context, InstallReceiver::class.java), flags).intentSender)
        }
    } catch (e: Throwable) {
        runCatching { installer.abandonSession(id) }
        throw e
    }
}

class InstallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val updater = (context.applicationContext as KkoeApp).updater
        when (intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                @Suppress("DEPRECATION")
                val confirm = intent.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
                val shown = confirm != null && runCatching { context.startActivity(confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.isSuccess
                if (!shown) updater.installEnded(cancelled = false)
            }
            // 성공하면 시스템이 이 앱을 새 버전으로 바꾸므로 더 할 일이 없다
            PackageInstaller.STATUS_SUCCESS -> Unit
            PackageInstaller.STATUS_FAILURE_ABORTED -> updater.installEnded(cancelled = true)
            else -> updater.installEnded(cancelled = false)
        }
    }
}
