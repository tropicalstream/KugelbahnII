package com.rayneo.kugelbahn2

import kotlin.math.*
import org.junit.Assert.*
import org.junit.Test

class SimulationTest {
    @Test fun routes() {
        for(r in Run.entries) {
            val c=Course(r)
            val a=c.rail
            assertTrue((a.first().p-c.lift(1.0)).length<1e-5)
            assertTrue((a.last().p-c.lift(0.0)).length<1e-5)
            assertTrue(a.zipWithNext().all{(q,w)->q.t<w.t && q.s<w.s})
            var clearance=Double.POSITIVE_INFINITY
            for(i in a.indices) for(j in i+1 until a.size) {
                if(a[j].air || a[i].air || a[j].s-a[i].s<.72)continue
                val d=(a[i].p-a[j].p).length
                clearance=min(clearance,d)
            }
            var near=100.0
            assertTrue("Self intersection on $r",clearance>2*RADIUS)
            for(i in 0..2000) {
                val t=i*c.slot/2000
                val balls=List(N){c.sample(t+it*c.slot)}
                for(k in balls.indices) {
                    val b=balls[k]
                    assertTrue(b.p.length.isFinite())
                    for(j in k+1 until N) {
                        val d=(balls[j].p-b.p).length
                        near=min(near,d)
                    }
                }
            }
            println("${a.last().s} units on $r   lap ${c.lap} s, minimum centre distance $near, track clearance $clearance")
            assertTrue(near>2*RADIUS)
        }
    }
    @Test fun startsWithOneBallEvenAfterAnUpgrade() {
        val g=Gallery(Gallery.defaults.copyOf().also{it[2]=3})
        assertEquals(N,g.step)
        for(run in Run.entries) {
            g.options[2]=3
            g.command(Command.DOUBLE);g.command(Command.TAP)
            g.selection=run.ordinal;g.command(Command.TAP)
            assertEquals(1,N/g.step)
            assertEquals(g.course.top,g.course.sample(g.t).p)
            assertEquals(.0,g.t,.0)
            g.advance(.02){_,_,_->}
            assertTrue(g.t>0)
        }
    }
    @Test fun silverLeadAndDistinctStableColors() {
        val g=Gallery(Gallery.defaults.copyOf())
        assertEquals(N,marbles.toSet().size)
        val colors=mutableMapOf<Int,V>()
        val mesh=g.sculpture.g
        val first=mesh.data[mesh.used-1].toInt()-N+1
        for(level in 0..3) {
            g.options[2]=level
            g.advance(.03){_,_,_->}
            var active=0
            for(i in 0 until N){
                val j=first+i
                val poses=g.sculpture.poses
                val visible=(0..2).sumOf{poses[j*16+it].toDouble().pow(2)}>.5
                assertEquals(i%g.step==0,visible)
                if(!visible)continue
                active++
                val vertex=(0 until mesh.size).first{mesh.data[it*STRIDE+10].toInt()==j}*STRIDE
                val tint=v(mesh.data[vertex+6],mesh.data[vertex+7],mesh.data[vertex+8])
                assertEquals(if(i==0) 7f else 8f,mesh.data[vertex+9],.0f)
                assertTrue((tint-rgb(marbles[i])).length<1e-6)
                if(i==0)assertTrue(abs(tint.x-tint.z)<.04)
                if(i in colors)assertEquals(colors[i],tint)
                colors[i]=tint
            }
            assertEquals(1 shl level,active)
        }
        assertEquals(N,colors.values.toSet().size)
    }
    @Test fun lowerDeckLengthAndPinContacts() {
        val viaduct=Course(Run.VIADUCT)
        assertEquals(Course(Run.STEAM).rail.last().s*2,viaduct.rail.last().s,1e-5)
        val pins=Course(Run.PINS)
        val strikes=pins.hits.filter{it.type==Device.PIN}
        assertEquals(60,Pegboard.pins.size)
        assertEquals(12,strikes.size)
        for(hit in strikes) {
            val p=Pegboard.pins[hit.note].p
            val k=pins.rail[hit.k]
            assertEquals(Pegboard.radius+RADIUS,(k.p-p).length,1e-6)
            assertTrue((pins.rail[hit.k+1].p-p).length>=(k.p-p).length)
        }
        for(k in pins.rail.filter{it.air}) {
            assertEquals(0.0,(k.p-Pegboard.origin) dot Pegboard.normal,1e-6)
            assertTrue(Pegboard.pins.all{(it.p-k.p).length>=RADIUS+Pegboard.radius-1e-6})
        }
    }
    @Test fun fullCatalogueFitsOneCircuit(){
        val c=Course(Run.GRAND)
        assertEquals(14,c.sections.size)
        assertEquals(Feature.entries.toSet(),c.sections.map{it.kind}.toSet())
        assertTrue(c.rail.last().s>130.0)
        assertTrue(c.sections.zipWithNext().all{(a,b)->a.last<=b.first})
        val loop=c.rail.filter{it.loop}
        val peak=loop.maxBy{it.p.y}
        assertTrue(peak.speed.pow(2)>9.81*(peak.p.y-loop.minOf{it.p.y})/2)
        val contacts=c.hits.filter{it.type==Device.IMPACT || it.type==Device.REBOUND}
        assertEquals(2,contacts.size)
        assertEquals(Transport.reboundTime,c.rail[contacts[1].k].t-c.rail[contacts[0].k].t,.026)
        assertEquals(1.48,(contacts[1].source!!-contacts[0].source!!).length,1e-5)
        assertEquals(5,c.hits.count{it.type==Device.STUD})
        val keys=c.hits.filter{it.type==Device.HOP}
        assertEquals((0..5).toList(),keys.map{it.note})
        for(h in keys) {
            val i=h.k-8
            val dt=c.rail[i].t-c.rail[i-1].t
            val a=(c.rail[i+1].p+c.rail[i-1].p-c.rail[i].p*2.0)*(1/(dt*dt))
            assertEquals(-9.81,a.y,1e-6)
        }
    }
    @Test fun carriersStayUnderMarbleAndResetBeforeNextArrival(){
        for(run in listOf(Run.CLOCK,Run.GRAND,Run.COSMOS)){
            val c=Course(run)
            for(s in c.sections) {
                val d=(s.b.p-s.a.p).copy(y=.0).unit()
                val f=if(s.kind==Feature.BUCKET) s.first+12 else s.first
                val a=c.rail[f]
                val time=s.b.t-a.t
                if(s.kind==Feature.ROCKER || s.kind==Feature.BUCKET)assertTrue(time+.68<c.slot)
                for(i in 0..100){
                    val u=i/100.0
                    val p=c.sample(a.t+u*time).p
                    val contact=when(s.kind){
                        Feature.ROCKER -> Transport.rocker(a.p,d,u)
                        Feature.BUCKET -> Transport.bucket(a.p,d,u)
                        Feature.BARREL -> Transport.barrel(a.p,s.b.p,u)
                        Feature.WHEEL -> Transport.gondola(a.p,u)
                        Feature.AUGER -> a.p.mix(s.b.p,u)
                        else -> continue
                    }
                    assertTrue("$run ${s.kind} $u",(p-contact).length<.001)
                }
            }
        }
    }
    @Test fun flightAndRollingEnergy(){
        val sky=Course(Run.SKY)
        val a=sky.rail
        var count=0
        for(i in 1 until a.lastIndex) {
            val q=a[i]
            if(!q.air || !a[i+1].air || a[i].t-a[i-1].t<.01 || sky.hits.any{it.k==i})continue
            val dt=a[i+1].t-q.t
            val acceleration=(a[i-1].p+a[i+1].p-q.p*2.0)*(1/(dt*dt))
            assertEquals(-9.81,acceleration.y,.000001)
            assertEquals(.0,acceleration.x,.000001)
            assertEquals(.0,acceleration.z,.000001)
            count++
        }
        assertEquals(93,count)
        for(r in listOf(Run.SKY,Run.ORRERY)) {
            val loop=Course(r).rail.filter{it.loop}
            val top=loop.maxBy{it.p.y}
            val radius=(top.p.y-loop.minOf{it.p.y})/2
            assertTrue("Insufficient speed to maintain contact on $r",top.speed*top.speed>9.81*radius)
        }
    }
    @Test fun eventTimingIsIndependentOfFrameRate(){
        val g=Gallery(Gallery.defaults.copyOf())
        for(r in Run.entries) {
            g.page=Page.TRACKS;g.selection=r.ordinal;g.command(Command.TAP)
            val c=g.course
            for(step in 0..3) {
                g.options[2]=step
                for(fps in listOf(24,60)) {
                    val frames=ceil(c.lap*fps).toInt()
                    var hits=0
                    repeat(frames) {g.advance(c.lap/frames){d,_,_->if(d!=Device.RATCHET && d!=Device.PISTON)hits++}}
                    assertEquals("$r at $fps",c.hits.size*(1 shl step),hits)
                }
            }
        }
    }
    @Test fun riderHasAContinuousHorizon(){
        for(r in Run.entries) {
            val c=Course(r)
            val ride=Ride(c)
            var prev=ride.shot(0.0,.0,.0)
            var maxAngle=0.0
            var at=0.0
            for(i in 1..ceil(c.lap*120).toInt()){
                val t=i/120.0
                val cam=ride.shot(t,.0,.0)
                assertEquals(0.0,(cam.eye-c.sample(t).p).length,1e-5)
                assertEquals(1.0,cam.right.length,.0001)
                assertEquals(1.0,cam.up.length,.0001)
                assertEquals(0.0,cam.up dot cam.right,.0001)
                val angle=acos(min(prev.up dot cam.up,min(prev.right dot cam.right,prev.back dot cam.back)).coerceIn(-1.0,1.0))
                if(angle>maxAngle) {maxAngle=angle;at=t}
                prev=cam
            }
            println("$r, fastest change ${maxAngle*180/PI} degrees at $at s, descent ${c.descent}")
            assertTrue("Camera jump on $r, t=$at",maxAngle<.22)
        }
    }
    @Test fun introAndPicker(){
        val g=Gallery(Gallery.defaults.copyOf())
        g.openIntro()
        repeat(120){g.advance(1.0/10){_,_,_->}}
        assertEquals(Page.SHOW,g.page)
        g.openIntro()
        g.command(Command.TAP)
        assertFalse(g.paused)
        g.openIntro()
        g.command(Command.DOUBLE)
        assertEquals(Page.SETTINGS,g.page)
        g.command(Command.NEXT)
        g.command(Command.TAP)
        assertEquals(Page.VIEWS,g.page)
        g.command(Command.NEXT)
        g.command(Command.TAP)
        assertTrue(g.riding)
        g.command(Command.DOUBLE);g.command(Command.TAP);g.command(Command.PREVIOUS)
        g.command(Command.TAP)
        assertEquals(Run.PIXEL,g.course.run)
        g.command(Command.DOUBLE)
        repeat(3){g.command(Command.PREVIOUS)}
        g.command(Command.TAP)
        assertTrue(g.intro)
        g.command(Command.NEXT)
        assertEquals(Page.SHOW,g.page)
        assertEquals(Lens.FOLLOW,g.lens)
    }
    @Test fun controlsAndGeometry(){
        val g=Gallery(Gallery.defaults.copyOf())
        repeat(Run.entries.size) {
            g.command(Command.DOUBLE)
            assertEquals(Page.SETTINGS,g.page)
            g.command(Command.TAP)
            assertEquals(Page.TRACKS,g.page)
            g.command(Command.NEXT)
            g.command(Command.TAP)
            assertEquals((it+1)%Run.entries.size,g.course.run.ordinal)
            val model=g.sculpture.g
            println("${g.course.run} mesh ${model.count/3}")
            assertTrue(model.count in 5000..400000)
            for(i in 0 until model.count)assertTrue(model.indices[i] in 0 until model.size)
            for(i in 0 until model.used)assertTrue(model.data[i].isFinite())
            repeat(Lens.entries.size) {
                g.command(Command.NEXT)
                repeat(121) { g.advance(1.0/60.0){_,_,_->} }
                assertTrue(g.camera.focus>1.0)
                assertTrue(g.sculpture.poses.all{it.isFinite()})
            }
            assertEquals(Lens.DISPLAY,g.lens)
            g.command(Command.TAP)
            val now=g.t
            g.advance(.2){_,_,_->fail()}
            assertEquals(now,g.t,1e-8)
            g.command(Command.TAP)
        }
    }
}
