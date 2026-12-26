in vec3 world,norm,objectN;
flat in vec4 finish;
uniform highp sampler2DShadow shadows;
out vec4 color;
uniform vec4 beads[8];
uniform vec3 colors[8];
uniform vec3 railAlong,railSide,railTint;
float power4(float x){x*=x;return x*x;}
float shadow(vec3 p,float d) {
    vec3 u=sunCoord(p)*.5+.5;
    u.z-=.0012+.0014*(1.-d);
    const vec2 t=vec2(.00061,.00026);
    return .25*(texture(shadows,u+vec3(t,0))+texture(shadows,u-vec3(t,0))+
                texture(shadows,u+vec3(t.y,-t.x,0))+texture(shadows,u-vec3(t.y,-t.x,0)));
}
// A silver sphere reflects the light tent, the darker room below it and both
// rails. For the rail reflections intersect the reflected ray with the local
// rail cylinders in the plane perpendicular to their axis.
vec3 railImage(vec3 room, vec3 ray, vec3 p, vec3 across, vec3 up, float signX) {
    vec2 ray2=vec2(dot(ray,across),dot(ray,up));
    vec2 center=vec2(.145*signX,-.196)-vec2(dot(p,across),dot(p,up));
    float d=dot(ray2,ray2)+.00001;
    float u=max(0.,dot(center,ray2)/d);
    vec2 separation=center-u*ray2;
    float dist=length(separation);
    float visibility=(1.-smoothstep(.038,.054,dist))*(1.-smoothstep(.48,1.,u));
    vec3 metal=signX>0. ? railTint : vec3(.73,.83,.94);
    vec3 strip=metal*(.40+.45*smoothstep(.006,.028,dist))+.13;
    return mix(room,strip,visibility*.86);
}
vec3 silverImage(vec3 r,vec3 n,vec3 p,float nv,float sh) {
    float h=r.y+.08*r.z;
    // Broad rectangular ceiling lights with dark seams, plus the smaller key.
    vec3 room=mix(vec3(.42,.39,.355),vec3(.075,.092,.119),smoothstep(-.84,.01,h));
    room=mix(room,vec3(.55,.60,.68),smoothstep(.03,.28,h));
    room+=vec3(.31,.31,.30)*smoothstep(.34,.98,h);
    float softBox=(1.-smoothstep(.13,.20,abs(h-.47)))*(1.-smoothstep(.76,.92,abs(r.x)));
    float edgeBox=(1.-smoothstep(.025,.09,abs(r.x+.80)))*smoothstep(-.31,.04,h);
    room+=vec3(.46,.46,.45)*softBox+.29*edgeBox;
    room+=vec3(.27,.25,.21)*(1.-smoothstep(.014,.095,abs(h+.29)));
    room+=vec3(.18,.20,.23)*power4(max(0.,-r.z));
    room+=.65*power4(power4(max(dot(r,sun),0.)));
    if(dot(railAlong,railAlong)>.5) {
        vec3 up=cross(railSide,railAlong);
        room=railImage(room,r,p,railSide,up,-1.);
        room=railImage(room,r,p,railSide,up,1.);
        room*=.72+.28*smoothstep(-1.,-.24,dot(n,up));
    }
    room*=.80+.20*sh;
    return mix(room,vec3(.97,.98,1.),.82*power4(1.-nv));
}
// SURFACES
void main() {
#ifdef PLANETARIUM
    if(finish.a>8.5){color=vec4(astronomical(finish.a,normalize(norm),normalize(eye-world),finish.rgb),1.);return;}
#endif
    vec3 n=normalize(norm),v=normalize(eye-world);
    vec3 base=finish.rgb;
    float k=finish.a;
    vec3 r=reflect(-v,n);
    float nv=clamp(dot(n,v),0.,1.);
    float edge=power4(1.-nv);
    float d=max(dot(n,sun),0.);
    float sh=shadow(world,d);
    float fill=max(0.,dot(n,vec3(.80,.35,-.48)));
    float light=0.29+.22*n.y+.64*d*(.16+.84*sh);
    vec3 c=base*(vec3(.88,.91,1.)*light+vec3(1.,.76,.42)*.1+sky*fill*.66);
    float key=max(0.,dot(r,sun));
    float s=power4(power4(key));
    float strip=power4(clamp(1.-abs(r.y-.48)*2.4,0.,1.));
    float panel=smoothstep(.82,.99,dot(r,vec3(.803,.403,-.44)));
    if(k>7.5){
        // Glossy enamel. Keep the tint visible even when a second ball is small.
        c=base*(.50+.38*d*(.3+.7*sh)+.28*nv+.14*fill);
        c+=vec3(.86,.94,1.)*(.48*strip+.37*panel+.25*edge)+.92*s*s;
    } else if(k>6.5) {
        c=base*silverImage(r,n,world-beads[0].xyz,nv,sh);
    } else if(k>5.5){
        // Two strip lights, a cool skylight and a warmer reflected deck.
        float h=r.y+.12*r.x;
        float stripe=1.-smoothstep(.045,.18,abs(h-.38));
        float rim=1.-smoothstep(.022,.118,abs(h+.38));
        float glass=smoothstep(.49,.88,h);
        vec3 studio=mix(vec3(.20,.26,.36),vec3(.42,.56,.70),smoothstep(-.5,.28,h));
        studio*=.41+.59*smoothstep(.018,.155,abs(h-.115));
        studio+=vec3(.56,.61,.66)*stripe+vec3(.65,.53,.43)*rim+vec3(.61,.64,.69)*glass;
        c=studio*(.71+.29*sh)+.22*edge+.47*panel+1.4*s*s;
    } else if(k>4.5){
        float u=world.z*46.+world.y*55.+2.7*sin(world.x*2.+world.z*4.)+.42*sin(121.*world.z);
        float grain=.73+.12*sin(u)+.12*cos(2.7*u)+.062*sin(5.5*u);
        c=base*grain*(.42+.68*sh)+vec3(.26,.119,.048)*(strip*.5+s*s);
    } else if(k>3.5) {
        float range=length(world.xz);
        float a=atan(world.z,world.x);
        float engraving=.46+.27*sin(range*35.+.29*sin(8.*a));
        c=base*(.60+.40*engraving)*(.62+.60*sh)+sky*(.19*sh)*max(0.,1.-.16*range);
        c+=.1*accent*power4(max(0.,dot(v,normalize(vec3(.12,.58,.8)))));
    } else if(k>2.5) {
        float w=abs(objectN.y+.28*sin(4.*objectN.x)*cos(4.*objectN.z));
        vec3 fire=mix(base,vec3(1.,.99,.88),.84*(1.-smoothstep(.05,.13,w)));
        c=fire*(.33+.55*d+.20*edge+.26*nv)+base*(.09+fill*.34);
        c+=vec3(.15,.24,.36)*strip+1.10*s*s*s+.46*panel+.44*edge;
    } else if(k>1.5) {
        c=base*(1.05+.18*nv)+.07;
    } else {
        if(k>.5) {
            vec3 env=base*(.27+.34*r.y+.19*abs(r.x)+.17*sin(r.y*14.));
            env+=base*(.61*strip+.49*panel)+.5*sky*fill;
            c=mix(c,env,.55)+base*(.23*edge+.12*d);
        }
        c+=vec3(1.,.94,.82)*(s*s*(.32+.68*sh)+.12*strip+.08*panel)+edge*(.19+.28*sky);
    }
    if(k<1.5 || (k>3.5 && k<6.5)){
        vec3 shine=vec3(0.);
        for(int i=0;i<8;i++) {
            vec3 d=beads[i].xyz-world;
            float dd=dot(d,d);
            float l=max(dot(n,d),0.)*inversesqrt(.012+dd);
            shine+=colors[i]*beads[i].w*(.22+.78*l)/(.28+dd*4.5);
        }
        c+=shine*(k>3.5 ? vec3(.32) : .28*base+.075);
    }
    float fade=clamp(.032*(length(eye-world)-focus),0.,.31);
    color=vec4(mix(c,sky*.28,fade),1.);
}
