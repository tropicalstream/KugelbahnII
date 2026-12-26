package com.rayneo.kugelbahn2

import kotlin.math.*

/** The label measures the age of the incoming light. Model distances and the running
 * time are deliberately compressed. Saturn is a range because both worlds move. */
enum class Beacon(val title:String,val delay:String,val hue:Int,val center:V,val radius:Double) {
    MOON("The Moon","1.3 seconds",0x7bdfff,v(-5.40,5.05,-3.30),1.47),
    SUN("The Sun","8 min 20 sec",0xffb542,v(.0,4.33,-5.10),1.62),
    SATURN("Saturn","74–84 minutes",0xffdaa2,v(6.50,3.23,-2.35),1.42),
    PROXIMA("Proxima Centauri","4.24 years",0xff765a,v(1.92,.96,.06),.96),
    CRAB("Crab Pulsar","6,500 years",0x7bf7ed,v(-4.03,-.74,-.26),.32),
    CORE("Sagittarius A*","26,000 years",0xff9b44,v(5.10,-3.55,.68),1.16),
    M31("Andromeda","2.5 million years",0xc4adff,v(-3.70,-4.95,1.86),.44)
}

data class Visit(val target:Beacon,val start:Double)
fun Course.visit(t:Double):Visit {
    val at=t.wrap(lap)
    return visits.last{it.start<=at}
}

// The outbound and reflected laser dots each travel 1.3 simulation seconds.
// Keep the emitter off the planet's centre so the signal is visible to both eyes.
const val ECHO_START=.71
const val ECHO_TIME=1.3
private val earthSite=Beacon.MOON.center
private val laserVector=(moonPosition-earthSite).unit()
val laserFrom=earthSite+laserVector*1.48
val laserTo=moonPosition-laserVector*.49
internal fun echoPosition(age:Double):V {
    val f=1-abs(age/ECHO_TIME-1)
    return laserFrom.mix(laserTo,f.coerceIn(.0,1.0))
}

internal fun Course.lightYears(){
    // Powered launch speeds at the relay gates. Gravity and rolling loss act between them.
    fun relay(b:Beacon,launch:Double) {
        visits+=Visit(b,rail.last().t)
        mark(Device.RELAY,b.ordinal)
        speed(launch)
    }
    fun orbit(b:Beacon,r:Double,turns:Double,endY:Double,fromFront:Boolean=false) {
        val a=rail.last()
        val count=(turns*116).toInt()
        val sign=if(fromFront) -1.0 else 1.0
        for(i in 1..count){
            val u=i.toDouble()/count
            val angle=TAU*turns*u
            add(b.center.copy(y=a.p.y+(endY-a.p.y)*u)+v(sin(angle),.0,-cos(angle))*(sign*r))
            if(i==count/2) mark(Device.FLYBY,b.ordinal)
        }
    }
    relay(Beacon.MOON,2.73)
    line(v(-5.40,5.68,-5.56),34)
    orbit(Beacon.MOON,2.26,1.0,4.58)
    for(i in 0..2) {
        val time=ECHO_START+i*ECHO_TIME
        hits+=Hit(rail.indexOfFirst { it.t>=time },Device.ECHO,i,if(i==1)laserTo else laserFrom,time)
    }
    hits.sortBy{it.at ?: rail[it.k].t}
    relay(Beacon.SUN,2.15)
    curve(v(-3.22,4.57,-5.56),v(-2.48,4.42,-2.70),v(-.09,4.34,-2.70),58)
    mark(Device.FLYBY,Beacon.SUN.ordinal)
    curve(v(2.44,4.27,-2.70),v(3.49,4.24,-5.58),v(6.50,4.20,-5.58),64)
    relay(Beacon.SATURN,3.33)
    orbit(Beacon.SATURN,3.23,1.5,1.71)
    relay(Beacon.PROXIMA,3.09)
    curve(v(4.92,1.69,.88),v(3.78,1.62,1.94),v(1.92,1.56,1.94))
    orbit(Beacon.PROXIMA,1.88,1.0,.33,true)
    relay(Beacon.CRAB,3.64)
    curve(v(-.18,.32,1.94),v(-1.83,.28,2.20),v(-4.03,.22,2.20),48)
    orbit(Beacon.CRAB,2.46,1.5,-1.97,true)
    relay(Beacon.CORE,4.19)
    curve(v(-.35,-1.99,-2.72),v(2.13,-2.14,-2.48),v(5.10,-2.27,-2.48),76)
    orbit(Beacon.CORE,3.16,1.5,-4.23)
    relay(Beacon.M31,3.04)
    curve(v(2.21,-4.28,3.84),v(.25,-4.44,5.58),v(-3.70,-4.54,5.58),83)
    mark(Device.FLYBY,Beacon.M31.ordinal)
    curve(v(-5.80,-4.71,5.58),v(-8.09,-4.97,4.37),v(-8.09,-5.12,1.77),63)
    mark(Device.RETURN)
    curve(v(-8.09,-5.34,-.99),v(-6.20,-5.75,-5.56),base,70)
}

/** Directed cameras track each light source with gentle parallax from head motion. */
fun Course.observatory(time:Double,yaw:Double=.0,pitch:Double=.0):Camera {
    val t=time.wrap(lap)
    val visit=visit(t)
    val b=visit.target
    val end=visits.getOrNull(b.ordinal+1)?.start ?: descent
    val u=((t-visit.start)/(end-visit.start)).coerceIn(.0,1.0)
    val ball=sample(t).p
    fun frame(q:V,d:Double,az:Double,el:Double,zoom:Double=2.18):Camera {
        val a=az+yaw*.30
        val e=el+pitch*.24
        return Camera(q+v(sin(a)*cos(e),sin(e),cos(a)*cos(e))*d,q,zoom)
    }
    if(t>=descent) {
        val w=ease(((t-descent)/liftTime).coerceIn(.0,1.0))
        return frame((ball+v(1.0,.0,.0)).mix(v(.0,.15,-.22),w),6.68+19.1*w,-.48+.71*w,.19+.18*w)
    }
    val q=b.center.mix(ball,.20)
    return when(b){
        Beacon.MOON -> frame(q-X*.31,7.11+.5*cos(u*TAU),-.91+u*1.32,.23+.38*u)
        Beacon.SUN -> frame(q,7.85,-.83+u*1.54,.26)
        Beacon.SATURN -> frame(q,9.54+.82*cos(u*TAU),.86-1.27*u,.23+.35*sin(PI*u))
        Beacon.PROXIMA -> frame(q,6.83,.64-.94*u,.43)
        Beacon.CRAB -> frame(q,8.33,.91-1.53*u,.25+.43*u)
        Beacon.CORE -> frame(q,9.92,.77-1.24*u,.31+.19*cos(u*TAU))
        Beacon.M31 -> frame(q,11.30,-.48+.69*u,.37+.53*u)
    }
}
