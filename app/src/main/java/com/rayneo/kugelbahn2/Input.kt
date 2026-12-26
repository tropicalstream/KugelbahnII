package com.rayneo.kugelbahn2

import android.content.Context
import android.hardware.*
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.MotionEvent
import kotlin.math.*

/** The touch pad also emits a key on some firm taps. Delay a single tap, merge twins,
 * and commit at most one horizontal change per stroke, including sparse DOWN/UP swipes. */
class Temple(private val submit: (Command)->Unit) {
    private val handler=Handler(Looper.getMainLooper())
    private var x=0f
    private var y=0f
    private var at=0L
    private var moved=false
    private var down=false
    private var pending=false
    private var last=-1000L
    private var source=0
    private var stroke=-1000L
    private var lastDouble=-1000L
    private val one=Runnable{pending=false;submit(Command.TAP)}
    private fun left(name: String?)=name?.contains("cyttsp6",true)==true
    private fun tap(now: Long,path: Int) {
        if(now-stroke<120 || now-last < (if(path==source) 42 else 240)) return
        val twice=pending && now-last<289
        last=now;source=path
        handler.removeCallbacks(one)
        if(twice) {pending=false;lastDouble=now;submit(Command.DOUBLE)}
        else {pending=true;handler.postDelayed(one,290)}
    }
    fun reset() {handler.removeCallbacks(one);pending=false;down=false}
    fun touch(e: MotionEvent): Boolean {
        if(left(e.device?.name)) {
            if(e.actionMasked==MotionEvent.ACTION_UP) submit(Command.CENTER)
            return true
        }
        when(e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {x=e.x;y=e.y;at=e.eventTime;down=true;moved=false}
            MotionEvent.ACTION_CANCEL -> down=false
            MotionEvent.ACTION_MOVE,MotionEvent.ACTION_UP -> if(down) {
                val dx=e.x-x
                val dy=e.y-y
                if(!moved && abs(dx)>65 && abs(dx)>abs(dy)) {
                    moved=true
                    if(e.eventTime-stroke>120)submit(if(dx>0) Command.NEXT else Command.PREVIOUS)
                    stroke=e.eventTime
                }
                if(e.actionMasked==MotionEvent.ACTION_UP) {
                    if(!moved && max(abs(dx),abs(dy))<54 && e.eventTime-at<460) tap(e.eventTime,1)
                    down=false
                }
            }
        }
        return true
    }
    fun key(e: KeyEvent): Boolean {
        if(left(e.device?.name))return false
        val fire=e.action==KeyEvent.ACTION_DOWN && e.repeatCount==0
        when(e.keyCode) {
            KeyEvent.KEYCODE_BUTTON_A,KeyEvent.KEYCODE_ENTER,KeyEvent.KEYCODE_DPAD_CENTER,KeyEvent.KEYCODE_NUMPAD_ENTER,KeyEvent.KEYCODE_SPACE ->
                if(fire) tap(e.eventTime,2)
            KeyEvent.KEYCODE_BACK,KeyEvent.KEYCODE_ESCAPE -> if(fire && e.eventTime-lastDouble>450) {
                reset();lastDouble=e.eventTime;submit(Command.DOUBLE)
            }
            KeyEvent.KEYCODE_DPAD_RIGHT,KeyEvent.KEYCODE_DPAD_LEFT -> if(fire && e.eventTime-stroke>120) {
                submit(if(e.keyCode==KeyEvent.KEYCODE_DPAD_RIGHT) Command.NEXT else Command.PREVIOUS)
                stroke=e.eventTime
            }
            else -> return false
        }
        return true
    }
}
class Pose(context: Context):SensorEventListener {
    private val manager=context.getSystemService(SensorManager::class.java)
    private val sensor=manager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)?:manager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val now=FloatArray(9)
    private val zero=FloatArray(9)
    private var anchor=true
    @Volatile var yaw=0.0
    @Volatile var pitch=0.0
    fun start(){center();sensor?.let{manager.registerListener(this,it,SensorManager.SENSOR_DELAY_GAME)}}
    fun stop()=manager.unregisterListener(this)
    @Synchronized fun center(){anchor=true;yaw=0.0;pitch=0.0}
    override fun onAccuracyChanged(s: Sensor?,a: Int){}
    @Synchronized override fun onSensorChanged(e: SensorEvent) {
        SensorManager.getRotationMatrixFromVector(now,e.values)
        if(now.any{!it.isFinite()})return
        if(anchor){now.copyInto(zero);anchor=false}
        fun proj(i: Int)=(zero[i]*now[2]+zero[i+3]*now[5]+zero[i+6]*now[8]).toDouble()
        yaw=atan2(-proj(0),proj(2))
        pitch=asin(-proj(1).coerceIn(-1.0,1.0))
    }
}
