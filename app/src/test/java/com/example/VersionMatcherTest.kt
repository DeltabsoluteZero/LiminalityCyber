package com.example

import com.example.domain.model.AffectedRange
import com.example.domain.util.VersionCheckResult
import com.example.domain.util.VersionMatcher
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionMatcherTest {

    @Test
    fun `detects vulnerable version below fixed bound`() {
        val ranges = listOf(
            AffectedRange(
                packageName = "log4j-core",
                ecosystem = "Maven",
                introduced = "2.0",
                fixed = "2.17.1",
                lastAffected = null
            )
        )
        val result = VersionMatcher.checkVersion("2.14.1", ranges, listOf("2.17.1"))
        assertTrue(result is VersionCheckResult.Vulnerable)
    }

    @Test
    fun `detects safe version at or above fixed bound`() {
        val ranges = listOf(
            AffectedRange(
                packageName = "log4j-core",
                ecosystem = "Maven",
                introduced = "2.0",
                fixed = "2.17.1",
                lastAffected = null
            )
        )
        val result = VersionMatcher.checkVersion("2.17.1", ranges, listOf("2.17.1"))
        assertTrue(result is VersionCheckResult.Safe)
    }
}
