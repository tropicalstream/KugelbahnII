package com.rayneo.kugelbahn2

import kotlin.math.*

data class Era(val start: Double,val label: String,val hue: Int)

/** Three stacked runs. The bead doubles as the scope trace, rally ball and avatar.
 * The rendering, emitters and labels use the same time stamps as the pickups. */
internal fun Course.odyssey() {
    fun era(label: String,hue: Int) { eras+=Era(rail.last().t,label,hue) }
    fun hop(dest: V,duration: Double,number: Int) {
        val a=rail.last()
        val velocity=(dest-a.p)*(1/duration)+Y*(4.905*duration)
        for(j in 1..40) {
            val t=j*duration/40
            val p=a.p+velocity*t-Y*(4.905*t*t)
            rail+=Knot(p,a.t+t,rail.last().s+(p-rail.last().p).length,(velocity-Y*(9.81*t)).length,air=true)
            if(j==20 && number>=0) mark(Device.PRIZE,number)
        }
    }
    era("1958    Oscilloscope tennis",0x64ff98)
    line(v(-6.60,4.18,-3.20),8)
    mark(Device.TRACE)
    hop(v(-4.22,4.09,-3.20),.86,-1)
    mark(Device.TRACE,1)
    speed(2.16)
    line(v(-3.92,4.04,-3.20),6)
    era("1970s    Paddle arcades",0xf6f7ff)
    for(i in 0..3) {
        val p=v(-3.28+1.08*i,3.97-.13*i,-3.2+if(i%2==0) .69 else -.69)
        line(p,20)
        mark(Device.BAT,i)
        speed(2.48+i*.13)
    }
    curve(v(.21,3.49,-3.72),v(.34,3.42,-3.20),v(.73,3.38,-3.20))
    era("1980s    Pixel shooters",0xff57b7)
    for(i in 0..2){
        line(v(1.26+i*1.86,3.32-.11*i,-3.20),22)
        mark(Device.BLAST,i)
        speed(2.33)
    }
    fun bend(x: Double,y: Double,z: Double,r: Double,sign: Int) {
        val h=rail.last().p.y
        for(i in 1..60){
            val a=PI*i/60
            add(v(x+sign*r*sin(a),h+(y-h)*ease(i/60.0),z-sign*r*cos(a)))
        }
    }
    bend(4.98,2.14,-1.40,1.80,1)
    era("8 / 16-bit    Platform games",0xffd854)
    for(i in 0..3){
        mark(Device.SPRING,i)
        hop(v(4.98-1.92*(i+1),2.14-.184*(i+1),.40),if(i%2==0) .83 else .68,i)
    }
    mark(Device.SPRING,4)
    speed(3.1)
    line(v(-4.22,1.21,.40))
    bend(-4.22,.40,-1.35,1.75,-1)
    era("1990s    Polygon racing",0xff7944)
    mark(Device.TURBO)
    speed(5.24)
    line(v(3.48,-.08,-3.10),72)
    // Three half-turns and a flying finish across the front of the deck.
    for(i in 1..202) {
        val a=3*PI*i/202
        val r=3.23+.13*ease(i/202.0)
        add(v(3.48+r*sin(a),-.08-2.68*i/202,.13-r*cos(a)))
        if(i==82 || i==154) mark(Device.TURBO,if(i==82) 1 else 2)
    }
    era("2000s    Online worlds",0x4ceaff)
    speed(1.88)
    for(i in 0..2) {
        line(v(3.04-1.01*i,-2.82-.067*i,3.49),12)
        mark(Device.LINK,i)
    }
    line(v(.32,-2.99,3.49))
    era("2010s    Voxel builders",0x98ff54)
    for(i in 0..3) {
        line(v(-.14-i*.91,-3.04-i*.076,3.49),10)
        mark(Device.BUILD,i)
        speed(1.77)
    }
    line(v(-3.42,-3.36,3.49))
    era("2020s    Immersive games",0xd192ff)
    curve(v(-5.20,-3.44,3.49),v(-5.60,-3.52,2.07),v(-5.60,-3.58,1.33))
    mark(Device.WARP)
    line(v(-5.60,-3.84,-.82),30)
    mark(Device.LIFE)
    curve(v(-5.60,-4.01,-2.08),v(-5.92,-4.2,-3.20),base)
}

internal fun points(type: Device): Int = when(type) {
    Device.LIFE -> 1000
    Device.PRIZE, Device.BLAST -> 250
    Device.LINK, Device.BUILD, Device.BAT, Device.TRACE -> 100
    Device.TURBO, Device.WARP -> 500
    else -> 0
}

/** Directed views are cued by the simulation, including speed changes and the lift.
 * The preview uses this same path. Small head movements still allow a look around.
 */
internal fun Course.arcadeCamera(time: Double,yaw: Double=.0,pitch: Double=.0): Camera {
    val t=time.wrap(lap)
    val ball=sample(t).p
    val section=eras.indexOfLast{it.start<=t}
    val age=t-eras[section].start
    fun shot(target: V,range: Double,az: Double,el: Double): Camera {
        val a=az+.24*yaw
        val b=el+.21*pitch
        return Camera(target+v(sin(a)*cos(b),sin(b),cos(a)*cos(b))*range,target,2.15)
    }
    return when{
        t>=descent -> {
            val u=ease(((t-descent-1.85)/(liftTime-2.15)).coerceIn(0.0,1.0))
            shot((ball+v(.28,.15,.21)).mix(v(.0,.22,0),u),6.68+14.74*u,-.36+.49*u,.21+.12*u)
        }
        section==0 -> shot(v(-5.49,4.58,-3.34),4.55,-.37+.33*t,.12)
        section==1 -> shot(v(-1.71+.33*(age-1.18),3.99,-3.20),5.62,.33-.27*age,.52+.21*age)
        section==2 -> shot(v(2.69+.58*age,3.61,-3.04),6.77,-.36+.29*age,.21+.08*age)
        section==3 && age<3.27 -> shot(v(3.23-age*1.33,2.09,.40),6.43,.41-age*.24,.24)
        section==3 -> shot(v(-3.9,.71,-.72),6.78,-.46+(age-3.42)*.19,.46)
        // Track the racing line from the rear, staying under the paddle deck.
        section==4 && age<1.36 -> shot(ball+X*.17,3.34,PI+.99-.55*age,.51)
        section==4 && age<3.18 -> shot(v(3.57,-1.08,.1),9.47+.19*age,.77-.14*age,.54+.068*age)
        section==4 && age<4.42 -> shot(ball,3.68,PI+.66-.66*(age-3.18),.22)
        section==4 -> shot(v(3.55,-1.25,.17),10.73,.62-.35*(age-4.42),.65)
        section==5 -> shot(v(2.26,-1.95,2.64),5.7,.58-.44*age,.13)
        section==6 -> shot(v(-.88-.69*age,-2.69,2.93),5.94,-.27+.36*age,.22)
        else -> shot(v(-5.55,-3.56,.88),6.88-.66*age,-.55+.16*age,.20)
    }
}
