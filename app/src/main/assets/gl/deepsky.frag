in vec2 uv;
out vec4 color;
vec3 pinpoints(vec2 p){
    vec2 index=floor(p);
    vec2 j=fract(p)-.5;
    vec3 seed=fract(index.xyx*vec3(.1031,.1030,.0973));
    seed+=dot(seed,seed.yzx+33.33);
    vec3 r=fract((seed.xxy+seed.yzz)*seed.zyx);
    vec2 d=j-(r.xy-.5)*.74;
    float star=max(0.,1.-dot(d,d)*215.);
    return mix(vec3(.39,.66,.95),vec3(1.,.88,.64),r.y)*star*star*smoothstep(.71,1.,r.z);
}
void main(){
    vec2 q=(uv-.5)*vec2(1.33333,1.);
    vec3 ray=normalize(-backV*zoom*.5+rightV*q.x+upV*q.y);
    vec2 st=sphereUV(ray);
    vec2 p=st*vec2(3.,1.5);
    vec2 neb=field(p+.17*field(p*2.));
    float y=dot(ray,normalize(vec3(-.34,1.,.25)))+.24*(neb.r-.5);
    float band=exp(-abs(y)*5.8);
    float veil=clamp((neb.g*.85+field(4.*p).r*.39-.26)*band,0.,1.);
    vec3 c=mix(vec3(.056,.14,.32),vec3(.38,.073,.29),smoothstep(.24,.90,neb.r))*veil;
    c+=vec3(.008,.012,.038)+vec3(.075,.093,.27)*neb.g*neb.g;
    c*=.51+.65*smoothstep(.19,.68,neb.r);
    c+=pinpoints(st*vec2(165.,84.))*.76;
    c+=pinpoints(st*vec2(321.,169.))*(.33+band*.48);
    color=vec4(c,1.);
}
