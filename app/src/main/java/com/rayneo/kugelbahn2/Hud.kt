package com.rayneo.kugelbahn2

import android.graphics.*
import kotlin.math.*

class Hud {
    val bitmap=Bitmap.createBitmap(640,480,Bitmap.Config.ARGB_8888)
    private val c=Canvas(bitmap)
    private val p=Paint(Paint.ANTI_ALIAS_FLAG)
    private val medium=Typeface.create("sans-serif-medium",Typeface.NORMAL)
    private val book=Typeface.create("serif",Typeface.NORMAL)
    private val bold=Typeface.create("sans-serif",Typeface.BOLD)
    private val cream=0xfffff4dc.toInt()
    private val soft=0xffb9cddd.toInt()
    private val gold=0xffffcb79.toInt()
    private val navy=0xff081323.toInt()
    private var stamp=""
    private fun word(s: String,x: Int,y: Int,size: Int,color: Int=cream,font: Typeface=medium,space: Float=0f,end: Boolean=false) {
        p.color=color;p.typeface=font;p.textSize=size.toFloat();p.letterSpacing=space
        p.textAlign=if(end) Paint.Align.RIGHT else Paint.Align.LEFT
        p.setShadowLayer(3f,0f,1f,Color.BLACK)
        c.drawText(s,x.toFloat(),y.toFloat(),p);p.clearShadowLayer()
    }
    private fun bar(x: Int,y: Int,w: Int,h: Int,color: Int) {
        p.color=color
        c.drawRect(x.toFloat(),y.toFloat(),(x+w).toFloat(),(y+h).toFloat(),p)
    }
    private fun emblem(x: Int,y: Int,color: Int) {
        c.save();c.translate(x.toFloat(),y.toFloat())
        p.style=Paint.Style.STROKE;p.strokeCap=Paint.Cap.ROUND;p.strokeWidth=2.7f;p.color=gold
        c.drawArc(-13f,-13f,13f,13f,90f,304f,false,p)
        c.drawLine(-16f,13f,0f,13f,p)
        c.drawLine(-15f,7f,17f,7f,p)
        p.style=Paint.Style.FILL;p.color=color;c.drawCircle(3f,.6f,4.9f,p);c.restore()
    }
    private fun opening(t: Double) {
        val accent=0xff53f4dd.toInt()
        val beat=titlePulse(t).toFloat()
        val enter=ease((t/.68).coerceIn(0.0,1.0)).toFloat()
        c.save()
        c.translate(0f,(1-enter)*18)
        p.typeface=bold;p.textSize=61f;p.letterSpacing=.095f
        val title="KUGELBAHN"
        val w=p.measureText(title)
        val x=(640-w-52)/2
        p.shader=LinearGradient(0f,260f,0f,326f,intArrayOf(0xffffffff.toInt(),cream,0xfffbd19b.toInt()),null,Shader.TileMode.CLAMP)
        word(title,x.toInt(),318,61,cream,bold,.095f)
        p.shader=null
        word("Ⅱ",(x+w+16).toInt(),318,64,gold,book)
        p.color=gold
        p.strokeWidth=1.8f
        c.drawLine(90f,352f,233f,352f,p)
        c.drawLine(407f,352f,550f,352f,p)
        for(i in 0..5) {
            val age=if(t in 3.0..5.5) max(0.0,t-titleStrikes[i]/120.0).let{if(it==0.0) 1.0 else it} else (t-.25*i).wrap(2.0)
            val x0=260f+24*i
            val h=5+exp(-9*age).toFloat()*14+2*beat
            p.color=if(age<.31) cream else accent
            c.drawRoundRect(x0-3,352-h,x0+3,352+h,3f,3f,p)
        }
        c.restore()
        word("TAP TO SKIP",252,427,17,soft,bold,.16f)
        bar(242,443,154,2,0xff3c535e.toInt())
        bar(242,443,(154*t/INTRO_SECONDS).toInt(),2,accent)
    }
    fun paint(g: Gallery): Boolean {
        val key=if(g.intro) "intro${(g.introTime*30).toInt()}" else "${g.page}-${g.selection}-${g.change}-${g.paused}-${g.welcome}-${g.caption}-${g.score}-${g.banner>0}"
        if(stamp==key) return false
        stamp=key
        val accent=g.course.run.light or Color.BLACK
        bitmap.eraseColor(0)
        if(g.intro) {opening(g.introTime);return true}
        if(g.page==Page.SHOW) {
            val current=g.caption
            if(current!=null && g.course.run==Run.COSMOS && g.banner<=0) {
                val b=g.course.visit(g.t).target
                val returning=g.t.wrap(g.course.lap)>=g.course.descent
                val color=if(returning)accent else b.hue or Color.BLACK
                val value=if(returning) "Return lift" else b.delay
                bar(18,13,604,57,0xae020610.toInt())
                bar(19,17,3,48,color)
                word(current,36,42,24,cream,book)
                for(i in Beacon.entries.indices) {
                    bar(37+i*24,55,18,3,if(i<=b.ordinal) Beacon.entries[i].hue or Color.BLACK else 0xff4d5270.toInt())
                }
                word(if(returning) "BACK TO EARTH" else "LIGHT TRAVEL TIME TO EARTH",607,32,13,soft,bold,.13f,true)
                word(value,607,58,22,color,medium,.02f,true)
            } else if(current!=null && g.course.run==Run.PIXEL && g.banner<=0) {
                val eras=g.course.eras
                val j=eras.indexOfLast{it.start<=g.t.wrap(g.course.lap)}
                val tint=eras[j].hue or Color.BLACK
                bar(18,12,324,46,0xc80b0821.toInt())
                for(i in eras.indices)bar(28+i*38,50,34,3,if(i<=j) (eras[i].hue or Color.BLACK) else 0xff3b3551.toInt())
                word(current,28,40,21,cream,medium,.02f)
                bar(478,12,144,46,0xc80b0821.toInt())
                for((row,line) in listOf("0110110","1111111","1111111","0111110","0011100","0001000").withIndex())
                    for((col,cell) in line.withIndex())if(cell=='1')bar(491+3*col,26+3*row,3,3,0xffff367a.toInt())
                word(g.score.toString().padStart(6,'0'),609,43,23,tint,Typeface.MONOSPACE,.04f,true)
            } else if(current!=null && g.banner<=0) {
                p.typeface=medium;p.textSize=21f;p.letterSpacing=.04f
                val span=p.measureText(current).toInt()
                bar(20,14,span+23,46,0xbc030916.toInt())
                word(current,31,42,21,cream,medium,.04f)
                bar(31,55,41,2,accent)
            } else if(g.film) {
                emblem(42,38,accent)
                word("KUGELBAHN",71,46,21,cream,bold,.11f)
                word("II",238,46,23,gold,book)
                word(g.course.run.title,610,46,23,cream,book,end=true)
            } else if(g.welcome) {
                emblem(45,40,accent)
                word("KUGELBAHN",74,48,23,cream,bold,.114f)
                word("II",257,48,25,gold,book)
                word(g.course.run.title,608,48,24,cream,book,end=true)
                bar(0,419,640,61,0xcc030916.toInt())
                word("Swipe   View",32,455,19,accent)
                word("Tap   Pause",215,455,19,cream)
                word("Double tap   Settings",413,455,19,gold)
            } else {
                bar(0,0,640,66,0xad030916.toInt())
                emblem(41,35,accent)
                word(g.course.run.title,72,43,24,cream,book)
                word(if(g.paused) "Paused   /   Tap to play" else g.lens.label,607,43,22,accent,end=true)
            }
            if(current!=null && g.banner>0) {
                val text=if(g.course.run==Run.COSMOS && g.t.wrap(g.course.lap)<g.course.descent)
                    current+"    •    "+g.course.visit(g.t).target.delay+" to Earth" else current
                word(text,34,96,19,accent,medium,.035f)
            }
            return true
        }
        val tracks=g.page==Page.TRACKS
        val views=g.page==Page.VIEWS
        val labels=when{tracks->Run.entries.map{it.title};views->Gallery.views.map{it.label};else->Gallery.rows}
        val selected=g.selection
        val first=(selected-2).coerceIn(0,max(0,labels.size-5))
        emblem(54,44,accent)
        word(if(tracks) "New track" else if(views) "View" else "Settings",86,56,33,cream,book)
        word("KUGELBAHN  II",601,52,17,gold,bold,.13f,true)
        bar(37,77,566,1,0xff516279.toInt())
        for(i in 0..4) {
            val k=first+i
            val active=k==selected
            val tint=if(tracks) Run.entries[k].light or Color.BLACK else accent
            val y=89+i*62
            if(active) {
                bar(37,y,566,59,0xff162e42.toInt())
                bar(37,y,5,59,tint)
            }
            if(tracks || views) {
                word((k+1).toString().padStart(2,'0'),58,y+38,21,tint,bold)
                word(labels[k],108,y+25,23,if(active) cream else soft,medium)
                word(if(tracks) Run.entries[k].description else Gallery.views[k].description,108,y+48,16,soft)
                if(if(tracks) k==g.options[0] else Gallery.views[k]==g.lens) word(if(tracks) "Playing" else "Current",584,y+37,17,tint,end=true)
            } else {
                word(labels[k],59,y+38,24,if(active) cream else soft)
                if(k<g.options.size) word(Gallery.values[k][g.options[k]],581,y+38,22,if(active) accent else cream,end=true)
                else if(active) word("›",580,y+39,28,accent,end=true)
            }
        }
        if(labels.size>5) {
            bar(612,91,3,303,0xff3c505e.toInt())
            bar(612,91+first*303/labels.size,3,303*5/labels.size,gold)
        }
        bar(37,411,566,1,0xff516279.toInt())
        word("Swipe to move",38,448,17,soft)
        word(if(tracks) "Tap to load" else "Tap to select",231,448,17,accent)
        word("Double tap to close",601,448,17,gold,end=true)
        return true
    }
}
