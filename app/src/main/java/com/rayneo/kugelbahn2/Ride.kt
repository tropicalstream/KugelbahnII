package com.rayneo.kugelbahn2

import kotlin.math.*

/** Centre-of-marble camera. Use a short chord of the path to soften the sampled tangent.
 * Rail gauge supplies the horizon on an inversion so looking straight up never flips the eye pair.
 * The lift has its own horizon that turns from the intake towards the departure rail.
 */
class Ride(private val course: Course) {
    private val wheel=course.sections.firstOrNull{it.kind==Feature.WHEEL}
    private val firstLoop=course.rail.firstOrNull{it.loop}?.t ?: -2.0
    private val lastLoop=course.rail.lastOrNull{it.loop}?.t ?: -2.0
    fun shot(t: Double,yaw: Double,pitch: Double): Camera {
        val time=t.wrap(course.lap)
        val ball=course.sample(time)
        // Filter the viewing direction only. The camera position stays on the marble.
        var forward=O
        var gauge=O
        for(i in -6..6){
            val k=exp(-.067*i*i)
            val axis=axes((time+.024*i).wrap(course.lap))
            forward+=axis.first*k
            gauge+=axis.second*k
        }
        val tangent=forward.unit()
        val right=(gauge-tangent*(gauge dot tangent)).unit()
        val up=(right cross tangent).unit()
        // Look through each bend while staying on the tangent at straight sections.
        val cosmic=course.run==Run.COSMOS
        val aim=if(cosmic && time<course.descent) {
            val q=course.sample(min(time+.57,course.descent)).p-ball.p
            val fade=ease((min(time,course.descent-time)/.62).coerceIn(.0,1.0))
            atan2(q dot right,max(.025,q dot tangent)).coerceIn(-.57,.57)*fade
        } else .0
        val side=right.rotate(up,-yaw*.8-aim)
        val f=tangent.rotate(up,-yaw*.8-aim).rotate(side,pitch*.7-if(cosmic).12 else .19)
        return Camera(ball.p,ball.p+f*1.48,if(cosmic) 1.17 else 1.36,side)
    }
    private fun axes(time: Double): Pair<V,V> {
        val ahead=course.sample(time+.099)
        val behind=course.sample(time-.053)
        var f=(ahead.p-behind.p).unit()
        var hint=f cross Y
        if(wheel!=null && time in wheel.a.t..wheel.b.t) {
            val a=PI*(time-wheel.a.t)/wheel.duration
            // An upright gondola turns the rider outwards instead of inverting the horizon.
            f=v(-cos(a),-.66*sin(a),sin(a)).unit()
            hint=f cross Y
        } else if(course.run==Run.PINS && course.sample(time).air) {
            // Keep the rider looking down the slope during a rebound.
            f=(Pegboard.down+X*(f.x*.82)).unit()
            hint=f cross Pegboard.normal
        } else if(time in firstLoop-.15..lastLoop+.15) {
            hint=if(course.run==Run.SKY) -Z else Z
        } else if(time>course.descent-.17 || time<.17) {
            val u=if(time<.17) 1.0 else ((time-course.descent)/course.liftTime).coerceIn(0.0,1.0)
            val w=sin(PI*u)
            when(course.run.lift) {
                Lift.WHEEL -> {
                    // Let the wheel itself act as the visual reference on the vertical climb.
                    f=(f+v(.83,0,-1.3)*w).unit()
                    hint=f cross Y
                }
                Lift.CHAIN -> {
                    // Let the rider look out of the open lift while climbing.
                    val a=(PI-.58)*(1-ease(min(1.0,u*3.9)))+.58*(1-ease(u))
                    val outward=v(cos(a),0,sin(a))
                    val face=ease(min(1.0,min(u*6,(1-u)*7)))
                    f=f.mix((outward+Y*(.66-.77*u)).unit(),face).unit()
                    hint=outward cross Y
                }
                Lift.SCREW -> {
                    // Round the near U-turn at the screw discharge before looking down the chute.
                    val end=if(time<.17) time else time-course.lap
                    if(end>-.16) {
                        val a=PI*(1-ease(((end+.16)/.32).coerceIn(.0,1.0)))
                        val arc=v(cos(a),.24*sin(a),-sin(a))
                        f=f.mix(arc,min(1.0,(.16-abs(end))/.05)).unit()
                    }
                    hint=f cross Y
                }
            }
        }
        return f to (hint-f*(hint dot f)).unit()
    }
}
