package com.rayneo.kugelbahn2

import kotlin.math.*

// One indexed buffer per sculpture. A palette of rigid transforms moves independent parts.
data class Finish(val tint: V,val type: Double)
fun paint(c: Int)=Finish(rgb(c),0.0)
fun metal(c: Int)=Finish(rgb(c),1.0)
fun lit(c: Int)=Finish(rgb(c),2.0)
fun gem(c: Int)=Finish(rgb(c),3.0)
val gold=metal(0xf9b25c)
val silver=metal(0xbfdef4)
val brass=metal(0xb16e36)
val dark=metal(0x344560)
val ivory=paint(0xffefd0)
val ink=paint(0x192740)
val black=paint(0x0e1421)
val flame=lit(0xffb851)
val pearl=lit(0xfff4c7)
const val STRIDE=11
class Geometry {
    var data=FloatArray(65536)
    var indices=IntArray(65536)
    var used=0
    var count=0
    var joint=0
    val size get()=used/STRIDE
    fun vert(p: V,n: V,m: Finish) {
        if(used+STRIDE>data.size) data=data.copyOf(data.size*2)
        data[used++]=p.x.toFloat();data[used++]=p.y.toFloat();data[used++]=p.z.toFloat()
        data[used++]=n.x.toFloat();data[used++]=n.y.toFloat();data[used++]=n.z.toFloat()
        data[used++]=m.tint.x.toFloat();data[used++]=m.tint.y.toFloat();data[used++]=m.tint.z.toFloat()
        data[used++]=m.type.toFloat();data[used++]=joint.toFloat()
    }
    fun quad(a: Int,b: Int,c: Int,d: Int) {
        if(count+6>indices.size) indices=indices.copyOf(indices.size*2)
        indices[count++]=a;indices[count++]=b;indices[count++]=c
        indices[count++]=c;indices[count++]=d;indices[count++]=a
    }
    fun face(a: V,b: V,c: V,d: V,m: Finish) {
        val n=((b-a) cross (c-a)).unit()
        val k=size
        vert(a,n,m);vert(b,n,m);vert(c,n,m);vert(d,n,m)
        quad(k,k+1,k+2,k+3)
    }
    fun box(p: V,x: V,y: V,z: V,m: Finish) {
        fun side(x: V,y: V,z: V) {
            val o=p+z
            face(o-x-y,o+x-y,o+x+y,o-x+y,m)
            val w=p-z
            face(w-x+y,w+x+y,w+x-y,w-x-y,m)
        }
        side(x,y,z);side(y,z,x);side(z,x,y)
    }
    fun slab(p: V,w: Double,h: Double,d: Double,m: Finish)=box(p,X*(w*.5),Y*(h*.5),Z*(d*.5),m)
    private fun link(k: Int,n: Int) {
        for(i in 0 until n) {
            val a=k+i
            val b=k+(i+1)%n
            quad(a-n,b-n,b,a)
        }
    }
    fun tube(path: List<V>,r: Double,m: Finish,n: Int=7) {
        if(path.size<2) return
        var axis=O
        for(i in path.indices) {
            val d=(path[min(i+1,path.lastIndex)]-path[max(i-1,0)]).unit()
            if(i==0 || abs(axis dot d)>.93) axis=if(abs(d.y)<.8) Y else X
            val w=(d cross axis).unit()
            axis=w cross d
            val k=size
            for(j in 0 until n) {
                val a=j*TAU/n
                val normal=axis*cos(a)+w*sin(a)
                vert(path[i]+normal*r,normal,m)
            }
            if(i>0) link(k,n)
        }
    }
    fun rod(a: V,b: V,r: Double,m: Finish,n: Int=8) {
        if((b-a).length>.0001) tube(listOf(a,b),r,m,n)
    }
    fun disc(p: V,axis: V,r: Double,h: Double,m: Finish,n: Int=24,r2: Double=r) {
        val u=(axis cross if(abs(axis.y)<.9) Y else Z).unit()
        val w=axis cross u
        val a=p-axis*(h/2)
        val b=p+axis*(h/2)
        val slope=(r-r2)/h
        val k=size
        for(j in 0..3) {
            for(i in 0 until n) {
                val d=u*cos(TAU*i/n)+w*sin(TAU*i/n)
                val q=if(j<2) a+d*r else b+d*r2
                vert(q,when(j){0 -> -axis;3 -> axis;else -> (d+axis*slope).unit()},m)
            }
        }
        link(k+2*n,n)
        for(i in 1 until n-1 step 2) {
            val z=k+3*n
            quad(k,k+min(i+2,n-1),k+i+1,k+i)
            quad(z,z+i,z+i+1,z+min(i+2,n-1))
        }
    }
    fun orb(p: V,r: Double,m: Finish,n: Int=12) {
        for(i in 0..n/2) {
            val a=PI*(i.toDouble()/(n/2)-.5)
            val k=size
            for(j in 0 until n) {
                val d=polar(-TAU*j/n)*cos(a)+Y*sin(a)
                vert(p+d*r,d,m)
            }
            if(i>0) link(k,n)
        }
    }
    fun rim(p: V,axis: V,r: Double,w: Double,m: Finish,n: Int=36,sides: Int=6) {
        val x=(axis cross if(abs(axis.y)<.9) Y else Z).unit()
        val y=axis cross x
        for(i in 0..n) {
            val d=x*cos(TAU*i/n)+y*sin(TAU*i/n)
            val k=size
            for(j in 0 until sides) {
                val normal=d*cos(-TAU*j/sides)+axis*sin(-TAU*j/sides)
                vert(p+d*r+normal*w,normal,m)
            }
            if(i>0)link(k,sides)
        }
    }
}
