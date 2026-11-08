package app.grip_gains_companion.service.ble

import app.grip_gains_companion.config.AppConstants

/** Serializes startup writes so a battery query never interrupts streaming or consumes a shutdown ack. */
internal class ProgressorBatterySession(private val write: (ByteArray) -> Boolean) {
    private enum class Command { BATTERY, START }
    private var pending: Command? = null
    private var started = false
    private var awaitingBattery = false

    // Call only after notifications have been enabled.
    fun start() {
        if (started) return
        started = true
        awaitingBattery = true
        pending = Command.BATTERY
        if (!write(AppConstants.PROGRESSOR_GET_BATTERY_VOLTAGE_COMMAND)) {
            awaitingBattery = false
            startMeasurement()
        }
    }

    /** Returns true for startup acknowledgments, which must not reach the shutdown coordinator. */
    fun onWriteComplete(success: Boolean): Boolean {
        val command = pending ?: return false
        pending = null
        if (command == Command.BATTERY) {
            if (!success) awaitingBattery = false
            startMeasurement()
        }
        return true
    }

    fun batteryLevel(data: ByteArray): Int? {
        if (!awaitingBattery) return null
        val millivolts = DeviceBattery.progressorMillivolts(data) ?: return null
        awaitingBattery = false
        return DeviceBattery.percentFromMillivolts(millivolts)
    }

    fun reset() {
        pending = null
        started = false
        awaitingBattery = false
    }

    private fun startMeasurement() {
        pending = Command.START
        if (!write(AppConstants.PROGRESSOR_START_WEIGHT_COMMAND)) pending = null
    }
}
