package com.rayneo.kugelbahn2

import android.app.Activity
import android.app.Application
import android.opengl.GLSurfaceView
import android.os.Bundle
import android.util.Log
import android.view.*
import com.ffalcon.mercury.android.sdk.MercurySDK
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.math.*

class BahnApp:Application() {
    override fun onCreate(){ super.onCreate();MercurySDK.init(this) }
}
class MainActivity:Activity(),GLSurfaceView.Renderer {
    private lateinit var view: GLSurfaceView
    private lateinit var stage: StageSound
    private lateinit var painter: Painter
    private lateinit var pose: Pose
    private lateinit var g: Gallery
    private val queue=ConcurrentLinkedQueue<Command>()
    private val temple=Temple{queue.add(it)}
    private val prefs by lazy {getSharedPreferences("cabinet",MODE_PRIVATE)}
    private var last=0L
    private var checkAt=0L
    private var frames=0
    private var warmer: Thread?=null
    override fun onCreate(saved: Bundle?) {
        super.onCreate(saved)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        pose=Pose(this)
        stage=StageSound(this)
        val config=Gallery.defaults.copyOf()
        for(i in config.indices)config[i]=prefs.getInt("p$i",config[i]).mod(Gallery.values[i].size)
        g=Gallery(config).apply{openIntro()}
        view=GLSurfaceView(this).apply{
            setEGLContextClientVersion(3)
            setEGLConfigChooser(8,8,8,0,0,0)
            preserveEGLContextOnPause=true
            setRenderer(this@MainActivity)
            isSoundEffectsEnabled=false
        }
        setContentView(view)
        warmer=Thread({
            android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND)
            for(i in Run.entries.indices){ if(Thread.currentThread().isInterrupted) break;g.warm(i) }
        },"Course cache").also{it.start()}
    }
    override fun onWindowFocusChanged(f: Boolean) {
        super.onWindowFocusChanged(f)
        if(f) {
            if(android.os.Build.VERSION.SDK_INT<30) {
                @Suppress("DEPRECATION")
                window.decorView.systemUiVisibility=5894
            } else window.insetsController?.apply{
                systemBarsBehavior=WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                hide(WindowInsets.Type.systemBars())
            }
        }
    }
    override fun onDestroy(){warmer?.interrupt();super.onDestroy()}
    override fun onResume(){super.onResume();last=0;checkAt=0;stage.start();pose.start();view.onResume()}
    override fun onPause(){temple.reset();view.onPause();stage.stop();pose.stop();super.onPause()}
    override fun dispatchTouchEvent(e: MotionEvent)=temple.touch(e)
    override fun dispatchGenericMotionEvent(e: MotionEvent)=when(e.actionMasked) {
        MotionEvent.ACTION_DOWN,MotionEvent.ACTION_MOVE,MotionEvent.ACTION_UP,MotionEvent.ACTION_CANCEL -> temple.touch(e)
        else -> super.dispatchGenericMotionEvent(e)
    }
    override fun dispatchKeyEvent(e: KeyEvent)=temple.key(e) || super.dispatchKeyEvent(e)
    override fun onSurfaceCreated(gl: GL10?,config: EGLConfig?) {painter=Painter(assets)}
    override fun onSurfaceChanged(gl: GL10?,w: Int,h: Int)=painter.size(w,h)
    override fun onDrawFrame(gl: GL10?) {
        val now=System.nanoTime()
        val dt=if(last==0L) .016 else ((now-last)*1e-9).coerceIn(.001,.08)
        last=now
        val rev=g.change
        while(true) {
            val action=queue.poll()?:break
            g.command(action)
            stage.select(action==Command.TAP || action==Command.DOUBLE)
            if(BuildConfig.DEBUG)Log.i("Kugel","$action ${g.page} ${g.selection} ${g.course.run} ${g.lens}")
        }
        if(rev!=g.change) {
            val edit=prefs.edit()
            for(i in g.options.indices)edit.putInt("p$i",g.options[i])
            edit.apply()
        }
        if(g.center){pose.center();g.center=false}
        if(g.exit){g.exit=false;runOnUiThread{finish()}}
        val k=1-exp(-dt*12)
        g.yaw+=(pose.yaw-g.yaw)*k;g.pitch+=(pose.pitch-g.pitch)*k
        val step=if(g.intro) (stage.introClock(g.introSerial)-g.introTime).coerceAtLeast(0.0) else dt
        g.advance(step){device,n,pos->stage.hit(device,n,g.camera.pan(pos))}
        stage.frame(g)
        painter.render(g)
        if(BuildConfig.DEBUG) {
            frames++
            if(now-checkAt>4000000000L) {
                if(checkAt>0) Log.i("Kugel","%.1f fps  %s  %s".format(frames*1e9/(now-checkAt),g.course.run,g.lens))
                frames=0;checkAt=now
            }
        }
    }
}
