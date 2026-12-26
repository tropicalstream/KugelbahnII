package com.rayneo.kugelbahn2

import kotlin.math.*

private val cyan=lit(0x12cdef)
private val magenta=lit(0xf51278)
private val lime=lit(0x37ed72)
private val amber=lit(0xffa51a)
private val ultraviolet=lit(0x7631f8)
private val violet=paint(0x5636b4)
private val shell=paint(0x191440)
private val screen=paint(0x040819)
private val lamps=listOf(magenta,amber,cyan,ultraviolet,lime)

internal fun Geometry.arcadeDeck(y: Double) {
    // Layered console with edge lighting, etched perspective grid and speaker grilles.
    val o=Y*y
    slab(o-Y*.29,16.94,.43,10.2,shell)
    slab(o-Y*.09,17.02,.067,10.24,ultraviolet)
    slab(o-Y*.033,16.99,.066,10.22,screen)
    for(i in -10..10) slab(o+X*(i*.8),.013,.009,9.78,metal(0x4256b1))
    for(i in -6..6) slab(o+Z*(i*.8),16.5,.01,.013,metal(0x4256b1))
    for(s in listOf(-1,1)) {
        slab(o+Z*(4.96*s),16.7,.04,.036,cyan)
        slab(o+X*(8.34*s),.036,.04,9.95,cyan)
        for(i in 0..21)slab(o+v(s*(5.20+i*.132),-.30,5.11),.073,.245,.03,black)
        for(i in 0..4) slab(o+v(s*(1.92+i*.50),-.30,5.11),.39,.106,.035,lamps[i])
    }
    // A little cross key and two action switches on the deck.
    val pad=o+v(-7.12,0,3.67)
    disc(pad,Y,1.0,.18,dark,32)
    for(a in 0..3){
        val u=polar(a*PI/2)
        box(pad+u*.495+Y*.17,u*.31,Y*.123,(Y cross u)*.225,ink)
        box(pad+u*.57+Y*.295,u*.08,Y*.014,(Y cross u)*.108,cyan)
    }
    disc(pad+Y*.17,Y,.296,.24,ink)
    for(i in 0..1) {
        val p=o+v(6.12+i*1.27,.05,4.05-i*.62)
        disc(p,Y,.65,.12,dark);disc(p+Y*.12,Y,.5,.23,if(i==0) magenta else cyan)
        rim(p+Y*.18,Y,.51,.028,chrome)
    }
}

private fun Geometry.pixels(at: V,unit: Double,pattern: List<String>,tints: List<Finish>) {
    for((row,line) in pattern.withIndex()) for((col,pixel) in line.withIndex()) {
        if(pixel=='.')continue
        val p=at+v(col-(line.length-1)*.5,(pattern.size-1)*.5-row,0)*unit
        slab(p,unit*.982,unit*.982,unit*1.20,tints[pixel-'0'])
    }
}
private val heart=listOf(".00.00.","0110010","0100000",".00000.","..000..","...0...")
private val comet=listOf("....0....","...010...","...010...","..00100..",".0022200.","000101000","0..101..0","...2.2...")

internal fun Sculpture.arcade() {
    scopeAndRally()
    starPatrol()
    cabinet()
    polygonRace()
    worlds()
    with(g) {
        // Each illuminated chevron and its sound are keyed to the passing lift tray.
        for((i,era) in c.eras.withIndex()){
            val f=(i+.5)/c.eras.size
            val q=c.lift(f)-X*1.04
            val at=c.descent+c.liftTime*f
            rod(q-Z*.3,q+X*.61-Z*.3,.036,dark)
            moving({t,s->
                val a=(t-at).wrap(s*c.slot)
                turn(Y,.0,q+Y*(.24*sin(PI*min(1.0,a/.66))),.45+.78*exp(-1.46*a))
            }){
                for(side in listOf(-1,1))
                    box(X*(side*.128),v(.16,-side*.114,0),v(side*.034,.047,0),Z*.067,lit(era.hue))
            }
        }
    }
}
private fun Sculpture.scopeAndRally() = with(g) {
    // The physical flight and the green phosphor trace have the exact same parabola.
    val p=v(-5.41,4.48,-3.85)
    slab(p,3.07,2.84,.62,metal(0x527070))
    slab(p+Z*.32,2.94,2.73,.06,paint(0x162630))
    disc(p+Z*.38,Z,1.34,.13,dark,48)
    disc(p+Z*.45,Z,1.225,.03,paint(0x001d1a),56)
    rim(p+Z*.45,Z,1.26,.035,lime,52)
    for(i in -4..4) {
        val l=2*sqrt(1.40-i*i*.06)
        slab(p+v(i*.245,0,.47),.012,l,.01,paint(0x186044))
        slab(p+v(0,i*.245,.47),l,.012,.01,paint(0x186044))
    }
    for(dx in listOf(-1.29,1.29)) for(dy in listOf(-1.17,1.17))
        disc(p+v(dx,dy,.41),Z,.118,.18,chrome,14)
    val trace=c.hits.filter{it.type==Device.TRACE}
    tube(c.rail.subList(trace.first().k,trace.last().k+1).map{it.p-Z*.16},.021,lime,5)
    slab(p+v(0,-.38,.49),2.14,.038,.03,lime)
    slab(p+v(0,-.11,.49),.033,.52,.031,lime)
    for(h in trace) {
        val k=c.rail[h.k]
        moving({t,s->basis(-Y*(.09*exp(-11*(t-k.t).wrap(s*c.slot))))}){
            disc(k.p-Y*.33,Y,.31,.25,shell,16)
            rim(k.p-Y*.212,Y,.27,.036,lime,16)
        }
    }
    // Long white bats at the four reversals slide to intercept the incoming ball.
    slab(v(-1.53,3.27,-3.2),4.52,.10,2.38,screen)
    for(i in 0..13)slab(v(-3.56+i*.313,3.335,-3.2),.151,.024,.031,pearl)
    for(h in c.hits.filter{it.type==Device.BAT}) {
        val k=c.rail[h.k]
        val sign=if(h.note%2==0) 1 else -1
        val q=k.p+Z*(sign*.267)
        moving({t,s->
            val a=(t-k.t).wrap(s*c.slot)
            basis(X*(.33*sin(TAU*a/(s*c.slot)))+Z*(sign*.13*exp(-7*a)*sin(21*a)))
        }) {
            slab(q,1.12,.46,.127,pearl)
            slab(q-Y*.21,1.17,.068,.18,if(sign>0) cyan else magenta)
        }
    }
    for(i in 0..1){
        val digit=if(i==0)listOf("111","..1","111","1..","111") else listOf(".1.","11.",".1.",".1.","111")
        pixels(v(-2.25+i*1.65,4.87,-4.25),.155,digit,listOf(black,pearl))
    }
}

private fun Sculpture.starPatrol() = with(g) {
    val moth=listOf("0.......0",".01...10.",".0000000.","00.222.00","01.000.10","0.0...0.0")
    for(h in c.hits.filter{it.type==Device.BLAST}){
        val k=c.rail[h.k]
        val q=k.p+Y*1.45
        val accent=lamps[h.note]
        // Split each target into its own shower of tumbling pixels after the shot.
        moving({t,s->
            val a=(t-k.t).wrap(c.slot*s)
            val size=ease(((a-.52)/.28).coerceIn(0.0,1.0))
            turn(Z,.105*sin(4*t+h.note),q+Y*(.12*sin(3*t+h.note)),size)
        }){ pixels(O,.158,moth,listOf(accent,pearl,screen)) }
        moving({t,s->
            val u=(t-k.t).wrap(c.slot*s)
            turn(Y,.0,k.p+Y*.87,if(u<.12) 1.0-u/.12 else 0.0)
        }){slab(O,.082,1.24,.082,pearl)}
        for(j in 0..5) {
            val d=X.rotate(Z,j*TAU/6)+Z*(.55*sin(7.3*j))
            moving({t,s->
                val a=min(.52,(t-k.t).wrap(c.slot*s))
                turn(Z,11*a,q+d*(a*2.71)-Y*(4.9*a*a),1-a/.52)
            }){ slab(O,.23,.17,.17,accent);slab(X*.24,.085,.085,.085,pearl) }
        }
        slab(k.p-Y*.335,.67,.135,.77,shell)
        slab(k.p-Y*.279,.43,.03,.66,accent)
    }
    for(h in c.hits.filter{it.type==Device.SPRING}) {
        val k=c.rail[h.k]
        moving({t,s->
            val a=(t-k.t).wrap(c.slot*s)
            basis(-Y*(.126*exp(-8*a)*sin(20*a)))
        }){
            val p=k.p-Y*.47
            slab(p,.99,.45,.97,violet)
            slab(p+Y*.19,1.04,.132,1.03,cyan)
            slab(p-Y*.182,.93,.093,.99,magenta)
            for(s in listOf(-1,1))box(p+v(.125*s,-.02,.50),v(.14,-.09*s,0),v(.027*s,.042,0),Z*.016,pearl)
        }
    }
    for(h in c.hits.filter{it.type==Device.PRIZE}) {
        val k=c.rail[h.k]
        moving({t,s->
            val a=(t-k.t).wrap(c.slot*s)
            val lift=if(a<.5) .89*min(1.0,a/.34) else .0
            val size=max(1-a/.33,ease(((a-.60)/.28).coerceIn(.0,1.0)))
            turn(Y,3.8*t+h.note,k.p+Y*lift,size)
        }){
            rim(O,Z,.337,.064,amber,4,6);rim(O,Z,.244,.021,pearl,4,5)
            box(O,v(.089,.089,0),v(-.089,.089,0),Z*.053,gold)
        }
    }
}

private fun Sculpture.cabinet() = with(g) {
    val p=v(-2.13,-.80,-.94)
    slab(p-Y*1.24,3.26,5.44,1.58,shell)
    slab(p+v(0,.24,.81),2.85,2.11,.14,screen)
    for(s in listOf(-1,1)){
        slab(p+v(1.6*s,-1.23,.80),.084,5.39,.13,if(s==1) cyan else magenta)
        slab(p+v(1.55*s,-1.11,1.20),.194,.48,1.3,violet)
    }
    for(i in -5..5)slab(p+v(0,.20+i*.172,.887),2.74,.013,.011,paint(0x274087))
    moving({t,_->basis(p+v(.81*sin(1.87*t),.14+.16*sin(4*t),.995))}){
        pixels(O,.133,comet,listOf(cyan,pearl,magenta))
    }
    for(i in 0..5){
        val a=p+v((i-2.5)*.44,1.44,.91)
        slab(a,.31,.095,.121,lamps[i%5])
    }
    val desk=p+v(0,-1.14,1.30)
    slab(desk,3.13,.34,1.1,ink)
    slab(desk+v(0,.09,.56),3.06,.027,.034,cyan)
    val stick=desk+v(-.8,.20,.05)
    disc(stick,Y,.28,.09,dark)
    moving({t,_->pivot(stick,Z,.32*sin(t*2.3))}){
        rod(stick,stick+Y*.72,.082,chrome)
        orb(stick+Y*.78,.259,gem(0xf4133d),22)
    }
    for(i in 0..2){
        val pad=desk+v(.15+i*.48,.16,.1-.12*i)
        disc(pad,Y,.229,.10,black)
        moving({t,_->basis(-Y*(.089*max(0.0,sin(t*6+i*2.35))))}){
            disc(pad+Y*.10,Y,.171,.15,lamps[i])
        }
    }
    for(s in listOf(-1,1)) {
        val slot=p+v(.35*s,-2.24,.85)
        slab(slot,.47,.72,.13,dark)
        slab(slot+Z*.075,.38,.40,.05,magenta)
        slab(slot+Z*.111,.082,.31,.05,black)
    }
}

private fun Sculpture.polygonRace() = with(g) {
    val checkpoints=c.hits.filter{it.type==Device.TURBO}
    val first=checkpoints.first().k
    val last=c.rail.indexOfFirst{it.t>=c.eras[5].start}
    val sides=Array(2){ArrayList<V>()}
    for(i in first..last){
        val d=c.direction(i)
        val w=c.across(i)
        val p=c.rail[i].p-Y*.325
        for(j in 0..1){
            val side=sides[j]
            val q=p+w*(if(j==0) -.54 else .54)
            if(side.isNotEmpty()){
                val a=side.last();val b=c.rail[i-1].p-Y*.325
                if(j==0) face(b,a,q,p,ink) else face(p,q,a,b,ink)
            }
            side+=q
            if(i%2==0)box(q,d*.11,w*.072,Y*.048,if(i%4==0) ivory else paint(0xe92445))
        }
        if((i-first)%29==0 && c.rail.none{it.p.y<p.y && (it.p-p).copy(y=.0).length<.47}){
            val a=p.copy(y=c.floor)
            rod(a,p,.093,metal(0x483478))
            disc(a+Y*.05,Y,.255,.095,shell,8)
            box(p-Y*.066,w*.49,Y*.06,d*.08,dark)
        }
    }
    for(side in sides)tube(side,.027,magenta,6)
    for(h in checkpoints){
        val k=c.rail[h.k]
        val d=c.direction(h.k)
        val w=c.across(h.k)
        val q=k.p+Y*.73
        for(s in listOf(-1,1)) {
            rod(k.p+w*(s*.61)-Y*.32,q+w*(s*.61),.046,cyan)
            orb(q+w*(s*.61),.081,magenta,8)
        }
        for(i in -4..4)for(j in 0..1)
            box(q+w*(i*.135)+Y*(j*.134),w*.0675,Y*.067,d*.052,if((i+j)%2==0) pearl else screen)
    }
    // Faceted horizon and a slatted sunset inside the spiral.
    val sun=v(4.61,.48,-.93)
    for(i in -6..6){
        val h=i*.196
        val r=sqrt(1.78-h*h)
        slab(sun+Y*h,2*r,.142+.046*(i+6)/12,.094,if(i< -1) magenta else if(i<3) lit(0xff5118) else amber)
    }
    for(i in 0..6){
        val p=v(1.27+i*.747,c.floor,.33+.55*cos(i*2.4))
        val peak=p+v(.21*sin(i*1.3),3.37+1.65*(.5+.5*cos(2.45*i)),.09)
        for(j in 0..4){
            val a=p+polar(TAU*j/5)*.94
            val b=p+polar(TAU*(j+1)/5)*.94
            face(b,a,peak,peak,if(j%2==0) violet else shell)
            rod(a,peak,.018,if(j%2==0) cyan else ultraviolet,4)
        }
    }
    // A low polygon pace car runs alongside the rail on a separate lane.
    val start=c.rail[first].t
    val span=c.rail[last].t-start
    moving({t,s->
        val age=(t-start).wrap(c.slot*s)
        val u=age.wrap(span)
        val b=c.sample(start+u)
        val w=(b.dir cross Y).unit()
        val k=if(age<span) min(1.0,min(u,span-u)*6.0) else .0
        basis(b.p-w*.395-Y*.176,b.dir*k,(w cross b.dir)*k,w*k)
    }){
        slab(O,.65,.129,.235,paint(0xf01f31))
        slab(-X*.036+Y*.089,.261,.091,.190,cyan)
        slab(-X*.264+Y*.103,.084,.045,.301,amber)
        for(s in listOf(-1,1))for(i in listOf(-1,1)){
            disc(v(s*.206,-.051,i*.12),Z,.076,.06,black,8)
            slab(v(.33,.033,i*.076),.02,.041,.046,pearl)
        }
    }
}

private fun Sculpture.worlds() = with(g) {
    val globe=v(2.39,-1.30,1.46)
    val links=c.hits.filter{it.type==Device.LINK}
    // A rotating longitude grid. A packet leaves each port on contact with a marble.
    moving({t,_->pivot(globe,Y,t*.66)}){
        orb(globe,1.003,paint(0x143094),24)
        for(i in 0..5)rim(globe,polar(PI*i/6),1.025,.015,cyan,32,4)
        for(i in -2..2)rim(globe+Y*(i*.35),Y,sqrt(1.05-i*i*.1225),.016,cyan,32,4)
        for(i in 0..14)orb(globe+polar(i*2.40).rotate((Y cross polar(i*2.40)).unit(),(i-7)*.137)*1.04,.078,pearl,8)
    }
    for(h in links){
        val k=c.rail[h.k]
        val dest=globe+v((h.note-1)*.61,-.26,.77)
        val a=k.p+Z*.34
        rod(a,dest,.022,ultraviolet)
        orb(a,.11,cyan,10)
        moving({t,s->
            val f=min(1.0,(t-k.t).wrap(s*c.slot)/.49)
            turn(Y,0.0,a.mix(dest,f),sin(PI*f))
        }){ orb(O,.144,pearl,10) }
    }
    for(h in c.hits.filter{it.type==Device.BUILD}){
        val k=c.rail[h.k]
        val n=intArrayOf(4,6,5,7)[h.note]
        val p=k.p.copy(y=c.floor)+v(.0,.279,-1.1)
        for(i in 0 until 2){
            val x=p+X*((i-.5)*.432)
            moving({t,s->
                val a=(t-k.t).wrap(s*c.slot)
                val f=ease(min(1.0,a/.48))
                val span=.28+.72*f+.11*sin(a*14)*exp(-4*a)-.72*ease(((a-c.slot*s+.58)/.58).coerceIn(.0,1.0))
                basis(x-Y*(span*.22),X,Y*max(.08,span),Z)
            }) {
                for(j in 0 until n-i){
                    val top=j==n-i-1
                    slab(Y*(j*.45),.421,.439,.45,if(top) lime else if(j%2==0) violet else paint(0x295dad))
                    if(j>0 && j%2==i)slab(v(0,j*.45,.232),.18,.14,.02,amber)
                }
            }
        }
        val q=k.p-Y*.37
        slab(q,.82,.21,.84,shell);slab(q+Y*.096,.85,.041,.86,lime)
        rod(q,q.copy(y=c.floor),.095,chrome)
    }
    val warp=c.hits.single{it.type==Device.WARP}
    val enter=c.rail[warp.k]
    for(i in 0..6){
        val j=warp.k+i*4
        val k=c.rail[j]
        val d=c.direction(j)
        val hue=listOf(magenta,ultraviolet,cyan)[i%3]
        val radius=1.025-.074*i
        moving({t,s->
            val a=(t-k.t).wrap(s*c.slot)
            turn(d,PI*i/7+t*(if(i%2==0) .64 else -.64),k.p,1.0+.18*sin(12*a)*exp(-5*a))
        }){
            rim(O,d,radius,.064,shell,8)
            rim(O,d,radius-.046,.028,hue,8)
            for(jj in 0..3) {
                val p=X.rotate(d,PI*jj/2)*radius
                orb(p,.064,pearl,8)
            }
        }
    }
    val finish=c.rail[c.hits.single{it.type==Device.LIFE}.k]
    moving({t,s->
        val a=(t-finish.t).wrap(s*c.slot)
        val rise=sin(PI*min(1.0,a/1.36))
        turn(Y,.38*sin(t*3),finish.p+Y*(1.01+rise*.69)-Z*.52,1.0+.32*rise)
    }){pixels(O,.154,heart,listOf(magenta,pearl))}
    // A line of chase lights leads back to the elevator.
    for(i in 0..15) {
        val p=enter.p.copy(y=c.floor+.035)+v(-1.24,0,1.62-i*.335)
        slab(p,.128,.065,.13,lamps[i%lamps.size])
    }
}
