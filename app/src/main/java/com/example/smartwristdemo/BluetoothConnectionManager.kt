package com.example.smartwristdemo

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.InputStream
import java.util.UUID

sealed class ConnectionState {
    object Disconnected : ConnectionState()
    object Connecting : ConnectionState()
    object Connected : ConnectionState()
    data class Error(val message: String) : ConnectionState()
}

data class VitalsReading(
    val bpm: Int? = null,
    val temperatureC: Double? = null
)

class BluetoothConnectionManager {

    companion object {
        val SPP_UUID: UUID =
            UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    }

    private val _connectionState =
        MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)

    val connectionState: StateFlow<ConnectionState> =
        _connectionState.asStateFlow()

    private val _latestReading =
        MutableStateFlow(VitalsReading())

    val latestReading: StateFlow<VitalsReading> =
        _latestReading.asStateFlow()

    private var socket: BluetoothSocket? = null
    private var connectionJob: Job? = null

    private val scope =
        CoroutineScope(Dispatchers.IO + SupervisorJob())

    fun connect(device: BluetoothDevice) {

        connectionJob?.cancel()

        connectionJob = scope.launch {

            _connectionState.value =
                ConnectionState.Connecting

            try {

                BluetoothAdapter
                    .getDefaultAdapter()
                    ?.cancelDiscovery()

                val sock =
                    device.createRfcommSocketToServiceRecord(
                        SPP_UUID
                    )

                sock.connect()

                socket = sock

                _connectionState.value =
                    ConnectionState.Connected

                readLoop(sock.inputStream)

            } catch (e: Exception) {

                _connectionState.value =
                    ConnectionState.Error(
                        e.message ?: "Connection failed"
                    )
            }
        }
    }

    fun disconnect() {

        connectionJob?.cancel()

        try {
            socket?.close()
        } catch (_: Exception) {
        }

        socket = null

        _connectionState.value =
            ConnectionState.Disconnected

        _latestReading.value =
            VitalsReading()
    }

    private suspend fun readLoop(inputStream: InputStream) {

        val buffer = ByteArray(1024)
        val data = StringBuilder()

        while (currentCoroutineContext().isActive) {

            try {

                val count = inputStream.read(buffer)

                if (count == -1) {
                    _connectionState.value =
                        ConnectionState.Error(
                            "Device disconnected"
                        )
                    return
                }

                if (count > 0) {

                    val received =
                        String(buffer, 0, count)

                    data.append(received)

                    // Process every complete line
                    while (data.contains("\n")) {

                        val newlineIndex =
                            data.indexOf("\n")

                        val line =
                            data.substring(
                                0,
                                newlineIndex
                            ).trim()

                        data.delete(
                            0,
                            newlineIndex + 1
                        )

                        if (line.isNotEmpty()) {
                            parseArduinoLine(line)
                        }
                    }
                }

            } catch (e: Exception) {

                _connectionState.value =
                    ConnectionState.Error(
                        "Reading failed: ${e.message}"
                    )

                return
            }
        }
    }

    private fun parseArduinoLine(line: String) {

        val text = line.trim()

        // ============================================
        // FORMAT 1:
        // BPM = 78
        // ============================================

        if (text.startsWith("BPM", ignoreCase = true)) {

            val valueText = when {

                text.contains(",") ->
                    text.substringAfter(",")

                text.contains("=") ->
                    text.substringAfter("=")

                else -> ""
            }.trim()

            val bpm =
                valueText
                    .filter { it.isDigit() || it == '.' }
                    .toDoubleOrNull()
                    ?.toInt()

            if (bpm != null && bpm in 30..250) {

                _latestReading.value =
                    _latestReading.value.copy(
                        bpm = bpm
                    )
            }

            return
        }

        // ============================================
        // FORMAT 2:
        // TEMP,36.5
        // TEMP = 36.5
        // ============================================

        if (text.startsWith("TEMP", ignoreCase = true)) {

            val valueText = when {

                text.contains(",") ->
                    text.substringAfter(",")

                text.contains("=") ->
                    text.substringAfter("=")

                text.contains(":") ->
                    text.substringAfter(":")

                else -> ""
            }.trim()

            val temp =
                valueText
                    .filter {
                        it.isDigit() || it == '.' || it == '-'
                    }
                    .toDoubleOrNull()

            if (temp != null && temp in 0.0..60.0) {

                _latestReading.value =
                    _latestReading.value.copy(
                        temperatureC = temp
                    )
            }

            return
        }

        // ============================================
        // FORMAT 3:
        // 36.5 °C
        // ============================================

        if (
            text.contains("°C", ignoreCase = true) ||
            text.contains("Temperature", ignoreCase = true)
        ) {

            val regex =
                Regex("""[-+]?\d+(\.\d+)?""")

            val match =
                regex.find(text)

            val temp =
                match?.value?.toDoubleOrNull()

            if (temp != null && temp in 0.0..60.0) {

                _latestReading.value =
                    _latestReading.value.copy(
                        temperatureC = temp
                    )
            }

            return
        }

        // Ignore:
        // SpO2
        // glucose
        // normal/abnormal
        // other Arduino messages
    }
}