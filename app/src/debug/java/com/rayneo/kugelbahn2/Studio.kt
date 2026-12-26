package com.rayneo.kugelbahn2

import android.app.Activity
import android.graphics.Bitmap
import android.opengl.GLES30.*
import android.opengl.GLSurfaceView
import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import java.io.*
import java.nio.*
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.*

/** Deterministic debug shoot on the glasses. Only the left viewport of our own
 * renderer is read. No microphone, screen capture permission or system audio. */
class Studio:Activity(),GLSurfaceView.Renderer {
    private lateinit var view: GLSurfaceView
    private lateinit var mixer: StageSound
    private lateinit var painter: Painter
    private lateinit var gallery: Gallery
    private lateinit var video: BufferedOutputStream
    private lateinit var sound: BufferedOutputStream
    private val pixels=ByteBuffer.allocateDirect(640*480*4)
    private val image=Bitmap.createBitmap(640,480,Bitmap.Config.ARGB_8888)
    private val pcm=ByteBuffer.allocate(3200*4).order(ByteOrder.LITTLE_ENDIAN)
    private val chunk=FloatArray(640)
    private var frame=0
    private val cuts=intArrayOf(0,144,216,360,504,648,792,864,1008)
    private val tourReel by lazy{intent.getBooleanExtra("tour",false)}
    private val arcadeReel by lazy{intent.getBooleanExtra("arcade",false)}
    private val lightReel by lazy{intent.getBooleanExtra("light",false)}
    private val totalFrames get()=if(lightReel) 1530 else if(arcadeReel) 1080 else if(tourReel) 1560 else cuts.last()
    private val expansionReel by lazy{intent.getBooleanExtra("expansion",false)}
    private val spotlight by lazy{intent.getBooleanExtra("spotlight",false)}
    private val runs=intArrayOf(0,0,1,2,3,4,0,0)
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        video=File(cacheDir,"film.mjpg").outputStream().buffered(524288)
        sound=File(cacheDir,"film.f32").outputStream().buffered()
        mixer=StageSound(this)
        gallery=Gallery(Gallery.defaults.copyOf().also{if(spotlight)it[0]=Run.STEAM.ordinal else if(expansionReel)it[0]=Run.VIADUCT.ordinal else if(tourReel)it[0]=Run.GRAND.ordinal else if(arcadeReel)it[0]=Run.PIXEL.ordinal else if(lightReel)it[0]=Run.COSMOS.ordinal})
        gallery.film=!spotlight
        if(tourReel) gallery.banner=1.95
        gallery.options[4]=0
        if(spotlight)gallery.openIntro()
        view=GLSurfaceView(this).apply{
            setEGLContextClientVersion(3)
            setEGLConfigChooser(8,8,8,0,0,0)
            setRenderer(this@Studio)
        }
        setContentView(view)
    }
    override fun onSurfaceCreated(gl: GL10?,config: EGLConfig?) {
        painter=Painter(assets)
        mixer.load()
    }
    override fun onSurfaceChanged(gl: GL10?,w: Int,h: Int){check(w==1280 && h==480);painter.size(w,h)}
    override fun onPause(){view.onPause();super.onPause()}
    override fun onResume(){super.onResume();view.onResume()}
    override fun onDestroy(){video.close();sound.close();super.onDestroy()}
    private fun machines(g: Gallery) {
        val j=cuts.indexOfLast{it<=frame}
        val age=frame-cuts[j]
        val u=age.toDouble()/(cuts[j+1]-cuts[j])
        if(age==0) {
            if(g.course.run.ordinal!=runs[j]) {
                g.page=Page.TRACKS;g.selection=runs[j];g.command(Command.TAP)
            }
            g.change++
            g.banner=if(j==1 || j==6) 0.0 else 2.6
            g.options[3]=if(j==1 || j==6) 0 else 1
            Log.i("Kugel","Take $j  ${g.course.run}")
        }
        fun lens(q: V,r: Double,a: Double,e: Double): Camera =
            Camera(q+v(sin(a)*cos(e),sin(e),cos(a)*cos(e))*r,q,2.44)
        val cam=when(j) {
            0 -> lens(v(-.06,-.37,.0),14.6-u*1.32,-.42+u*.69,.32+u*.12)
            1 -> lens(v(-3.13,.1,-2),8.78-u*1.54,-.5+u*.64,.2)
            2 -> lens(v(.2,-.27,-.32),14.4-u*3.83,.33-.65*u,.35+.23*u)
            3 -> g.course.observatory(g.t)
            4 -> lens(v(.63+1.03*u,.55*u,-.67),14.65-u*5.1,-.55+.36*u,.32-.11*u)
            5 -> lens(v(-.4+u*1.68,.0,0),14.56-u*5.35,.26-.94*u,.48+.34*u)
            6 -> lens(v(3.18,.0,1.1),6.6,.63+u*.71,.42+.21*u)
            else -> lens(v(.58-.62*u,-.27,0),9.2+u*5.37,.51-.77*u,.43-.17*u)
        }
        g.advance(1.0/30){d,n,p->mixer.hit(d,n,cam.pan(p))}
        g.camera=cam
    }
    private fun highlights(g: Gallery) {
        when(frame) {
            540 -> {g.t=0.0;g.command(Command.NEXT)}
            738 -> {g.command(Command.NEXT);g.command(Command.NEXT)}
            858 -> repeat(3){g.command(Command.PREVIOUS)}
        }
        if(frame%90==0)Log.i("Kugel","Highlights $frame ${g.page} ${g.lens}")
        g.advance(if(frame==0) 0.0 else 1.0/30){d,n,p->mixer.hit(d,n,g.camera.pan(p))}
        if(frame>=858) {
            val u=(frame-858)/150.0
            val q=v(-.53+.53*u,-.44,.02)
            val a=.49-.72*u
            val b=.21+.18*u
            g.camera=Camera(q+v(sin(a)*cos(b),sin(b),cos(a)*cos(b))*(8.41+6*u),q,2.49)
        }
    }
    private fun expansion(g: Gallery) {
        fun shot(q: V,r: Double,a: Double,e: Double): Camera =
            Camera(q+v(sin(a)*cos(e),sin(e),cos(a)*cos(e))*r,q,2.43)
        when(frame) {
            0 -> g.banner=3.76
            168 -> { g.t=1.31;g.command(Command.NEXT);g.banner=0.0 }
            390 -> { g.command(Command.PREVIOUS);g.t=5.15;g.banner=0.0 }
            540 -> {
                g.page=Page.TRACKS;g.selection=Run.PINS.ordinal;g.command(Command.TAP)
                g.banner=2.48
            }
            717 -> {
                g.t=.86;g.options[3]=0
                g.command(Command.NEXT);g.command(Command.NEXT)
                g.banner=0.0
            }
            906 -> g.options[3]=1
        }
        if(frame%90==0)Log.i("Kugel","Expansion $frame ${g.course.run} ${g.lens}")
        g.advance(1.0/30){d,n,p->mixer.hit(d,n,g.camera.pan(p))}
        when(frame) {
            in 0..167 -> {
                val u=frame/168.0
                g.camera=shot(v(0,-.23,.0),20.78-u*1.54,-.34+u*.49,.32+u*.15)
            }
            in 390..539 -> {
                val u=(frame-390)/150.0
                val p=g.course.sample(g.t).p
                g.camera=shot(p*.72+v(.04,.02,.02),7.24+1.3*u,.69-u*.97,.48+u*.20)
            }
            in 540..716 -> {
                val u=(frame-540)/177.0
                g.camera=shot(v(.08,-.17,0),14.23-u*1.39,.28-u*.47,.47+u*.22)
            }
            in 717..1007 -> {
                val u=ease(((frame-874)/134.0).coerceIn(.0,1.0))
                val p=g.course.sample(g.t).p
                g.camera=shot((p*.8).mix(v(0,-.23,0),u),5.75+8.11*u,-.22+.46*u,.74-.31*u)
            }
        }
    }
    private fun tour(g: Gallery) {
        if(frame==60){g.film=false;g.banner=0.0}
        val t=g.t
        fun shot(target: V,range: Double,az: Double,el: Double): Camera =
            Camera(target+v(sin(az)*cos(el),sin(el),cos(az)*cos(el))*range,target,2.16)
        val ball=g.course.sample(t).p
        val cam=when{
            frame<60 -> shot(v(0,-.45,0),22.8-frame*.032,-.24+.005*frame,.28)
            t<3.32 -> shot(v(-6.90+1.22*t,4.73,-3.9),4.98,-.42+t*.25,.34)
            t<5.48 -> shot(v(-1.09,4.07,-4.08),4.03,.48-(t-3.32)*.33,.49)
            t<7.91 -> shot(v(2.24,3.98,-3.90),4.27,-.74+(t-5.48)*.47,.38)
            t<16.07 -> shot(v(5.54,2.88,-1.60),6.61+.54*cos(t),.33*t-3.50,.56+.57*ease((t-7.91)/8.16))
            t<18.17 -> shot(v(.07,1.20,-1.05),6.53,.11,.93)
            t<21.96 -> shot(v(-4.27,2.06,-1.05),5.58,-.52+(t-18.17)*.26,.35)
            t<25.79 -> shot(v(-6.62,1.59,-1.05),5.53,.25-(t-21.96)*.16,.18)
            t<28.5 -> shot(v(-5.42,-.21,1.31),5.31,.56,1.01)
            t<30.49 -> shot(v(-2.82,.62,4.20),5.78,-.39+(t-28.5)*.32,.15)
            t<32.97 -> shot(v(.96,-1.18,4.70),4.84,.28,.32)
            t<39.91 -> shot(v(5.54,-2.97,2.92),7.67,-.34+.21*(t-32.97),.41)
            t<42.39 -> shot(v(.06,-5.10,-.43),5.91,.04,.82)
            t<43.78 -> shot(ball,6.19,.18,.40)
            else -> shot(v(-8.16,ball.y,-3.90).mix(v(0,-.49,0),ease((t-43.78)/6.16)),
                5.41+16.76*ease((t-43.78)/6.16),-.40+.103*(t-43.78),.21)
        }
        g.advance(if(frame<60) 0.0 else 1.0/30){d,n,p->mixer.hit(d,n,cam.pan(p))}
        g.camera=cam
        if(frame%180==0)Log.i("Kugel","Tour $frame")
    }
    private fun arcade(g: Gallery) {
        if(frame==66){g.film=false;g.banner=0.0}
        val cam=if(frame<66) {
            val az=-.32+.005*frame
            val q=v(.0,.29,.0)
            Camera(q+v(sin(az)*cos(.27),sin(.27),cos(az)*cos(.27))*(21.42-frame*.024),q,2.15)
        } else g.course.arcadeCamera(g.t)
        g.advance(if(frame<66) .0 else 1.0/30){d,n,p->mixer.hit(d,n,cam.pan(p))}
        g.camera=cam
        if(frame%180==0)Log.i("Kugel","Pixel Odyssey $frame")
    }
    private fun lightYears(g: Gallery) {
        if(frame==60){g.film=false;g.banner=0.0}
        val cam=if(frame<60) {
            val q=v(0,.19,-.4)
            val a=.22-frame*.005
            Camera(q+v(sin(a)*cos(.26),sin(.26),cos(a)*cos(.26))*(25.74-frame*.025),q,2.21)
        } else g.course.observatory(g.t)
        g.advance(if(frame<60) .0 else 1.0/30){d,n,p->mixer.hit(d,n,cam.pan(p))}
        g.camera=cam
        if(frame%180==0)Log.i("Kugel","Light Years $frame")
    }
    override fun onDrawFrame(gl: GL10?) {
        if(frame>=totalFrames)return
        val g=gallery
        if(lightReel)lightYears(g) else if(arcadeReel)arcade(g) else if(tourReel)tour(g) else if(expansionReel)expansion(g) else if(spotlight)highlights(g) else machines(g)
        mixer.frame(g)
        pcm.clear()
        val dst=pcm.asFloatBuffer()
        repeat(5) {mixer.mix(chunk);dst.put(chunk)}
        sound.write(pcm.array())
        painter.render(g)
        pixels.clear()
        glReadPixels(0,0,640,480,GL_RGBA,GL_UNSIGNED_BYTE,pixels)
        pixels.rewind()
        image.copyPixelsFromBuffer(pixels)
        check(image.compress(Bitmap.CompressFormat.JPEG,97,video))
        if(++frame==totalFrames) {
            video.close();sound.close();Log.i("Kugel","Reel complete")
            runOnUiThread{finish()}
        }
    }
}
