package com.rayneo.kugelbahn2

import android.content.Context
import android.media.*
import android.os.Process
import android.util.Log
import java.nio.*
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.math.*

/** All playback shares one 48 kHz clock. Incoming hits carry their position at contact. */
class StageSound(context: Context) {
    private val app=context.applicationContext
    private val res=context.resources
    private val ids=intArrayOf(R.raw.peck,R.raw.snap,R.raw.wind,R.raw.bell,R.raw.metal,R.raw.click,R.raw.skitter,R.raw.title_run,R.raw.bar,R.raw.exhaust,R.raw.meridian,
        R.raw.laser,R.raw.race,R.raw.warp,R.raw.bat,R.raw.jump,R.raw.token,R.raw.packet,R.raw.place,R.raw.credit,R.raw.odyssey,
        R.raw.lightyears,R.raw.gravity,R.raw.stardust,R.raw.pulsar)
    private var bank=emptyArray<ShortArray>()
    private data class Strike(val sound: Int,val pan: Float,val pitch: Float,val gain: Float)
    private class Voice(val hit: Strike,val pcm: ShortArray) {
        var at=0f
        var filtered=0f
        val brightness=if(hit.sound==3) .23f else if(hit.sound==2) .33f else .58f
        val l=hit.gain*sqrt(.5f-.49f*hit.pan)
        val r=hit.gain*sqrt(.5f+.49f*hit.pan)
    }
    private val incoming=ConcurrentLinkedQueue<Strike>()
    private val voices=ArrayList<Voice>()
    private val rates=FloatArray(N)
    private val amp=FloatArray(N)
    private val pans=FloatArray(N)
    private val roll=Array(N){ Roller(it) }
    private class Roller(i: Int) {
        var phase=i*5132f
        var rumble=0f
        var speed=1f
        var volume=0f
        var pan=0f
        var seed=1234567+i*71513
    }
    private val roomL=FloatArray(5291)
    private val roomR=FloatArray(6857)
    private var li=0
    private var ri=0
    private var scoreAt=0
    private var gameAt=0
    @Volatile private var gameTrack=false
    private var blend=0f
    private var spaceAt=0
    private var spaceBlend=0f
    @Volatile private var inSpace=false
    @Volatile private var request=0
    @Volatile private var heard=0
    @Volatile private var introAt=0
    private var introLevel=0f
    @Volatile private var introTarget=0f
    fun introClock(serial: Int): Double {
        if(heard!=serial) return 0.0
        return introAt/96000.0
    }
    @Volatile private var playing=false
    @Volatile private var scoreGain=0f
    @Volatile private var fxGain=0f
    private var music=0f
    private var effects=0f
    private var thread: Thread?=null
    private var duck=0f
    private var strike=0
    private val stairs=floatArrayOf(1f,1.122f,1.26f,1.335f,1.498f,1.682f)
    fun hit(d: Device,n: Int,p: Float) {
        val touch=1f+.104f*sin(++strike*2.39996f)
        fun play(s: Int,rate: Float,gain: Float) { incoming.add(Strike(s,p,rate,gain*touch)) }
        val tune=when(n.mod(6)) {0->.406f;1->.483f;2->.543f;3->.609f;4->.725f;else->.813f}
        when(d) {
            Device.ECHO -> play(17,if(n==1) 1.42f else 1.06f,.194f)
            Device.RELAY -> {
                play(17,.53f+.075f*n,.217f)
                if(n==0 || n==2 || n==6)play(23,if(n==2) 1.51f else 1.05f,.19f)
                if(n==1 || n==3)play(22,1.56f,.19f)
                if(n==5)play(22,.63f,.31f)
            }
            Device.FLYBY -> when(Beacon.entries[n]){
                Beacon.CRAB -> play(24,1f,.245f)
                Beacon.CORE -> play(22,.77f,.27f)
                Beacon.M31 -> play(23,.88f,.228f)
                else -> play(3,.41f+n*.075f,.18f)
            }
            Device.RETURN -> {play(22,1.15f,.205f);play(23,.84f,.185f)}
            Device.TRACE -> play(14,.59f+.22f*n,.32f)
            Device.BAT -> {play(14,if(n%2==0) .89f else 1.26f,.36f);play(5,1.27f,.105f)}
            Device.BLAST -> {play(11,1.58f+n*.23f,.36f);play(18,.72f,.26f)}
            Device.SPRING -> {play(1,.8f,.19f);if(n!=4)play(15,1f-.068f*(n%2),.34f)}
            Device.PRIZE -> play(16,1f+n*.055f,.36f)
            Device.TURBO -> play(12,1.14f+.21f*n,.395f)
            Device.LINK -> play(17,.94f+.16f*n,.34f)
            Device.BUILD -> {play(18,.81f+n*.125f,.43f);play(5,1.46f,.21f)}
            Device.WARP -> play(13,.98f,.31f)
            Device.LIFE -> play(19,1f,.39f)
            Device.STOP -> {play(1,.68f,.43f);play(0,.58f,.26f)}
            Device.SCOOP -> play(1,.60f,.46f)
            Device.TIP -> {play(4,.71f,.25f);play(5,.81f,.30f)}
            Device.IMPACT -> {play(0,1.47f,.60f);play(4,1.32f,.25f)}
            Device.REBOUND -> {play(0,1.22f,.53f);play(4,1.14f,.18f)}
            Device.TUMBLE -> {play(0,.52f+.002f*n,.36f);play(1,.43f,.15f)}
            Device.CANNON -> {play(2,1.27f,.35f);play(1,.37f,.42f);play(3,1.04f,.16f)}
            Device.WORM -> play(5,.78f+.046f*n,.30f)
            Device.CAR -> play(4,.57f,.27f)
            Device.LAND -> play(1,.82f,.43f)
            Device.HOP -> {play(8,stairs[n.mod(stairs.size)],.38f);play(5,1.14f,.17f)}
            Device.STUD -> {play(0,.77f+n*.07f,.48f);play(4,tune,.16f)}
            Device.DRAIN -> {play(2,1.49f,.29f);play(1,.74f,.29f)}
            Device.XYLO -> play(8,stairs[n.mod(stairs.size)],.29f)
            Device.PISTON -> {play(9,touch,.24f);play(1,.37f,.16f)}
            Device.DRUM -> {play(1,.28f,.54f);play(3,tune*.45f,.245f)}
            Device.BELL -> play(3,tune*.75f,.276f)
            Device.SPINNER -> play(2,1.13f*touch,.18f)
            Device.BOOST -> play(2,.54f,.32f)
            Device.PIN -> {
                val pin=Pegboard.pins[n]
                val pitch=.82f+.051f*pin.row
                play(0,pitch,.41f)
                play(8,pitch,.195f)
            }
            Device.PEG -> play(0,.77f+n*.05f,.48f)
            Device.GATE -> play(4,1.05f*touch,.17f)
            Device.BAR -> {play(3,tune*(if(n%3==0) .5f else 1f),.143f);play(5,tune*1.35f,.32f)}
            Device.TUNNEL -> play(6,1.6f,.21f)
            Device.PICKUP -> play(1,.86f,.3f)
            Device.DROP -> play(0,1.26f,.38f)
            Device.RATCHET -> if(gameTrack) {
                play(5,.91f,.15f)
                play(17,.47f+.046f*n,.115f)
            } else play(5,.58f,.15f)
        }
    }
    fun select(confirm: Boolean) {
        incoming.add(if(confirm) Strike(3,0f,.61f,.26f) else Strike(5,0f,1.35f,.22f))
    }
    fun frame(g: Gallery) {
        val live=g.page==Page.SHOW && !g.paused
        val camera=g.camera
        synchronized(roll) {
            for(i in 0 until N) {
                amp[i]=0f
                if(!live || i%g.step!=0) continue
                val b=g.course.sample(g.t+i*g.course.slot)
                val speed=(b.speed*g.tempo).toFloat()
                val distance=(camera.eye-b.p).length.toFloat()
                rates[i]=(.27f+speed*.107f).coerceIn(.32f,1.54f)
                if((!b.air || g.course.run==Run.PINS) && !b.lifted) amp[i]=(.025f+speed*.014f).coerceAtMost(.15f)*(11f/distance.coerceAtLeast(5f))
                pans[i]=camera.pan(b.p)
            }
        }
        gameTrack=g.course.run==Run.PIXEL
        inSpace=g.course.run==Run.COSMOS
        fxGain=g.sound
        introTarget=if(g.intro) g.music*.61f else 0f
        request=if(g.intro) g.introSerial else 0
        scoreGain=g.music*(if(g.intro) 0f else if(live) .83f else if(g.paused && g.page==Page.SHOW) 0f else .23f)
    }
    internal fun mix(buf: FloatArray) {
        while(true) {
            val h=incoming.poll()?:break
            if(voices.size>=40) voices.removeAt(0)
            voices.add(Voice(h,bank[h.sound]))
            duck=max(duck,h.gain*.56f)
        }
        synchronized(roll){
            for(i in 0 until N) {
                val r=roll[i]
                r.pan+=(pans[i]-r.pan)*.27f
                r.speed+=(rates[i]-r.speed)*.18f
                r.volume+=(amp[i]-r.volume)*.18f
            }
        }
        val musicPcm=bank[10]
        val arcade=bank[20]
        val space=bank[21]
        val towardsSpace=inSpace
        val towardsGame=gameTrack
        val serial=request
        val intro=bank[7]
        if(serial!=0 && heard!=serial) {
            introAt=0;heard=serial;introLevel=introTarget
        }
        var cursor=introAt
        val di=(introTarget-introLevel)*2f/buf.size*.21f
        val track=bank[6]
        val step=2f/buf.size
        val dm=(scoreGain-music)*step*.16f
        val ds=(fxGain-effects)*step*.15f
        for(i in buf.indices step 2) {
            var l=0f
            var r=0f
            for(j in voices.lastIndex downTo 0) {
                val v=voices[j]
                val s=v.at.toInt()
                if(s>=v.pcm.lastIndex) {voices.removeAt(j);continue}
                val x=(v.pcm[s]+(v.pcm[s+1]-v.pcm[s])*(v.at-s))*(1f/32768)
                v.filtered+=(x-v.filtered)*v.brightness
                l+=v.filtered*v.l;r+=v.filtered*v.r
                v.at+=v.hit.pitch
            }
            for(b in roll) {
                if(b.volume<.0001f) continue
                b.phase+=b.speed
                if(b.phase>=track.size)b.phase-=track.size
                // Band-limited surface noise under the irregular rail-joint chatter.
                b.seed=b.seed*1664525+1013904223
                b.rumble+=((b.seed*4.656613e-10f)-b.rumble)*(.012f+.038f*b.speed)
                val x=(track[b.phase.toInt()]*(1f/32768)+1.09f*b.rumble)*b.volume
                l+=x*(.7f-.635f*b.pan); r+=x*(.7f+.635f*b.pan)
            }
            val a=roomL[li]
            val b=roomR[ri]
            roomL[li]=l*.23f+b*.38f;roomR[ri]=r*.23f+a*.38f
            if(++li==roomL.size)li=0
            if(++ri==roomR.size)ri=0
            l+=a*.72f+b*.28f;r+=b*.72f+a*.28f
            music+=dm;effects+=ds;duck*=.99983f
            val scale=music*(1f-duck*effects)/32768
            l*=effects;r*=effects
            introLevel+=di
            if(serial!=0 || introLevel>.0001f){
                if(cursor<intro.size){
                    l+=intro[cursor++]*introLevel/32768
                    r+=intro[cursor++]*introLevel/32768
                }
            }
            if(serial==0 || music>.0001f){
                // A short crossfade prevents a step at the menu selection boundary.
                blend=if(towardsGame) min(1f,blend+.000068f) else max(0f,blend-.000068f)
                spaceBlend=if(towardsSpace) min(1f,spaceBlend+.000068f) else max(0f,spaceBlend-.000068f)
                val main=max(0f,1f-blend-spaceBlend)
                if(spaceBlend>0f){
                    l+=space[spaceAt++]*scale*spaceBlend
                    r+=space[spaceAt++]*scale*spaceBlend
                    if(spaceAt==space.size)spaceAt=0
                } else spaceAt=0
                if(main>0f){
                    l+=musicPcm[scoreAt++]*scale*main
                    r+=musicPcm[scoreAt++]*scale*main
                    if(scoreAt==musicPcm.size) scoreAt=0
                }
                if(blend>0f){
                    l+=arcade[gameAt++]*scale*blend
                    r+=arcade[gameAt++]*scale*blend
                    if(gameAt==arcade.size) gameAt=0
                } else gameAt=0
            }
            buf[i]=l/(1f+.31f*abs(l)).coerceAtLeast(abs(l)*1.045f)
            buf[i+1]=r/(1f+.31f*abs(r)).coerceAtLeast(abs(r)*1.045f)
        }
        introAt=cursor
    }
    internal fun load() {
        if(bank.isEmpty()) bank=Array(ids.size){i->
            // All PCM resources are uncompressed. Read directly into the final sample
            // bank in small blocks to avoid a second 18 MB copy while GL warms up.
            res.openRawResourceFd(ids[i]).use { fd->
                val pcm=ShortArray((fd.length/2).toInt())
                val bytes=ByteArray(65536)
                val samples=ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
                java.io.DataInputStream(fd.createInputStream()).use{stream->
                    var pos=0
                    while(pos<pcm.size){
                        val n=min(pcm.size-pos,bytes.size/2)
                        stream.readFully(bytes,0,n*2)
                        samples.rewind()
                        samples.get(pcm,pos,n)
                        pos+=n
                    }
                }
                pcm
            }
        }
    }
    // The title uses a single stereo file. Exercise the rolling and event paths
    // before play() so the first live hits don't trigger cold ART compilation on
    // the deadline. Use separate cursors, queues and reverb with the same PCM bank.
    private fun warmMixer(context: Context){
        val dry=StageSound(context)
        dry.bank=bank
        dry.inSpace=true
        dry.scoreGain=.5f
        dry.fxGain=1f
        dry.amp.fill(.08f)
        dry.rates.fill(1f)
        val block=FloatArray(768)
        repeat(80){
            if(it%15==0)dry.hit(Device.RELAY,0,.4f)
            dry.mix(block)
        }
    }
    fun start() {
        if(playing)return
        playing=true
        thread=Thread({
            val first=bank.isEmpty()
            load()
            if(first)warmMixer(app)
            Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
            val format=AudioFormat.Builder().setSampleRate(48000).setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                .setEncoding(AudioFormat.ENCODING_PCM_FLOAT).build()
            val minBytes=AudioTrack.getMinBufferSize(48000,AudioFormat.CHANNEL_OUT_STEREO,AudioFormat.ENCODING_PCM_FLOAT)
            val out=AudioTrack.Builder().setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()).setAudioFormat(format)
                .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY).setBufferSizeInBytes(max(minBytes,12288)).build()
            try {
                val buf=FloatArray(768)
                // Prime the stream before starting the hardware clock.
                repeat((out.bufferSizeInFrames/384).coerceAtLeast(1)) {
                    mix(buf)
                    out.write(buf,0,buf.size,AudioTrack.WRITE_NON_BLOCKING)
                }
                out.play()
                var faults=0
                while(playing) {
                    val at=if(BuildConfig.DEBUG) System.nanoTime() else 0L
                    mix(buf)
                    if(BuildConfig.DEBUG && System.nanoTime()-at>8000000)
                        Log.w("Kugel","Mix took ${(System.nanoTime()-at)/1000000} ms")
                    if(out.write(buf,0,buf.size,AudioTrack.WRITE_BLOCKING)<0) break
                    if(BuildConfig.DEBUG && out.underrunCount!=faults){
                        faults=out.underrunCount
                        Log.w("Kugel","Audio underrun count $faults")
                    }
                }
                if(BuildConfig.DEBUG)Log.i("Kugel","Stereo output ${out.sampleRate} Hz, underruns ${out.underrunCount}")
                out.pause();out.flush()
            } finally {out.release()}
        },"Marble audio").also{it.start()}
    }
    fun stop() {playing=false;thread?.join();thread=null;incoming.clear();voices.clear()}
}
