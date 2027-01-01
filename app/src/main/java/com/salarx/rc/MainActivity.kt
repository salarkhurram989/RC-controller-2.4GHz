package com.salarx.rc

import android.Manifest
import android.app.Activity
import android.bluetooth.*
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.*
import java.util.UUID
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private val spp = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    private var socket: BluetoothSocket? = null
    private var output: java.io.OutputStream? = null
    private lateinit var status: TextView
    private lateinit var picker: Spinner
    private lateinit var steeringBar: SeekBar
    private lateinit var throttleBar: SeekBar
    private var devices = listOf<BluetoothDevice>()
    private var steering = 0
    private var throttle = 0
    private val handler = Handler(Looper.getMainLooper())
    private val heartbeat = object : Runnable {
        override fun run() {
            if (output != null) {
                sendAxes()
                handler.postDelayed(this, 150)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = 0xff0c0f13.toInt()
        window.navigationBarColor = 0xff0c0f13.toInt()

        val root = LinearLayout(this).apply {
            orientation = 1
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(18, 24, 18, 18)
            setBackgroundColor(0xff0c0f13.toInt())
        }
        fun text(value: String, size: Float = 16f) = TextView(this).apply {
            text = value
            textSize = size
            gravity = Gravity.CENTER
            setTextColor(-1)
            setPadding(5, 9, 5, 9)
        }

        root.addView(text("SALARX  /  RC CONTROLLER", 23f))
        root.addView(text("Y882x • 1:24 DRIFT CAR • 2.4GHz", 13f).apply {
            setTextColor(0xff20c8df.toInt())
        })
        status = text("DISCONNECTED • Pair your bridge first", 13f)
        root.addView(status)
        picker = Spinner(this)
        root.addView(picker)
        root.addView(Button(this).apply {
            text = "CONNECT BLUETOOTH BRIDGE"
            setOnClickListener { connectBridge() }
        })

        root.addView(text("STEERING  •  LEFT  ←  CENTER  →  RIGHT", 14f))
        steeringBar = SeekBar(this).apply {
            max = 200
            progress = 100
        }
        root.addView(steeringBar)
        steeringBar.setOnSeekBarChangeListener(axisListener { steering = it })

        root.addView(text("THROTTLE  •  REVERSE  ←  STOP  →  FORWARD", 14f))
        throttleBar = SeekBar(this).apply {
            max = 200
            progress = 100
        }
        root.addView(throttleBar)
        throttleBar.setOnSeekBarChangeListener(axisListener { throttle = it })

        root.addView(Button(this).apply {
            text = "CENTER STEERING + STOP"
            setOnClickListener {
                steering = 0
                throttle = 0
                steeringBar.progress = 100
                throttleBar.progress = 100
                sendAxes()
            }
        })
        root.addView(text(
            "Workaround mode: a compatible ESP32 Bluetooth bridge operates the original remote externally. The original remote sends its own 2.4GHz signal.",
            12f
        ).apply { setTextColor(0xff20c8df.toInt()) })
        root.addView(text(
            "This app does not transmit the car's 2.4GHz protocol directly. External actuator hardware and careful calibration are required.",
            12f
        ).apply { setTextColor(0xffffc45c.toInt()) })
        root.addView(Button(this).apply {
            text = "DISCONNECT"
            setOnClickListener {
                steering = 0
                throttle = 0
                sendAxes()
                closeLink()
                status.text = "DISCONNECTED"
            }
        })

        setContentView(ScrollView(this).apply { addView(root) })
        loadPaired()
    }

    private fun axisListener(update: (Int) -> Unit) =
        object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar?, progress: Int, fromUser: Boolean) {
                update(progress - 100)
                sendAxes()
            }
            override fun onStartTrackingTouch(bar: SeekBar?) {}
            override fun onStopTrackingTouch(bar: SeekBar?) {}
        }

    private fun loadPaired() {
        if (Build.VERSION.SDK_INT >= 31 &&
            checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.BLUETOOTH_CONNECT), 7)
            return
        }
        val adapter = BluetoothAdapter.getDefaultAdapter()
        if (adapter == null) {
            status.text = "Bluetooth unavailable"
            return
        }
        devices = try { adapter.bondedDevices.toList() } catch (_: Exception) { emptyList() }
        picker.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            devices.map { it.name ?: it.address }
        )
        if (devices.isEmpty()) status.text = "Pair your bridge in Android Bluetooth settings first"
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 7 && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            loadPaired()
        } else if (requestCode == 7) {
            status.text = "Bluetooth permission denied"
        }
    }

    private fun connectBridge() {
        val device = devices.getOrNull(picker.selectedItemPosition) ?: run {
            status.text = "No paired bridge"
            return
        }
        status.text = "CONNECTING…"
        thread {
            try {
                BluetoothAdapter.getDefaultAdapter()?.cancelDiscovery()
                val newSocket = device.createRfcommSocketToServiceRecord(spp)
                newSocket.connect()
                socket = newSocket
                output = newSocket.outputStream
                runOnUiThread {
                    status.text = "CONNECTED • " + (device.name ?: device.address)
                    handler.removeCallbacks(heartbeat)
                    handler.post(heartbeat)
                }
                sendAxes()
            } catch (error: Exception) {
                closeLink()
                runOnUiThread {
                    status.text = "Connection failed: " + (error.message ?: "check bridge")
                }
            }
        }
    }

    private fun sendAxes() {
        send("C,$steering,$throttle")
    }

    @Synchronized
    private fun send(command: String) {
        try {
            output?.write((command + "\n").toByteArray())
            output?.flush()
        } catch (_: Exception) {}
    }

    private fun closeLink() {
        handler.removeCallbacks(heartbeat)
        try { output?.close() } catch (_: Exception) {}
        try { socket?.close() } catch (_: Exception) {}
        output = null
        socket = null
    }

    override fun onDestroy() {
        steering = 0
        throttle = 0
        sendAxes()
        closeLink()
        super.onDestroy()
    }
}
