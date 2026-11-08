package app.grip_gains_companion.service.ble

import org.junit.Assert.*
import org.junit.Test

class DeviceBatteryTest {
    @Test fun parsesUnsignedLittleEndianVoltage() {
        assertEquals(3820L, DeviceBattery.progressorMillivolts(byteArrayOf(0, 4, 0xEC.toByte(), 0x0E, 0, 0)))
        assertEquals(4294967295L, DeviceBattery.progressorMillivolts(byteArrayOf(0, 4, -1, -1, -1, -1)))
    }

    @Test fun rejectsTruncatedAndUnrelatedPackets() {
        for (size in 0..5) assertNull(DeviceBattery.progressorMillivolts(ByteArray(size)))
        assertNull(DeviceBattery.progressorMillivolts(byteArrayOf(1, 4, 0, 0, 0, 0)))
        assertNull(DeviceBattery.progressorMillivolts(byteArrayOf(0, 3, 0, 0, 0, 0)))
    }

    @Test fun estimatesBatteryWithInterpolationAndClampsToPercentageRange() {
        val examples = mapOf(0L to 0, 3300L to 0, 3450L to 5, 3680L to 10,
            3740L to 20, 3820L to 50, 3960L to 75, 4200L to 100, 5000L to 100)
        examples.forEach { (mv, expected) -> assertEquals(expected, DeviceBattery.percentFromMillivolts(mv)) }
    }
}
