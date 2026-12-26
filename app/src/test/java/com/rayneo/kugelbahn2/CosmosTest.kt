package com.rayneo.kugelbahn2

import org.junit.Assert.*
import org.junit.Test

class CosmosTest {
    @Test fun lightEchoAndSurfaceClearance(){
        assertEquals(10,Run.entries.size)
        assertEquals(2,Run.COSMOS.ordinal)
        val c=Course(Run.COSMOS)
        assertEquals(Beacon.entries.toList(),c.visits.map{it.target})
        assertEquals(48.850076111,c.lap,1e-6)
        val timestamps=c.hits.filter{it.type==Device.ECHO}.map{it.at!!}
        assertEquals(3,timestamps.size)
        assertEquals(1.3,timestamps[1]-timestamps[0],1e-8)
        assertEquals(2.6,timestamps[2]-timestamps[0],1e-8)
        assertEquals(.0,(echoPosition(1.3)-laserTo).length,1e-6)
        assertEquals(.0,(echoPosition(2.6)-laserFrom).length,1e-6)
        for(b in Beacon.entries){
            val radius=when(b){
                Beacon.CORE->2.72
                Beacon.SATURN->2.81
                else->b.radius
            }
            val distance=c.rail.minOf{(it.p-b.center).length}
            assertTrue("Clearance from $b is $distance",distance>radius+RADIUS)
        }
        assertTrue(c.rail.all{(it.p-moonPosition).length>.48+RADIUS})
    }
    @Test fun directorsCueOnSimulationTime(){
        val g=Gallery(Gallery.defaults.copyOf().apply{this[0]=Run.COSMOS.ordinal;this[1]=Lens.DIRECTOR.ordinal})
        for(visit in g.course.visits){
            g.t=visit.start+.01
            g.advance(1.0/60){_,_,_->}
            assertEquals(visit.target.title,g.caption)
            assertTrue((g.camera.at-visit.target.center).length<2.2)
        }
        g.t=g.course.descent+.3
        assertEquals("Homeward",g.caption)
        g.command(Command.TAP)
        assertNull(g.caption)
    }
}
