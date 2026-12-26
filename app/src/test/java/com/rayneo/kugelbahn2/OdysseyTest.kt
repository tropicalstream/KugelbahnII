package com.rayneo.kugelbahn2

import org.junit.Test
import org.junit.Assert.*

class OdysseyTest {
    @Test fun pickupsAtApexAndSoundOnContact(){
        val c=Course(Run.PIXEL)
        assertEquals(8,c.eras.size)
        assertTrue(c.eras.zipWithNext().all{(a,b)->a.start<b.start})
        val prizes=c.hits.filter{it.type==Device.PRIZE}
        assertEquals(4,prizes.size)
        for(h in prizes) {
            val a=c.rail[h.k-1]
            val b=c.rail[h.k]
            val d=c.rail[h.k+1]
            assertTrue(b.air)
            assertEquals(-9.81,(a.p.y+d.p.y-2*b.p.y)/((b.t-a.t)*(b.t-a.t)),1e-6)
            assertTrue(b.p.y>c.rail[h.k-20].p.y+.42)
        }
        assertEquals(4,c.hits.count{it.type==Device.BAT})
        assertEquals(3,c.hits.count{it.type==Device.BLAST})
        assertEquals(1,c.hits.count{it.type==Device.LIFE})
    }

    @Test fun scoreAndHistoryFollowTheMarble(){
        val g=Gallery(Gallery.defaults.copyOf().apply{this[0]=Run.PIXEL.ordinal})
        val c=g.course
        val labels=mutableSetOf<String>()
        for(i in 0 until 3000){
            g.advance(c.lap/3000){_,_,_->}
            labels+=g.caption!!
        }
        assertTrue(labels.containsAll(c.eras.map{it.label}))
        assertEquals(c.hits.sumOf{points(it.type)},g.score)
        assertTrue(g.score>0)
        g.command(Command.DOUBLE);g.command(Command.TAP);g.command(Command.TAP)
        assertEquals(0,g.score)
        assertEquals(1,N/g.step)
    }
}
