in vec4 light;
out vec4 color;
void main() {
    vec2 q=gl_PointCoord*2.-1.;
    float d=max(0.,1.-dot(q,q));
    color=vec4(light.rgb*d*d*light.w,1.);
}
