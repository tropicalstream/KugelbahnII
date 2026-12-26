package com.rayneo.kugelbahn2

import kotlin.math.*

enum class Feature(val label: String) {
    ROCKER("See-saw"), BUCKET("Tipping bucket"), CRADLE("Newton’s cradle"),
    BARREL("Trommel"), FUNNEL("Gravity funnel"), SNAKE("Snake"),
    AUGER("Archimedes screw"), WHEEL("Ferris wheel"), PINS("Pachinko"),
    GAUSS("Gauss cannon"), LOOP("Vertical loop"), KEYS("Xylophone"),
    TWIN("Double spiral"), HELIX("Corkscrew")
}
data class Section(val kind: Feature,val first: Int,val last: Int,val a: Knot,val b: Knot) {
    val duration=b.t-a.t
    fun age(t: Double,period: Double)=(t-a.t).wrap(period)
    fun phase(t: Double,period: Double)=(age(t,period)/duration).coerceIn(.0,1.0)
}
internal inline fun Course.section(kind: Feature,build: Course.()->Unit) {
    val first=rail.lastIndex
    build()
    sections+=Section(kind,first,rail.lastIndex,rail[first],rail.last())
}

// The same functions drive both the contact point and the visible machinery.
object Transport {
    const val arm=1.11
    const val wheel=1.40
    const val string=.79
    const val drumRadius=.35
    const val drop=.18
    const val screwPitch=.64
    fun rockerAngle(u: Double)=.092-.396*ease(((u-.5)/.32).coerceIn(.0,1.0))
    fun rockerPivot(start: V,d: V)=start-(-d*arm+Y*(RADIUS+.14)).rotate(d cross Y,rockerAngle(.0))
    fun rocker(start: V,d: V,u: Double): V {
        val a=rockerAngle(u)
        val q=2*u-1
        val x=arm*q*(.68+.32*q*q)
        return rockerPivot(start,d)+(d*x+Y*(RADIUS+.14)).rotate(d cross Y,a)
    }
    fun tip(u: Double)=-.89*ease(((u-.35)/.65).coerceIn(0.0,1.0))
    fun pivot(start: V,d: V)=start-d*.23-Y*.54
    fun bucket(start: V,d: V,u: Double): V {
        val run=.046*u+.396*max(.0,(u-.58)/.42).pow(2)
        return pivot(start,d)+(d*(.23+run)+Y*.54).rotate(d cross Y,tip(u))
    }
    fun drumAngle(u: Double): Double {
        val v=if(u<.60) u/.60 else (1-u)/.40
        return 1.33*ease(v)
    }
    fun barrel(a: V,b: V,u: Double): V {
        val axis=(b-a).unit()
        val side=axis cross Y
        val up=(side cross axis).unit()
        return a.mix(b,u)+(up-up.rotate(axis,drumAngle(u)))*drumRadius
    }
    fun gondola(a: V,u: Double)=a-Y*wheel+v(-wheel*sin(PI*u),wheel*cos(PI*u),0)
    fun bob(contact: V)=contact+v(.18,0,-sqrt((RADIUS+.185).pow(2)-.18*.18))
    val cradleAxis=v(.965,0,-.259).unit()
    val reboundTime=PI*sqrt(string/9.81)
}

// Sampling these driven intervals on a time grid also gives sound events and
// motion blur a common time reference, independent of the render frame rate.
private inline fun Course.carry(seconds: Double,steps: Int,path: (Double)->V) {
    val start=rail.last()
    for(i in 1..steps) {
        val p=path(i.toDouble()/steps)
        val prev=rail.last()
        val ds=(p-prev.p).length
        rail+=Knot(p,start.t+i*seconds/steps,prev.s+ds,ds*steps/seconds,air=true)
    }
}

internal fun Course.rocker(d: V)=section(Feature.ROCKER){
    val a=rail.last().p
    carry(1.16,72){Transport.rocker(a,d,it)}
    hits+=Hit(rail.lastIndex-13,Device.STOP,0)
    speed(2.65)
}
internal fun Course.bucket(d: V)=section(Feature.BUCKET){
    val a=rail.last().p
    line(a+d*.48-Y*.273,12)
    mark(Device.SCOOP)
    val b=rail.last().p
    carry(1.22,72){Transport.bucket(b,d,it)}
    hits+=Hit(rail.lastIndex-44,Device.TIP,0)
    speed(2.1)
}
internal fun Course.cradle()=section(Feature.CRADLE){
    val a=rail.last().p
    line(a+X*.41,8)
    val hit=rail.last()
    val p=hit.p
    val left=Transport.bob(p)
    hits+=Hit(rail.lastIndex,Device.IMPACT,0,left)
    // The transfer takes place at a glancing angle. The marble then rolls
    // clear of the suspended bobs on the forward side of the bridge.
    speed(.066)
    line(p+v(.021,0,.018),7)
    speed(1.54)
    curve(p+v(.62,-.01,.56),p+v(1.28,-.03,.0),a+v(2.61,-.05,0),48)
    val ret=(rail.lastIndex-47..rail.lastIndex).minBy{abs(rail[it].t-hit.t-Transport.reboundTime)}
    hits+=Hit(ret,Device.REBOUND,0,left+Transport.cradleAxis*1.48)
}
internal fun Course.barrel(d: V,length: Double)=section(Feature.BARREL){
    val a=rail.last().p
    val b=a+d*length-Y*Transport.drop
    carry(1.88,80){Transport.barrel(a,b,it)}
    for(j in listOf(4,21,40,64,77))hits+=Hit(rail.lastIndex-80+j,Device.TUMBLE,j)
    speed(2.29)
}
internal fun Course.keys(to: V,n: Int)=section(Feature.KEYS){
    val a=rail.last().p
    for(i in 1..n) {
        val start=rail.last().p
        val target=a.mix(to,i.toDouble()/n)
        val seconds=.315-.009*i
        val initial=(target-start)*(1/seconds)+Y*(4.905*seconds)
        carry(seconds,16) {val t=it*seconds; start+initial*t-Y*(4.905*t*t)}
        mark(Device.HOP,i-1)
    }
    speed(2.78)
}
internal fun Course.cannon(to: V,launch: Double)=section(Feature.GAUSS){
    val a=rail.last().p
    line(a.mix(to,.28),8)
    mark(Device.CANNON)
    speed(launch)
    line(to,21)
}
internal fun Course.grandTour() {
    // The skyline. There is enough level rail between the carriers to let
    // the nose of each one swing clear before its return stroke.
    line(v(-7.6,5.53,-3.9))
    rocker(X)
    line(v(-4.62,5.12,-3.9))
    bucket(X)
    val out=rail.last().p
    curve(out+v(.15,-.19,0),v(-2.87,3.89,-3.9),v(-2.40,3.89,-3.9))
    cradle()
    line(v(.90,3.78,-3.9))
    barrel(X,2.80)
    line(v(5.54,3.55,-3.9))
    section(Feature.FUNNEL) {
        val start=rail.last().p
        val center=start+Z*2.30
        speed(2.78)
        for(i in 1..210) {
            val u=i/210.0
            val angle=5*PI*u-PI/2
            add(center+polar(angle)*(2.30-1.75*u)-Y*(1.49*u*u))
        }
        mark(Device.DRAIN)
        curve(v(4.92,1.32,-1.05),v(3.61,1.31,-1.05),v(2.72,1.28,-1.05))
    }
    section(Feature.SNAKE) {
        speed(3.04)
        for(i in 1..120) {
            val u=i/120.0
            add(v(2.72-5.38*u,1.28-.37*u,-1.05+.68*sin(4*PI*u)*sin(PI*u)))
        }
    }
    section(Feature.AUGER) {
        val a=rail.last().p
        val b=v(-5.92,3.04,-1.05)
        carry(3.32,80){a.mix(b,it)}
        for(i in 1..6)hits+=Hit(rail.lastIndex-80+12*i,Device.WORM,i)
    }
    line(v(-6.63,3.0,-1.05))
    section(Feature.WHEEL) {
        val a=rail.last().p
        mark(Device.CAR)
        carry(3.25,100){Transport.gondola(a,it)}
        mark(Device.LAND)
        speed(2.0)
    }
    curve(v(-5.91,.19,-1.05),v(-5.45,.11,-.62),v(-5.45,.05,-.10))
    section(Feature.PINS) {
        for(i in 1..5) {
            val side=if(i%2==0) 1 else -1
            line(v(-5.45+.39*side,.05-.11*i,-.10+.58*i),10)
            mark(Device.STUD,i)
            speed(rail.last().speed*.89)
        }
    }
    curve(v(-5.79,-.56,3.57),v(-5.34,-.67,3.68),v(-4.59,-.69,3.68))
    cannon(v(-2.12,-.74,3.68),9.86)
    section(Feature.LOOP) {
        for(i in 1..110) {
            val a=TAU*i/110
            add(v(-2.12+1.53*sin(a),-.74+1.53*(1-cos(a)),3.68+1.02*ease(i/110.0)),true)
            if(i==55)mark(Device.BELL,4)
        }
    }
    line(v(-.86,-.82,4.7))
    keys(v(2.68,-1.44,4.7),6)
    line(v(5.54,-1.51,4.7),26)
    section(Feature.TWIN) {
        for(i in 1..205) {
            val u=i/205.0
            add(v(5.54,-1.51-2.94*u,2.92)+polar(PI/2-5*PI*u)*1.78)
        }
    }
    line(v(.06,-4.57,1.14),44)
    section(Feature.HELIX) {
        for(i in 1..86) {
            val u=i/86.0
            add(v(.06,-4.57-.82*u,-.43)+polar(PI/2+TAU*u)*1.57)
        }
    }
    line(v(-3.63,-5.45,1.14),30)
    mark(Device.TUNNEL)
    curve(v(-6.90,-5.51,1.14),v(-4.84,-5.6,-3.90),base,66)
}
