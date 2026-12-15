package com.example.domain.util

import com.example.domain.model.AffectedRange

sealed interface VersionCheckResult {
    data class Vulnerable(val reason: String, val upgradeTo: String?) : VersionCheckResult
    data class Safe(val reason: String) : VersionCheckResult
    data class Inconclusive(val reason: String) : VersionCheckResult
}

object VersionMatcher {

    fun checkVersion(
        installedVersion: String,
        affectedRanges: List<AffectedRange>,
        patchedVersions: List<String>
    ): VersionCheckResult {
        val cleanInstalled = normalize(installedVersion)
        if (cleanInstalled.isBlank()) {
            return VersionCheckResult.Inconclusive("Enter a version string (e.g. 2.14.1) to verify.")
        }

        // 1. Check structured affected ranges first (from OSV / NVD CPE bounds)
        for (range in affectedRanges) {
            val fixed = range.fixed?.let { normalize(it) }
            val introduced = range.introduced?.let { normalize(it) }
            val lastAffected = range.lastAffected?.let { normalize(it) }

            val afterIntro = if (introduced.isNullOrBlank() || introduced == "0") {
                true
            } else {
                compareVersions(cleanInstalled, introduced) >= 0
            }

            if (!afterIntro) continue

            if (!fixed.isNullOrBlank()) {
                val cmpFixed = compareVersions(cleanInstalled, fixed)
                if (cmpFixed < 0) {
                    return VersionCheckResult.Vulnerable(
                        reason = "Version $installedVersion is older than patched release $fixed (${range.packageName}).",
                        upgradeTo = fixed
                    )
                }
            } else if (!lastAffected.isNullOrBlank()) {
                val cmpLast = compareVersions(cleanInstalled, lastAffected)
                if (cmpLast <= 0) {
                    return VersionCheckResult.Vulnerable(
                        reason = "Version $installedVersion falls within affected range <= $lastAffected (${range.packageName}).",
                        upgradeTo = patchedVersions.firstOrNull()
                    )
                }
            }
        }

        // 2. Compare against known patched versions if ranges existed or patchedVersions are known
        val normalizedFixes = patchedVersions.mapNotNull { raw ->
            val extracted = extractVersionToken(raw)
            if (extracted.isNotBlank()) extracted else null
        }

        if (normalizedFixes.isNotEmpty()) {
            val matchesOrExceedsFix = normalizedFixes.any { fix ->
                sameMajorTrackOrSafe(cleanInstalled, fix)
            }
            if (matchesOrExceedsFix) {
                return VersionCheckResult.Safe(
                    reason = "Version $installedVersion meets or exceeds a known patched release (${normalizedFixes.joinToString(", ")})."
                )
            }
            val lowestFix = normalizedFixes.minWithOrNull { a, b -> compareVersions(a, b) }
            if (lowestFix != null && compareVersions(cleanInstalled, lowestFix) < 0) {
                return VersionCheckResult.Vulnerable(
                    reason = "Version $installedVersion is below the earliest patched version ($lowestFix).",
                    upgradeTo = lowestFix
                )
            }
        }

        if (affectedRanges.any { !it.fixed.isNullOrBlank() }) {
            val allFixes = affectedRanges.mapNotNull { it.fixed }.distinct()
            return VersionCheckResult.Safe(
                reason = "Version $installedVersion does not fall below recorded fixed thresholds (${allFixes.joinToString(", ")})."
            )
        }

        return VersionCheckResult.Inconclusive(
            "Automated range comparison is inconclusive for \"$installedVersion\". Check the advisory or ask the LC AI Analyst."
        )
    }

    private fun sameMajorTrackOrSafe(installed: String, fix: String): Boolean {
        val instParts = parseNumericParts(installed)
        val fixParts = parseNumericParts(fix)
        if (instParts.isEmpty() || fixParts.isEmpty()) return false
        return compareVersions(installed, fix) >= 0
    }

    fun compareVersions(a: String, b: String): Int {
        val partsA = parseNumericParts(normalize(a))
        val partsB = parseNumericParts(normalize(b))
        val maxLen = maxOf(partsA.size, partsB.size)
        for (i in 0 until maxLen) {
            val va = partsA.getOrElse(i) { 0 }
            val vb = partsB.getOrElse(i) { 0 }
            if (va != vb) return va.compareTo(vb)
        }
        return normalize(a).compareTo(normalize(b), ignoreCase = true)
    }

    private fun normalize(raw: String): String {
        return raw.trim().removePrefix("v").removePrefix("V")
    }

    private fun extractVersionToken(raw: String): String {
        val match = Regex("""\d+(?:\.\d+){1,3}(?:-[A-Za-z0-9.]+)?""").find(raw)
        return match?.value ?: ""
    }

    private fun parseNumericParts(version: String): List<Int> {
        val core = version.substringBefore('-').substringBefore('+')
        return core.split('.').mapNotNull { seg ->
            seg.takeWhile { it.isDigit() }.toIntOrNull()
        }
    }
}
