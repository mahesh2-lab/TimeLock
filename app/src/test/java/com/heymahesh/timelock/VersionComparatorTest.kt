package com.heymahesh.timelock

import com.heymahesh.timelock.update.VersionComparator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionComparatorTest {

    @Test
    fun testUpdateAvailableWhenRemoteVersionCodeIsHigher() {
        val result = VersionComparator.isUpdateAvailable(
            currentVersionCode = 4,
            currentVersionName = "1.2.3",
            remoteVersionCode = 5,
            remoteVersionName = "1.2.3"
        )
        assertTrue(result)
    }

    @Test
    fun testNoUpdateWhenRemoteVersionCodeIsLower() {
        val result = VersionComparator.isUpdateAvailable(
            currentVersionCode = 5,
            currentVersionName = "1.2.4",
            remoteVersionCode = 4,
            remoteVersionName = "1.2.5"
        )
        assertFalse(result)
    }

    @Test
    fun testUpdateAvailableWhenSemVerIsHigher() {
        val result = VersionComparator.isUpdateAvailable(
            currentVersionCode = 4,
            currentVersionName = "1.2.3",
            remoteVersionCode = 4,
            remoteVersionName = "1.2.4"
        )
        assertTrue(result)
    }

    @Test
    fun testNoUpdateWhenVersionsAreIdentical() {
        val result = VersionComparator.isUpdateAvailable(
            currentVersionCode = 4,
            currentVersionName = "1.2.3",
            remoteVersionCode = 4,
            remoteVersionName = "1.2.3"
        )
        assertFalse(result)
    }

    @Test
    fun testUpdateAvailableWhenRemoteVersionCodeIsZeroButSemVerIsHigher() {
        val result = VersionComparator.isUpdateAvailable(
            currentVersionCode = 4,
            currentVersionName = "1.2.3",
            remoteVersionCode = 0,
            remoteVersionName = "1.3.0"
        )
        assertTrue(result)
    }

    @Test
    fun testNoUpdateWhenVersionsAreIdenticalAndRemoteCodeIsZero() {
        val result = VersionComparator.isUpdateAvailable(
            currentVersionCode = 4,
            currentVersionName = "1.2.3",
            remoteVersionCode = 0,
            remoteVersionName = "1.2.3"
        )
        assertFalse(result)
    }

    @Test
    fun testNoUpdateWhenRemoteSemVerIsLowerEvenIfRemoteCodeIsHigher() {
        val result = VersionComparator.isUpdateAvailable(
            currentVersionCode = 4,
            currentVersionName = "1.2.3",
            remoteVersionCode = 10,
            remoteVersionName = "1.2.2"
        )
        assertFalse(result)
    }
}
