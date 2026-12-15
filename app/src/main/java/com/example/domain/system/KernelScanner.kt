package com.example.domain.system

import android.os.Build
import android.system.Os
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class KernelScanReport(
    val kernelRelease: String,
    val baseKernelVersion: String,
    val majorMinor: String,
    val architecture: String,
    val androidVersion: String,
    val sdkInt: Int,
    val securityPatchLevel: String,
    val buildTags: String,
    val procVersionSnippet: String?,
    val deviceSummary: String,
    val scannedAtMillis: Long = System.currentTimeMillis()
)

class KernelScanner {

    suspend fun scanKernel(): KernelScanReport = withContext(Dispatchers.IO) {
        val uname = runCatching { Os.uname() }.getOrNull()
        val rawRelease = uname?.release?.takeIf { it.isNotBlank() }
            ?: System.getProperty("os.version")
            ?: "Unknown"

        val arch = uname?.machine?.takeIf { it.isNotBlank() }
            ?: Build.SUPPORTED_ABIS.firstOrNull()
            ?: "Unknown"

        val procVersion = runCatching {
            File("/proc/version").takeIf { it.exists() && it.canRead() }
                ?.readText()
                ?.trim()
                ?.take(140)
        }.getOrNull()

        val baseVersion = parseBaseKernelVersion(rawRelease)
        val majorMinor = parseMajorMinor(baseVersion)

        val securityPatch = Build.VERSION.SECURITY_PATCH.ifBlank { "Unknown" }
        val buildTags = Build.TAGS.orEmpty().ifBlank { "unknown" }
        val deviceName = listOf(Build.MANUFACTURER, Build.MODEL)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { "Android Device" }

        KernelScanReport(
            kernelRelease = rawRelease,
            baseKernelVersion = baseVersion,
            majorMinor = majorMinor,
            architecture = arch,
            androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            sdkInt = Build.VERSION.SDK_INT,
            securityPatchLevel = securityPatch,
            buildTags = buildTags,
            procVersionSnippet = procVersion,
            deviceSummary = deviceName
        )
    }

    companion object {
        internal fun parseBaseKernelVersion(release: String): String {
            val match = Regex("""\d+\.\d+(?:\.\d+)?""").find(release)
            return match?.value ?: release.substringBefore('-')
        }

        internal fun parseMajorMinor(baseVersion: String): String {
            val parts = baseVersion.split('.')
            return if (parts.size >= 2) "${parts[0]}.${parts[1]}" else baseVersion
        }
    }
}
