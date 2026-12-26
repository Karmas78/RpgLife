package com.karmas.rpglife.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

data class UpdateInfo(
    val versionCode: Long,
    val versionName: String,
    val url: String,
    val sha256: String,
    val notes: String
)

data class UpdateState(
    val currentVersionCode: Long = 0L,
    val currentVersionName: String = "",
    val checking: Boolean = false,
    val downloading: Boolean = false,
    val progress: Float = 0f,
    val latest: UpdateInfo? = null,
    val available: Boolean = false,
    val downloadedFile: String? = null,
    val message: String? = null,
    val error: String? = null
)

class UpdateManager(private val context: Context) {

    fun currentVersion(): Pair<Long, String> {
        return try {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                info.versionCode.toLong()
            }
            code to (info.versionName ?: "?")
        } catch (e: Exception) {
            0L to "?"
        }
    }

    private fun openFollowingRedirects(url: String): HttpURLConnection {
        var current = URL(url)
        var redirects = 0
        while (true) {
            val conn = current.openConnection() as HttpURLConnection
            conn.connectTimeout = 15000
            conn.readTimeout = 30000
            conn.instanceFollowRedirects = false
            conn.requestMethod = "GET"
            conn.setRequestProperty("User-Agent", "RPG-Life-Updater/1.0")
            val code = conn.responseCode
            if (code in 300..399 && redirects < 6) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) throw IOException("Redirección sin destino")
                current = URL(current, location)
                redirects++
                continue
            }
            if (code !in 200..299) {
                conn.disconnect()
                throw IOException("HTTP $code")
            }
            return conn
        }
    }

    suspend fun fetchManifest(url: String): Result<UpdateInfo> = withContext(Dispatchers.IO) {
        try {
            val conn = openFollowingRedirects(url)
            val body = try {
                conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } finally {
                conn.disconnect()
            }
            val obj = JSONObject(body)
            val info = UpdateInfo(
                versionCode = obj.getLong("versionCode"),
                versionName = obj.optString("versionName", "?"),
                url = obj.getString("url"),
                sha256 = obj.optString("sha256", ""),
                notes = obj.optString("notes", "")
            )
            if (info.url.isBlank()) throw IOException("El manifiesto no contiene URL de descarga")
            Result.success(info)
        } catch (e: Exception) {
            Result.failure(IOException(e.message ?: "Error al leer el manifiesto", e))
        }
    }

    suspend fun downloadApk(info: UpdateInfo, onProgress: (Float) -> Unit): Result<File> =
        withContext(Dispatchers.IO) {
            val dir = File(context.filesDir, "updates").apply { mkdirs() }
            val safeName = info.versionName.replace(Regex("[^A-Za-z0-9._-]"), "_")
            val target = File(dir, "rpg-life-$safeName.apk")
            try {
                if (target.exists() && info.sha256.isNotBlank() && sha256(target).equals(info.sha256, ignoreCase = true)) {
                    onProgress(1f)
                    return@withContext Result.success(target)
                }
                val part = File(dir, "rpg-life-$safeName.apk.part")
                if (part.exists()) part.delete()
                val conn = openFollowingRedirects(info.url)
                val total = conn.contentLengthLong
                val digest = MessageDigest.getInstance("SHA-256")
                try {
                    conn.inputStream.use { input ->
                        java.io.FileOutputStream(part).use { output ->
                            val buffer = ByteArray(16 * 1024)
                            var downloaded = 0L
                            var lastPercent = -1
                            while (true) {
                                val read = input.read(buffer)
                                if (read <= 0) break
                                output.write(buffer, 0, read)
                                digest.update(buffer, 0, read)
                                downloaded += read
                                if (total > 0) {
                                    val percent = ((downloaded * 100) / total).toInt()
                                    if (percent != lastPercent) {
                                        lastPercent = percent
                                        onProgress((downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                                    }
                                }
                            }
                        }
                    }
                } finally {
                    conn.disconnect()
                }
                val receivedHash = digest.digest().joinToString("") { "%02x".format(it) }
                if (info.sha256.isNotBlank() && !receivedHash.equals(info.sha256, ignoreCase = true)) {
                    part.delete()
                    throw IOException("La verificación SHA-256 falló")
                }
                if (target.exists()) target.delete()
                if (!part.renameTo(target)) {
                    part.copyTo(target, overwrite = true)
                    part.delete()
                }
                onProgress(1f)
                Result.success(target)
            } catch (e: Exception) {
                Result.failure(IOException(e.message ?: "Error al descargar la actualización", e))
            }
        }

    fun canInstallPackages(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.packageManager.canRequestPackageInstalls() else true

    fun openInstallPermissionSettings() {
        try {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                val intent = Intent(Settings.ACTION_SECURITY_SETTINGS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                context.startActivity(intent)
            } catch (_: Exception) {
            }
        }
    }

    fun installApk(file: File): Result<Unit> {
        if (!file.exists()) return Result.failure(IOException("El archivo APK ya no existe"))
        if (!canInstallPackages()) return Result.failure(IOException("Falta el permiso para instalar apps desconocidas"))
        return try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(IOException(e.message ?: "No se pudo abrir el instalador", e))
        }
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(16 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
