uniform sampler2D earthMap;
uniform sampler2D moonMap;

// Ray coordinates are evaluated separately for the two eyes on a bounding sphere.
// The disk is an optical illustration of light bending, not a relativistic solver.
vec3 horizon(vec3 origin,vec3 ray){
    vec3 away=normalize(eye-origin);
    vec3 tangent=normalize(cross(vec3(.17,.98,.06),away));
    vec3 impact=cross(ray,cross(eye-origin,ray));
    vec2 q=vec2(dot(impact,tangent),dot(impact,cross(away,tangent)))/1.16;
    float r=length(impact)/1.16;
    float a=atan(q.y,q.x);
    float slope=.16+.31*abs(away.y);
    float arc=abs(length(vec2(q.x,q.y*1.12))-1.19);
    float farSide=exp(-arc*7.5)*smoothstep(-.09,.64,q.y);
    float lower=exp(-abs(r-1.058)*13.)*(1.-smoothstep(-.8,.0,q.y));
    float front=abs(q.y+.14*sqrt(max(0.,1.2-q.x*q.x)));
    float side=exp(-front*4./slope)*smoothstep(.38,.98,r+.76*smoothstep(.045,.23,-q.y));
    float streak=farSide+.43*lower+side*1.67;
    float ring=exp(-abs(r-.972)*58.);
    float fall=1.-smoothstep(1.42,2.29,r);
    if(r>1.32 && fall*streak<.062) discard;
    float spin=a*.33-clockTime*.32;
    float s=field(vec2(spin,.60*r+front*.62)).x;
    float ridges=.79+.15*sin((front+.17*s)*140.+3.*a)+.06*cos(r*91.);
    float f=(streak*1.42*fall*mix(.54,1.22,s)*ridges+ring*1.35)*(.91-.31*q.x);
    if(r<.925 && q.y>.0) f*=smoothstep(.87,.93,r);
    vec3 fire=mix(vec3(1.,.29,.048),vec3(1.,.84,.51),smoothstep(.45,2.,f));
    return mix(vec3(.003,.002,.006),vec3(.023,.027,.073),smoothstep(1.,1.65,r))+fire*f;
}

vec3 spiral(vec3 origin,vec3 ray){
    vec3 axis=normalize(vec3(-.19,.92,.35));
    vec3 p=eye-origin;
    float denom=dot(ray,axis);
    if(abs(denom)<.02)discard;
    float at=-dot(p,axis)/denom;
    if(at<0.)discard;
    vec3 d=(p+ray*at)/3.30;
    float r=length(d);
    if(r>1.)discard;
    float a=atan(dot(d,normalize(cross(axis,vec3(1,0,0)))),d.x);
    float ph=a-r*6.8+.09*clockTime;
    vec2 n=field(vec2(cos(ph),sin(ph))*r*.95);
    float arm=.5+.5*cos(2.*ph+n.g*2.6);
    vec2 dust=field(d.xz*4.35+field(d.xz*2.4)*.12);
    float lane=.43+.57*smoothstep(.17,.68,dust.r);
    float mist=(.25+arm*arm*1.17)*(.24+.76*n.r)*lane*(.38+.94*dust.g)*(1.-smoothstep(.55,1.,r));
    float core=1.28*exp(-r*6.5)+1.14*exp(-r*21.);
    if(mist+core<.072)discard;
    return vec3(1.,.78,.51)*core+mix(vec3(.26,.51,1.36),vec3(.96,.27,.81),dust.r*dust.r)*mist;
}

vec3 astronomical(float kind,vec3 n,vec3 view,vec3 o){
    float nv=max(0.,dot(n,view));
    vec3 l=normalize(vec3(-.76,.46,.62));
    float day=dot(n,l);
    float diffuse=.058+.99*smoothstep(-.14,.72,day);
    float rim=atmosphere(nv);
    if(kind<9.5){
        vec2 st=sphereUV(normalize(objectN));
        vec3 ground=texture(earthMap,st).rgb;
        vec2 cloud=field(st*vec2(3.,1.5)+vec2(.002*clockTime,.0));
        float opacity=smoothstep(.615,.905,cloud.r-.16*cloud.g+.18*field(st*14.).g);
        vec3 air=vec3(.045,.42,1.);
        ground=ground*vec3(.86,1.04,1.18)+vec3(.0,.029,.114);
        vec3 sea=mix(ground,vec3(.92,.96,.99),opacity*.65);
        sea+=vec3(.29,.35,.41)*pow(max(0.,dot(n,normalize(l+view))),42.);
        return sea*diffuse+air*(.054+.94*rim)*(.34+.72*diffuse);
    }
    if(kind<10.5){
        vec2 st=sphereUV(normalize(objectN));
        vec3 albedo=texture(moonMap,st).rgb;
        return albedo*vec3(.86,.88,.98)*(.13+max(.0,day)*.89)+rim*.11;
    }
    if(kind<12.5){
        vec2 st=sphereUV(n);
        vec2 uv=vec2(st.x*3.+clockTime*.021,st.y*2.);
        vec2 n1=field(uv+field(st*6.+clockTime*.009)*.12);
        float a=n1.r*.66+n1.g*.34+field(uv*4.).x*.30;
        float heat=smoothstep(.23,1.02,a);
        vec3 fire=(kind>11.5)?vec3(1.,.095,.035):vec3(1.,.36,.031);
        return mix(fire*vec3(.63,.23,.21),vec3(1.22,.92,.44),heat*heat)*(.95+nv*.3)+fire*(.26+.44*rim);
    }
    vec3 axis=normalize(vec3(.32,.93,.18));
    if(kind<13.5){
        float y=dot(n,axis)+.007*(field(n.xz*2.).r-.5);
        float stripes=.5+.28*sin(y*21.)+.094*sin(y*101.)+.11*cos(y*42.);
        vec3 base=mix(vec3(.78,.44,.24),vec3(1.,.94,.76),stripes);
        vec3 pt=world-o;
        float t=-dot(axis,pt)/dot(axis,l);
        float r=length(pt+t*l);
        float shade=float(t>.0 && r>1.69 && r<2.81 && abs(r-2.395)>.045);
        return base*(.16+.92*max(0.,day))*(1.-.40*shade)+vec3(.38,.41,.52)*rim;
    }
    if(kind<14.5){
        vec3 p=world-o;
        float r=length(p);
        float lines=.75+.08*sin(r*310.)+.10*cos(r*77.)+.15*sin(r*26.);
        float shade=dot(p,l)<.0?smoothstep(1.35,1.48,length(cross(p,l))):1.;
        return mix(vec3(.59,.45,.31),vec3(1.,.87,.71),smoothstep(1.73,2.02,r))*lines*(.19+.81*shade);
    }
    if(kind<15.5)return horizon(o,-view);
    return spiral(o,-view);
}
