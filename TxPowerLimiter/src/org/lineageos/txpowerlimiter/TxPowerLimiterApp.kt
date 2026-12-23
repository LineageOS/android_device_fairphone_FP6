/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.txpowerlimiter

import android.app.Application
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.net.wifi.WifiManager
import android.os.Handler
import android.os.HandlerExecutor
import android.os.HandlerThread
import android.telephony.TelephonyCallback
import android.telephony.TelephonyManager
import android.util.Log
import com.qualcomm.qcrilhook.QcRilHook
import com.qualcomm.qcrilhook.QcRilHookCallback
import java.nio.ByteBuffer
import java.nio.ByteOrder

class TxPowerLimiterApp : Application(), QcRilHookCallback {
    private val audioManager by lazy { getSystemService(AudioManager::class.java)!! }
    private val bluetoothManager by lazy { getSystemService(BluetoothManager::class.java)!! }
    private val telephonyManager by lazy { getSystemService(TelephonyManager::class.java)!! }
    private val wifiManager by lazy { getSystemService(WifiManager::class.java)!! }

    private val handler = Handler(HandlerThread(TAG).apply { start() }.looper)
    private val executor = HandlerExecutor(handler)

    private lateinit var qcRilHook: QcRilHook

    private val broadcastReceiver =
        object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) = updateState()
        }

    private val telephonyCallback =
        object : TelephonyCallback(), TelephonyCallback.RadioPowerStateListener {
            override fun onRadioPowerStateChanged(state: Int) {
                if (state == TelephonyManager.RADIO_POWER_ON) {
                    updateState()
                }
            }
        }

    override fun onCreate() {
        super.onCreate()

        qcRilHook = QcRilHook(this, this)

        audioManager.addOnModeChangedListener(executor) { updateState() }
        audioManager.addOnCommunicationDeviceChangedListener(executor) { updateState() }
        telephonyManager.registerTelephonyCallback(executor, telephonyCallback)
        registerReceiver(
            broadcastReceiver,
            IntentFilter().apply {
                addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
                addAction(WifiManager.WIFI_AP_STATE_CHANGED_ACTION)
                addAction(WifiManager.WIFI_STATE_CHANGED_ACTION)
            },
            null,
            handler,
        )
    }

    override fun onQcRilHookReady() {
        handler.post { updateState() }
    }

    override fun onQcRilHookDisconnected() {}

    private fun updateState() {
        var state = 0
        if (wifiManager.isWifiApEnabled) {
            state = state or STATE_HOTSPOT
        }
        if (isEarpieceInUse()) {
            state = state or STATE_EARPIECE
        }
        if (wifiManager.isWifiEnabled || bluetoothManager.adapter?.isEnabled == true) {
            state = state or STATE_WIFI_BT
        }

        Log.d(TAG, "Setting state $state")
        val payload =
            ByteBuffer.allocate(2 * Int.SIZE_BYTES + 1)
                .order(ByteOrder.nativeOrder())
                .putInt(state)
                .putInt(0 /* compatibilityKey */)
                .put(0 /* compatibilityKeyValid */)
                .array()
        qcRilHook.sendQcRilHookMsg(QCRIL_EVT_HOOK_SET_TRANSMIT_POWER, payload).exception?.let {
            Log.e(TAG, "Failed to set state $state", it)
        }
    }

    private fun isEarpieceInUse() =
        audioManager.mode in CALL_MODES &&
            audioManager.communicationDevice?.type == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE

    companion object {
        private const val TAG = "TxPowerLimiter"

        private const val QCRILHOOK_BASE = 0x80000
        private const val QCRIL_EVT_HOOK_SET_TRANSMIT_POWER = QCRILHOOK_BASE + 201

        private const val STATE_HOTSPOT = 1 shl 0
        private const val STATE_EARPIECE = 1 shl 1
        private const val STATE_WIFI_BT = 1 shl 2

        private val CALL_MODES =
            setOf(AudioManager.MODE_IN_CALL, AudioManager.MODE_IN_COMMUNICATION)
    }
}
