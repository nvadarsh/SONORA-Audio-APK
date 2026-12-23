package com.sonora.audio.audio

import android.content.Context
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import com.sonora.audio.model.ConnectedAudioDevice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AudioDeviceTracker(context: Context) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val _connectedDevice = MutableStateFlow(ConnectedAudioDevice())
    val connectedDevice: StateFlow<ConnectedAudioDevice> = _connectedDevice.asStateFlow()

    private val callback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
            scanDevices()
        }

        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
            scanDevices()
        }
    }

    fun start() {
        audioManager.registerAudioDeviceCallback(callback, null)
        scanDevices()
    }

    fun stop() {
        runCatching { audioManager.unregisterAudioDeviceCallback(callback) }
    }

    fun scanDevices() {
        val outputs = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        val btDevice = outputs.firstOrNull { device ->
            device.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    (device.type == AudioDeviceInfo.TYPE_BLE_HEADSET ||
                        device.type == AudioDeviceInfo.TYPE_BLE_SPEAKER))
        }
        if (btDevice != null) {
            val name = btDevice.productName?.toString()?.takeIf { it.isNotBlank() } ?: "Bluetooth TWS"
            _connectedDevice.value = ConnectedAudioDevice(
                name = name,
                typeLabel = "Bluetooth Audio",
                isBluetooth = true,
                isConnected = true,
                sampleRateHint = "48 kHz • Wireless"
            )
            return
        }

        val wired = outputs.firstOrNull {
            it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
                it.type == AudioDeviceInfo.TYPE_USB_HEADSET ||
                it.type == AudioDeviceInfo.TYPE_USB_DEVICE
        }
        if (wired != null) {
            val name = wired.productName?.toString()?.takeIf { it.isNotBlank() } ?: "Wired Headphones"
            _connectedDevice.value = ConnectedAudioDevice(
                name = name,
                typeLabel = "Wired Hi-Res Output",
                isBluetooth = false,
                isConnected = true,
                sampleRateHint = "96 kHz • Direct"
            )
            return
        }

        _connectedDevice.value = ConnectedAudioDevice(
            name = "Phone Speaker",
            typeLabel = "Internal Output",
            isBluetooth = false,
            isConnected = false,
            sampleRateHint = "48 kHz / 24-bit"
        )
    }
}
