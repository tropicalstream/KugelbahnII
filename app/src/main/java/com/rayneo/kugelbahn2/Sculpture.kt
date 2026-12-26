package com.rayneo.kugelbahn2

import kotlin.math.*

// Count changes reveal fixed slots in the order 0, 4, 2/6, 1/3/5/7.
// A marble already in motion keeps the same finish when the count changes.
val marbles = intArrayOf(0xf4f6fa,0x3974ff,0xffbd17,0x13da69,0xff391e,0x9947ff,0x10e6fb,0xff3089)
val ballFinishes=marbles.mapIndexed { i,color ->
    Finish(rgb(color),if(i==0) 7.0 else 8.0)
}
const val FLOOR = -3.11
const val JOINTS = 160
class Sculpture(val c: Course,private val title: Boolean=false) {
    private var rider=false
    private val steam=c.run==Run.STEAM
    private val iron=c.run==Run.VIADUCT
    private val timber=Finish(rgb(0x965433),5.0)
    val g=Geometry()
    private val ceramic=paint(c.run.enamel)
    private val glow=lit(c.run.light)
    val poses=FloatArray(JOINTS*16)
    private val motors=ArrayList<(Double,Int)->FloatArray>()
    internal fun moving(motion: (Double,Int)->FloatArray,build: Geometry.()->Unit) {
        val old=g.joint
        motors+=motion
        g.joint=motors.size
        check(g.joint<JOINTS)
        g.build()
        g.joint=old
    }
    fun update(t: Double,step: Int,inside: Boolean=false) {
        rider=inside
        for(i in motors.indices) motors[i](t,step).copyInto(poses,(i+1)*16)
    }
    init {
        basis(O).copyInto(poses)
        with(g) {
            if(title) { titleMachine();return@with }
            if(c.run==Run.COSMOS) planetarium() else {
                plinth()
                track()
                centerpiece()
                installMechanisms()
                when(c.run.lift) { Lift.WHEEL -> wheel();Lift.CHAIN -> chain();Lift.SCREW -> screw() }
                for(hit in c.hits) device(hit)
            }
            for(i in 0 until N) {
                moving({t,step->
                    val b=c.sample(t+i*c.slot)
                    val a=(b.dir cross Y)
                    turn(if(a.length<.05) Z else a.unit(),-b.spin,b.p,if(i%step==0 && !(i==0 && rider)) 1.0 else 0.0)
                }) { orb(O,RADIUS,ballFinishes[i],if(i==0) 48 else 28) }
            }
        }
    }
    private fun Geometry.titleMachine() {
        val q=v(0,1.72,0)
        val teal=metal(0x15858a)
        val ice=lit(0x51ffe6)
        for(s in listOf(-1.0,1.0)) {
            // A pair of wind-up wings and cam-operated bars.
            val a=q+v(2.55*s,0,-.37)
            val b=q+v(3.94*s,0,-.37)
            moving({t,_->pivot(a,Z,-t*.84*s)}) { gear(a,.84,24) }
            moving({t,_->pivot(b,Z,t*1.26*s)}) { gear(b,.56,16) }
            for(i in -3..3) {
                val offset=v(1.19*s,i*.23,-.81)
                val end=v((5.2-.24*abs(i))*s,i*.51,-.81)
                val start=q+offset
                val e=q+end
                val d=(end-offset).unit()
                val index=if(s<0) i+3 else 3-i
                rod(start,e,.022,gold,8)
                moving({t,_->
                    val u=t-titleStrikes[index.coerceAtMost(5)]/120.0
                    val pressure=if(t in 3.0..5.3) (if(u>=0) exp(-10*u) else .0)
                        else exp(-10*(t-.25*index-(if(s<0) 0.0 else 1.0)).wrap(2.0))
                    basis(d*(pressure*.36))
                }){
                    disc(e-d*.33,d,.083,.71,teal,10)
                    disc(e+d*.03,d,.092,.061,gold,10)
                    orb(e+d*.16,.064,if(i%2==0) ice else flame,10)
                }
            }
            for(sign in listOf(-1,1)){
                val p=q+v(2.54*s,sign*.96,-.65)
                rod(p-X*.82,p+X*.82,.023,gold)
                orb(p+X*(s*.82),.061,flame)
            }
        }
        disc(q-Z*.69,Z,1.73,.15,ink,84)
        rim(q-Z*.54,Z,1.79,.054,gold,96)
        rim(q-Z*.52,Z,1.64,.024,ice,96)
        moving({t,_->pivot(q,Z,t*.22)}) {
            for(i in 0 until 72){
                val d=X.rotate(Z,TAU*i/72)
                val major=i%6==0
                box(q+d*1.885-Z*.54,d*(if(major) .146 else .068),(Z cross d)*.022,Z*.043,if(major) pearl else gold)
            }
        }
        for(j in 0..1) {
            val axis=v(if(j==0) .68 else -.68,.61,.41).unit()
            val a=(axis cross Z).unit()
            val r=if(j==0) 1.52 else 1.30
            rim(q,axis,r,.052,if(j==0) gold else silver,92,8)
            moving({t,_->pivot(q,axis,(if(j==0) PI else -PI*.5)*t)}) {
                orb(q+a*r,.18,if(j==0) gem(0xff5e33) else gem(0xffc328),20)
                orb(q-a*r,.086,ice,14)
            }
        }
        moving({t,_->
            val pulse=titlePulse(t)
            turn(v(.32,1,.27).unit(),t*1.54,q,.94+.065*pulse)
        }) {
            orb(O,.88,gem(0x17e3cc),52)
            rim(O,Y,.894,.029,gold,64)
            for(s in listOf(-1,1))rim(Y*(s*.077),Y,.881,.014,pearl,64)
        }
    }
    private fun Geometry.plinth() {
        if(c.run==Run.PIXEL){arcadeDeck(c.floor);return}
        if(c.run==Run.GRAND){grandBase(c.floor);return}
        if(iron) {workbench();return}
        fun ellipse(y: Double,rx: Double,rz: Double,w: Double,m: Finish) =
            tube(List(105){val a=it*TAU/104; v(rx*cos(a),y,rz*sin(a))},w,m)
        fun layer(y: Double,w: Double,d: Double,h: Double,m: Finish) {
            val a=v(0,y,0)
            for(i in 0 until 96) {
                fun edge(j: Int)=v(w*cos(j*TAU/96),0,d*sin(j*TAU/96))
                val b=a+edge(i)
                val e=a+edge(i+1)
                face(a,e,b,b,m)
                face(b,e,e-Y*h,b-Y*h,m)
            }
        }
        layer(FLOOR,6.48,4.17,.23,if(steam) timber else Finish(rgb(0x162337),4.0))
        layer(FLOOR-.22,6.25,4.01,.17,ceramic)
        ellipse(FLOOR,6.45,4.15,.036,gold)
        ellipse(FLOOR-.21,6.44,4.14,.024,glow)
        ellipse(FLOOR-.39,6.21,3.98,.042,brass)
        ellipse(FLOOR+.006,5.99,3.76,.014,brass)
        for(i in 0..95) {
            val a=i*TAU/96
            val p=v(6.14*cos(a),FLOOR+.012,3.89*sin(a))
            rod(p,p+polar(a)*(if(i%4==0) .20 else .08),.012,if(i%12==0) glow else gold,4)
        }
        val ctr=when(c.run) { Run.ORRERY -> v(3.21,FLOOR+.014,1.13);else -> v(0,FLOOR+.014,0) }
        for(i in 1..4) rim(ctr,Y,i*.48,.012,if(i==4) brass else dark,56,4)
    }
    private fun Geometry.column(p: V,r: Double=.065) {
        val a=p.copy(y=c.floor)
        if(p.y<c.floor+.13) return
        rod(a,p,r,dark)
        rod(a+X*(r*.98),p+X*(r*.98),r*.19,gold,5)
        disc(a+Y*.055,Y,r*2.6,.11,brass,12,r*2)
        disc(a+Y*.185,Y,r*1.5,.17,ceramic,12)
        disc(a+Y*.28,Y,r*1.62,.034,gold,12)
        disc(p-Y*.05,Y,r*1.52,.095,gold,12)
    }
    private fun Geometry.track() {
        val rails=Array(2){ArrayList<V>()}
        fun flush() {
            for((j,a) in rails.withIndex()) {
                if(c.run==Run.PIXEL) {
                    tube(a,.048,chrome,10)
                    tube(a.map{it-Y*.04},.024,if(j==0) lit(0xfa228e) else glow,5)
                } else if(c.run==Run.GRAND) tube(a,.049,if(j==0) chrome else gold,9)
                else if(iron) tube(a,.052,chrome,14)
                else tube(a,.046,if(steam) gold else if(j==0) metal(0x85b4d4) else metal(0xfab85c),8)
                a.clear()
            }
        }
        var atTie=-1.0
        var atPost=-1.0
        val board=c.sections.firstOrNull{it.kind==Feature.PINS}
        for((i,k) in c.rail.withIndex()) {
            // Leave the last portion of the delivery to the carrier. The
            // rising ball needs an opening between the ends of the rails.
            if(k.s<.34 || c.rail.last().s-k.s<.19)continue
            if(board!=null && i>board.first && i<board.last) {
                if(rails[0].isNotEmpty())flush()
                continue
            }
            if(k.air) {
                if(rails[0].isNotEmpty()) flush()
                if(i<c.rail.lastIndex && c.rail[i+1].air) continue
            }
            val d=c.direction(i)
            val w=c.across(i)
            val up=(w cross d).unit()
            val p=k.p-up*.196
            rails[0]+=p-w*.145
            rails[1]+=p+w*.145
            if(k.s-atTie>.52 || i==c.rail.lastIndex) {
                atTie=k.s
                val q=p-up*.056
                box(q,d*.043,w*.226,up*.03,if(i%3==0) ceramic else if(iron) dark else brass)
                for(s in listOf(-1.0,1.0)) rod(q+w*(s*.192),q+w*(s*.218),.043,if(iron) chrome else gold,6)
                val clearOfLift=(c.run.lift!=Lift.SCREW || (q-c.hub).copy(y=.0).length>1.46)
                if(c.run!=Run.PIXEL && clearOfLift && !k.loop && up.y>.7 && k.s-atPost>3.3 && (!iron || k.p.y<1.42) && ((c.run!=Run.GRAND && k.p.y<-.38) ||
                    c.rail.none { abs(it.p.x-q.x)<.34 && abs(it.p.z-q.z)<.34 && it.p.y<q.y-.1 })) {
                    if(iron && q.y>FLOOR+.22) {
                        val a=q.copy(y=FLOOR)
                        strap(a,q,Z,metal(0x899ab1),.21)
                        slab(a+Y*.067,.55,.134,.48,ceramic)
                    } else if(!iron) column(q)
                    atPost=k.s
                }
            }
        }
        flush()
    }
    private fun Geometry.gear(p: V,r: Double,n: Int,axis: V=Z) {
        val up=if(axis==Y) Z else Y
        rim(p,axis,r*.82,.084,gold,n*2)
        rim(p,axis,r*.59,.024,glow,n*2)
        for(i in 0 until n) {
            val a=TAU*i/n
            val d=X*cos(a)+up*sin(a)
            box(p+d*r*.956,d*(r*.092),(-X*sin(a)+up*cos(a))*(r*1.53/n),axis*.063,brass)
            if(i%3==0) rod(p,p+d*r*.85,r*.075,gold,6)
        }
        disc(p,axis,r*.38,.24,ceramic)
        disc(p+axis*.11,axis,r*.24,.1,gold)
        disc(p+axis*.18,axis,r*.14,.04,glow)
    }
    private fun Geometry.cup() {
        disc(-Y*.247,Y,.186,.092,ceramic,14,.236)
        rim(-Y*.234,Y,.211,.021,gold,16)
        rim(-Y*.279,Y,.164,.014,glow,16,4)
    }
    private fun Geometry.wheel() {
        val p=c.hub-Z*.67
        for(s in listOf(-1.0,1.0)) {
            val q=p+Z*(s*.4)
            for(j in listOf(-1.0,1.0)) {
                val b=q+X*(1.16*j)+Y*FLOOR
                rod(b,q,.102,dark)
                rod(b+Z*.089,q+Z*.089,.024,brass)
                disc(b+Y*.06,Y,.23,.12,gold,16)
            }
            rim(q,Z,.38,.068,ceramic)
        }
        rod(p-Z*.55,p+Z*.55,.18,brass)
        moving({t,_-> pivot(p,Z,-(t-c.descent)*PI/c.liftTime) }) {
            for(s in listOf(-1.0,1.0)) {
                val q=p+Z*(s*.283)
                rim(q,Z,H,.059,gold,84)
                rim(q,Z,H-.19,.034,ceramic,84)
                rim(q,Z,H-.115,.016,glow,84,4)
                rim(q,Z,.98,.036,brass,48)
                for(i in 0 until 12) {
                    val a=i*PI/6
                    val d=X*cos(a)+Y*sin(a)
                    val b=q+d*H
                    val tangent=Z cross d
                    rod(q+tangent*.37,b,.036,gold,6)
                    rod(q-tangent*.37,b,.021,silver,6)
                    disc(b,Z,.105,.095,ceramic,10)
                    disc(b+Z*.056,Z,.054,.031,pearl,8)
                }
            }
            gear(p+Z*.51,.71,24)
        }
        moving({t,_->pivot(p+v(1.05,-.55,.425),Z,(t-c.descent)*PI*1.5/c.liftTime)}) {
            gear(p+v(1.05,-.55,.425),.49,16)
        }
        for(i in 0 until 2*c.seats) moving({t,_->
            val u=((t-c.descent+i*c.slot)/c.liftTime).wrap(2.0)
            val recess=if(u>1) .61*ease(min(1.0,min(u-1,2-u)*36)) else .0
            basis(c.lift(u)-Z*recess)
        }) {
            cup()
            rod(v(0,-.21,-.19),v(0,-.21,-.275),.045,gold)
            rod(v(0,-.21,-.275),v(0,0,-.275),.045,gold)
            rod(v(0,0,-.275),v(0,0,-.62),.058,brass)
        }
    }
    private fun Geometry.chain() {
        val hub=c.hub
        val H=c.height
        column(hub+v(-.32,H,-.38),.15)
        for(x in listOf(0.0,-.52)) {
            rod(hub+v(x,-H,-.33),hub+v(x,H,-.33),.078,brass)
            rod(hub+v(x,-H,-.255),hub+v(x,H,-.255),.021,glow)
            for(i in 0..20) disc(hub+v(x,H*(i/10.0-1),-.33),Y,.101,.082,ceramic,8)
        }
        for(y in listOf(-H,H)) {
            val p=hub+v(-.26,y,-.44)
            moving({t,_->pivot(p,Z,t*2*H/c.liftTime/.3)}) { gear(p,.4,12) }
        }
        for(i in 0 until 2*c.seats) moving({t,_->
            basis(c.lift(((t-c.descent+i*c.slot)/c.liftTime).wrap(2.0)))
        }) { cup();rod(-Y*.258,-Y*.258-Z*.33,.047,gold) }
    }
    private fun Geometry.screw() {
        val h=c.hub
        column(h+Y*(H+.16),.169)
        for(angle in listOf(-PI*.22,PI*.73,PI*1.22)) {
            val q=h+polar(angle)*1.25
            column(q+Y*H,.045)
        }
        for(s in listOf(-1.0,1.0)){
            tube(List(55){i-> h+Y*(H*s)+polar(PI*(.55+1.39*i/54))*1.25},.04,gold)
        }
        moving({t,_->pivot(h,Y,-(t-c.descent)*TAU*3/c.liftTime)}) {
            gear(h+Y*(H+.04),.51,18,Y)
            for(i in 0 until 4) {
                val d=polar(PI/2-TAU*i/4)
                rod(h+d*.36-Y*H,h+d*.36+Y*H,.037,glow)
                for(j in 0..4) rod(h+d*.36+Y*(H*(j*.5-1)),h+Y*(H*(j*.5-1)),.05,gold)
            }
        }
        for(i in 0 until c.seats) moving({t,_->
            val u=((t-c.descent+i*c.slot)/c.liftTime).wrap(1.0)
            turn(Y,-u*TAU*3,c.lift(u))
        }) {cup();rod(-Y*.255,-Y*.255-Z*.6,.045,gold)}
        tube(List(166){val u=(it+6)/179.0; c.lift(u)+polar(PI/2+TAU*3*u)*.25},.034,silver)
    }
    /** Slide-crank, eccentric pin and crosshead share the same crank angle. */
    private fun Geometry.engine() {
        val red=paint(0xaa3222)
        val iron=metal(0x52605c)
        val axle=v(-1.56,-.41,.38)
        val boiler=v(.40,-.42,-.59)
        val hub=boiler+X*1.48
        val bed=v(-.68,-2.77,-.29)
        slab(bed,5.25,.58,2.14,timber)
        slab(bed+Y*.32,5.38,.088,2.23,gold)
        slab(bed+Y*.39,5.14,.10,2.04,ceramic)
        for(i in 0..14) disc(bed+v(-2.38+.34*i,.013,1.08),Z,.057,.07,gold,8)
        for(x in listOf(-.68,1.39)) {
            slab(v(x,-1.78,-.59),.31,1.42,.85,ceramic)
            slab(v(x,-2.33,-.59),.48,.12,1.03,gold)
        }
        disc(boiler,X,.816,2.93,ceramic,48)
        for(j in 0..5) {
            val p=boiler+X*(-1.42+.57*j)
            disc(p,X,.842,.069,if(j==0 || j==5) gold else brass,48)
            for(k in 0 until 12)orb(p+Y.rotate(X,TAU*k/12)*.849,.041,gold,8)
        }
        disc(hub,X,.79,.11,iron)
        disc(hub+X*.065,X,.445,.08,brass)
        // Flared stack with alternating pressure bands and a mechanical gauge.
        val stack=boiler+v(.83,.75,0)
        disc(stack+Y*.99,Y,.219,2.05,iron)
        for(h in listOf(.13,1.35,1.95))disc(stack+Y*h,Y,.26,.075,gold)
        disc(stack+Y*1.70,Y,.243,.45,ceramic,28,.45)
        rim(stack+Y*1.94,Y,.426,.056,gold,38)
        disc(stack+Y*1.944,Y,.39,.035,black,36)
        val gauge=boiler+v(-.37,1.22,.30)
        rod(gauge-Y*.66,gauge,.111,brass)
        disc(gauge,Z,.42,.2,gold,36)
        disc(gauge+Z*.11,Z,.36,.045,ivory,36)
        for(i in -5..5){
            val d=Y.rotate(Z,.394*i)
            rod(gauge+Z*.14+d*.248,gauge+Z*.14+d*.32,.021,ink,6)
        }
        moving({t,_->pivot(gauge,Z,.58*sin(t*1.65)+.2*sin(t*6))}){
            rod(gauge+Z*.17-Y*.057,gauge+Z*.17+Y*.26,.03,red)
            orb(gauge+Z*.17,.052,brass)
        }
        for(j in listOf(-1.0,1.0)) {
            rod(axle+v(j*.97,-1.99,-.35),axle-Z*.35,.12,iron)
            rod(axle+v(j*.97,-1.99,-.24),axle-Z*.24,.035,gold)
        }
        rod(axle-Z*1.51,axle+Z*.29,.15,gold)
        val omega=TAU/c.slot
        val crank=.53
        val span=1.74
        fun angle(t: Double)=(t-c.descent)*omega
        fun pin(t: Double)=axle+X.rotate(Z,angle(t))*crank+Z*.31
        fun crosshead(t: Double): V {
            val dy=crank*sin(angle(t))
            return pin(t)+v(sqrt(span*span-dy*dy),-dy,0)
        }
        moving({t,_->pivot(axle,Z,angle(t))}){
            rim(axle,Z,1.64,.088,gold,88,8)
            rim(axle,Z,1.47,.151,red,80,8)
            rim(axle+Z*.147,Z,1.485,.032,gold,80)
            rim(axle,Z,.915,.044,gold,60)
            for(i in 0 until 12) {
                val d=X.rotate(Z,TAU*i/12)
                rod(axle,axle+d*1.38,.079,red)
                rod(axle+d*.35+Z*.072,axle+d*1.39+Z*.072,.021,gold)
                disc(axle+d*1.48+Z*.148,Z,.065,.06,ivory,10)
            }
            disc(axle,Z,.34,.38,brass)
            disc(axle+Z*.205,Z,.212,.077,red)
            rod(axle+X*crank,axle+X*crank+Z*.41,.098,gold)
        }
        moving({t,_->val a=pin(t);val d=(crosshead(t)-a).unit();basis(a,d,Z cross d,Z)}) {
            slab(X*(span/2),span,.119,.085,silver)
            for(x in listOf(0.0,span)) {
                disc(X*x,Z,.151,.136,brass,16)
                disc(X*x+Z*.087,Z,.072,.093,iron,8)
            }
        }
        moving({t,_->basis(crosshead(t))}){
            disc(X*.71,X,.077,1.48,silver)
            disc(O,Z,.061,.25,gold,8)
        }
        val sleeve=axle+v(2.96,0,.31)
        disc(sleeve,X,.238,.89,red)
        for(i in -1..1)disc(sleeve+X*(i*.375),X,.257,.08,gold)
        tube(listOf(sleeve,sleeve-Y*.68,sleeve-Y*.68-Z*.74,boiler+X*.80),.073,brass)
        for(i in 0..1) {
            val pivot=if(i==0) v(-2.73,-1.88,.65) else v(-1.48,-2.01,.65)
            moving({t,_->pivot(pivot,Z,angle(t)*(if(i==0) -.59 else .885))}) {
                gear(pivot,if(i==0) .74 else .50,if(i==0) 24 else 16)
            }
        }
        // Brass guard hoops and riveted sleepers over the high line.
        for(k in 32..64 step 8){
            val p=c.rail[k].p
            rim(p,c.direction(k),.42,.056,brass,24)
            rim(p+X*.08,c.direction(k),.40,.023,gold,24)
        }
    }
    private fun Geometry.pinfield() {
        val e=Pegboard.down
        val n=Pegboard.normal
        val center=Pegboard.origin+X*.46+e*(Pegboard.length/2)
        val face=center-n*RADIUS
        val coral=paint(0xe25248)
        val teal=paint(0x138c93)
        val cyan=lit(0x58f7ee)
        val tangerine=lit(0xff9e45)
        // Lacquered cabinet, gilded inlay, guide lips and numbered-row lights.
        box(face-n*.156,X*4.07,-e*2.82,n*.148,ceramic)
        box(face-n*.035,X*3.91,-e*2.73,n*.035,paint(0x122744))
        for(s in listOf(-1.0,1.0)){
            val side=face+X*(s*3.92)
            box(side,X*.14,-e*2.81,n*.208,gold)
            box(side+n*.19,X*.105,-e*2.82,n*.07,teal)
            rod(side-e*2.76+n*.274,side+e*2.76+n*.274,.029,cyan)
            val rail=face+e*(s*2.77)-n*.09
            box(rail,X*3.90,-e*.05,n*.112,brass)
            box(rail+n*.109,X*3.83,-e*.041,n*.013,gold)
            for(i in 0..6){
                val p=side+e*(.74+i*.68-Pegboard.length/2)+n*.28
                disc(p,n,.124,.065,brass,12)
                disc(p+n*.041,n,.08,.047,if(i%2==0) tangerine else cyan,12)
            }
            val leg=face+X*(s*3.28)-e*1.93-n*.32
            column(leg,.129)
            rod(leg,leg+n*.19,.143,gold)
        }
        for(i in 0..6) {
            val a=face+e*(.74+i*.68-Pegboard.length/2)
            rod(a-X*3.74,a+X*3.74,.009,metal(0x50688b),4)
            for(j in -4..3) {
                val p=a+X*(.84*(j+.5))
                if(i%2==0) {
                    val tip=p+e*.122
                    for(s in listOf(-1,1)) rod(tip,p+X*(.10*s)+e*.02,.014,brass,5)
                }
            }
        }
        for((i,pin) in Pegboard.pins.withIndex()){
            val p=pin.p
            val odd=pin.row%2==1
            val enamel=if(odd) teal else coral
            val light=if(odd) cyan else tangerine
            val base=p-n*(RADIUS-.016)
            disc(base,n,.223,.032,brass,16)
            disc(base+n*.025,n,.191,.026,enamel,16)
            disc(p,n,Pegboard.radius,.412,chrome,16)
            disc(p+n*.215,n,.119,.065,enamel,14)
            disc(p+n*.261,n,.064,.035,if(odd) cyan else ivory,12)
            val contacts=c.hits.filter{it.type==Device.PIN && it.note==i}.map{c.rail[it.k].t}
            if(contacts.isNotEmpty()) {
                moving({t,s->
                    val age=contacts.minOf{(t-it).wrap(s*c.slot)}
                    val strength=exp(-6.6*age)
                    turn(n,0.0,base+n*.05,1+strength*.87)
                }) { rim(O,n,.175,.019,light,20,5) }
            } else rim(base+n*.05,n,.175,.019,silver,16,4)
        }
        // A flared exit funnels the ball onto the two return rails.
        val mouth=c.rail.last{it.air}.p
        for(s in listOf(-1.0,1.0)){
            val a=mouth+X*(.318*s)-n*.15
            val b=a+e*.127-X*.078
            rod(a,b,.064,gold)
            rod(a,a-e*.257+X*(s*.216),.053,ceramic)
        }
    }
    private fun Geometry.centerpiece() {
        when(c.run) {
            Run.PIXEL -> arcade()
            Run.GRAND -> Unit
            Run.VIADUCT -> {
                viaduct()
                val shaft=v(4.65,3.35,-.70)
                moving({t,_->turn(Y,-t*1.54,shaft)}){rotor()}
                // The travelling hoist runs under the rear span, above the return line.
                val cable=1.19
                fun carriage(t: Double): V {
                    val x=1.97*sin(t*.77)
                    return v(x,1.59-.04*x,-2.84)
                }
                moving({t,_->basis(carriage(t))}) { trolley() }
                moving({t,_->turn(Z,.16*sin(t*.77)-.055*sin(t*1.61),carriage(t))}) {
                    tackle(cable)
                }
            }
            Run.PINS -> pinfield()
            Run.STEAM -> engine()
            Run.ORRERY -> {
                val q=v(.68,-.23,-1.26)
                // A planetary gear train is suspended inside the loop on a rear spindle.
                val mount=q-Z*1.22
                column(mount,.088)
                rod(mount,q,.058,brass)
                orb(q,.226,flame,20)
                val a=v(.28,.86,.49).unit()
                val b=v(.5,-.35,.81).unit()
                for((j,axis) in listOf(a,b).withIndex()) {
                    val radius=.548+.31*j
                    val d=(axis cross Y).unit()
                    moving({t,_->pivot(q,axis,(if(j==0) 1.28 else -.66)*t)}) {
                        rim(q,axis,radius,.022,if(j==0) silver else gold,46)
                        val u=q+d*radius
                        rod(q,u,.019,brass)
                        orb(u,.113+j*.044,if(j==0) glow else ceramic,16)
                        if(j==1)rim(u,a,.227,.018,ivory,24)
                        orb(q-d*radius,.064,gold)
                    }
                }
            }
            Run.CLOCK -> {
                val q=v(.58,1.73,-2.68)
                val axle=q-Z*.23
                column(axle,.1)
                disc(q,Z,1.20,.19,brass,64)
                disc(q+Z*.113,Z,1.139,.066,ink,64)
                rim(q+Z*.136,Z,1.17,.046,gold,64)
                rim(q+Z*.176,Z,.842,.016,flame,64)
                for(i in 0 until 60) {
                    val a=TAU*i/60
                    val d=X*cos(a)+Y*sin(a)
                    val mark=i%5==0
                    box(q+Z*.16+d, d*(if(mark) .11 else .05), (Z cross d)*(if(mark) .031 else .013),Z*.036,if(mark) ivory else gold)
                }
                val hub=q+Z*.235
                for(j in 0..1) moving({t,s->
                    val phase=(t-c.rail[c.hits.first{it.type==Device.PEG}.k].t)/(s*c.slot)
                    pivot(hub,Z,if(j==0) -t*.11 else -PI/6*(floor(phase)+ease(min(1.0,phase.wrap(1.0)*4))))
                }) {
                    val h=hub+Z*(.055*j)
                    rod(h-Y*.18,h+Y*(.595+.25*j),.046-.016*j,if(j==0) ivory else glow)
                    disc(h,Z,.107,.09,gold,16)
                }
                val pin=q+Z*.197-Y*1.22
                moving({t,_->pivot(pin,Z,.34*sin(t*PI))}) {
                    rod(pin,pin-Y*2.6,.046,gold)
                    disc(pin-Y*2.62,Z,.357,.121,gold)
                    disc(pin-Y*2.62+Z*.072,Z,.271,.084,ceramic)
                    rim(pin-Y*2.62+Z*.138,Z,.208,.022,glow)
                }
                for(i in 0..6){
                    val p=v(3.16+i*.23,FLOOR,-1.81)
                    val len=1.83+.33*i
                    rod(p,p+Y*len,.087,brass)
                    disc(p+Y*len,Y,.11,.083,gold,10)
                    disc(p+Y*(len-.18),Y,.096,.064,flame,10)
                }
            }
            Run.COSMOS -> Unit
            Run.SKY -> {
                // Each jump has a hollow target centred at the top of its flight.
                for(hit in c.hits.filter{it.type==Device.DRUM && it.note!=0}) {
                    val i=hit.k-16
                    val q=c.rail[i].p
                    val d=c.direction(i).rotate(Y,.56)
                    val axis=(d cross Y).unit()
                    val arch= q-d*.09
                    val stem=arch+Z*(-.58)
                    column(stem,.047)
                    tube(listOf(stem,stem+Y*.25,arch+axis*(-.562)+Y*.16),.027,gold)
                    moving({t,s->
                        val age=(t-c.rail[i].t).wrap(c.slot*s)
                        pivot(q,d,t*.7+PI*.5*ease(min(1.0,age/.47)))
                    }) {
                        rim(q,d,.55,.046,gold,36)
                        rim(q,d,.46,.023,glow,36)
                        for(j in 0 until 8) {
                            val e=axis.rotate(d,j*PI/4)
                            rod(q+e*.47,q+e*.67,.035,gold)
                            orb(q+e*.69,.063,if(j%2==0) glow else ivory,8)
                        }
                    }
                }
            }
            Run.BLOOM -> {
                for(j in listOf(-1,1)) {
                    val q=v(j*2.56,if(j<0) -.11 else .7,0)
                    column(q,.09)
                    orb(q,.242,flame,16)
                    for(i in 0 until 12) {
                        val a=i*TAU/12
                        val d=polar(a)
                        val axis=d cross Y
                        val tint=if(i%2==1) ceramic else paint(0xfa89ae)
                        moving({t,_->
                            val tilt=.43+.36*cos(t*2.24+j+i*.52)+.28*(i%2)
                            pivot(q,axis,tilt)
                        }) {
                            val root=q+d*.13
                            val tip=q+d*(1.24-.26*(i%2))+Y*.22
                            val b=q+d*.68-Y*.14+axis*.19
                            val e=b-axis*.38
                            val spine=q+d*.72-Y*.07
                            face(root,e,tip,spine,tint)
                            face(root,spine,tip,b,tint)
                            face(spine,tip,e,root,tint)
                            face(b,tip,spine,root,tint)
                            tube(listOf(root,e,tip,b,root),.022,gold,5)
                            orb(tip,.052,glow,8)
                        }
                    }
                }
            }
        }
    }
    private fun Geometry.device(hit: Hit) {
        val k=c.rail[hit.k]
        val p=k.p
        val d=c.direction(hit.k)
        val w=c.across(hit.k)
        val up=w cross d
        fun impulse(t: Double,step: Int): Double {
            val a=(t-k.t).wrap(step*c.slot)
            return exp(-6*a)*sin(22*a)
        }
        when(hit.type) {
            Device.BAR,Device.XYLO -> {
                val q=p-up*.286
                moving({t,s->basis(-up*(.067*impulse(t,s)))}) {
                    val l=.435+.043*hit.note
                    box(q,d*.153,w*l,up*.055,if(hit.note%2==0) ceramic else ivory)
                    for(sign in listOf(-1,1)) {
                        box(q+w*((l-.055)*sign),d*.151,w*.026,up*.058,gold)
                        orb(q+w*(.31*sign)+up*.054,.034,brass,8)
                    }
                }
            }
            Device.PEG -> {
                val q=p+Z*(if(hit.note%2==0) -.392 else .392)
                column(q+Y*.16)
                moving({t,s->basis(Y*(.17*impulse(t,s)))}) {
                    disc(q,Y,.103,.48,gold)
                    disc(q+Y*.19,Y,.192,.19,ceramic,16,.082)
                    rim(q+Y*.095,Y,.18,.025,glow,16)
                }
            }
            Device.SPINNER -> {
                val q=p+Y*.623
                rod(q-w*.38,q+w*.38,.053,brass)
                for(s in listOf(-1,1)) rod(p+w*(s*.33)-Y*.21,q+w*(s*.33),.038,gold)
                moving({t,s->
                    val a=(t-k.t).wrap(s*c.slot)
                    pivot(q,w,PI*.4*ease(min(1.0,a/.66)))
                }) {
                    for(i in 0..4) {
                        val r=(-Y).rotate(w,i*TAU/5)
                        rod(q,q+r*.362,.037,gold)
                        box(q+r*.383,(r cross w)*.032,r*.06,w*.226,if(i%2==0) ceramic else ivory)
                    }
                    disc(q,w,.11,.5,gold,12)
                }
            }
            Device.BELL -> {
                val q=p+up*.821
                for(s in listOf(-1,1)) rod(p+w*(s*.32),q+w*(s*.32),.032,brass)
                rod(q-w*.34,q+w*.34,.04,gold)
                moving({t,s->pivot(q,w,impulse(t,s)*.78)}) {
                    disc(q-up*.242,up,.254,.346,gold,24,.072)
                    rim(q-up*.411,up,.252,.039,brass,22)
                    rod(q,q-up*.508,.033,dark)
                    orb(q-up*.52,.077,glow)
                }
            }
            Device.DRUM -> {
                column(p-Y*.45,.08)
                moving({t,s->basis(-Y*(.105*impulse(t,s)))}) {
                    disc(p-Y*.39,Y,.31,.394,ceramic,24,.423)
                    disc(p-Y*.20,Y,.401,.045,ivory)
                    rim(p-Y*.244,Y,.424,.033,gold)
                    rim(p-Y*.52,Y,.342,.025,glow)
                    for(i in 0..9) {
                        val a=i*TAU/10
                        rod(p-Y*.23+polar(a)*.42,p-Y*.53+polar(a+.29)*.34,.018,gold,5)
                    }
                }
            }
            Device.TUNNEL -> {
                for(i in -2..2) {
                    val q=p+d*(i*.192)
                    rim(q,d,.354,.113,if(i%2==0) ceramic else gold,8,8)
                    rim(q,d,.464,.019,glow,8)
                }
            }
            Device.GATE,Device.BOOST -> {
                val n=if(hit.type==Device.BOOST) 2 else 1
                for(i in -n..n) rim(p+d*(.156*i),d,.342-.023*abs(i),.038,if(i==0) glow else gold,24)
            }
            else -> Unit
        }
    }
}
