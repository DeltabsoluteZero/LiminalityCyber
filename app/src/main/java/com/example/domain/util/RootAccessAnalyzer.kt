package com.example.domain.util

import com.example.domain.model.RootAccessRisk

data class RootAccessAssessment(
    val canGrantRoot: Boolean,
    val risk: RootAccessRisk,
    val reason: String
)

object RootAccessAnalyzer {

    private val EXPLICIT_ROOT_PHRASES = listOf(
        "gain root",
        "root access",
        "root privilege",
        "root privileges",
        "escalate to root",
        "escalation to root",
        "elevate to root",
        "become root",
        "uid=0",
        "uid 0",
        "as root",
        "root user",
        "root shell",
        "cap_sys_admin",
        "nt authority\\system",
        "system privileges",
        "local administrator",
        "administrative privileges",
        "administrator privileges"
    )

    private val LPE_PHRASES = listOf(
        "local privilege escalation",
        "privilege escalation",
        "escalation of privilege",
        "elevation of privilege",
        "escalate privileges",
        "elevate privileges",
        "gain elevated privileges",
        "gain higher privileges",
        "gain additional privileges",
        "bypass privilege",
        "arbitrary kernel"
    )

    private val PRIVILEGED_TARGETS = listOf(
        "linux kernel",
        "android kernel",
        "kernel",
        "sudo",
        "polkit",
        "pkexec",
        "setuid",
        "suid",
        "dirty pipe",
        "dirty cow",
        "systemd",
        "dbus",
        "openssh",
        "sshd",
        "binder",
        "ashmem",
        "netfilter",
        "io_uring",
        "ebpf"
    )

    private val EXPLOIT_PRIMITIVE_PHRASES = listOf(
        "arbitrary code",
        "execute code",
        "code execution",
        "arbitrary write",
        "overwrite arbitrary",
        "use-after-free",
        "use after free",
        "out-of-bounds write",
        "heap-based buffer overflow",
        "stack-based buffer overflow",
        "buffer overflow",
        "memory corruption",
        "race condition",
        "type confusion",
        "double free",
        "command injection"
    )

    private val DOS_ONLY_HINTS = listOf(
        "denial of service",
        "denial-of-service",
        "system crash",
        "kernel panic",
        "null pointer dereference",
        "infinite loop",
        "resource exhaustion"
    )

    private val PRIVILEGE_CWES = setOf(
        "CWE-250", // Execution with Unnecessary Privileges
        "CWE-264", // Permissions, Privileges, and Access Controls
        "CWE-266", // Incorrect Privilege Assignment
        "CWE-267", // Privilege Defined With Unsafe Actions
        "CWE-269", // Improper Privilege Management
        "CWE-274", // Improper Handling of Insufficient Privileges
        "CWE-276", // Incorrect Default Permissions
        "CWE-732"  // Incorrect Permission Assignment for Critical Resource
    )

    private val CORRUPTION_CWES = setOf(
        "CWE-119",
        "CWE-120",
        "CWE-122",
        "CWE-125",
        "CWE-190",
        "CWE-362",
        "CWE-415",
        "CWE-416",
        "CWE-787",
        "CWE-843"
    )

    fun analyze(
        id: String = "",
        title: String = "",
        description: String = "",
        vendorProduct: String = "",
        cweIds: List<String> = emptyList(),
        cvssVector: String? = null,
        kevRequiredAction: String? = null
    ): RootAccessAssessment {
        val combined = listOf(id, title, description, vendorProduct, kevRequiredAction.orEmpty())
            .joinToString(" ")
            .lowercase()

        val normalizedCwes = cweIds.map { it.trim().uppercase() }.toSet()
        val vectorUpper = cvssVector.orEmpty().uppercase()
        val isLocalVector = "AV:L" in vectorUpper
        val hasHighIntegrityAndScope = ("S:C" in vectorUpper || "I:H" in vectorUpper || "VI:H" in vectorUpper)
        val hasHighImpact = ("C:H" in vectorUpper && "I:H" in vectorUpper) || ("VC:H" in vectorUpper && "VI:H" in vectorUpper)

        val matchedExplicitRoot = EXPLICIT_ROOT_PHRASES.firstOrNull { it in combined }
        if (matchedExplicitRoot != null) {
            return RootAccessAssessment(
                canGrantRoot = true,
                risk = RootAccessRisk.CONFIRMED,
                reason = "Advisory telemetry explicitly cites root or highest-privilege execution (\"$matchedExplicitRoot\")."
            )
        }

        val matchedLpe = LPE_PHRASES.firstOrNull { it in combined }
        val matchedTarget = PRIVILEGED_TARGETS.firstOrNull { it in combined }
        if (matchedLpe != null) {
            val targetSuffix = if (matchedTarget != null) " targeting $matchedTarget" else ""
            return RootAccessAssessment(
                canGrantRoot = true,
                risk = RootAccessRisk.CONFIRMED,
                reason = "Telemetry indicates $matchedLpe$targetSuffix, which can elevate an unprivileged user to root/SYSTEM."
            )
        }

        val matchedPrivilegeCwe = normalizedCwes.firstOrNull { it in PRIVILEGE_CWES }
        if (matchedPrivilegeCwe != null) {
            val scopeDetail = if (matchedTarget != null) "in $matchedTarget" else "in privileged access controls"
            return RootAccessAssessment(
                canGrantRoot = true,
                risk = RootAccessRisk.LIKELY,
                reason = "Mapped to $matchedPrivilegeCwe $scopeDetail; improper privilege controls may permit root escalation."
            )
        }

        val matchedPrimitive = EXPLOIT_PRIMITIVE_PHRASES.firstOrNull { it in combined }
        val hasCorruptionCwe = normalizedCwes.any { it in CORRUPTION_CWES }
        val appearsDosOnly = DOS_ONLY_HINTS.any { it in combined } &&
            matchedPrimitive == null &&
            !hasHighImpact

        if (matchedTarget != null && !appearsDosOnly && (matchedPrimitive != null || (hasCorruptionCwe && hasHighImpact))) {
            val detail = matchedPrimitive ?: normalizedCwes.firstOrNull { it in CORRUPTION_CWES } ?: "memory corruption"
            return RootAccessAssessment(
                canGrantRoot = true,
                risk = RootAccessRisk.LIKELY,
                reason = "High-impact $detail in privileged component ($matchedTarget) can allow local or remote root privilege escalation."
            )
        }

        if (isLocalVector && hasHighIntegrityAndScope && hasHighImpact && !appearsDosOnly) {
            return RootAccessAssessment(
                canGrantRoot = true,
                risk = RootAccessRisk.LIKELY,
                reason = "CVSS local attack vector with high confidentiality/integrity impact suggests potential local privilege escalation."
            )
        }

        return RootAccessAssessment(
            canGrantRoot = false,
            risk = RootAccessRisk.NONE,
            reason = if (appearsDosOnly) {
                "Advisory telemetry primarily describes denial-of-service or crash impact without direct root privilege escalation."
            } else {
                "No direct root or OS-level privilege escalation indicators found in feed telemetry."
            }
        )
    }

    fun mergeWithAi(
        heuristic: RootAccessAssessment,
        aiCanGrantRoot: Boolean,
        aiReason: String
    ): RootAccessAssessment {
        val cleanReason = aiReason.trim()
        return when {
            heuristic.risk == RootAccessRisk.CONFIRMED -> RootAccessAssessment(
                canGrantRoot = true,
                risk = RootAccessRisk.CONFIRMED,
                reason = cleanReason.ifBlank { heuristic.reason }
            )
            aiCanGrantRoot -> RootAccessAssessment(
                canGrantRoot = true,
                risk = RootAccessRisk.CONFIRMED,
                reason = cleanReason.ifBlank { heuristic.reason }
            )
            else -> RootAccessAssessment(
                canGrantRoot = false,
                risk = RootAccessRisk.NONE,
                reason = cleanReason.ifBlank { heuristic.reason }
            )
        }
    }
}
