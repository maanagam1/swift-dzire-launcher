package com.drivedeck.launcher.service

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ConnectivityUiState(
    val wifiConnected: Boolean = false,
    val internetOnline: Boolean = false,
    val bluetoothEnabled: Boolean = false,
    val bluetoothConnected: Boolean = false
)

class SystemStatusMonitor(
    private val context: Context,
    private val onBluetoothDeviceConnected: () -> Unit
) {
    private val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val _state = MutableStateFlow(ConnectivityUiState())
    val state: StateFlow<ConnectivityUiState> = _state.asStateFlow()

    private var btReceiverRegistered = false
    private var networkRegistered = false
    private var lastBtAlertMs = 0L

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) = refreshNetwork()
        override fun onLost(network: Network) = refreshNetwork()
        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) = refreshNetwork()
    }

    private val btReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context, intent: Intent) {
            when (intent.action) {
                BluetoothDevice.ACTION_ACL_CONNECTED -> {
                    _state.value = _state.value.copy(bluetoothEnabled = true, bluetoothConnected = true)
                    val now = System.currentTimeMillis()
                    if (now - lastBtAlertMs > 15_000L) {
                        lastBtAlertMs = now
                        onBluetoothDeviceConnected()
                    }
                }
                BluetoothDevice.ACTION_ACL_DISCONNECTED -> refreshBluetooth()
                BluetoothAdapter.ACTION_STATE_CHANGED,
                BluetoothAdapter.ACTION_CONNECTION_STATE_CHANGED -> refreshBluetooth()
            }
        }
    }

    fun start() {
        refreshNetwork()
        refreshBluetooth()
        if (!networkRegistered) {
            runCatching {
                val req = NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .build()
                cm.registerNetworkCallback(req, networkCallback)
                networkRegistered = true
            }
        }
        if (!btReceiverRegistered) {
            runCatching {
                val filter = IntentFilter().apply {
                    addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
                    addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
                    addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
                    addAction(BluetoothAdapter.ACTION_CONNECTION_STATE_CHANGED)
                }
                context.registerReceiver(btReceiver, filter)
                btReceiverRegistered = true
            }
        }
    }

    fun stop() {
        if (networkRegistered) {
            runCatching { cm.unregisterNetworkCallback(networkCallback) }
            networkRegistered = false
        }
        if (btReceiverRegistered) {
            runCatching { context.unregisterReceiver(btReceiver) }
            btReceiverRegistered = false
        }
    }

    fun refreshAll() {
        refreshNetwork()
        refreshBluetooth()
    }

    private fun refreshNetwork() {
        runCatching {
            val active = cm.activeNetwork
            val caps = active?.let { cm.getNetworkCapabilities(it) }
            val hasWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
            val hasInternet = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
            _state.value = _state.value.copy(
                wifiConnected = hasWifi,
                internetOnline = hasInternet
            )
        }
    }

    @SuppressLint("MissingPermission")
    private fun refreshBluetooth() {
        runCatching {
            val mgr = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            val adapter = mgr?.adapter
            val enabled = adapter?.isEnabled == true
            val connected = if (enabled && adapter != null) {
                val a2dp = adapter.getProfileConnectionState(BluetoothProfile.A2DP) == BluetoothProfile.STATE_CONNECTED
                val hfp = adapter.getProfileConnectionState(BluetoothProfile.HEADSET) == BluetoothProfile.STATE_CONNECTED
                a2dp || hfp
            } else false
            _state.value = _state.value.copy(
                bluetoothEnabled = enabled,
                bluetoothConnected = connected
            )
        }.onFailure {
            // Safely ignore missing BLUETOOTH_CONNECT permission on Android 12+
            _state.value = _state.value.copy(bluetoothConnected = false)
        }
    }
}
