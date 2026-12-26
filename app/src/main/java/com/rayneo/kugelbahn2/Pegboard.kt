package com.rayneo.kugelbahn2

import kotlin.math.*

/** Coordinates along and across the tilted playfield, measured at ball-centre height. */
object Pegboard {
    const val radius=.109
    const val length=5.36
    private const val gravity=4.97 // 5/7 g sin(theta)
    private const val sine=gravity*7/(5*9.81)
    val down=v(0,-sine,sqrt(1-sine*sine))
    val normal=down cross X
    val origin=v(0,2.09,-1.68)
    val entry=v(2.58,0,0)+down*1.35
    val start=origin-X*1.821
    data class Pin(val row: Int,val x: Double,val y: Double){
        val p=origin+X*x+down*y
    }
    val pins=(0..6).flatMap { j->
        (-4..4-j%2).map { i-> Pin(j,.84*(i+(j%2)*.5)+.46,.74+j*.68) }
    }

    // Use a fixed clock so a passage has identical contacts on the headset, in
    // slow motion and in a capture. There is no spline under the pin field.
    fun roll(rail: ArrayList<Knot>,hits: ArrayList<Hit>): V {
        var x=start.x
        var y=0.0
        var vx=entry.x
        var vy=1.35
        val dt=1.0/240
        repeat(240*8) {
            vy+=gravity*dt
            x+=vx*dt
            y+=vy*dt
            var contact=-1
            val r=RADIUS+radius
            for(i in pins.indices) {
                val pin=pins[i]
                val dx=x-pin.x
                val dy=y-pin.y
                if(abs(dx)>r || abs(dy)>r) continue
                val dist=sqrt(dx*dx+dy*dy)
                if(dist>r) continue
                val nx=dx/dist
                val ny=dy/dist
                val inward=vx*nx+vy*ny
                if(inward>=0) continue
                x=pin.x+r*nx
                y=pin.y+r*ny
                vx-=1.77*inward*nx
                vy-=1.77*inward*ny
                contact=i
            }
            val p=origin+X*x+down*y
            val prev=rail.last()
            rail+=Knot(p,prev.t+dt,prev.s+(p-prev.p).length,sqrt(vx*vx+vy*vy),air=true)
            if(contact>=0) hits+=Hit(rail.lastIndex,Device.PIN,contact)
            if(y>=length) return X*vx+down*vy
        }
        error("Pegboard did not drain")
    }
}
