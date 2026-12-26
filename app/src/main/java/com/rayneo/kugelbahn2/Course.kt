package com.rayneo.kugelbahn2

import kotlin.math.*

enum class Lift { WHEEL, CHAIN, SCREW }
enum class Device { BELL, BOOST, SPINNER, PEG, BAR, DRUM, TUNNEL, GATE, PICKUP, DROP, RATCHET, XYLO, PISTON, PIN,
    STOP, SCOOP, TIP, IMPACT, REBOUND, TUMBLE, CANNON, WORM, CAR, LAND, HOP, STUD, DRAIN, TRACE, BAT, BLAST, SPRING, PRIZE, TURBO, LINK, BUILD, WARP, LIFE, RELAY, FLYBY, RETURN, ECHO }
enum class Run(val title: String,val description: String,val lift: Lift,val enamel: Int,val light: Int,val sky: Int) {
    ORRERY("The Orrery","Gauss cannon  /  Loop  /  Xylophone",Lift.WHEEL,0x117580,0x47ffeb,0x22688d),
    CLOCK("Brass Cascade","Pin cascade  /  Bucket  /  See-saw",Lift.CHAIN,0xad3543,0xff8246,0x933749),
    COSMOS("Light Years","From the Moon to Andromeda",Lift.CHAIN,0x274da3,0x7bdfff,0x2e357a),
    SKY("Spring Tide","Wheel lift  /  Drum jumps  /  Induction",Lift.WHEEL,0x138a66,0xaeff52,0x147e69),
    BLOOM("Night Bloom","Newton’s cradle  /  Crossovers  /  Pinwheels",Lift.CHAIN,0x933690,0xff77db,0x6530a4),
    STEAM("Steamworks","Piston engine  /  Flywheel  /  Bell run",Lift.CHAIN,0x11654f,0xffb94e,0x773a20),
    VIADUCT("The Viaduct","Chrome rails  /  Truss bridge  /  Double run",Lift.CHAIN,0xde3225,0xffdc69,0x385a98),
    PINS("Pinfall","Pegboard  /  60 pins  /  Chime return",Lift.CHAIN,0x20629e,0x70f5ff,0x303f9d),
    GRAND("Grand Tour","14 mechanisms  /  Full circuit",Lift.CHAIN,0x067e86,0x5bffde,0x2d5678),
    PIXEL("Pixel Odyssey","Video game history  /  1958 to VR",Lift.CHAIN,0x5045cd,0x56f7ff,0x5842ab)
}
const val H = 2.55
const val RADIUS = .199
const val N = 8
data class Knot(val p: V, val t: Double, val s: Double, val speed: Double, val air: Boolean=false, val loop: Boolean=false)
data class Hit(val k: Int,val type: Device,val note: Int,val source: V?=null,val at:Double?=null)
data class State(val p: V,val dir: V,val speed: Double,val spin: Double,val air: Boolean,val lifted: Boolean,val segment: Int = -1)
class Course(val run: Run) {
    val height=when(run) {Run.COSMOS -> 5.75; Run.GRAND -> 5.65; Run.PIXEL -> 4.2; else -> H}
    val floor=-height-.56
    val visits=ArrayList<Visit>()
    val eras=ArrayList<Era>()
    val sections=ArrayList<Section>()
    val rail = ArrayList<Knot>()
    val hits = ArrayList<Hit>()
    val hub = when(run.lift) {
        Lift.WHEEL -> v(-2.78,0,-1.92)
        Lift.CHAIN -> when(run) {
            Run.VIADUCT -> v(-6.4,0,-2.9)
            Run.COSMOS -> v(-9.2,0,-5.56)
            Run.PIXEL -> v(-7.1,0,-3.2)
            Run.GRAND -> v(-8.30,0,-3.90)
            else -> v(-4.55,0,-1.96)
        }
        Lift.SCREW -> v(-3.62,0,-1.51)
    }
    val center = if(run.lift==Lift.SCREW) hub+Z*.94 else hub
    val top = center+Y*height
    val base = center-Y*height
    val descent: Double
    val liftTime: Double
    val lap: Double
    val slot: Double
    val seats = when {run==Run.GRAND || run==Run.COSMOS -> 1; run==Run.PIXEL -> 2; run.lift==Lift.SCREW -> 4; else -> 3}

    // Solve the no-slip rolling sphere along the centreline. Mechanical catches and
    // induction coils reset speed. The table is integrated once, then sampled in time.
    internal fun add(p: V, loop: Boolean=false) {
        val q=rail.last()
        val ds=(p-q.p).length
        if(ds<.00001) return
        val e=q.speed*q.speed
        val speed=sqrt(max(.12,e+2*(5.0/7)*9.81*(q.p.y-p.y)-(.10+.014*e)*ds))
        rail += Knot(p,q.t+2*ds/(q.speed+speed),q.s+ds,speed,loop=loop)
    }
    internal fun speed(s: Double) { rail[rail.lastIndex]=rail.last().copy(speed=s) }
    internal fun mark(d: Device,n: Int=0) { hits+=Hit(rail.lastIndex,d,n) }
    internal fun curve(b: V,c: V,d: V,n: Int=34) {
        val a=rail.last().p
        for(i in 1..n) {
            val u=i.toDouble()/n
            val j=1-u
            add(a*(j*j*j)+b*(3*j*j*u)+c*(3*j*u*u)+d*(u*u*u))
        }
    }
    internal fun line(to: V,n: Int=16) {
        val a=rail.last().p
        for(i in 1..n) add(a.mix(to,i.toDouble()/n))
    }
    // Ballistic flight under gravity between spring diaphragms. No rail in mid-air.
    private fun fly(to: V,seconds: Double,note: Int) {
        val a=rail.last()
        val launch=(to-a.p)*(1/seconds)+Y*(4.905*seconds)
        for(i in 1..32) {
            val t=i*seconds/32
            val p=a.p+launch*t-Y*(4.905*t*t)
            rail+=Knot(p,a.t+t,rail.last().s+(p-rail.last().p).length,(launch-Y*(9.81*t)).length,air=true)
        }
        mark(Device.DRUM,note)
    }
    internal fun coil(x: Double,y: Double,z: Double,r: Double,d: Double,turns: Double,drop: Double) {
        val n=(turns*84).toInt()
        for(i in 1..n) {
            val t=i.toDouble()/n
            add(v(x,y-t*drop,z)+polar(TAU*t*turns-PI/2)*(r+(d-r)*ease(t)))
            if(i==n/2) mark(Device.GATE,4)
        }
    }
    private fun bars(to: V,n: Int) {
        val a=rail.last().p
        for(i in 1..n) { line(a.mix(to,i.toDouble()/n),6); mark(if(run==Run.STEAM) Device.XYLO else Device.BAR,i-1) }
    }
    private fun returnHome() {
        curve(v(-5.36,-2.31,2.26),v(-5.15,-2.35,.4),v(-3.86,-2.38,.12))
        mark(Device.GATE,3)
        val x=center.x
        curve(v(-2.52,-2.41,-.14),v(x+1.54,-2.38,center.z),base+X*.85)
        line(base)
    }
    private fun orrery() {
        curve(v(-1.4,H,-1.92),v(-1.76,-1.72,-1.85),v(-.29,-1.72,-1.85),56)
        cannon(v(.68,-1.72,-1.85),9.42)
        for(i in 1..114) {
            val a=TAU*i/114
            add(v(.68+1.50*sin(a),-1.72+1.50*(1-cos(a)),-1.85+1.18*ease(i/114.0)),true)
            if(i==57) mark(Device.BELL,4)
        }
        curve(v(1.94,-1.72,-.67),v(2.16,.84,-.48),v(3.21,.84,-.48))
        mark(Device.SPINNER,2)
        speed(3.8)
        coil(3.21,.84,1.13,1.61,.65,2.5,2.11)
        curve(v(2.42,-1.44,1.78),v(2.65,-1.53,2.56),v(1.54,-1.62,2.56))
        keys(v(-2.55,-2.07,2.56),7)
        returnHome()
    }
    private fun clock() {
        curve(v(-3,H,-1.96),v(-3.98,2.11,-1.85),v(-2.92,2.04,-1.85))
        val start=rail.lastIndex
        for(i in 1..6) {
            val x=-2.92+i*.93
            val y=2.04-i*.215
            val sign=if(i%2==1) 1 else -1
            line(v(x,y,-1.28+sign*.62))
            mark(Device.PEG,i)
            speed(rail.last().speed*.92)
        }
        sections+=Section(Feature.PINS,start,rail.lastIndex,rail[start],rail.last())
        curve(v(3.54,.62,-1.27),v(4.55,.59,-1.46),v(4.55,.52,-.50))
        mark(Device.SPINNER)
        line(v(4.55,.46,.01))
        bucket(Z)
        curve(v(4.55,-.90,1.68),v(4.15,-.97,2.87),v(3.38,-.99,2.87))
        mark(Device.BELL,3)
        line(v(2.89,-1.08,2.87))
        rocker(-X)
        bars(v(-3.71,-2.20,2.87),10)
        returnHome()
    }
    private fun sky() {
        curve(v(-1.23,2.55,-1.72),v(-2.01,.08,-1.65),v(-.94,.08,-1.65))
        mark(Device.DRUM)
        fly(v(.86,.0,-1.65),1.02,1)
        fly(v(2.65,.23,-1.65),.94,3)
        fly(v(4.46,.01,-1.56),1.16,5)
        speed(3.05)
        curve(v(5.28,.10,-.92),v(5.14,-.28,.06),v(3.85,-.48,.06))
        mark(Device.SPINNER)
        curve(v(3.26,-.58,.06),v(3.37,-1.90,1.72),v(2.70,-1.94,1.72))
        cannon(v(1.56,-2,1.72),9.97)
        for(i in 1..116) {
            val a=TAU*i/116
            add(v(1.56-1.61*sin(a),-2+1.61*(1-cos(a)),1.72+1.14*ease(i/116.0)),true)
            if(i==58) mark(Device.GATE)
        }
        line(v(-.92,-2.05,2.86))
        mark(Device.BELL,4)
        line(v(-2.94,-2.20,2.68))
        returnHome()
    }
    private fun steam() {
        // The high line crosses the engine before a full turn around its regulator.
        curve(v(-3.48,H,-1.96),v(-3.48,1.98,-1.53),v(-2.41,1.98,-1.53))
        mark(Device.BELL,1)
        curve(v(-1.26,1.98,-1.53),v(-.64,2.11,-2.22),v(.46,1.82,-2.22))
        mark(Device.SPINNER,2)
        curve(v(1.48,1.58,-2.22),v(2.26,1.49,-2.33),v(3.34,1.46,-2.33))
        mark(Device.GATE)
        coil(3.34,1.46,-.81,1.52,1.22,1.5,2.18)
        curve(v(2.42,-.84,.41),v(1.97,-1.09,.39),v(1.97,-1.22,1.46))
        mark(Device.BELL,3)
        curve(v(1.97,-1.38,2.59),v(1.33,-1.44,2.59),v(.65,-1.53,2.59))
        bars(v(-2.73,-2.09,2.59),6)
        returnHome()
    }
    private fun viaduct() {
        // The back span passes through a pair of lattice trusses. Both
        // half-circles and the three-layer spiral are tangent to the straights.
        curve(v(-5.6,H,-2.9),v(-5.5,2.51,-2.9),v(-4.5,2.45,-2.9))
        mark(Device.GATE)
        line(v(0,2.27,-2.9),36)
        mark(Device.BELL,2)
        line(v(4.65,2.084,-2.9),38)
        mark(Device.SPINNER)
        coil(4.65,2.084,-.70,2.20,1.76,1.5,1.49)
        curve(v(3.7,.51,1.06),v(3.09,.18,1.3),v(2.09,.18,1.3))
        mark(Device.BOOST)
        speed(6.72)
        curve(v(.43,.18,1.3),v(-1.47,.24,.18),v(-3.75,.03,.18),52)
        mark(Device.TUNNEL)
        fun bend(cx: Double,cz: Double,r: Double,sign: Double,drop: Double) {
            val y=rail.last().p.y
            for(i in 1..64) {
                val a=PI*i/64
                add(v(cx+sign*r*sin(a),y-drop*i/64,cz-sign*r*cos(a)))
                if(i==32) mark(Device.GATE)
            }
        }
        bend(-3.75,-1.22,1.4,-1.0,.64)
        curve(v(-2.56,-.72,-2.62),v(-1.26,-.82,-1.26),v(-.12,-.86,-1.26))
        mark(Device.SPINNER)
        // Trim the lower straight so the full run is twice the Steamworks centreline.
        val end=2.68664025245
        line(v(end,-1.07,-1.26),32)
        bend(end,1.12,2.38,1.0,.73)
        line(v(1.98,-1.87,3.5),8)
        mark(Device.BELL,5)
        bars(v(-2.57,-2.10,3.50),8)
        line(v(-4.60,-2.16,3.50))
        curve(v(-6.85,-2.24,3.50),v(-7.09,-2.31,1.26),v(-5.89,-2.37,.72),43)
        mark(Device.GATE,3)
        curve(v(-4.04,-2.43,-.13),v(-4.48,-2.49,-2.9),base,54)
    }
    private fun pins() {
        val start=Pegboard.start
        curve(top+X*.90,start-Pegboard.entry*.26,start)
        speed(Pegboard.entry.length)
        val exit=Pegboard.roll(rail,hits)
        val p=rail.last().p
        curve(p+exit*.093,v(-.36,-2.04,2.62),v(-1.05,-2.08,2.62))
        bars(v(-3.35,-2.23,2.62),5)
        returnHome()
    }
    private fun bloom() {
        curve(v(-2.80,2.55,-1.96),v(-5.46,2.49,2.91),v(-3.46,2.42,2.91),53)
        cradle()
        curve(v(.96,2.34,2.91),v(1.56,2.21,2.14),v(.39,2.14,1.76))
        mark(Device.SPINNER)
        curve(v(-.76,2.00,1.44),v(-.69,1.82,.64),v(0,1.72,0))
        for(i in 1..276) {
            val a=TAU*i/184
            add(v(4.26*sin(a),1.72-3.54*i/276,-2.19*sin(2*a)))
            when(i%92) { 18 -> mark(Device.GATE,2); 46 -> mark(Device.SPINNER,i/46); 73 -> mark(Device.BELL,i/46) }
        }
        curve(v(-.81,-1.92,-.8),v(-.96,-2.02,-1.96),v(-2,-2.12,-1.96))
        bars(base,5)
    }
    init {
        rail+=Knot(top,0.0,0.0,1.94)
        mark(Device.DROP)
        when(run) {
            Run.ORRERY -> orrery()
            Run.CLOCK -> clock()
            Run.COSMOS -> lightYears()
            Run.SKY -> sky()
            Run.BLOOM -> bloom()
            Run.STEAM -> steam()
            Run.VIADUCT -> viaduct()
            Run.PINS -> pins()
            Run.GRAND -> grandTour()
            Run.PIXEL -> odyssey()
        }
        mark(Device.PICKUP)
        descent=rail.last().t
        slot=descent/(N-seats)
        liftTime=slot*seats
        lap=descent+liftTime
    }
    fun direction(i: Int)=(rail[min(i+1,rail.lastIndex)].p-rail[max(0,i-1)].p).unit()
    fun across(i: Int): V {
        val d=direction(i)
        return if(rail[i].loop) (Z-d*d.z).unit() * (if(run==Run.SKY) -1.0 else 1.0) else (d cross Y).unit()
    }
    fun lift(u: Double): V = when(run.lift) {
        Lift.WHEEL -> hub+v(-H*sin(PI*u),-H*cos(PI*u),0)
        Lift.CHAIN -> if(u<=1) base+Y*(2*height*u) else {
            // Round under the intake before catching the arriving marble.
            val remaining=(2-u)*2*height
            val y=if(remaining<.48) remaining-.55*sin(PI*remaining/.48) else remaining
            base+Y*max(-.17,y)-X*(.52*min(1.0,min(u-1,2-u)*20))
        }
        Lift.SCREW -> hub+Y*(H*(2*u-1))+polar(PI/2+TAU*3*u)*.94
    }
    fun sample(whenAt: Double): State {
        val t=whenAt.wrap(lap)
        if(t>=descent) {
            val u=(t-descent)/liftTime
            return State(lift(u),(lift(u+.0001)-lift(u)).unit(),0.0,0.0,false,true)
        }
        var l=0
        var h=rail.lastIndex
        while(h-l>1) { val m=(l+h)/2; if(rail[m].t>t) h=m else l=m }
        val a=rail[l]
        val b=rail[h]
        val f=(t-a.t)/(b.t-a.t)
        return State(a.p.mix(b.p,f),(b.p-a.p).unit(),a.speed+(b.speed-a.speed)*f,(a.s+(b.s-a.s)*f)/RADIUS,b.air,false,l)
    }
}
