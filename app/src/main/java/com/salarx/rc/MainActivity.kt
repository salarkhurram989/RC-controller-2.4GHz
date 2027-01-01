package com.salarx.rc
import android.Manifest
import android.app.Activity
import android.bluetooth.*
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.MotionEvent
import android.widget.*
import java.util.UUID
import kotlin.concurrent.thread

class MainActivity : Activity() {
 private val spp=UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
 private var socket:BluetoothSocket?=null
 private var output:java.io.OutputStream?=null
 private lateinit var status:TextView
 private lateinit var picker:Spinner
 private var devices=listOf<BluetoothDevice>()
 override fun onCreate(savedInstanceState:Bundle?){
  super.onCreate(savedInstanceState)
  window.statusBarColor=0xff0c0f13.toInt(); window.navigationBarColor=0xff0c0f13.toInt()
  val root=LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER_HORIZONTAL;setPadding(18,24,18,18);setBackgroundColor(0xff0c0f13.toInt())}
  fun text(t:String,n:Float=16f)=TextView(this).apply{text=t;textSize=n;gravity=Gravity.CENTER;setTextColor(-1);setPadding(5,9,5,9)}
  root.addView(text("SALARX  /  RC CONTROLLER",23f))
  root.addView(text("Y882x • 1:24 DRIFT CAR",13f).apply{setTextColor(0xff20c8df.toInt())})
  status=text("DISCONNECTED • Pair a Bluetooth bridge",13f);root.addView(status)
  picker=Spinner(this);root.addView(picker)
  root.addView(Button(this).apply{text="CONNECT BLUETOOTH BRIDGE";setOnClickListener{connectBridge()}})
  root.addView(text("STEERING",14f))
  val row=LinearLayout(this).apply{gravity=Gravity.CENTER}
  row.addView(control("◀ LEFT","L"));row.addView(control("STOP","S"));row.addView(control("RIGHT ▶","R"));root.addView(row)
  root.addView(text("THROTTLE",14f))
  val row2=LinearLayout(this).apply{gravity=Gravity.CENTER}
  row2.addView(control("▲ FORWARD","F"));row2.addView(control("▼ REVERSE","B"));root.addView(row2)
  root.addView(text("Release each control to send STOP. Test with drive wheels safely raised.",12f))
  root.addView(text("COMPATIBILITY: Bluetooth SPP bridge interface only. The car's proprietary 2.4GHz protocol is not yet identified.",12f).apply{setTextColor(0xffffc45c.toInt())})
  root.addView(Button(this).apply{text="DISCONNECT";setOnClickListener{send("S");closeLink();status.text="DISCONNECTED"}})
  setContentView(ScrollView(this).apply{addView(root)})
  loadPaired()
 }
 private fun control(title:String,command:String)=Button(this).apply{text=title;setOnTouchListener{_,e->when(e.action){MotionEvent.ACTION_DOWN->send(command);MotionEvent.ACTION_UP,MotionEvent.ACTION_CANCEL->send("S")};true}}
 private fun loadPaired(){
  if(Build.VERSION.SDK_INT>=31&&checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)!=PackageManager.PERMISSION_GRANTED){requestPermissions(arrayOf(Manifest.permission.BLUETOOTH_CONNECT),7);return}
  val a=BluetoothAdapter.getDefaultAdapter()
  if(a==null){status.text="Bluetooth unavailable";return}
  devices=try{a.bondedDevices.toList()}catch(_:Exception){emptyList()}
  picker.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,devices.map{it.name?:it.address})
  if(devices.isEmpty())status.text="Pair your bridge in Android Bluetooth settings first"
 }
 override fun onRequestPermissionsResult(r:Int,p:Array<out String>,g:IntArray){super.onRequestPermissionsResult(r,p,g);if(r==7&&g.firstOrNull()==PackageManager.PERMISSION_GRANTED)loadPaired()else status.text="Bluetooth permission denied"}
 private fun connectBridge(){
  val d=devices.getOrNull(picker.selectedItemPosition)?:run{status.text="No paired bridge";return}
  status.text="CONNECTING…"
  thread{try{BluetoothAdapter.getDefaultAdapter()?.cancelDiscovery();val s=d.createRfcommSocketToServiceRecord(spp);s.connect();socket=s;output=s.outputStream;runOnUiThread{status.text="CONNECTED • "+(d.name?:d.address)};send("S")}catch(e:Exception){closeLink();runOnUiThread{status.text="Connection failed: "+(e.message?:"check bridge")}}}
 }
 @Synchronized private fun send(c:String){try{output?.write((c+"\n").toByteArray());output?.flush()}catch(_:Exception){}}
 private fun closeLink(){try{output?.close()}catch(_:Exception){};try{socket?.close()}catch(_:Exception){};output=null;socket=null}
 override fun onDestroy(){send("S");closeLink();super.onDestroy()}
}
