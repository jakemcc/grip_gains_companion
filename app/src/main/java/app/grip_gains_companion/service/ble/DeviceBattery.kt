package app.grip_gains_companion.service.ble

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.roundToInt

internal object DeviceBattery {
    // Tindeq command response: tag 0, length 4, unsigned little-endian millivolts.
    fun progressorMillivolts(data: ByteArray): Long? {
        if (data.size < 6 || data[0] != 0.toByte() || data[1] != 4.toByte()) return null
        return ByteBuffer.wrap(data, 2, 4).order(ByteOrder.LITTLE_ENDIAN).int.toLong() and 0xFFFFFFFFL
    }

    // Same resting single-cell Li-ion curve as the iOS app. Voltage under load can sag;
    // this is an estimate, rather than a fuel-gauge reading.
    private val curve = listOf(
        4200 to 100, 4100 to 90, 4000 to 80, 3920 to 70, 3870 to 60, 3820 to 50,
        3790 to 40, 3770 to 30, 3740 to 20, 3680 to 10, 3450 to 5, 3300 to 0
    )

    fun percentFromMillivolts(millivolts: Long): Int {
        for ((upper, lower) in curve.zipWithNext()) {
            if (millivolts >= upper.first) return upper.second
            if (millivolts >= lower.first) {
                val fraction = (millivolts - lower.first).toDouble() / (upper.first - lower.first)
                return (lower.second + fraction * (upper.second - lower.second)).roundToInt()
            }
        }
        return 0
    }
}
