package com.rayneo.kugelbahn2

import kotlin.math.*

const val TAU = 2 * PI
data class V(val x: Double,val y: Double,val z: Double) {
    operator fun plus(o: V) = V(x+o.x,y+o.y,z+o.z)
    operator fun minus(o: V) = V(x-o.x,y-o.y,z-o.z)
    operator fun unaryMinus() = V(-x,-y,-z)
    operator fun times(k: Double) = V(x*k,y*k,z*k)
    infix fun dot(o: V) = x*o.x+y*o.y+z*o.z
    infix fun cross(o: V) = V(y*o.z-z*o.y,z*o.x-x*o.z,x*o.y-y*o.x)
    val length get() = sqrt(this dot this)
    fun unit() = this*(1/max(1e-10,length))
    fun mix(to: V,k: Double) = this+(to-this)*k
    fun rotate(axis: V,a: Double) = this*cos(a)+(axis cross this)*sin(a)+axis*((axis dot this)*(1-cos(a)))
}
fun v(x: Number,y: Number,z: Number) = V(x.toDouble(),y.toDouble(),z.toDouble())
val X = v(1,0,0)
val Y = v(0,1,0)
val Z = v(0,0,1)
val O = v(0,0,0)
fun polar(a: Double) = V(cos(a),0.0,sin(a))
fun rgb(hex: Int) = v(hex shr 16 and 255,hex shr 8 and 255,hex and 255)*(1/255.0)
fun Double.wrap(d: Double) = (this % d + d) % d
fun ease(f: Double) = f*f*(3-2*f)
fun basis(p: V,x: V=X,y: V=Y,z: V=Z) = floatArrayOf(
    x.x.toFloat(), x.y.toFloat(), x.z.toFloat(),0f,
    y.x.toFloat(), y.y.toFloat(), y.z.toFloat(),0f,
    z.x.toFloat(), z.y.toFloat(), z.z.toFloat(),0f,
    p.x.toFloat(), p.y.toFloat(), p.z.toFloat(),1f)
fun turn(axis: V,a: Double,p: V=O,s: Double=1.0) =
    basis(p,X.rotate(axis,a)*s,Y.rotate(axis,a)*s,Z.rotate(axis,a)*s)
fun pivot(p: V,axis: V,a: Double) = turn(axis,a,p-p.rotate(axis,a))
data class Camera(val eye: V,val at: V,val zoom: Double,val lateral: V?=null) {
    val back = (eye-at).unit()
    val right = lateral ?: (Y cross back).unit()
    val up = back cross right
    val focus = (eye-at).length
    // Swing around the model, even when the two views face in opposite directions.
    fun blend(other: Camera,s: Double): Camera {
        val a=atan2(back.x,back.z)
        val da=(atan2(other.back.x,other.back.z)-a+PI).wrap(TAU)-PI
        val b=asin(back.y)
        val el=b+s*(asin(other.back.y)-b)
        val az=a+s*da
        val q=at.mix(other.at,s)
        val dir=V(cos(el)*sin(az),sin(el),cos(el)*cos(az))
        return Camera(q+dir*(focus+(other.focus-focus)*s),q,zoom+(other.zoom-zoom)*s)
    }
    fun pan(p: V) = (((p-at) dot right)*zoom / (max(2.2, (eye-p) dot back)*1.33)).coerceIn(-.97,.97).toFloat()
}
