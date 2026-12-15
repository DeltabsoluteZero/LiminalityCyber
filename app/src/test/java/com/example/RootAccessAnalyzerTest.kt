package com.example

import com.example.domain.model.RootAccessRisk
import com.example.domain.util.RootAccessAnalyzer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RootAccessAnalyzerTest {

    @Test
    fun `detects explicit root privilege escalation in kernel CVE`() {
        val result = RootAccessAnalyzer.analyze(
            id = "CVE-2022-0847",
            title = "Linux Kernel Dirty Pipe Privilege Escalation",
            description = "A flaw in the Linux kernel allows an unprivileged user to overwrite read-only files and gain root privileges.",
            vendorProduct = "Linux • Kernel",
            cweIds = listOf("CWE-269"),
            cvssVector = "CVSS:3.1/AV:L/AC:L/PR:L/UI:N/S:U/C:H/I:H/A:H"
        )
        assertTrue(result.canGrantRoot)
        assertEquals(RootAccessRisk.CONFIRMED, result.risk)
    }

    @Test
    fun `detects kernel use-after-free LPE without literal root word`() {
        val result = RootAccessAnalyzer.analyze(
            id = "CVE-2023-52468",
            title = "Linux Kernel Netfilter Vulnerability",
            description = "A use-after-free flaw in the Linux kernel netfilter subsystem allows a local attacker to trigger memory corruption.",
            vendorProduct = "Linux • Kernel",
            cweIds = listOf("CWE-416"),
            cvssVector = "CVSS:3.1/AV:L/AC:L/PR:L/UI:N/S:U/C:H/I:H/A:H"
        )
        assertTrue(result.canGrantRoot)
        assertEquals(RootAccessRisk.LIKELY, result.risk)
    }

    @Test
    fun `does not flag denial-of-service only kernel null deref as granting root`() {
        val result = RootAccessAnalyzer.analyze(
            id = "CVE-2023-50431",
            title = "Linux Kernel Crash Vulnerability",
            description = "In the Linux kernel, a null pointer dereference can be triggered to cause a denial of service (system crash).",
            vendorProduct = "Linux • Kernel",
            cweIds = listOf("CWE-476"),
            cvssVector = "CVSS:3.1/AV:L/AC:L/PR:L/UI:N/S:U/C:N/I:N/A:H"
        )
        assertFalse(result.canGrantRoot)
        assertEquals(RootAccessRisk.NONE, result.risk)
    }

    @Test
    fun `does not flag plain web XSS as granting root`() {
        val result = RootAccessAnalyzer.analyze(
            id = "CVE-2024-9999",
            title = "Cross-site scripting in Web Dashboard",
            description = "Reflected XSS allows remote attackers to inject arbitrary web script.",
            vendorProduct = "Example • WebUI",
            cweIds = listOf("CWE-79"),
            cvssVector = "CVSS:3.1/AV:N/AC:L/PR:N/UI:R/S:C/C:L/I:L/A:N"
        )
        assertFalse(result.canGrantRoot)
        assertEquals(RootAccessRisk.NONE, result.risk)
    }

    @Test
    fun `mergeWithAi elevates subtle vulnerability when AI confirms root access`() {
        val heuristic = RootAccessAnalyzer.analyze(
            id = "CVE-2024-1086",
            title = "nf_tables issue",
            description = "Incorrect reference count handling.",
            vendorProduct = "Linux"
        )
        val merged = RootAccessAnalyzer.mergeWithAi(
            heuristic = heuristic,
            aiCanGrantRoot = true,
            aiReason = "Local unprivileged users can exploit the double-free in nf_tables to gain root access."
        )
        assertTrue(merged.canGrantRoot)
        assertEquals(RootAccessRisk.CONFIRMED, merged.risk)
        assertTrue(merged.reason.contains("nf_tables"))
    }
}
