in vec2 uv;
uniform sampler2D picture, bloom, hud;
uniform float dim, effects, hudAlpha;
out vec4 color;
vec3 blur(vec2 p,vec2 off){
    vec2 q=p+off*vec2(1./320.,1./120.);
    q.x=clamp(q.x,step(.5,p.x)*.5+.0016,step(.5,p.x)*.5+.4984);
    return texture(bloom,q).rgb;
}
void main() {
    vec3 c=texture(picture,uv).rgb;
    vec3 sum=blur(uv,vec2(0.))*2.;
    for(int i=0;i<8;i++){
        float a=float(i)*.785398;
        vec2 d=vec2(cos(a),sin(a));
        sum+=blur(uv,d*1.17)+.6*blur(uv,d*3.15);
    }
    c+=sum*(effects*.032);
    vec4 ui=texture(hud,vec2(fract(uv.x*2.),1.-uv.y))*hudAlpha;
    color=vec4(c*dim*(1.-ui.a)+ui.rgb,1.);
}
