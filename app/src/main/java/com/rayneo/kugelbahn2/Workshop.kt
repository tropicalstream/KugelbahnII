package com.rayneo.kugelbahn2

import kotlin.math.*

private val vermilion=paint(0xd5442c)
private val petrol=paint(0x08757a)
private val ice=lit(0x62f8e0)
private val walnut=Finish(rgb(0x84452a),5.0)
private val copper=metal(0xe38641)
private val sides=listOf(-1.0,1.0)

internal fun Geometry.grandBase(y: Double) {
    // A stepped instrument case with brass corner shoes and tapered corners.
    val outline=listOf(v(-8.96,0,-5.48),v(8.96,0,-5.48),v(9.57,0,-4.87),
        v(9.57,0,4.87),v(8.96,0,5.48),v(-8.96,0,5.48),v(-9.57,0,4.87),v(-9.57,0,-4.87))
    val p=Y*y
    for(i in outline.indices){
        val a=outline[i];val b=outline[(i+1)%outline.size]
        face(p,p+b,p+a,p+a,Finish(rgb(0x142034),4.0))
        face(p+a,p+b,p+b-Y*.46,p+a-Y*.46,if(i%2==0) walnut else gold)
        for(j in 0..2){
            val h=p-Y*(.205*j)
            rod(h+a,h+b,if(j==1) .023 else .053,if(j==1) ice else gold)
        }
        rod(p+a*.963,p+b*.963,.018,copper)
        for(k in 0..3)disc(p+(a.mix(b,k*.25))*.98,Y,.077,.052,gold,8)
    }
    for(x in listOf(-6.63,.06,5.54)) {
        val z=when(x){-6.63 -> -1.05; .06 -> -.43; else -> 2.92}
        for(i in 1..3)rim(p+v(x,.013,z),Y,.66*i,.018,if(i==3) gold else dark,48,4)
    }
}

private fun Geometry.post(p: V,bottom: Double) {
    if(p.y<bottom+.15)return
    val foot=p.copy(y=bottom)
    rod(foot,p,.083,dark)
    rod(foot+Z*.082,p+Z*.082,.017,gold,5)
    disc(foot+Y*.11,Y,.212,.211,petrol,12,.14)
    disc(foot+Y*.22,Y,.139,.056,gold,12)
    disc(p-Y*.08,Y,.137,.148,brass,10)
}

private fun Geometry.hinge(q: V,d: V,bottom: Double) {
    val w=d cross Y
    rod(q-w*.55,q+w*.55,.065,chrome)
    for(side in sides) {
        val h=q+w*(side*.459)
        post(h,bottom)
        disc(h,w,.143,.11,petrol,16)
        disc(h+w*(side*.076),w,.087,.075,gold,8)
    }
}

private fun Section.returnStroke(age: Double): Double {
    if(age<=duration) return age/duration
    return 1-ease(((age-duration-.12)/.51).coerceIn(.0,1.0))
}

internal fun Sculpture.installMechanisms() {
    val floor=c.floor
    for(part in c.sections) with(g) {
        val a=part.a.p
        val b=part.b.p
        val d=(b-a).copy(y=0.0).unit()
        val w=d cross Y
        fun age(t: Double,s: Int)=part.age(t,s*c.slot)
        when(part.kind) {
            Feature.ROCKER -> {
                val q=Transport.rockerPivot(a,d)
                hinge(q,d,floor)
                moving({t,s->pivot(q,w,Transport.rockerAngle(part.returnStroke(age(t,s))))}) {
                    box(q+Y*.077,d*Transport.arm,Y*.063,w*.309,walnut)
                    for(side in sides) {
                        box(q+Y*.14+w*(side*.29),d*Transport.arm,Y*.092,w*.034,vermilion)
                        for(i in -4..4)
                            disc(q+Y*.14+d*(i*.243)+w*(side*.33),w,.039,.038,gold,8)
                        rod(q+Y*.14+w*(side*.197)-d*1.11,q+Y*.14+w*(side*.197)+d*1.11,.012,brass,6)
                    }
                    disc(q,w,.108,.77,brass,16)
                }
            }
            Feature.BUCKET -> {
                val k=c.rail[part.first+12]
                val q=Transport.pivot(k.p,d)
                hinge(q,d,floor)
                moving({t,s->
                    val elapsed=(t-k.t).wrap(s*c.slot)
                    val u=if(elapsed<=part.b.t-k.t) elapsed/(part.b.t-k.t)
                        else 1-ease(((elapsed-(part.b.t-k.t)-.13)/.55).coerceIn(.0,1.0))
                    pivot(q,w,Transport.tip(u))
                }) {
                    val seat=k.p-Y*RADIUS
                    val ctr=seat+d*.065-Y*.048
                    box(ctr,d*.369,Y*.048,w*.285,copper)
                    for(side in sides) {
                        val x=w*(side*.27)
                        val p=ctr+x
                        box(p+Y*.164,d*.359,Y*.179,w*.033,petrol)
                        rod(p-d*.35+Y*.344,p+d*.35+Y*.344,.038,gold)
                        rod(q+x,p,.055,brass)
                        rod(q+x,q-d*.45-Y*.09+x,.041,gold)
                        disc(q-d*.45-Y*.09+x,w,.132,.126,vermilion,16)
                        disc(p+x*.15+Y*.192,w,.066,.036,gold,8)
                    }
                    rod(ctr+d*.369-w*.292+Y*.042,ctr+d*.369+w*.292+Y*.042,.024,gold)
                }
            }
            Feature.CRADLE -> {
                val hit=c.rail[part.first+8]
                val start=Transport.bob(hit.p)
                val along=Transport.cradleAxis
                val side=along cross Y
                for(s in sides) {
                    val p=start+Y*Transport.string+side*(.246*s)
                    rod(p-along*.28,p+along*1.81,.042,gold)
                    for(x in listOf(-.28,1.81)) {
                        val h=p+along*x
                        orb(h,.069,gold,10)
                        if(s<0){
                            rod(h,h+side*.492,.043,brass)
                            post(h,floor)
                        }
                    }
                }
                for(i in 0..4) {
                    val bob=start+along*(.37*i)
                    val anchor=bob+Y*Transport.string
                    moving({t,s->
                        val u=(t-hit.t).wrap(c.slot*s)
                        val angle=when {
                            i==4 && u<Transport.reboundTime -> .98*sin(PI*u/Transport.reboundTime)
                            i==0 && u in Transport.reboundTime..(Transport.reboundTime*2) ->
                                .205*sin(PI*u/Transport.reboundTime)
                            else -> 0.0
                        }
                        pivot(anchor,side,angle)
                    }) {
                        for(j in sides)rod(anchor+side*(j*.246),bob,.010,chrome,5)
                        orb(bob,.185,chrome,18)
                        rim(bob,side,.184,.009,if(i==0 || i==4) gold else dark,16,4)
                    }
                }
            }
            Feature.BARREL -> {
                val axis=(b-a).unit()
                val up=w cross axis
                val r=Transport.drumRadius+RADIUS
                val start=a+up*Transport.drumRadius
                val end=b+up*Transport.drumRadius
                for(q in listOf(start,end)){
                    rim(q,axis,r+.088,.071,brass,36)
                    rim(q,axis,r+.121,.026,ice,36)
                    post(q-up*(r+.071),floor)
                }
                moving({t,s->
                    val dt=age(t,s)
                    val roll=if(dt<=part.duration) Transport.drumAngle(dt/part.duration)
                        else TAU*ease((dt-part.duration)/(c.slot*s-part.duration))
                    pivot(start,axis,roll)
                }) {
                    for(j in 0..15) {
                        val radial=(-up).rotate(axis,TAU*j/16)
                        val o=radial*(r+.034)
                        rod(start+o,end+o,if(j%4==0) .049 else .032,if(j%4==0) vermilion else chrome,7)
                        for(y in listOf(.12,.88))disc(start.mix(end,y)+o+radial*.047,radial,.047,.111,gold,8)
                    }
                    for(j in listOf(.12,.5,.88)) {
                        val p=start.mix(end,j)
                        rim(p,axis,r+.05,.047,petrol,32)
                        rim(p+axis*.054,axis,r+.061,.019,gold,32)
                    }
                }
            }
            Feature.AUGER -> {
                val axis=(b-a).unit()
                val up=w cross axis
                val start=a-up*.403
                val end=b-up*.403
                for(s in sides)rod(a+w*(s*.247)-up*.055,b+w*(s*.247)-up*.055,.035,chrome)
                for(q in listOf(start,end)){
                    disc(q-axis*.063,axis,.158,.11,brass,22)
                    post(q-Y*.11,floor)
                }
                val pitch=Transport.screwPitch
                val turns=(end-start).length/pitch
                moving({t,s->
                    val u=age(t,s)/part.duration
                    val f=if(u<=1) turns*u else turns+(ceil(turns)+1-turns)*
                        ((age(t,s)-part.duration)/(c.slot*s-part.duration))
                    pivot(start,axis,-TAU*f)
                }) {
                    rod(start,end-axis*.093,.163,chrome,20)
                    // Leading side of each helical flight pushes the ball up the incline.
                    var prev=O;var root=O
                    val lip=ArrayList<V>()
                    for(j in 0..180) {
                        val k=j/180.0
                        val p=start.mix(end,k)
                        val n=up.rotate(axis,TAU*(k*turns+.32))
                        val edge=p+n*.384
                        val hub=p+n*.161
                        if(j>0)face(root,hub,edge,prev,copper)
                        lip+=edge
                        root=hub;prev=edge
                    }
                    tube(lip,.022,gold,6)
                }
            }
            Feature.WHEEL -> {
                val r=Transport.wheel
                val q=a-Y*r
                for(j in sides) {
                    val axle=q+Z*(.375*j)
                    for(s in sides) {
                        val foot=axle.copy(y=floor)+X*(s*1.05)
                        rod(foot,axle,.065,brass)
                        rod(foot,axle.mix(foot,.85),.108,petrol)
                    }
                }
                fun angle(t: Double,s: Int): Double {
                    val dt=age(t,s)
                    return if(dt<part.duration) PI*dt/part.duration else
                        PI*(1+(dt-part.duration)/(s*c.slot-part.duration))
                }
                moving({t,s->pivot(q,Z,angle(t,s))}) {
                    for(s in sides){
                        val center=q+Z*(.342*s)
                        rim(center,Z,r,.073,copper,60)
                        rim(center,Z,r-.127,.022,ice,56)
                        rim(center,Z,.49,.047,vermilion,32)
                        for(j in 0..11){
                            val e=Y.rotate(Z,TAU*j/12)
                            val pt=center+e*r
                            rod(center+e*.123,pt,.034,gold)
                            disc(pt,Z,.084,.122,petrol,10)
                            disc(pt+Z*(s*.074),Z,.040,.042,if(j%3==0) pearl else gold,8)
                        }
                    }
                    disc(q,Z,.269,.902,brass)
                    disc(q+Z*.46,Z,.163,.05,vermilion,16)
                    disc(q+Z*.496,Z,.09,.026,gold,8)
                }
                for(j in 0..3) moving({t,s->basis(q+Y.rotate(Z,angle(t,s)+j*PI/2)*r)}) {
                    disc(-Y*.227,Y,.218,.066,vermilion,16,.264)
                    rim(-Y*.235,Y,.244,.022,gold,16)
                    for(s in sides){
                        val p=Z*(s*.25)
                        rod(p-Y*.213,p,.035,gold)
                        rod(p,p+Z*(s*.094),.044,chrome)
                    }
                }
            }
            Feature.GAUSS -> {
                val axis=(b-a).unit()
                for(i in 0..6) {
                    val p=a.mix(b,(i+.5)/7)
                    rim(p,axis,.329,.048,if(i%2==0) copper else dark,24)
                    rim(p,axis,.373,.019,if(i==6) flame else ice,24,5)
                }
                for(s in sides) rod(a+w*(s*.388),b+w*(s*.388),.035,brass)
            }
            Feature.FUNNEL -> {
                val origin=a+Z*2.30
                // Keep a generous cut-out around the incoming rail and at the
                // drain. Check the actual descending path before laying each rib.
                fun rib(path: List<V>,thickness: Double,finish: Finish){
                    val piece=ArrayList<V>()
                    fun flush(){ if(piece.size>1) tube(piece,thickness,finish,5);piece.clear() }
                    for(v in path) {
                        if((part.first-26..part.last).any{(v-c.rail[it].p).length<RADIUS+thickness+.038})flush()
                        else piece.add(v)
                    }
                    flush()
                }
                for(i in 0..7) {
                    val u=i/7.0
                    val r=2.30-1.75*u
                    val center=origin-Y*(.30+1.49*u*u)
                    rib(List(85){center+polar(it*TAU/84)*r},if(i==0) .067 else .022,if(i%3==0) copper else petrol)
                    if(i==0)rib(List(111){center+Y*.156+polar(it*TAU/110)*(r+.196)},.022,ice)
                }
                for(i in 0..17) {
                    val e=polar(i*TAU/18)
                    // Leave the west side of the throat open for the drain.
                    if(e.x<-.30 && e.z>0)continue
                    val strip=List(20){ j->
                        val u=j/19.0
                        origin+e*(2.30-1.75*u)-Y*(.30+1.49*u*u)
                    }
                    rib(strip,.028,brass)
                }
                post(origin-Y*1.86,floor)
            }
            Feature.PINS -> {
                val clock=c.run==Run.CLOCK
                val advance=if(clock) v(.93,-.215,0) else v(0,-.11,.58)
                val axis=advance.unit()
                val lateral=axis cross Y
                val side=lateral.unit()
                val up=side cross axis
                val length=advance.length*(if(clock) 6 else 5)
                val center=if(clock) a.copy(z=-1.28) else a
                val deck=center+axis*(length*.5)-up*(RADIUS+.049)
                val width=if(clock) 1.11 else .884
                box(deck,axis*(length*.5),up*.047,side*width,if(clock) walnut else petrol)
                for(j in sides){
                    val start=deck-axis*(length*.5)+side*(width*j)
                    rod(start,start+axis*length,.062,brass)
                    rod(start+up*.06,start+axis*length+up*.06,.022,if(clock) flame else ice)
                }
                for(i in 1 until if(clock) 6 else 5){
                    val p=center+advance*i.toDouble()-up*RADIUS
                    rod(p-side*(width-.14),p+side*(width-.14),.009,brass,4)
                }
                for(h in c.hits.filter{it.type==Device.STUD}) {
                    val knot=c.rail[h.k]
                    val p=knot.p+X*(if(h.note%2==0) .313 else -.313)
                    post(p-Y*.31,floor)
                    moving({t,s->
                        val dt=(t-knot.t).wrap(s*c.slot)
                        basis(p-Y*(.142*exp(-9*dt)*sin(22*dt)))
                    }) {
                        disc(O,Y,.114,.69,chrome,16)
                        disc(Y*.28,Y,.163,.143,vermilion,16)
                        rim(Y*.217,Y,.156,.018,flame,14,5)
                        disc(Y*.355,Y,.104,.044,gold,8)
                    }
                }
            }
            Feature.KEYS -> {
                val keys=c.hits.filter{it.type==Device.HOP}
                for(h in keys) {
                    val knot=c.rail[h.k]
                    val p=knot.p-Y*(RADIUS+.051)
                    val width=.65-h.note*.041
                    moving({t,s->
                        val dt=(t-knot.t).wrap(s*c.slot)
                        basis(-Y*(.063*exp(-12*dt)*sin(36*dt)))
                    }){
                        box(p,d*.193,Y*.051,w*width,if(h.note%2==0) petrol else ivory)
                        for(j in sides) {
                            box(p+w*(j*(width-.048)),d*.191,Y*.058,w*.043,if(h.note%2==0) ice else gold)
                            disc(p+w*(j*.276)+Y*.056,Y,.043,.046,brass,8)
                        }
                    }
                }
                val first=c.rail[keys.first().k].p
                for(s in sides) {
                    val offset=w*(s*.276)-Y*.387
                    rod(first+offset-d*.22,b+offset+d*.22,.049,brass)
                }
                for(p in listOf(first,b)) {
                    rod(p-w*.30-Y*.387,p+w*.30-Y*.387,.052,brass)
                    post(p-Y*.39,floor)
                }
            }
            Feature.TWIN -> {
                // The second strand winds half a revolution behind the running pair.
                val twin=ArrayList<V>()
                for(i in part.first..part.last) {
                    val m=c.rail[i].p
                    val axis=v(5.54,m.y,2.92)
                    val p=axis*2.0-m
                    twin+=p
                    if((i-part.first)%12==0) {
                        rod(axis,p,.023,brass,5)
                        orb(p,.068,ice,8)
                    }
                }
                tube(twin,.056,petrol,8)
                tube(twin.map{it-Y*.063},.019,ice,6)
                val top=v(5.54,a.y+.16,2.92)
                post(top,floor)
                disc(top,Y,.212,.135,brass,16)
                orb(top+Y*.143,.118,ice)
            }
            Feature.HELIX -> {
                val top=v(.06,a.y+.12,-.43)
                post(top,floor)
                disc(top,Y,.132,.104,brass,16)
                for(i in part.first..part.last step 7) {
                    val p=c.rail[i].p-Y*.272
                    rod(top.copy(y=p.y),p,.025,brass,5)
                }
            }
            Feature.SNAKE -> {
                for(i in part.first+8..part.last-8 step 17) {
                    val p=c.rail[i].p
                    val dir=c.direction(i)
                    for(s in sides) {
                        val end=p+c.across(i)*(.287*s)
                        rod(end-Y*.26,end+Y*.022,.031,petrol)
                        disc(end,dir,.057,.076,gold,8)
                    }
                }
            }
            Feature.LOOP -> {
                // End plates at the feet of the loop leave the rider's view open.
                for(p in listOf(a,b)) {
                    post(p-Y*.247,floor)
                    disc(p-Y*.286,Y,.247,.074,copper,16)
                }
            }
        }
    }
}
