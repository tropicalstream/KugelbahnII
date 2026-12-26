package com.rayneo.kugelbahn2

import kotlin.math.*

enum class Command { NEXT, PREVIOUS, TAP, DOUBLE, CENTER }
enum class Page { SHOW, SETTINGS, TRACKS, VIEWS, INTRO }
// Ordinals are persisted. Keep the first six compatible with 2.0.
enum class Lens(val label: String, val description: String) {
    DISPLAY("Showcase","The whole machine, gently turning"),
    FOLLOW("Marble cam","Follow the silver marble from outside"),
    TOP("Bird’s eye","See the crossings from above"),
    ORBIT("Orbit","Travel all the way around the machine"),
    DETAIL("Lift study","The return mechanism up close"),
    DIRECTOR("Director","Automatic cuts for each machine"),
    RIDER("Ball POV","Look forward from inside the silver marble"),
    TRACKSIDE("Trackside","Watch marbles sweep past a fixed camera")
}
const val INTRO_SECONDS=12.0
// SoundPool callbacks for level 1 of TapKugelbahn, in the original 120 Hz clock.
val titleStrikes=intArrayOf(381,408,434,460,486,512)
fun titlePulse(t: Double): Double {
    val tick=t*120
    val last=titleStrikes.lastOrNull{it<=tick} ?: 229
    return if(tick>=last) exp(-(tick-last)*.077) else 0.0
}
class Gallery(private val prefs: IntArray) {
    companion object {
        val views=listOf(Lens.DISPLAY,Lens.RIDER,Lens.FOLLOW,Lens.TRACKSIDE,Lens.TOP,Lens.ORBIT,Lens.DETAIL,Lens.DIRECTOR)
        val rows=listOf("New track","View","Marbles","Speed","Depth","Effects","Sound","Music","Head motion","Replay intro","Resume","Exit")
        val values=listOf(Run.entries.map{it.title},Lens.entries.map{it.label},listOf("One","Two","Four","Eight"),
            listOf("Slow","Normal","Fast"),listOf("Flat","Soft","Deep","Extra"),listOf("Low","Full"),
            listOf("Off","Soft","Medium","Full"),listOf("Off","Soft","Medium","Full"),listOf("Off","On"))
        val defaults=intArrayOf(0,0,0,1,2,1,3,2,1)
    }
    // Extra marbles are temporary and never carry over from another run.
    init { prefs[2]=0 }
    val options get()=prefs
    val lens get()=Lens.entries[prefs[1]]
    val step get()=8 shr prefs[2]
    val riding get()=lens==Lens.RIDER && !intro
    val tempo get()=when(prefs[3]) {0 -> .53;1 -> 1.0;else -> 1.39}*(if(riding) .42 else 1.0)
    val separation get()=prefs[4]*(if(riding) .008 else .014)
    val effects get()=prefs[5]==1
    val sound get()=prefs[6]/3f
    val music get()=prefs[7]/3f
    val head get()=prefs[8]==1
    private val collection=Run.entries.map{lazy{Sculpture(Course(it))}}
    private val emblem by lazy {Sculpture(Course(Run.ORRERY),title=true)}
    private val rides=Run.entries.map{lazy{Ride(collection[it.ordinal].value.c)}}
    val sculpture get()=if(intro) emblem else collection[prefs[0]].value
    fun warm(i: Int){collection[i].value}
    val course get()=collection[prefs[0]].value.c
    var page=Page.SHOW
    val intro get()=page==Page.INTRO
    var introTime=0.0
    var introSerial=0
    var selection=0
    var t=0.0
    var elapsed=0.0
    var paused=false
    var score=0
        private set
    val caption: String?
        get(){
            if(page!=Page.SHOW || paused || film) return null
            val time=t.wrap(course.lap)
            if(course.run==Run.COSMOS) return if(time>=course.descent) "Homeward" else course.visit(t).target.title
            if(course.run==Run.PIXEL) return if(time>=course.descent) "1UP    •    Play again" else course.eras.last { it.start<=time }.label
            if(course.run!=Run.GRAND) return null
            if(time>=course.descent)return "Chain elevator"
            val i=course.sections.indexOfLast{it.a.t<=time+.15}
            if(i<0)return null
            val part=course.sections[i]
            return if(time<part.b.t+.26) (i+1).toString().padStart(2,'0')+"    "+part.kind.label else null
        }
    var banner=6.8
    var welcome=true
    var film=false
    var yaw=0.0
    var pitch=0.0
    var exit=false
    var change=0
    var center=false
    var camera=shot(lens)
    private var previous=camera
    private var transition=1.0
    private var lastShot=lens
    private fun switch(index: Int,by: Int) {
        prefs[index]=(prefs[index]+by).mod(values[index].size)
        change++
    }
    private fun show(time: Double=2.4) {
        page=Page.SHOW;welcome=false;banner=time
    }
    fun openIntro() {
        page=Page.INTRO;introTime=0.0;introSerial++
        emblem.update(0.0,1)
    }
    private fun leaveIntro() {
        page=Page.SHOW;welcome=!paused;banner=5.5;center=true
        lastShot=lens;transition=1.0;camera=shot(lens)
    }
    fun command(cmd: Command) {
        if(intro && cmd!=Command.CENTER) {
            leaveIntro()
            if(cmd==Command.TAP) return
        }
        when(cmd) {
            Command.CENTER -> center=true
            Command.DOUBLE -> {
                if(page==Page.SHOW){ page=Page.SETTINGS;selection=0 }
                else show()
            }
            Command.NEXT,Command.PREVIOUS -> {
                val by=if(cmd==Command.NEXT) 1 else -1
                when(page){
                    Page.SHOW -> { prefs[1]=views[(views.indexOf(lens)+by).mod(views.size)].ordinal;change++;show() }
                    Page.SETTINGS -> selection=(selection+by).mod(rows.size)
                    Page.TRACKS -> selection=(selection+by).mod(Run.entries.size)
                    Page.VIEWS -> selection=(selection+by).mod(views.size)
                    Page.INTRO -> Unit
                }
            }
            Command.TAP -> when(page) {
                Page.INTRO -> Unit
                Page.SHOW -> { paused=!paused; show(1.8) }
                Page.TRACKS -> {
                    prefs[0]=selection
                    prefs[2]=0
                    change++; t=0.0; score=0
                    transition=1.0; lastShot=lens
                    elapsed=0.0; paused=false;center=true
                    show(3.4)
                }
                Page.VIEWS -> {
                    prefs[1]=views[selection].ordinal;change++;show()
                }
                Page.SETTINGS -> when(selection) {
                    0 -> {page=Page.TRACKS;selection=prefs[0]}
                    1 -> {page=Page.VIEWS;selection=views.indexOf(lens)}
                    9 -> openIntro()
                    10 -> show()
                    11 -> exit=true
                    else -> switch(selection,1)
                }
            }
        }
    }
    fun advance(dt: Double,hit: (Device,Int,V)->Unit) {
        if(intro) {
            introTime+=dt
            if(introTime<INTRO_SECONDS-1e-6) {
                val q=introTime
                val eye=v(.72*sin(q*.77),.21*cos(q*.9),10.35+2.02*exp(-q*2.0)-.20*sin(q*PI*.5))
                camera=Camera(eye,v(0,0,0),2.28)
                sculpture.update(q,1)
                return
            }
            leaveIntro()
        }
        val play=page==Page.SHOW && !paused
        if(page==Page.SHOW) banner=max(0.0,banner-dt)
        if(play){
            elapsed+=dt
            val old=t
            t+=dt*tempo
            for(h in course.hits) {
                val k=course.rail[h.k]
                // Count events in [old,t), including the release on the very first frame.
                val period=course.slot*step
                val stamp=h.at ?: k.t
                if(floor((old-stamp-1e-8)/period)<floor((t-stamp-1e-8)/period)) {
                    if(course.run==Run.PIXEL)score=(score+points(h.type))%1000000
                    hit(h.type,h.note,h.source ?: if(h.type==Device.PIN) Pegboard.pins[h.note].p else k.p)
                }
            }
            if(course.run==Run.STEAM && (t-course.descent).wrap(course.slot*.5)<t-old) {
                hit(Device.PISTON,0,v(1.23,2.28,-.59))
            }
            if(course.run==Run.PIXEL) {
                for(i in course.eras.indices){
                    val at=course.descent+course.liftTime*(i+.5)/course.eras.size
                    if((t-at).wrap(step*course.slot)<t-old) hit(Device.RATCHET,i,course.lift((i+.5)/course.eras.size))
                }
            } else if((t-course.descent).wrap(course.slot/3)<t-old && step<=2) hit(Device.RATCHET,0,course.hub)
        }
        val requested=if(lens==Lens.DIRECTOR && course.run!=Run.PIXEL && course.run!=Run.COSMOS) when((elapsed/8).toInt()%6) {
            0 -> Lens.DISPLAY
            1,5 -> Lens.FOLLOW
            2 -> Lens.TOP
            3 -> Lens.DETAIL
            else -> Lens.ORBIT
        } else lens
        if(requested!=lastShot) {
            previous=camera
            // Cut directly at eye level to avoid flying through the machine.
            transition=if(requested==Lens.RIDER || lastShot==Lens.RIDER) 1.0 else 0.0
            lastShot=requested
        }
        transition=min(1.0,transition+dt*1.11)
        val goal=shot(requested)
        camera=if(transition<1) previous.blend(goal,ease(transition)) else goal
        sculpture.update(t,step,riding)
    }
    private fun shot(mode: Lens): Camera {
        val y=if(head) yaw.coerceIn(-.84,.84) else 0.0
        val p=if(head) pitch.coerceIn(-.54,.54) else 0.0
        fun view(at: V,distance: Double,az: Double,el: Double,zoom: Double): Camera {
            val a=az+y
            val b=(el+p*.8).coerceIn(-.08,1.51)
            return Camera(at+v(sin(a)*cos(b),sin(b),cos(a)*cos(b))*distance,at,zoom)
        }
        val wide=course.run==Run.VIADUCT
        val grand=course.run==Run.GRAND
        val cosmos=course.run==Run.COSMOS
        if(cosmos && mode==Lens.DIRECTOR)return course.observatory(t,y,p)
        val pixel=course.run==Run.PIXEL
        if(pixel && mode==Lens.DIRECTOR)return course.arcadeCamera(t,y,p)
        val scale=when{cosmos->1.95;pixel->1.66;grand->1.78;wide->1.46;else->1.0}
        return when(mode) {
            Lens.DISPLAY,Lens.DIRECTOR -> if(cosmos)
                view(v(0,.65,-.37),25.06,.22*sin(elapsed*.154),.19+.15*cos(elapsed*.13),2.39)
            else if(pixel)
                view(v(0,.25,0),23.5,.235*sin(elapsed*.185)-.08,.26+.085*sin(elapsed*.214),2.37)
            else if(grand)
                view(v(-.01,-.45,0),24.90,.22*sin(elapsed*.157)-.115,.246+.084*sin(elapsed*.224),2.55)
            else if(course.run==Run.PINS)
                view(v(.0,-.23,.08),14.20,.17*sin(elapsed*.23),.526+.095*sin(elapsed*.24),2.59)
            else view(v(-.12,-.36,0),14.4*scale,.31*sin(elapsed*.19)-.12,.358+.102*sin(elapsed*.31),2.56)
            Lens.ORBIT -> view(v(0,-.35,0),14.1*scale,elapsed*.17,.39+.1*sin(elapsed*.32),2.34)
            Lens.TOP -> view(v(0,-.45,0),13.85*scale,.12*sin(elapsed*.26),1.22,2.42)
            Lens.DETAIL -> view(course.hub+v(.48,-.05,.15),if(cosmos) 18.35 else if(grand) 17.35 else if(pixel) 13.1 else 8.62,.58+.25*sin(elapsed*.33),.18,2.39)
            Lens.RIDER -> rides[prefs[0]].value.shot(t,y,p)
            Lens.TRACKSIDE -> {
                val pnt=course.rail.maxBy{it.p.z-.035*it.p.x*it.p.x}.p
                view(pnt+Y*.35,3.64,.84,.21,1.87)
            }
            Lens.FOLLOW -> {
                val b=course.sample(t).p
                val lead=course.sample(t+.22*tempo).p
                val lag=course.sample(t-.22*tempo).p
                val target=(b*.59+lag*.16+lead*.25)*(if(wide) .955 else .87)
                if(grand || pixel || cosmos) {
                    val mid=b*.58+lag*.15+lead*.27
                    val height=.4-.12*ease(((b.y-2.6)/1.3).coerceIn(.0,1.0))-
                        .24*ease(((-b.y-2.90)/1.3).coerceIn(.0,1.0))
                    view(mid,5.45,.32*sin(elapsed*.33)+b.x*.05,height,2.02)
                } else view(target,5.4+.35*b.z,.18+.45*sin(elapsed*.25)+b.x*.073,.42+.13*sin(elapsed*.46),2.11)
            }
        }
    }
}
