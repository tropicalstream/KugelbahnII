package com.rayneo.kugelbahn2

import kotlin.math.*

// Material indices 9–16 use the astronomy surface program. Supply the physical
// centre in the tint channels so the shader can trace rays for each eye.
private fun surface(center:V,index:Int)=Finish(center,index.toDouble())
internal val moonPosition=v(-7.76,6.28,-2.02)
internal val ringAxis=v(.32,.93,.18).unit()
internal val galaxyAxis=v(-.19,.92,.35).unit()
private val ion=lit(0x6ad6ff)
private val midnight=metal(0x123168)

internal fun Sculpture.planetarium(){
    orbitalRail()
    observatories()
    transmitter()
    val earth=Beacon.MOON.center
    moving({t,_->turn(Y,-.42+.126*t,earth)}){
        orb(O,Beacon.MOON.radius,surface(earth,9),64)
    }
    g.orb(moonPosition,.48,surface(moonPosition,10),40)
    moving({t,s->
        val age=(t-ECHO_START).wrap(s*c.slot)
        turn(Y,.0,echoPosition(age),if(age<2*ECHO_TIME) 1.0 else .0)
    }){ orb(O,.053,lit(0x76ff93),10) }
    for(b in listOf(Beacon.SUN,Beacon.PROXIMA)){
        val p=b.center
        val r=b.radius
        val dwarf=b==Beacon.PROXIMA
        g.orb(p,r,surface(p,if(dwarf) 12 else 11),54)
        // Coronal prominences grow out of two magnetic footpoints.
        for(i in 0..10){
            val normal=X.rotate(Z,i*2.40).rotate(X,.54*sin(14.0*i))
            val across=(Z cross normal).unit()
            val hue=lit(if(dwarf)0xff4822 else 0xff8719)
            moving({t,_->
                val swell=.26+.08*sin(t*1.45+10*i)
                basis(p+normal*(r*.952),across*r,normal*(r*swell),Z*r)
            }){
                tube(List(19){j->val a=PI*j/18;v(.32*cos(a),sin(a)*(1+.15*cos(a*4)),.084*sin(a*2))},.016,hue,4)
            }
        }
    }
    val saturn=Beacon.SATURN.center
    g.orb(saturn,Beacon.SATURN.radius,surface(saturn,13),64)
    val axis=(X-ringAxis*ringAxis.x).unit()
    for(i in 0 until 144){
        val a=axis.rotate(ringAxis,i*TAU/144)
        val b=axis.rotate(ringAxis,(i+1)*TAU/144)
        for((inner,outer) in listOf(1.69 to 2.35,2.44 to 2.81)){
            g.face(saturn+a*inner,saturn+a*outer,saturn+b*outer,saturn+b*inner,surface(saturn,14))
        }
    }
    // The smallest bodies live on a tilted plane between Saturn and the rail.
    for(i in 0..2) moving({t,_->pivot(saturn,ringAxis,t*(.22+i*.095))}) {
        for(j in 0..38){
            val radial=axis.rotate(ringAxis,j*2.399+i*.542)
            val p=saturn+radial*(2.85+.054*i+.024*sin(j*3.13))+ringAxis*(.042*cos(j*4.6))
            orb(p,.009+.018*(.5+.5*cos(j*4.7)),if(j%6==0) pearl else silver,6)
        }
    }
    val red=Beacon.PROXIMA.center
    moving({t,_->pivot(red,v(.49,1,-.32).unit(),t*.78)}){
        orb(red+Z*1.45,.178,paint(0xa35c2c),22)
    }
    pulsar()
    val bh=Beacon.CORE.center
    // Invisible bounding sphere for the disk and the lensed photon ring.
    g.orb(bh,2.72,surface(bh,15),56)
    val galaxy=Beacon.M31.center
    // A thin galactic plane allows the star cloud to pass in front of the dust lanes.
    val major=(X-galaxyAxis*galaxyAxis.x).unit()*3.30
    val minor=galaxyAxis cross major
    g.face(galaxy-major-minor,galaxy+major-minor,galaxy+major+minor,galaxy-major+minor,surface(galaxy,16))
}

private fun Sculpture.orbitalRail()=with(g){
    val paths=Array(2){ArrayList<V>()}
    var tie=0.0
    var count=0
    for((i,k) in c.rail.withIndex()){
        if(k.s<.34 || c.rail.last().s-k.s<.2)continue
        val w=c.across(i)
        val d=c.direction(i)
        val up=w cross d
        val p=k.p-up*.196
        paths[0]+=p-w*.145;paths[1]+=p+w*.145
        if(k.s>tie) {
            val q=p-up*.049
            val color=if(count++%4==0)lit(c.visit(k.t).target.hue) else midnight
            box(q,d*.035,w*.226,up*.024,color)
            tie=k.s+.79
        }
    }
    for((i,path) in paths.withIndex())tube(path,.045,if(i==0)chrome else metal(0x6695d2),7)
    // Individual relay gates open in response to each passage.
    for(h in c.hits.filter{it.type==Device.RELAY && it.k>0 || it.type==Device.RETURN}){
        val k=c.rail[h.k]
        val d=c.direction(h.k)
        val u=c.across(h.k)
        val accent=lit(c.visit(k.t).target.hue)
        rim(k.p,d,.615,.037,midnight,36,6)
        moving({t,s->
            val a=(t-k.t).wrap(c.slot*s)
            turn(d,t*.73+ease(min(1.0,a/.80))*PI/2,k.p,1+.28*sin(6.0*a)*exp(-3.5*a))
        }){
            for(i in 0..3){
                val a=u.rotate(d,PI/2*i)
                val v=d cross a
                tube(List(11){j->a.rotate(d,(j-5)*.116)*.54},.019,accent,5)
                box(a*.613,a*.075,v*.052,d*.09,chrome)
            }
        }
    }
}

private fun Sculpture.transmitter()=with(g){
    val p=c.hub
    for(s in listOf(-1,1)){
        val a=p+Y*(s*c.height)
        rim(a,Y,.835,.052,midnight,40)
        rim(a,Y,.885,.017,ion,40)
    }
    for(i in 0 until 3){
        val a=polar(PI/2+i*PI/2)*.81
        rod(c.base+a,c.top+a,.026,chrome,6)
    }
    for(i in 0..1) moving({t,_->basis(c.lift(((t-c.descent+i*c.slot)/c.liftTime).wrap(2.0)))}){
        disc(-Y*.246,Y,.17,.098,midnight,18,.25)
        rim(-Y*.216,Y,.207,.021,ion,18)
        rim(-Y*.282,Y,.163,.019,gold,18)
    }
    for(i in 1..10){
        val q=c.base+Y*(2*c.height*i/11.0)
        moving({t,_->
            val f=(t-c.descent-c.liftTime*i/11).wrap(c.lap)
            turn(Y,t*1.61+i*.14,q,.91+.36*exp(-2.8*f))
        }){
            rim(O,Y,.694,.018,midnight,28,5)
            for(j in 0..2)tube(List(8){k->polar(j*TAU/3+k*.135)*.70},.017,ion,5)
        }
    }
}

private fun Sculpture.observatories()=with(g){
    // A free-flying observatory with twin articulated solar arrays and a gold mirror.
    val p=v(-5.86,2.24,-1.53)
    moving({t,_->turn(Y,.38*sin(t*.54),p+Y*(.18*sin(t*.77)))}){
        disc(O,Z,.25,.74,chrome,14)
        disc(Z*.38,Z,.31,.17,midnight,14)
        disc(Z*.469,Z,.25,.019,gold,12)
        disc(Z*.49,Z,.104,.059,ink,12)
        for(s in listOf(-1,1)){
            rod(X*(s*.19),X*(s*1.59),.026,chrome)
            for(i in 0..3)for(j in 0..1){
                val q=v(s*(.48+i*.30),(j-.5)*.36,0)
                slab(q,.297,.356,.047,silver)
                slab(q+Z*.029,.273,.338,.022,paint(0x2347b5))
            }
        }
    }
}

private fun Sculpture.pulsar()=with(g){
    val p=Beacon.CRAB.center
    val spin=v(-.40,.90,-.17).unit()
    val pole=v(-.18,.98,.15).unit()
    orb(p,.273,pearl,26)
    for(i in 0..3)rim(p,spin,.452+.16*i,.018,if(i%2==0)ion else midnight,48,5)
    // Slow visual rotation for comfortable viewing. The sound carries the 30 Hz rate.
    moving({t,_->pivot(p,spin,t*1.64)}){
        for(s in listOf(-1,1)){
            val side=pole*s.toDouble()
            rod(p,p+side*1.89,.037,pearl)
            for(i in 0 until 5){
                val axis=(side cross X).unit().rotate(side,i*TAU/5)
                tube(List(24){j->val u=j/23.0
                    p+side*(u*2.17)+axis.rotate(side,5*u)*(.034+.144*u)
                },.014,ion,5)
            }
        }
    }
}
