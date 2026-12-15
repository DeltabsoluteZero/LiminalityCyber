package com.example

import com.example.domain.system.KernelScanner
import org.junit.Assert.assertEquals
import org.junit.Test

class KernelScannerTest {

    @Test
    fun `parses base kernel version and major minor from android kernel release`() {
        val release = "6.1.75-android14-11-g8a123bc"
        val base = KernelScanner.parseBaseKernelVersion(release)
        val majorMinor = KernelScanner.parseMajorMinor(base)
        assertEquals("6.1.75", base)
        assertEquals("6.1", majorMinor)
    }
}
