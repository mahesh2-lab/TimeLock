package com.heymahesh.timelock

import com.heymahesh.timelock.data.network.DeviceRegisterResponse
import com.heymahesh.timelock.data.network.PairRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TimeLockApiClientTest {

    @Test
    fun testDeviceRegisterResponseWithDeviceName() {
        val response = DeviceRegisterResponse(
            deviceId = "dev_101",
            deviceSecret = "sec_101",
            platform = "android",
            name = "Mahesh's Phone",
            createdAt = "2026-12-04T00:00:00Z"
        )

        assertEquals("dev_101", response.deviceId)
        assertEquals("sec_101", response.deviceSecret)
        assertEquals("android", response.platform)
        assertEquals("Mahesh's Phone", response.name)
    }

    @Test
    fun testPairRecordWithPartnerName() {
        val pairRecord = PairRecord(
            id = "pair_1",
            status = "active",
            role = "limited",
            limitedDevice = "dev_1",
            approverDevice = "dev_2",
            partnerDeviceId = "dev_2",
            partnerName = "Taylor",
            partnerPushTokenInvalid = false,
            createdAt = "2026-12-04T00:00:00Z",
            unpairedBy = null,
            unpairedAt = null
        )

        assertEquals("pair_1", pairRecord.id)
        assertEquals("Taylor", pairRecord.partnerName)
    }

    @Test
    fun testPairRecordWithNullPartnerName() {
        val pairRecord = PairRecord(
            id = "pair_2",
            status = "active",
            role = "approver",
            limitedDevice = "dev_1",
            approverDevice = "dev_2",
            partnerDeviceId = "dev_1",
            partnerName = null,
            partnerPushTokenInvalid = false,
            createdAt = "2026-12-04T00:00:00Z",
            unpairedBy = null,
            unpairedAt = null
        )

        assertNull(pairRecord.partnerName)
    }

    @Test
    fun testUnpairResponseDataClass() {
        val response = com.heymahesh.timelock.data.network.UnpairResponse(
            status = "unpaired",
            pairId = "pair_100",
            unpairedAt = "2026-12-04T12:00:00Z"
        )

        assertEquals("unpaired", response.status)
        assertEquals("pair_100", response.pairId)
        assertEquals("2026-12-04T12:00:00Z", response.unpairedAt)
    }
}
