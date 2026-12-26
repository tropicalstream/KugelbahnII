#version 300 es
precision highp float;
precision highp int;
uniform vec3 eye, rightV, upV, backV;
uniform float shadowExtent;
uniform float zoom, eyeOffset, focus, clockTime;
uniform vec3 sky, accent;
const vec3 sun=vec3(-0.457496,0.853841,0.247094);
vec3 sunCoord(vec3 p) {
    vec3 a=normalize(cross(vec3(0,1,0),sun));
    return vec3(dot(p,a)/shadowExtent,dot(p,cross(sun,a))/shadowExtent,-dot(p,sun)/11.);
}
vec4 camera(vec3 p) {
    vec3 v=p-eye;
    float z=-dot(v,backV);
    float dx=clamp(eyeOffset*(z/focus-1.),-.027*abs(z),.027*abs(z));
    return vec4(dot(v,rightV)*zoom*.75+dx,dot(v,upV)*zoom,1.005*z-.2406,z);
}
