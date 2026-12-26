package com.rayneo.kugelbahn2

import android.content.res.AssetManager
import android.graphics.BitmapFactory
import android.opengl.GLES30.*
import android.opengl.GLUtils
import android.util.Log
import java.nio.*
import kotlin.math.*
import kotlin.random.Random

private fun floats(n: Int)=ByteBuffer.allocateDirect(n*4).order(ByteOrder.nativeOrder()).asFloatBuffer()
private fun gen(f: (Int,IntArray,Int)->Unit)=IntArray(1).also{f(1,it,0)}[0]

class Painter(private val assets: AssetManager) {
    private val w=1280
    private val h=480
    private val hud=Hud()
    private val common=read("common.glsl")
    private fun read(path: String)=assets.open("gl/$path").bufferedReader().use { it.readText() }
    private inner class Program(v: String,f: String,private val space:Boolean=false) {
        val id=glCreateProgram()
        private val loc=HashMap<String,Int>()
        private fun shader(file: String,kind: Int) {
            val s=glCreateShader(kind)
            val prefix=when{
                file=="deepsky.frag" -> read("cosmos.glsl")
                space && file=="body.frag" -> "#define PLANETARIUM\n"+read("cosmos.glsl")
                else -> ""
            }
            val source=if(space && file=="body.frag") read(file).replace("// SURFACES",read("astronomy.glsl")) else read(file)
            glShaderSource(s,common+"\n"+prefix+"\n"+source)
            glCompileShader(s)
            val ok=IntArray(1)
            glGetShaderiv(s,GL_COMPILE_STATUS,ok,0)
            check(ok[0]!=0){"$file "+glGetShaderInfoLog(s)}
            glAttachShader(id,s);glDeleteShader(s)
        }
        init {
            shader("$v.vert",GL_VERTEX_SHADER);shader("$f.frag",GL_FRAGMENT_SHADER)
            glLinkProgram(id)
            val ok=IntArray(1)
            glGetProgramiv(id,GL_LINK_STATUS,ok,0)
            check(ok[0]!=0){"$v/$f "+glGetProgramInfoLog(id)}
            if(v=="body") glUniformBlockBinding(id,glGetUniformBlockIndex(id,"Poses"),0)
        }
        fun use()=glUseProgram(id)
        private fun at(n: String)=loc.getOrPut(n){glGetUniformLocation(id,n)}
        fun value(n: String,b: Boolean)=glUniform1i(at(n),if(b) 1 else 0)
        fun value(n: String,x: Float)=glUniform1f(at(n),x)
        fun value(n: String,x: V)=glUniform3f(at(n),x.x.toFloat(),x.y.toFloat(),x.z.toFloat())
        fun tex(n: String,t: Int,slot: Int) {
            glActiveTexture(GL_TEXTURE0+slot);glBindTexture(GL_TEXTURE_2D,t);glUniform1i(at(n),slot)
        }
        fun lamps() {
            value("railAlong",railAlong)
            value("railSide",railSide)
            value("railTint",railTint)
            glUniform4fv(at("beads[0]"),N,beads,0)
            glUniform3fv(at("colors[0]"),N,palette,0)
        }
        fun lens(game: Gallery,side: Int) {
            value("clockTime",((if(game.intro) game.introTime else game.t)%2048).toFloat())
            val c=game.camera
            value("eye",c.eye);value("upV",c.up);value("rightV",c.right);value("backV",c.back)
            value("focus",c.focus.toFloat());value("zoom",c.zoom.toFloat())
            value("eyeOffset",(side*c.focus*game.separation).toFloat())
            value("sky",rgb(game.sculpture.c.run.sky));value("accent",rgb(game.sculpture.c.run.light))
        }
    }
    private fun texture(width: Int,height: Int,depth: Boolean=false): Int {
        val t=gen(::glGenTextures)
        glBindTexture(GL_TEXTURE_2D,t)
        glTexStorage2D(GL_TEXTURE_2D,1,if(depth) GL_DEPTH_COMPONENT24 else GL_RGBA8,width,height)
        for(i in intArrayOf(GL_TEXTURE_MIN_FILTER,GL_TEXTURE_MAG_FILTER)) glTexParameteri(GL_TEXTURE_2D,i,GL_LINEAR)
        for(i in intArrayOf(GL_TEXTURE_WRAP_S,GL_TEXTURE_WRAP_T)) glTexParameteri(GL_TEXTURE_2D,i,GL_CLAMP_TO_EDGE)
        if(depth) glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_COMPARE_MODE,GL_COMPARE_REF_TO_TEXTURE)
        return t
    }
    private fun ready()=check(glCheckFramebufferStatus(GL_FRAMEBUFFER)==GL_FRAMEBUFFER_COMPLETE){"Incomplete framebuffer"}
    private inner class Target(val width: Int,val height: Int,depth: Boolean=false) {
        val tex=texture(width,height,depth)
        val fb=gen(::glGenFramebuffers)
        init {
            bind()
            glFramebufferTexture2D(GL_FRAMEBUFFER,if(depth) GL_DEPTH_ATTACHMENT else GL_COLOR_ATTACHMENT0,GL_TEXTURE_2D,tex,0)
            if(depth) { glDrawBuffers(1,intArrayOf(GL_NONE),0);glReadBuffer(GL_NONE) }
            ready()
        }
        fun bind() { glBindFramebuffer(GL_FRAMEBUFFER,fb);glViewport(0,0,width,height) }
    }
    private val objectShader=Program("body","body")
    private val planets by lazy {Program("body","body",true)}
    private val deepSky by lazy {Program("quad","deepsky")}
    private fun map(name:String):Int {
        val id=gen(::glGenTextures)
        glBindTexture(GL_TEXTURE_2D,id)
        if(name.endsWith(".bin")) {
            val raw=assets.open(name).use{it.readBytes()}
            val buf=ByteBuffer.allocateDirect(raw.size)
            buf.put(raw).rewind()
            glTexImage2D(GL_TEXTURE_2D,0,GL_RG8,512,512,0,GL_RG,GL_UNSIGNED_BYTE,buf)
        } else {
            val data=assets.open(name).use{BitmapFactory.decodeStream(it)}
            GLUtils.texImage2D(GL_TEXTURE_2D,0,data,0)
            data.recycle()
        }
        glGenerateMipmap(GL_TEXTURE_2D)
        glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MIN_FILTER,GL_LINEAR_MIPMAP_LINEAR)
        glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MAG_FILTER,GL_LINEAR)
        return id
    }
    private val fields by lazy{map("gl/field.bin")}
    private val earth by lazy{map("earth.jpg")}
    private val moon by lazy{map("moon.jpg")}
    private val shade=Program("body","shadow")
    private val sky=Program("quad","sky")
    private val dust=Program("dust","dust")
    private val reduce=Program("quad","small")
    private val finish=Program("quad","finish")
    private val msaa=gen(::glGenFramebuffers)
    private val resolved=Target(w,h)
    private val small=Target(w/4,h/4)
    private val shadow=Target(1024,1024,true)
    private val ui=texture(640,480)
    private val mesh=gen(::glGenVertexArrays)
    private val points=gen(::glGenVertexArrays)
    private val positions=gen(::glGenBuffers)
    private val triangles=gen(::glGenBuffers)
    private val matrices=gen(::glGenBuffers)
    private val sparks=gen(::glGenBuffers)
    private val transforms=floats(JOINTS*16)
    private val particles=floats(6144*8)
    private var current: Sculpture?=null
    private var width=w
    private var height=h
    private var railAlong=O
    private var railSide=O
    private var railTint=O
    private val beads=FloatArray(N*4)
    private val palette=FloatArray(N*3){(marbles[it/3] shr (16-it%3*8) and 255)/255f}
    private val random=Random(1234)
    private val stars=Array(540){v(random.nextDouble(-14.0,14.0),random.nextDouble(-8.0,10.0),random.nextDouble(-12.0,6.0))}
    fun size(w: Int,h: Int){ width=w;height=h }
    private fun attr(index: Int,n: Int,step: Int,offset: Int) {
        glEnableVertexAttribArray(index)
        glVertexAttribPointer(index,n,GL_FLOAT,false,step*4,offset*4)
    }
    init {
        glBindFramebuffer(GL_FRAMEBUFFER,msaa)
        for(color in listOf(true,false)) {
            val buffer=gen(::glGenRenderbuffers)
            glBindRenderbuffer(GL_RENDERBUFFER,buffer)
            glRenderbufferStorageMultisample(GL_RENDERBUFFER,4,if(color) GL_RGBA8 else GL_DEPTH_COMPONENT24,w,h)
            glFramebufferRenderbuffer(GL_FRAMEBUFFER,if(color) GL_COLOR_ATTACHMENT0 else GL_DEPTH_ATTACHMENT,GL_RENDERBUFFER,buffer)
        }
        ready()
        glBindVertexArray(mesh)
        glBindBuffer(GL_ARRAY_BUFFER,positions)
        attr(0,3,STRIDE,0);attr(1,3,STRIDE,3);attr(2,4,STRIDE,6);attr(3,1,STRIDE,10)
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER,triangles)
        glBindBuffer(GL_UNIFORM_BUFFER,matrices)
        glBufferData(GL_UNIFORM_BUFFER,JOINTS*64,null,GL_DYNAMIC_DRAW)
        glBindBufferBase(GL_UNIFORM_BUFFER,0,matrices)
        glBindVertexArray(points)
        glBindBuffer(GL_ARRAY_BUFFER,sparks)
        attr(0,4,8,0);attr(1,4,8,4)
        glBindVertexArray(0)
        glClearColor(0f,0f,0f,1f)
        glDisable(GL_CULL_FACE)
    }
    private fun prepare(g: Gallery) {
        val sculpture=g.sculpture
        if(current!==sculpture) {
            val model=sculpture.g
            glBindVertexArray(mesh)
            glBindBuffer(GL_ARRAY_BUFFER,positions)
            glBufferData(GL_ARRAY_BUFFER,model.used*4,floats(model.used).put(model.data,0,model.used).flip(),GL_STATIC_DRAW)
            val e=ByteBuffer.allocateDirect(model.count*4).order(ByteOrder.nativeOrder()).asIntBuffer()
            glBufferData(GL_ELEMENT_ARRAY_BUFFER,model.count*4,e.put(model.indices,0,model.count).flip(),GL_STATIC_DRAW)
            current=sculpture
            Log.i("Kugel","Loaded ${g.course.run} ${model.count/3} triangles")
        }
        glBindBuffer(GL_UNIFORM_BUFFER,matrices)
        transforms.clear()
        glBufferSubData(GL_UNIFORM_BUFFER,0,JOINTS*64,transforms.put(sculpture.poses).flip())
        particles.clear()
        val c=sculpture.c
        val t=if(g.intro) g.introTime else g.t
        val color=rgb(c.run.light)
        if(g.effects) for((i,s) in stars.withIndex()) {
            val a=i*32.31+t*.55
            val p=s+Y*(.33*sin(a*.36))
            if(p.length>7 && ((p-g.camera.eye) dot g.camera.back)<-6.0)
                light(p,(if(g.riding) .129 else .059)+.088*sin(i*1.3).let{abs(it)},if(i%4==0) rgb(0xffc882) else color,.37+.26*cos(a))
        }
        beads.fill(0f)
        railAlong=O
        if(g.intro) {
            val q=v(0,1.72,0)
            val pulse=titlePulse(t)
            light(q-Z*.87,6.6,color,.55+.3*pulse)
            for(sign in listOf(-1,1)){
                light(q+X*(2.52*sign),1.84,rgb(0xffce70),.42)
                if(g.effects)for(i in 0..119) {
                    val phase=(i*.618+t*.48).wrap(1.0)
                    val beam=q+v(sign*(1.40+phase*4.8),sin(i*7.4)*(.6+phase*1.5),cos(i*3.8)*.65-1.02)
                    light(beam,.039+.074*phase,if(i%3==0) color else rgb(0xffce6f),sin(PI*phase)*(.43+.42*pulse))
                }
            }
        } else {
        if(c.run==Run.COSMOS) cosmosLights(g,c,t)
        if(g.effects && c.run==Run.STEAM) {
            for(i in 0..69){
                val age=(t*.53+i*.618034).wrap(1.0)
                val p=v(1.23+age*(sin(i*32.1)*.45+.42),2.29+age*1.93,-.59+.41*age*sin(i*8.41))
                light(p,.18+age*.92,rgb(0xffddc1),.092*(1-age)*(.61+.39*cos(2*TAU*t/c.slot-age*9)))
            }
        }
        if(g.effects && c.run==Run.BLOOM){
            for(i in 0 until 112){
                val a=(t*.22+i*.61803).wrap(1.0)
                val o=v(if(i%2==0) 2.56 else -2.56,-1,0)
                val p=o+Y*(5*a)+polar(t*(.32+i%4*.07)+i*49.4)*(.32+1.56*a)
                light(p,.055+.092*a,color,(.4+.32*sin(6*t+i))*sin(PI*a))
            }
        }
        for(i in 0 until N step g.step) {
            val u=t+i*c.slot
            val b=c.sample(u)
            val tint=rgb(marbles[i])
            beads[4*i]=b.p.x.toFloat()
            beads[4*i+1]=b.p.y.toFloat()
            beads[4*i+2]=b.p.z.toFloat()
            // Keep a restrained contact glint. The silver ball is reflective, not emissive.
            beads[4*i+3]=if(i==0) .085f else if(g.effects) .52f else .19f
            if(g.riding && i==0) continue
            if(i==0) {
                if(c.run==Run.COSMOS && g.effects){
                    val trail=rgb(c.visit(u).target.hue)
                    for(j in 1..26)light(c.sample(u-.011*j).p,.255-.007*j,trail,.49-.016*j)
                }
                if(c.run==Run.PIXEL && g.effects && !b.lifted) {
                    val hue=rgb(c.eras.last{it.start<=u.wrap(c.lap)}.hue)
                    for(j in 1..18)light(c.sample(u-.009*j).p,.23-.008*j,hue,.53-.025*j)
                }
                val k=b.segment
                if(k>=0 && !b.air && c.rail[k].s>.34 && c.rail.last().s-c.rail[k].s>.19 &&
                    c.sections.none{it.kind==Feature.PINS && k in it.first..it.last}) {
                    // A local tangent approximation keeps the reflections aligned through loops.
                    railAlong=c.direction(k)
                    railSide=c.across(k)
                    railTint=if(c.run==Run.COSMOS) rgb(0x77a6e8) else if(c.run==Run.PIXEL) rgb(0x60e6ff) else if(c.run==Run.VIADUCT) rgb(0xd7e2f0) else rgb(0xf9b25c)
                }
                continue
            }
            light(b.p,.8,tint,.14)
            if(!b.lifted && g.effects) {
                for(j in 1..14) {
                    val x=1-j/15.0
                    light(c.sample(u-.015*j).p,.31*x+.04,tint,x*.42)
                }
            }
        }
        if(g.effects) for((j,hit) in c.hits.withIndex()) {
            val k=c.rail[hit.k]
            val stamp=hit.at ?: k.t
            if(t<stamp && g.step==N) continue
            val a=(t-stamp).wrap(c.slot*g.step)
            if(a>.52 || (g.riding && (k.p-g.camera.eye).length<.31)) continue
            val point=hit.source ?: k.p
            val power=1-a/.52
            val hue=if(c.run==Run.PIXEL) rgb(c.eras.last{it.start<=k.t}.hue)
                else if(j%2==0) color else rgb(0xffb841)
            if(hit.type==Device.BLAST)light(point+Y*1.43,2.46,hue,power)
            if(hit.type==Device.LIFE)light(point+Y*1.26,2.80,rgb(0xff2370),power*.74)
            light(point,1.26,hue,power*.40)
            if(hit.type==Device.PIN) {
                val pin=Pegboard.pins[hit.note]
                val n=Pegboard.normal
                val p=pin.p+n*.291
                val tint=if(pin.row%2==0) rgb(0xff9233) else color
                for(i in 0 until 25) {
                    light(p+X.rotate(n,TAU*i/25)*(.12+.44*(1-power*power)),.092,tint,power*power)
                }
            }
            if(hit.type==Device.CANNON || hit.type==Device.DRUM || hit.type==Device.BOOST || hit.type==Device.BELL) {
                val axis=if(hit.type==Device.DRUM) Y else c.direction(hit.k)
                val u=(axis cross if(abs(axis.y)<.9) Y else X).unit()
                for(i in 0 until 40) {
                    val p=k.p+u.rotate(axis,TAU*i/40)*(.21+1.04*(1-power*power))
                    light(p,.102+.094*power,hue,.74*power*power)
                }
            }
            for(i in 0 until 12) {
                val d=polar(i*2.4+j*5.0)*(1.21+sin(i*8.0)) + Y*(1.14+1.82*cos(i*1.3))
                light(point+d*a-Y*(3.65*a*a),.09*power+.028,hue,power*1.36)
            }
        }
        }
        glBindBuffer(GL_ARRAY_BUFFER,sparks)
        particles.flip()
        glBufferData(GL_ARRAY_BUFFER,particles.remaining()*4,particles,GL_STREAM_DRAW)
        glActiveTexture(GL_TEXTURE0)
        if(hud.paint(g)){
            glBindTexture(GL_TEXTURE_2D,ui)
            GLUtils.texSubImage2D(GL_TEXTURE_2D,0,0,0,hud.bitmap)
        }
    }
    private val spiralStars by lazy {
        val rng=Random(3141)
        val axis=galaxyAxis
        val a=(X-axis*axis.x).unit()
        val b=axis cross a
        List(1500){i->
            val r=rng.nextDouble().pow(.72)
            val phi=r*6.8-.65+PI*(i%2)+rng.nextDouble(-.53,.53)
            (a*cos(phi)+b*sin(phi))*(3.22*r)+axis*(rng.nextDouble(-.21,.21)*(1.21-r)+.087)
        }
    }
    private fun cosmosLights(g:Gallery,c:Course,t:Double){
        val cold=rgb(0x60d4ff)
        val white=rgb(0xffecbe)
        val purple=rgb(0x9c7aff)
        val nova=rgb(0xf34273)
        val disk=Beacon.M31.center
        val a=cos(-.09*t)
        val b=sin(-.09*t)
        for(i in spiralStars.indices step if(g.effects) 1 else 4){
            val q=spiralStars[i]
            val s=q*a+(galaxyAxis cross q)*b+galaxyAxis*((q dot galaxyAxis)*(1-a))
            light(disk+s,if(i%19==0).109 else .057,when(i%9){0->nova;1,2->cold;3->purple;else->white},.74)
        }
        light(disk,.86,white,.85)
        if(!g.effects)return
        val echo=(t-ECHO_START).wrap(c.slot*g.step)
        if(echo<2*ECHO_TIME){
            for(i in 0..12)light(echoPosition(echo-i*.016),.22-.01*i,rgb(0x62ff92),.86-.061*i)
        }
        val pulsar=Beacon.CRAB.center
        for(i in 0..320){
            val u=i/320.0
            val d=X.rotate(Z,TAU*i*.618+t*.12)
            val r=.48+u*1.56+.20*cos(i*7.9)
            light(pulsar+d*r+Z*(.67*sin(i*4.01)),.24+.49*u,if(i%4==0)nova else if(i%3==0)cold else purple,.14+.05*cos(i*7.49+t))
        }
        light(pulsar,.89,cold,.89)
        for(star in listOf(Beacon.SUN,Beacon.PROXIMA)){
            val heat=if(star==Beacon.SUN)rgb(0xff832a) else rgb(0xff3715)
            for(i in 0 until 120){
                val phi=TAU*i/120
                val v=g.camera.right*cos(phi)+g.camera.up*sin(phi)
                val r=star.radius
                light(star.center+v*(r*1.04),.49*r,heat,.118+.056*cos(i*3.21+t))
            }
        }
        // Pinprick dust streaming upward on the return beam.
        for(i in 0..130) {
            val u=(t*.23+i*.618).wrap(1.0)
            val p=c.base+Y*(2*c.height*u)+polar(TAU*i*.28+u*5.09)*(.58+.062*sin(i*12.13))
            light(p,.156,if(i%3==0)white else cold,sin(PI*u)*.7)
        }
    }
    private fun light(p: V,w: Double,c: V,a: Double) {
        particles.put(p.x.toFloat()).put(p.y.toFloat()).put(p.z.toFloat()).put(w.toFloat())
        particles.put(c.x.toFloat()).put(c.y.toFloat()).put(c.z.toFloat()).put(a.toFloat())
    }
    private fun geometry(){
        glBindVertexArray(mesh);glDrawElements(GL_TRIANGLES,current!!.g.count,GL_UNSIGNED_INT,0)
    }
    private fun quad() { glBindVertexArray(0);glDrawArrays(GL_TRIANGLES,0,3) }
    private var frame=0
    fun render(g: Gallery) {
        // Do driver compilation and texture uploads while the opening scene is being
        // prepared. The first cut to Light Years should be no heavier than any other cut.
        if(frame==0 && g.intro){planets.use();deepSky.use();fields;earth;moon}
        prepare(g)
        shadow.bind()
        glEnable(GL_DEPTH_TEST);glDepthMask(true)
        glClear(GL_DEPTH_BUFFER_BIT)
        val space=current!!.c.run==Run.COSMOS
        val extent=when(current!!.c.run){Run.COSMOS->16f;Run.GRAND,Run.PIXEL->13f;Run.VIADUCT->10f;else->7.5f}
        shade.use();shade.value("casting",true);shade.value("shadowExtent",extent)
        geometry()
        glBindFramebuffer(GL_FRAMEBUFFER,msaa)
        glClear(GL_COLOR_BUFFER_BIT or GL_DEPTH_BUFFER_BIT)
        for(i in 0..1) {
            val side=i*2-1
            glViewport(640*i,0,640,h)
            glDisable(GL_DEPTH_TEST)
            val background=if(space) deepSky else sky
            background.use();background.lens(g,side)
            if(space)background.tex("fieldMap",fields,3)
            else background.value("pixelWorld",current!!.c.run==Run.PIXEL && g.effects)
            quad()
            glEnable(GL_DEPTH_TEST)
            val body=if(space)planets else objectShader
            body.use();body.value("shadowExtent",extent);body.lens(g,side);body.lamps()
            if(space){
                val globe=earth
                val lunar=moon
                body.tex("earthMap",globe,1);body.tex("moonMap",lunar,2);body.tex("fieldMap",fields,3)
            }
            body.tex("shadows",shadow.tex,0)
            geometry()
            glDepthMask(false);glEnable(GL_BLEND);glBlendFunc(GL_ONE,GL_ONE)
            dust.use();dust.lens(g,side);glBindVertexArray(points)
            glDrawArrays(GL_POINTS,0,particles.limit()/8)
            glDepthMask(true);glDisable(GL_BLEND)
        }
        glDisable(GL_DEPTH_TEST)
        glBindFramebuffer(GL_DRAW_FRAMEBUFFER,resolved.fb)
        glBlitFramebuffer(0,0,w,h,0,0,w,h,GL_COLOR_BUFFER_BIT,GL_NEAREST)
        glInvalidateFramebuffer(GL_READ_FRAMEBUFFER,2,intArrayOf(GL_COLOR_ATTACHMENT0,GL_DEPTH_ATTACHMENT),0)
        small.bind();reduce.use();reduce.tex("picture",resolved.tex,0);quad()
        glBindFramebuffer(GL_FRAMEBUFFER,0)
        glViewport(0,0,width,height)
        finish.use()
        finish.tex("picture",resolved.tex,0);finish.tex("bloom",small.tex,1);finish.tex("hud",ui,2)
        val introFade=if(g.intro) min(1.0,(INTRO_SECONDS-g.introTime)*1.85).coerceAtLeast(0.0).toFloat() else 1f
        finish.value("dim",if(g.intro || g.page==Page.SHOW) introFade else .13f)
        finish.value("effects",if(g.effects) 1f else .25f)
        finish.value("hudAlpha",if(g.page!=Page.SHOW || g.paused || g.caption!=null) introFade else min(1f,g.banner.toFloat()*2f))
        quad()
        if(frame++%120==0) {
            val err=glGetError()
            if(err!=0) Log.e("Kugel","GL error ${err.toString(16)}")
        }
    }
}
