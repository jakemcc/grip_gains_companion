package app.grip_gains_companion.service.ble

import org.junit.Assert.*
import org.junit.Test

class ProgressorBatterySessionTest {
    @Test fun queriesOnceAndWaitsForWriteAckBeforeStreaming() {
        val writes = mutableListOf<Int>()
        val session = ProgressorBatterySession { writes.add(it[0].toInt()); true }
        session.start()
        session.start()
        assertEquals(listOf(0x6F), writes)
        assertTrue(session.onWriteComplete(false)) // Even a failed query must allow streaming.
        assertEquals(listOf(0x6F, 101), writes)
        assertTrue(session.onWriteComplete(true))
        assertFalse(session.onWriteComplete(true)) // Shutdown ack is not consumed.
    }

    @Test fun failedQueueStillStartsStreamingAndResetAllowsAnotherQuery() {
        val writes = mutableListOf<Int>()
        val session = ProgressorBatterySession { writes.add(it[0].toInt()); it[0].toInt() != 0x6F }
        session.start()
        assertEquals(listOf(0x6F, 101), writes)
        assertNull(session.batteryLevel(byteArrayOf(0, 4, 0xEC.toByte(), 0x0E, 0, 0)))
        session.reset()
        session.start()
        assertEquals(listOf(0x6F, 101, 0x6F, 101), writes)
    }

    @Test fun successfulQueryCanReplyAfterStreamingStarts() {
        val session = ProgressorBatterySession { true }
        session.start()
        assertTrue(session.onWriteComplete(true))
        assertTrue(session.onWriteComplete(true))
        assertEquals(50, session.batteryLevel(byteArrayOf(0, 4, 0xEC.toByte(), 0x0E, 0, 0)))
        assertFalse(session.onWriteComplete(true))
    }

    @Test fun failedWriteDiscardsBatteryResponse() {
        val session = ProgressorBatterySession { true }
        session.start()
        session.onWriteComplete(false)
        assertNull(session.batteryLevel(byteArrayOf(0, 4, 0xEC.toByte(), 0x0E, 0, 0)))
    }

    @Test fun acceptsOneBatteryReplyWithoutMistakingForceForBattery() {
        val session = ProgressorBatterySession { true }
        val response = byteArrayOf(0, 4, 0xEC.toByte(), 0x0E, 0, 0)
        assertNull(session.batteryLevel(response))
        session.start()
        assertNull(session.batteryLevel(byteArrayOf(1, 4, 0, 0, 0, 0)))
        assertEquals(50, session.batteryLevel(response))
        assertNull(session.batteryLevel(response))
        session.reset()
        assertFalse(session.onWriteComplete(true))
    }
}
