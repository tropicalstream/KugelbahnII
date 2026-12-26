package com.rayneo.kugelbahn2

import kotlin.math.*

val chrome=Finish(rgb(0xf1f8ff),6.0)
private val scarlet=paint(0xe12c20)
private val yellow=paint(0xffba21)
private val steel=metal(0x869fba)
private val blue=paint(0x165baf)
private val lamp=lit(0xffe29a)
private const val deckWidth=16.36
// Twice the area of the 6.48 by 4.17 (radii) Steamworks plinth.
private const val deckDepth=2*PI*6.48*4.17/deckWidth

private fun Geometry.bolt(p: V,axis: V) {
    disc(p,axis,.104,.034,dark,10)
    disc(p+axis*.029,axis,.080,.061,chrome,6)
    val tangent=(axis cross if(abs(axis.y)<.8) Y else X).unit()
    rod(p+axis*.059-tangent*.052,p+axis*.059+tangent*.052,.012,ink,4)
}

/** Stamped metal strips. Each punched hole has a wall with its own normals
 * and is open on both sides, including in the shadow pass. */
fun Geometry.strap(a: V,b: V,normal: V,finish: Finish,width: Double=.268) {
    val u=(b-a).unit()
    val v=normal cross u
    val cells=max(2,((b-a).length/.345).roundToInt())
    val step=(b-a).length/cells
    val t=normal*.031
    val half=u*(step*.5)
    val lip=v*(width*.5)
    val r=width*.267
    val n=8
    for(i in 0 until cells) {
        val p=a+u*((i+.5)*step)
        val k=size
        for(j in 0 until n) {
            val c=cos(j*TAU/n)
            val s=sin(j*TAU/n)
            val d=u*c+v*s
            val outer=p+(half*c+lip*s)*(1/max(abs(c),abs(s)))
            val inner=p+d*r
            vert(outer+t,normal,finish);vert(inner+t,normal,finish)
            vert(outer-t,-normal,finish);vert(inner-t,-normal,finish)
            vert(inner+t,-d,steel);vert(inner-t,-d,steel)
        }
        for(j in 0 until n) {
            val first=k+j*6
            val next=k+(j+1)%n*6
            quad(first,next,next+1,first+1)
            quad(first+2,first+3,next+3,next+2)
            quad(first+4,next+4,next+5,first+5)
        }
    }
    face(a+lip+t,b+lip+t,b+lip-t,a+lip-t,finish)
    face(a-lip-t,b-lip-t,b-lip+t,a-lip+t,finish)
    face(a-lip+t,a+lip+t,a+lip-t,a-lip-t,finish)
    face(b-lip-t,b+lip-t,b+lip+t,b-lip+t,finish)
}
fun Geometry.workbench() {
    val q=Y*FLOOR
    slab(q-Y*.17,deckWidth,.34,deckDepth,Finish(rgb(0x162336),4.0))
    slab(q-Y*.37,deckWidth-.24,.09,deckDepth-.24,scarlet)
    for(s in listOf(-1.0,1.0)) {
        val a=q+Z*(deckDepth*.5*s)
        val b=q+X*(deckWidth*.5*s)
        strap(a-X*8.16-Y*.17,a+X*8.16-Y*.17,Z*s,steel,.286)
        strap(b-Z*5.14-Y*.17,b+Z*5.14-Y*.17,X*s,steel,.286)
        for(i in -4..4) bolt(a+v(1.96*i,-.17,s*.035),Z*s)
        slab(a-Z*(.047*s),deckWidth,.056,.089,chrome)
        slab(b-X*(.047*s),.089,.056,deckDepth,chrome)
        slab(a-Z*(.49*s),deckWidth-.84,.018,.045,yellow)
        slab(b-X*(.49*s),.045,.018,deckDepth-.93,yellow)
        for(j in listOf(-1.0,1.0)){
            val foot=q+v(j*7.73,.029,s*4.76)
            slab(foot,.73,.071,.73,scarlet)
            bolt(foot+Y*.053,Y)
        }
    }
    for(x in -7..7) slab(q+X*x.toDouble(),.015,.013,9.19,dark)
    for(z in -4..4) slab(q+Z*z.toDouble(),15.32,.013,.015,dark)
}
fun Geometry.viaduct() {
    val back=-2.9
    // The two trusses straddle the track, rising over the central five panels.
    fun deck(x: Double)=2.27-.04*x
    for(side in listOf(-1.0,1.0)) {
        val z=back+side*.58
        fun low(i: Int): V {
            val x=(i-4)*1.12
            return v(x,deck(x)-.365,z)
        }
        fun high(i: Int)=low(i)+Y*(if(i==0 || i==8) .0 else if(i==1 || i==7) 1.24 else 1.63)
        val out=Z*side
        strap(low(0),low(8),out,scarlet,.30)
        for(i in 0..7){
            val a=high(i)
            val b=high(i+1)
            strap(a,b,out,scarlet,.244)
            if(i in 1..6) {
                val u=if(i%2==1) a else low(i)
                val w=if(i%2==1) low(i+1) else b
                strap(u+out*.069,w+out*.069,out,yellow,.199)
            }
        }
        for(i in 0..8){
            val a=low(i)
            val b=high(i)
            if(i in 1..7){
                strap(a-out*.07,b-out*.07,out,steel,.174)
                bolt(b+out*.107,out)
            }
            bolt(a+out*.107,out)
            if(side>0) {
                slab(a-Z*.58-Y*.013,.114,.154,1.22,blue)
                if(i in 1..7)slab(b-Z*.58,.116,.112,1.23,steel)
            }
        }
    }
    // Portal legs carry the bridge from the outside, clear of the lower rails.
    for(x in listOf(-3.36,3.36)) {
        val top=v(x,deck(x)-.47,-3.97)
        val foot=top.copy(y=FLOOR)
        for(dx in listOf(-.39,.39)){
            val a=foot+X*dx
            strap(a,top+X*dx,Z,scarlet,.314)
            slab(a+Y*.103,.60,.20,.87,blue)
            bolt(a+Y*.214+Z*.281,Y)
        }
        for(i in 0..3) {
            val dir=if(i%2==0) 1 else -1
            val a=foot.mix(top,i*.25)+v(.38*dir,0,.085)
            val b=foot.mix(top,(i+1)*.25)+v(-.38*dir,0,.085)
            strap(a,b,Z,steel,.21)
            bolt(a+Z*.049,Z)
        }
        slab(top+Z*.48,1.29,.225,1.53,blue)
        val brace=top+Z*.76-Y*.95
        for(j in listOf(-.36,.36)) {
            strap(brace+X*j-Z*.76,top+X*j+Z*.75,X,yellow,.226)
        }
    }
    // Bolted guard rails carry the front set of tuned bars.
    for(i in -2..2) {
        val a=v(i*1.18,FLOOR+.045,3.50)
        slab(a,.59,.128,.95,blue)
        val b=a.copy(y=-2.37+i*.057)
        strap(a,b,Z,scarlet,.29)
        slab(b,.26,.091,.72,steel)
        bolt(a+Y*.096+Z*.33,Y)
    }
    // A central mast supports the helical return and a belt-driven warning rotor.
    val axis=v(4.65,0,-.7)
    val bottom=axis+Y*FLOOR
    slab(bottom+Y*.122,1.12,.244,1.04,scarlet)
    for(s in listOf(-1.0,1.0)) {
        val a=bottom+X*(.317*s)
        strap(a,a.copy(y=2.83),Z,blue,.27)
        bolt(a+Y*.264+Z*.33,Y)
    }
    for(i in 0..5){
        val a=axis+v(if(i%2==0) -.30 else .30,i*.96-2.88,.075)
        val b=a+v(if(i%2==0) .60 else -.60,.96,0)
        strap(a,b,Z,yellow,.19)
        bolt(a+Z*.054,Z)
    }
    for(i in 0..2){
        val u=(i+.5)/3
        val a=axis+Y*(2.084-1.49*u-.30)
        val side=if(i%2==0) 1 else -1
        val b=a+X*((2.2-.44*ease(u))*side)
        strap(a,b,Z,steel,.19)
        slab(b,.40,.092,.17,scarlet)
    }
    slab(axis+Y*2.86,1.02,.243,.60,scarlet)
    rod(axis+Y*2.85,axis+Y*3.55,.092,chrome)
    disc(axis+Y*3.04,Y,.127,.206,lamp)
}
fun Geometry.rotor(){
    for(i in 0..3) {
        val d=X.rotate(Y,i*PI/2)
        val w=d cross Y
        strap(d*.14,d*1.39,Y,if(i%2==0) scarlet else yellow,.253)
        box(d*1.32+Y*.11,d*.109,Y*.139,w*.173,if(i%2==0) yellow else blue)
        disc(d*1.32+Y*.25,Y,.083,.059,lamp,10)
    }
    disc(O,Y,.257,.202,chrome,16)
    bolt(Y*.114,Y)
}

fun Geometry.trolley() {
    slab(O,1.03,.307,.621,yellow)
    slab(Y*.177,1.11,.059,.65,steel)
    for(s in listOf(-1.0,1.0)){
        for(w in listOf(-1.0,1.0)){
            val q=v(s*.372,.151,w*.327)
            disc(q,Z,.143,.121,scarlet,14)
            bolt(q+Z*(w*.072),Z*w)
        }
        strap(v(s*.466,-.03,-.364),v(s*.466,-.03,.364),Y,steel,.154)
    }
    for(i in -2..2) {
        box(v(i*.185,0,.318),v(.05,0,0),v(.078,.137,0),Z*.009,black)
    }
    disc(-Y*.127,Z,.151,.37,steel,14)
}

fun Geometry.tackle(length: Double) {
    val p=-Y*length
    for(s in listOf(-1,1)) {
        val d=X*(.125*s)
        rod(d,p+d,.023,chrome,6)
    }
    disc(p,Z,.18,.16,scarlet,18)
    bolt(p+Z*.09,Z)
    val q=p-Y*.391
    rod(p,q+Y*.164,.049,chrome)
    tube(List(22){i->q+Y.rotate(Z,1.57*PI*i/21)*.169},.046,chrome,8)
    disc(q+X*.169,Y,.046,.098,chrome,8,.008)
}
